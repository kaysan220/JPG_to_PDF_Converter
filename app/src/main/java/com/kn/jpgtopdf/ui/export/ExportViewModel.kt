package com.kn.jpgtopdf.ui.export

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.ExportOptions
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.domain.model.SettingsValidator
import com.kn.jpgtopdf.domain.usecase.GenerateFileNameUseCase
import com.kn.jpgtopdf.domain.usecase.GeneratePdfUseCase
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import kotlin.coroutines.cancellation.CancellationException

/** Where the export screen is in the create-PDF flow. */
sealed interface ExportPhase {
    /** Nothing created yet (or the previous result was discarded). */
    data object Idle : ExportPhase

    /** [total] is 0 until the page count is known. */
    data class Generating(val page: Int, val total: Int) : ExportPhase

    /** The files are in `cache/export/`. [filePaths] are their absolute paths. */
    data class Done(
        val pageCount: Int,
        val fileCount: Int,
        val totalBytes: Long,
        val filePaths: List<String>
    ) : ExportPhase

    data class Failed(val error: ExportError, val detail: String?) : ExportPhase

    /** The user cancelled; nothing was left in the cache. */
    data object Cancelled : ExportPhase
}

data class ExportUiState(
    val mode: ExportMode,
    val quality: Quality,
    /** Text of the file name field (without extension). */
    val name: String,
    val phase: ExportPhase
) {
    val isGenerating: Boolean get() = phase is ExportPhase.Generating

    /** Mode, quality and name can change unless a PDF is being created. */
    val optionsEnabled: Boolean get() = !isGenerating
}

/**
 * Export screen: options, creating the files, progress and cancel. The work runs in
 * [viewModelScope], so it survives rotation; leaving the screen cancels it and the use case
 * deletes the partial files.
 *
 * Mode and quality live in the [session] (and are saved from there). The file name is kept here,
 * in [SavedStateHandle]: it starts as the automatic name, and if the user leaves it unchanged the
 * name is built again from the time **Buat PDF** is pressed (spec 02 §8).
 */
class ExportViewModel(
    private val session: SessionViewModel,
    private val generatePdf: GeneratePdfUseCase,
    private val savedStateHandle: SavedStateHandle,
    private val fileNames: GenerateFileNameUseCase = GenerateFileNameUseCase(),
    private val now: () -> LocalDateTime = { LocalDateTime.now() }
) : ViewModel() {

    // The automatic name shown when the screen opened; a field equal to it counts as "not changed".
    private val autoName: String = savedStateHandle.get<String>(KEY_AUTO_NAME)
        ?: fileNames.defaultBaseName(now()).also { savedStateHandle[KEY_AUTO_NAME] = it }

    private val name = MutableStateFlow(savedStateHandle.get<String>(KEY_NAME) ?: autoName)
    private val phase = MutableStateFlow<ExportPhase>(ExportPhase.Idle)
    private var job: Job? = null

    val state: StateFlow<ExportUiState> = combine(
        session.exportMode, session.quality, name, phase, ::ExportUiState
    ).stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        ExportUiState(session.exportMode.value, session.quality.value, name.value, phase.value)
    )

    fun onModeSelected(mode: ExportMode) {
        if (state.value.isGenerating || mode == session.exportMode.value) return
        discardResult()
        session.updateExportMode(mode)
    }

    fun onQualitySelected(quality: Quality) {
        if (state.value.isGenerating || quality == session.quality.value) return
        discardResult()
        session.updateQuality(quality)
    }

    fun onNameChanged(text: String) {
        if (state.value.isGenerating || text == name.value) return
        discardResult()
        name.value = text
        savedStateHandle[KEY_NAME] = text
    }

    /** **Buat PDF**: creates the files for the current session. Ignored while already running. */
    fun onGenerateClicked() {
        if (state.value.isGenerating) return
        val settings = session.settings.value
        if (SettingsValidator.validate(settings).isNotEmpty()) {
            phase.value = ExportPhase.Failed(ExportError.UNKNOWN, "Invalid settings")
            return
        }
        val time = now()
        val typed = name.value
        val baseName = if (typed == autoName) fileNames.defaultBaseName(time) else fileNames.sanitize(typed, time)
        val options = ExportOptions(session.exportMode.value, session.quality.value, baseName)
        val images = session.state.value.images

        phase.value = ExportPhase.Generating(page = 0, total = 0)
        job = viewModelScope.launch {
            try {
                val result = generatePdf(images, settings, options) { page, total ->
                    // Called off the main thread; a late call after the end must not undo the result.
                    phase.update { if (it is ExportPhase.Generating) ExportPhase.Generating(page, total) else it }
                }
                phase.value = result.toPhase()
            } catch (e: CancellationException) {
                // The scope itself was cancelled (screen left): the use case already cleaned up.
                phase.value = ExportPhase.Cancelled
                throw e
            }
        }
    }

    /** **Batal**: stops creating the files; the phase becomes [ExportPhase.Cancelled]. */
    fun onCancelClicked() {
        if (state.value.isGenerating) job?.cancel()
    }

    /** Drops a finished, failed or cancelled result after an option changed. */
    private fun discardResult() {
        val old = phase.value
        if (old is ExportPhase.Idle || old is ExportPhase.Generating) return
        phase.value = ExportPhase.Idle
        if (old is ExportPhase.Done) viewModelScope.launch { generatePdf.discard() }
    }

    private fun ExportResult.toPhase(): ExportPhase = when (this) {
        is ExportResult.Success -> ExportPhase.Done(pageCount, cacheFiles.size, totalBytes, cacheFiles)
        is ExportResult.Failure -> ExportPhase.Failed(error, detail)
        ExportResult.Cancelled -> ExportPhase.Cancelled
    }

    private companion object {
        const val KEY_AUTO_NAME = "export_auto_name"
        const val KEY_NAME = "export_name"
    }
}
