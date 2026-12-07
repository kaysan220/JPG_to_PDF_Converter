package com.kn.jpgtopdf.ui.export

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.ExportOptions
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.PublicPathFormatter
import com.kn.jpgtopdf.domain.model.PublishResult
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.domain.model.SavedExport
import com.kn.jpgtopdf.domain.model.SettingsValidator
import com.kn.jpgtopdf.domain.usecase.GenerateFileNameUseCase
import com.kn.jpgtopdf.domain.usecase.GeneratePdfUseCase
import com.kn.jpgtopdf.domain.usecase.SaveExportUseCase
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import kotlin.coroutines.cancellation.CancellationException

/** Where the export screen is in the create-and-save flow. */
sealed interface ExportPhase {
    /** Nothing created yet (or the previous result was discarded). */
    data object Idle : ExportPhase

    /** Creating the files in `cache/export/`. [total] is 0 until the page count is known. */
    data class Generating(val page: Int, val total: Int) : ExportPhase

    /** The files are being copied to `Documents/JPG to PDF`. */
    data object Saving : ExportPhase

    /**
     * Saved to `Documents/JPG to PDF`. The files stay in `cache/export/` for sharing.
     * [location] is the path shown to the user, e.g. `Documents/JPG to PDF/Laporan.pdf`.
     */
    data class Saved(
        val pageCount: Int,
        val fileCount: Int,
        val totalBytes: Long,
        val filePaths: List<String>,
        val location: String,
        /** Folder created inside `Documents/JPG to PDF` (folder mode), or null. */
        val subfolder: String? = null
    ) : ExportPhase

    data class Failed(val error: ExportError, val detail: String?) : ExportPhase

    /** The user cancelled; nothing was left in the cache or in Documents. */
    data object Cancelled : ExportPhase
}

data class ExportUiState(
    val mode: ExportMode,
    val quality: Quality,
    /** Text of the file name field (without extension). */
    val name: String,
    val phase: ExportPhase,
    /** The **Hapus file sebelumnya?** dialog is open. */
    val confirmDeletePrevious: Boolean = false
) {
    /** Creating or saving: options are locked and **Batal** is shown. */
    val isBusy: Boolean get() = phase is ExportPhase.Generating || phase is ExportPhase.Saving

    val isSaved: Boolean get() = phase is ExportPhase.Saved

    /** Mode, quality and name can change unless files are being created or saved. */
    val optionsEnabled: Boolean get() = !isBusy

    /** **Bagikan** is shown: there is a saved result to share. */
    val canShare: Boolean get() = phase is ExportPhase.Saved && phase.filePaths.isNotEmpty()
}

/** One-time messages for the screen. */
sealed interface ExportEvent {
    /**
     * The files were saved; [location] is the path to show. [previousNotDeleted]: the user asked
     * to delete the previous result but that failed.
     */
    data class SavedTo(val location: String, val previousNotDeleted: Boolean = false) : ExportEvent

    /**
     * Open the share sheet for [filePaths] (absolute paths in `cache/export/`, in result order),
     * all of type [mimeType].
     */
    data class Share(val filePaths: List<String>, val mimeType: String) : ExportEvent

    /**
     * Open the folder of the saved files: [subfolder] inside `Documents/JPG to PDF`, or that
     * folder itself. [location] is the path to show if no app can open it.
     */
    data class OpenLocation(val subfolder: String?, val location: String) : ExportEvent

    /** **Buat baru** cleared the project: go back to Beranda. */
    data object NewProject : ExportEvent
}

/**
 * Export screen: options, creating the files, saving them to `Documents/JPG to PDF` (D30), and
 * **Buat baru**. The work runs in [viewModelScope], so it survives rotation; leaving the screen
 * cancels it and the use cases delete partial files.
 *
 * Mode and quality live in the [session] (and are saved from there). The file name is kept here,
 * in [SavedStateHandle]: it starts as the automatic name, and if the user leaves it unchanged the
 * name is built again from the time **Buat PDF** is pressed (spec 02 §8).
 */
