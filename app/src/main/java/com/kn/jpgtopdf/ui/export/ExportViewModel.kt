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
import com.kn.jpgtopdf.domain.usecase.SaveExportUseCase
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.Job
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

/**
 * Progress of a save. [total] is the number of files being written: 1 for one document, the PDF
 * count when saving into a folder. [finished] files are done.
 */
data class SaveProgress(val finished: Int, val total: Int)

data class ExportUiState(
    val mode: ExportMode,
    val quality: Quality,
    /** Text of the file name field (without extension). */
    val name: String,
    val phase: ExportPhase,
    /** Non-null while the result is being copied to the chosen document or folder. */
    val saveProgress: SaveProgress? = null,
    /** **Simpan** is shown: the result can be saved (one document, or a folder in folder mode). */
    val canSave: Boolean = false,
    /** **Bagikan** is shown: there is a result in `cache/export/` to share. */
    val canShare: Boolean = false
) {
    val isGenerating: Boolean get() = phase is ExportPhase.Generating

    val isSaving: Boolean get() = saveProgress != null

    /** Mode, quality and name can change unless files are being created or saved. */
    val optionsEnabled: Boolean get() = !isGenerating && !isSaving
}

/** One-time messages for the screen. */
sealed interface ExportEvent {
    /** Open the system "create document" picker for [fileName] of type [mimeType]. */
    data class CreateDocument(val fileName: String, val mimeType: String) : ExportEvent

    /** Open the system folder picker (SEPARATE_TO_FOLDER). */
    data object OpenFolder : ExportEvent

    data object Saved : ExportEvent

    data object SaveFailed : ExportEvent

    /** Saving into a folder finished; at least one file was written ([saved] > 0). */
    data class FolderSaved(val saved: Int, val failed: Int) : ExportEvent

    /**
     * Open the share sheet for [filePaths] (absolute paths in `cache/export/`, in result order),
     * all of type [mimeType]. One path → a single file, several → multiple files.
     */
    data class Share(val filePaths: List<String>, val mimeType: String) : ExportEvent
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
    private val saving = MutableStateFlow<SaveProgress?>(null)
    private var job: Job? = null

    private val _events = Channel<ExportEvent>(Channel.BUFFERED)
    val events: Flow<ExportEvent> = _events.receiveAsFlow()

    val state: StateFlow<ExportUiState> = combine(
        session.exportMode, session.quality, name, phase, saving, ::buildState
    ).stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        buildState(session.exportMode.value, session.quality.value, name.value, phase.value, saving.value)
    )

    private fun buildState(
        mode: ExportMode,
        quality: Quality,
        name: String,
        phase: ExportPhase,
        saveProgress: SaveProgress?
    ) = ExportUiState(
        mode = mode,
        quality = quality,
        name = name,
        phase = phase,
        saveProgress = saveProgress,
        canSave = phase is ExportPhase.Done && (
            saveExport.documentFor(mode, phase.filePaths) != null ||
                saveExport.folderFilesFor(mode, phase.filePaths) != null
            ),
        canShare = phase is ExportPhase.Done && phase.filePaths.isNotEmpty()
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

    /** **Buat PDF**: creates the files for the current session. Ignored while already running. */
    fun onGenerateClicked() {
        if (state.value.isGenerating || state.value.isSaving) return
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

    /**
     * **Simpan**: asks the screen to open the document picker with the suggested name and type, or
     * the folder picker in folder mode.
     */
    fun onSaveClicked() {
        if (state.value.isSaving) return
        val document = currentDocument()
        when {
            document != null -> _events.trySend(ExportEvent.CreateDocument(document.fileName, document.mimeType))
            currentFolderFiles() != null -> _events.trySend(ExportEvent.OpenFolder)
        }
    }

    /**
     * The picker returned [uri] (null if the user backed out). Copies the result there and reports
     * [ExportEvent.Saved] or [ExportEvent.SaveFailed]. Ignored if the result is gone meanwhile.
     */
    fun onSaveTargetChosen(uri: String?) {
        if (uri == null || state.value.isSaving) return
        val document = currentDocument() ?: return
        saving.value = SaveProgress(finished = 0, total = 1)
        viewModelScope.launch {
            try {
                val saved = saveExport(document, uri)
                _events.trySend(if (saved) ExportEvent.Saved else ExportEvent.SaveFailed)
            } finally {
                saving.value = null
            }
        }
    }

    /**
     * The folder picker returned [treeUri] (null if the user backed out). Writes every PDF there,
     * continuing past failures, then reports [ExportEvent.FolderSaved] (with the failure count), or
     * [ExportEvent.SaveFailed] if no file could be written. Ignored if the result is gone meanwhile.
     */
    fun onFolderChosen(treeUri: String?) {
        if (treeUri == null || state.value.isSaving) return
        val files = currentFolderFiles() ?: return
        saving.value = SaveProgress(finished = 0, total = files.size)
        viewModelScope.launch {
            try {
                val result = saveExport.saveToFolder(files, treeUri) { finished, total ->
                    saving.value = SaveProgress(finished, total)
                }
                _events.trySend(
                    if (result.saved > 0) ExportEvent.FolderSaved(result.saved, result.failed)
                    else ExportEvent.SaveFailed
                )
            } finally {
                saving.value = null
            }
        }
    }

    /**
     * **Bagikan**: asks the screen to share the current result — the PDF (SINGLE_PDF), every PDF
     * (SEPARATE_TO_FOLDER) or the ZIP (SEPARATE_TO_ZIP). Ignored without a result.
     */
    fun onShareClicked() {
        val done = phase.value as? ExportPhase.Done ?: return
        if (done.filePaths.isEmpty()) return
        val mimeType =
            if (session.exportMode.value == ExportMode.SEPARATE_TO_ZIP) SaveExportUseCase.MIME_ZIP
            else SaveExportUseCase.MIME_PDF
        _events.trySend(ExportEvent.Share(done.filePaths, mimeType))
    }

    /** The document for the current result, or null if there is nothing to save as one file. */
    private fun currentDocument(): SaveExportUseCase.Document? {
        val done = phase.value as? ExportPhase.Done ?: return null
        return saveExport.documentFor(session.exportMode.value, done.filePaths)
    }

    /** The PDFs of the current result to save into a folder, or null outside folder mode. */
    private fun currentFolderFiles(): List<SaveExportUseCase.Document>? {
        val done = phase.value as? ExportPhase.Done ?: return null
        return saveExport.folderFilesFor(session.exportMode.value, done.filePaths)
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