class ExportViewModel(
    private val session: SessionViewModel,
    private val generatePdf: GeneratePdfUseCase,
    private val saveExport: SaveExportUseCase,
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

    // Saved, so the dialog comes back after process death.
    private val confirmDelete = MutableStateFlow(
        savedStateHandle.get<Boolean>(KEY_CONFIRM_DELETE) == true && session.lastSavedExport != null
    )

    private val _events = Channel<ExportEvent>(Channel.BUFFERED)
    val events: Flow<ExportEvent> = _events.receiveAsFlow()

    val state: StateFlow<ExportUiState> = combine(
        session.exportMode, session.quality, name, phase, confirmDelete, ::buildState
    ).stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        buildState(session.exportMode.value, session.quality.value, name.value, phase.value, confirmDelete.value)
    )

    private fun buildState(
        mode: ExportMode,
        quality: Quality,
        name: String,
        phase: ExportPhase,
        confirmDelete: Boolean
    ) = ExportUiState(
        mode = mode,
        quality = quality,
        name = name,
        phase = phase,
        confirmDeletePrevious = confirmDelete
    )

    fun onModeSelected(mode: ExportMode) {
        if (!state.value.optionsEnabled || mode == session.exportMode.value) return
        discardResult()
        session.updateExportMode(mode)
    }

    fun onQualitySelected(quality: Quality) {
        if (!state.value.optionsEnabled || quality == session.quality.value) return
        discardResult()
        session.updateQuality(quality)
    }

    fun onNameChanged(text: String) {
        if (!state.value.optionsEnabled || text == name.value) return
        discardResult()
        name.value = text
        savedStateHandle[KEY_NAME] = text
    }

    /**
     * **Buat PDF**: creates the files for the current session, then saves them to
     * `Documents/JPG to PDF`. Ignored while busy or after a save (then the button is **Buat baru**).
     *
     * If this project was already saved with another quality, nothing starts yet: the user is
     * first asked whether to delete that result ([onDeletePreviousAnswered]).
     */
    fun onGenerateClicked() {
        if (state.value.isBusy || state.value.isSaved || confirmDelete.value) return
        if (SettingsValidator.validate(session.settings.value).isNotEmpty()) {
            phase.value = ExportPhase.Failed(ExportError.INVALID_SETTINGS, null)
            return
        }
        val previous = session.lastSavedExport
        // Without a valid image the export fails anyway, so there is nothing to ask.
        if (previous != null && previous.quality != session.quality.value &&
            session.state.value.images.any { it.isValid }
        ) {
            setConfirmDelete(true)
            return
        }
        startExport(toDelete = null)
    }

    /** **Ya** ([delete]) or **Tidak** in the dialog: the export starts either way. */
    fun onDeletePreviousAnswered(delete: Boolean) {
        if (!confirmDelete.value) return
        setConfirmDelete(false)
        startExport(toDelete = if (delete) session.lastSavedExport else null)
    }

    /** The dialog was closed without an answer (back, tap outside): nothing is created. */
    fun onDeletePreviousDismissed() {
        setConfirmDelete(false)
    }

    private fun setConfirmDelete(open: Boolean) {
        confirmDelete.value = open
        savedStateHandle[KEY_CONFIRM_DELETE] = open
    }

    private fun startExport(toDelete: SavedExport?) {
        val settings = session.settings.value
        val time = now()
        val typed = name.value
        val baseName = if (typed == autoName) fileNames.defaultBaseName(time) else fileNames.sanitize(typed, time)
        val options = ExportOptions(session.exportMode.value, session.quality.value, baseName)
        val images = session.state.value.images

        phase.value = ExportPhase.Generating(page = 0, total = 0)
        job = viewModelScope.launch {
            try {
                // Deleted first, so the new file can take the same name. A failure does not stop
                // the export.
                var previousNotDeleted = false
                if (toDelete != null) {
                    previousNotDeleted = !saveExport.deleteSaved(toDelete)
                    session.forgetSavedExport()
                }
                val result = generatePdf(images, settings, options) { page, total ->
                    // Called off the main thread; a late call after the end must not undo the result.
                    phase.update { if (it is ExportPhase.Generating) ExportPhase.Generating(page, total) else it }
                }
                phase.value = when (result) {
                    is ExportResult.Success -> saveResult(result, options, previousNotDeleted)
                    is ExportResult.Failure -> ExportPhase.Failed(result.error, result.detail)
                    ExportResult.Cancelled -> ExportPhase.Cancelled
                }
            } catch (e: CancellationException) {
                // Cancelled while saving (the generation step already cleaned up after itself).
                withContext(NonCancellable) { generatePdf.discard() }
                phase.value = ExportPhase.Cancelled
                throw e
            }
        }
    }

    /**
     * The storage permission was refused (API 26–28): nothing is created and the reason is shown.
     */
    fun onStoragePermissionDenied() {
        if (state.value.isBusy) return
        phase.value = ExportPhase.Failed(ExportError.STORAGE_PERMISSION_DENIED, null)
    }

    /** Copies the finished files to `Documents/JPG to PDF` and reports where they went. */
    private suspend fun saveResult(
        result: ExportResult.Success,
        options: ExportOptions,
        previousNotDeleted: Boolean
    ): ExportPhase {
        phase.value = ExportPhase.Saving
        return when (val published = saveExport(options.mode, result.cacheFiles, options.baseName)) {
            is PublishResult.Success -> {
                val location = PublicPathFormatter.display(published.subfolder, published.fileNames.singleOrNull())
                session.rememberSavedExport(
                    SavedExport(options.quality, published.subfolder, published.fileNames)
                )
                _events.trySend(ExportEvent.SavedTo(location, previousNotDeleted))
                ExportPhase.Saved(
                    pageCount = result.pageCount,
                    fileCount = result.cacheFiles.size,
                    totalBytes = result.totalBytes,
                    filePaths = result.cacheFiles,
                    location = location,
                    subfolder = published.subfolder
                )
            }
            is PublishResult.Failure -> ExportPhase.Failed(published.error, null)
        }
    }

    /** **Batal**: stops creating or saving; the phase becomes [ExportPhase.Cancelled]. */
    fun onCancelClicked() {
        if (state.value.isBusy) job?.cancel()
    }

    /**
     * **Buat baru** (after a successful save): empties the session, the saved draft and the temp
     * files, then asks the screen to go back to Beranda. No confirmation: the result is saved.
     */
    fun onNewProjectClicked() {
        if (!state.value.isSaved) return
        session.startNewAndClearDraft()
        _events.trySend(ExportEvent.NewProject)
    }

    /** **Bagikan**: asks the screen to share the saved files (PDF, every PDF, or the ZIP). */
    fun onShareClicked() {
        val saved = phase.value as? ExportPhase.Saved ?: return
        if (saved.filePaths.isEmpty()) return
        val mimeType =
            if (session.exportMode.value == ExportMode.SEPARATE_TO_ZIP) SaveExportUseCase.MIME_ZIP
            else SaveExportUseCase.MIME_PDF
        _events.trySend(ExportEvent.Share(saved.filePaths, mimeType))
    }

    /** **Buka lokasi file**: asks the screen to open the folder the result was saved in. */
    fun onOpenLocationClicked() {
        val saved = phase.value as? ExportPhase.Saved ?: return
        _events.trySend(ExportEvent.OpenLocation(saved.subfolder, saved.location))
    }

    /** Drops a finished, failed or cancelled result after an option changed. */
    private fun discardResult() {
        val old = phase.value
        if (old is ExportPhase.Idle || old is ExportPhase.Generating || old is ExportPhase.Saving) return
        phase.value = ExportPhase.Idle
        viewModelScope.launch { generatePdf.discard() }
    }

    private companion object {
        const val KEY_AUTO_NAME = "export_auto_name"
        const val KEY_NAME = "export_name"
        const val KEY_CONFIRM_DELETE = "export_confirm_delete"
    }
}
