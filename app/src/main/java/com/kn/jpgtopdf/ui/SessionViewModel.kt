package com.kn.jpgtopdf.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kn.jpgtopdf.domain.model.CropMath
import com.kn.jpgtopdf.domain.model.CropRect
import com.kn.jpgtopdf.domain.model.Draft
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.FlashMode
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.ImageLimits
import com.kn.jpgtopdf.domain.model.ImageListOps
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Margins
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PaperType
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.domain.model.SavedExport
import com.kn.jpgtopdf.domain.model.SettingsValidator
import com.kn.jpgtopdf.domain.repository.DraftRepository
import com.kn.jpgtopdf.domain.model.UriPermissionPolicy
import com.kn.jpgtopdf.domain.repository.NoDraftRepository
import com.kn.jpgtopdf.domain.repository.NoUriPermissionReleaser
import com.kn.jpgtopdf.domain.repository.UriPermissionReleaser
import com.kn.jpgtopdf.domain.repository.SettingsRepository
import com.kn.jpgtopdf.domain.repository.TempFileRepository
import com.kn.jpgtopdf.domain.usecase.LoadImagesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SessionState(
    val images: List<ImageItem> = emptyList(),
    val isLoading: Boolean = false
)

/** One-time events for the UI; each event is delivered to a single collector exactly once. */
sealed interface SessionEvent {
    /**
     * All running imports finished and at least one image was added (or the image limit cut an
     * import short, D43) since the last idle state.
     */
    data class ImportFinished(val addedCount: Int) : SessionEvent

    /**
     * Image [id] was removed. Show an undo Snackbar: Undo → `undoRemove(id)`,
     * dismissed any other way → `confirmRemove(id)`.
     */
    data class ImageRemoved(val id: String) : SessionEvent

    /** [SessionViewModel.saveDraft] succeeded; the session is empty now: go back to Beranda. */
    data object DraftSaved : SessionEvent

    /** [SessionViewModel.saveDraft] failed; the session is unchanged. */
    data object DraftSaveFailed : SessionEvent

    /** [SessionViewModel.openDraft] loaded the saved draft into the session: go to Kelola. */
    data object DraftOpened : SessionEvent
}

/** Layout of the image list in Kelola. */
enum class ViewMode { GRID, LIST }

/**
 * Session shared by all screens, scoped to the nav graph:
 * `by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }`.
 *
 * The image list (URI + metadata, never bitmaps), the PDF settings and the export choice are
 * mirrored into [SavedStateHandle] on every change and restored when the ViewModel is
 * recreated after process death.
 *
 * [cleanStaleTempFiles] is true only for the first ViewModel created in the process; it deletes
 * the cache files left by earlier processes when there is no session to restore.
 *
 * Settings and export choice also outlive the session through [SettingsRepository]: a new
 * session starts from the last saved values (defaults until they are loaded), and every
 * valid change is saved.
 */
class SessionViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val loadImages: LoadImagesUseCase,
    private val tempFiles: TempFileRepository,
    private val settingsRepository: SettingsRepository,
    private val draftRepository: DraftRepository = NoDraftRepository,
    private val cleanStaleTempFiles: Boolean = true,
    private val uriPermissions: UriPermissionReleaser = NoUriPermissionReleaser
) : ViewModel() {

    private val _viewMode = MutableStateFlow(
        savedStateHandle.get<String>(KEY_VIEW_MODE)?.let { name -> ViewMode.entries.firstOrNull { it.name == name } }
            ?: ViewMode.GRID
    )

    /** How Kelola shows the images; survives rotation and process death. */
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    /** Switches between [ViewMode.GRID] and [ViewMode.LIST]. */
    fun toggleViewMode() {
        val next = if (_viewMode.value == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
        _viewMode.value = next
        savedStateHandle[KEY_VIEW_MODE] = next.name
    }

    private val _state = MutableStateFlow(
        SessionState(images = savedStateHandle.get<String>(KEY_IMAGES)?.let(ImageItemsCodec::decode).orEmpty())
    )
    val state: StateFlow<SessionState> = _state.asStateFlow()

    private val _settings = MutableStateFlow(
        savedStateHandle.get<String>(KEY_SETTINGS)?.let(PdfSettingsCodec::decode) ?: PdfSettings()
    )

    /**
     * PDF settings of this session, possibly invalid while the user is still typing
     * (unparseable custom input is stored as `NaN`); check with `SettingsValidator`.
     */
    val settings: StateFlow<PdfSettings> = _settings.asStateFlow()

    private val _exportMode = MutableStateFlow(
        savedStateHandle.get<String>(KEY_EXPORT_MODE)?.let { name -> ExportMode.entries.firstOrNull { it.name == name } }
            ?: ExportMode.SINGLE_PDF
    )
    val exportMode: StateFlow<ExportMode> = _exportMode.asStateFlow()

    private val _quality = MutableStateFlow(
        savedStateHandle.get<String>(KEY_QUALITY)?.let { name -> Quality.entries.firstOrNull { it.name == name } }
            ?: Quality.BALANCED
    )
    val quality: StateFlow<Quality> = _quality.asStateFlow()

    private val _unreadableAfterRestore = MutableStateFlow(0)

    /**
     * Number of images marked invalid because they could no longer be read after the session
     * was restored (process death); 0 when there is nothing to tell. The visible screen shows
     * it once and calls [onRestoreNoticeShown].
     */
    val unreadableAfterRestore: StateFlow<Int> = _unreadableAfterRestore.asStateFlow()

    private val _imageLimitNotice = MutableStateFlow(false)

    /**
     * True after an import or capture was cut short by [ImageLimits.MAX_IMAGES] and nobody has told
     * the user yet. The visible screen that can add images shows the message once and calls
     * [onImageLimitNoticeShown]. Not persisted: after process death the notice is not repeated.
     */
    val imageLimitNotice: StateFlow<Boolean> = _imageLimitNotice.asStateFlow()

    private val _draftCount = MutableStateFlow(0)

    /** Number of photos in the saved draft; 0 when there is none. Kept up to date by this ViewModel. */
    val draftCount: StateFlow<Int> = _draftCount.asStateFlow()

    private val _cameraShotCount = MutableStateFlow(savedStateHandle.get<Int>(KEY_CAMERA_SHOTS) ?: 0)

    /**
     * Photos added to the session since the camera screen was opened ([startCameraVisit]);
     * survives rotation and process death.
     */
    val cameraShotCount: StateFlow<Int> = _cameraShotCount.asStateFlow()

    private val _flashMode = MutableStateFlow(
        savedStateHandle.get<String>(KEY_FLASH_MODE)?.let { name -> FlashMode.entries.firstOrNull { it.name == name } }
            ?: FlashMode.AUTO
    )

    /** Flash setting of the camera screen; survives rotation and process death. */
    val flashMode: StateFlow<FlashMode> = _flashMode.asStateFlow()

    /** The flash button: Otomatis → Nyala → Mati → Otomatis. */
    fun cycleFlashMode() {
        val next = _flashMode.value.next()
        _flashMode.value = next
        savedStateHandle[KEY_FLASH_MODE] = next.name
    }

    // Captured photos join the session one at a time, in the order they were taken.
    private val captureMutex = Mutex()

    private val _draftSavedNotice = MutableStateFlow(false)

    /**
     * True after [saveDraft] succeeded and nobody has told the user yet. The screen shown after
     * saving (Beranda) shows the message once and calls [onDraftSavedNoticeShown].
     */
    val draftSavedNotice: StateFlow<Boolean> = _draftSavedNotice.asStateFlow()

    // True once this session has its own value (restored, loaded or changed by the user),
    // so a late load from storage never overwrites it.
    private var hasSessionSettings = savedStateHandle.contains(KEY_SETTINGS)
    private var hasSessionExportMode = savedStateHandle.contains(KEY_EXPORT_MODE)
    private var hasSessionQuality = savedStateHandle.contains(KEY_QUALITY)

    // Completed when the initial load from storage is over (or was not needed). Export choice
    // writes wait for it, so they never write a default mode/quality over a stored one.
    private val storedLoaded = CompletableDeferred<Unit>()

    // Latest valid PDF settings waiting to be saved. StateFlow conflates, and a single collector
    // writes them one at a time, so the last value always wins.
    private val pdfSettingsToSave = MutableStateFlow<PdfSettings?>(null)

    // Signal that mode or quality changed; the collector writes the values current at that time.
    private val exportChoiceChanged = Channel<Unit>(Channel.CONFLATED)

    private val _events = Channel<SessionEvent>(Channel.BUFFERED)

    /** Collect only while the view is at least STARTED; events wait in the buffer otherwise. */
    val events: Flow<SessionEvent> = _events.receiveAsFlow()

    // Number of addImages calls still running, and images they added so far;
    // only touched on the main thread.
    private var activeLoads = 0
    private var addedWhileLoading = 0
    // An import of this burst was cut short by the image limit (see addWithinLimit).
    private var limitHitWhileLoading = false
    private var isSavingDraft = false
    private var isOpeningDraft = false

    // Bumped by startNew; imports started before it are dropped when they finish.
    // Main thread only.
    private var sessionGeneration = 0

    // The latest temp-file cleanup. A new camera file waits for it, so it is never deleted
    // right after being created.
    private var cleanupJob: Job? = null

    /**
     * The most recent removal that can still be undone. Only one at a time: a new removal
     * makes the previous one final. In memory only; after process death nothing is undoable.
     */
    private var lastRemoved: RemovedImage? = null

    private class RemovedImage(val item: ImageItem, val index: Int)

    init {
        if (!hasSessionSettings || !hasSessionExportMode || !hasSessionQuality) {
            viewModelScope.launch {
                try {
                    val stored = settingsRepository.load()
                    // Each value is taken only if this session has no value of its own yet.
                    if (!hasSessionSettings) {
                        hasSessionSettings = true
                        _settings.value = stored.pdfSettings
                        savedStateHandle[KEY_SETTINGS] = PdfSettingsCodec.encode(stored.pdfSettings)
                    }
                    if (!hasSessionExportMode) {
                        hasSessionExportMode = true
                        setExportMode(stored.exportMode)
                    }
                    if (!hasSessionQuality) {
                        hasSessionQuality = true
                        setQuality(stored.quality)
                    }
                } finally {
                    storedLoaded.complete(Unit)
                }
            }
        } else {
            storedLoaded.complete(Unit)
        }
        viewModelScope.launch { _draftCount.value = draftRepository.load()?.images?.size ?: 0 }
        // Captures that were still being written when the old process died: never complete.
        val interruptedCaptures = pendingCaptures()
        savedStateHandle.remove<ArrayList<String>>(KEY_PENDING_CAPTURES)
        if (_state.value.images.isEmpty()) {
            // No session to restore and this is the first ViewModel of the process: every temp
            // file is a leftover. Later ViewModels (a second MainActivity) must leave the cache
            // alone, it may hold the photos of the running session.
            if (cleanStaleTempFiles) clearTempFiles()
        } else if (interruptedCaptures.isNotEmpty()) {
            viewModelScope.launch { interruptedCaptures.forEach { tempFiles.deleteFile(it) } }
        }
        // Images came from SavedStateHandle: their read access may have ended with the old process.
        if (_state.value.images.any { it.isValid }) recheckRestoredImages()
        viewModelScope.launch {
            pdfSettingsToSave.filterNotNull().collect { settingsRepository.savePdfSettings(it) }
        }
        viewModelScope.launch {
            storedLoaded.await()
            exportChoiceChanged.receiveAsFlow().collect {
                settingsRepository.saveExportChoice(_exportMode.value, _quality.value)
            }
        }
    }

    /** Reads metadata for [uris] and appends the images to the session, in picker order. */
    fun addImages(uris: List<String>, isTemp: Boolean) {
        if (uris.isEmpty()) return
        val generation = sessionGeneration
        activeLoads++
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val items = loadImages(uris, isTemp)
                if (generation == sessionGeneration) {
                    addedWhileLoading += addWithinLimit(items)
                } else {
                    // Started before startNew: the images do not belong to the new session.
                    items.filter { it.isTempFile }.forEach { tempFiles.deleteFile(it.uri) }
                    releaseUnusedLater(items)
                }
            } finally {
                finishLoad()
            }
        }
    }

    /**
     * Appends as many of [items] as [ImageLimits.MAX_IMAGES] allows, in order. The rest is dropped:
     * camera files are deleted and picker permissions released, and [imageLimitNotice] is raised.
     * Returns how many were added. Runs on the main thread, against the list as it is now.
     */
    private suspend fun addWithinLimit(items: List<ImageItem>): Int {
        val accepted = items.take(ImageLimits.slotsLeft(_state.value.images.size))
        val rejected = items.drop(accepted.size)
        updateImages { ImageListOps.add(it, accepted) }
        if (rejected.isNotEmpty()) {
            limitHitWhileLoading = true
            _imageLimitNotice.value = true
            rejected.filter { it.isTempFile }.forEach { tempFiles.deleteFile(it.uri) }
            releaseUnusedLater(rejected)
        }
        return accepted.size
    }

    /** The image limit notice ([imageLimitNotice]) was shown. */
    fun onImageLimitNoticeShown() {
        _imageLimitNotice.value = false
    }

    /**
     * Marks restored images that can no longer be read as invalid and reports how many in
     * [unreadableAfterRestore]. Counts as a load, so the session shows loading meanwhile.
     */
    private fun recheckRestoredImages() {
        val generation = sessionGeneration
        val restored = _state.value.images
        activeLoads++
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val unreadable = loadImages.findUnreadable(restored)
                if (unreadable.isNotEmpty() && generation == sessionGeneration) {
                    // By id, so changes made meanwhile (order, rotation, removal) are kept.
                    updateImages { images -> images.map { if (it.id in unreadable) it.copy(isValid = false) else it } }
                    val marked = _state.value.images.count { it.id in unreadable }
                    if (marked > 0) _unreadableAfterRestore.value = marked
                }
            } finally {
                finishLoad()
            }
        }
    }

    /**
     * **Draft (n foto)** on Beranda: loads the saved draft (images, order, rotation, settings)
     * into the session and emits [SessionEvent.DraftOpened]. The images are re-checked like
     * after process death (unreadable ones are marked invalid). The session is remembered as
     * coming from the draft, see [discardProject]. Does nothing if the session already has
     * images or there is no draft.
     */
    fun openDraft() {
        if (_state.value.images.isNotEmpty() || isOpeningDraft) return
        isOpeningDraft = true
        val generation = sessionGeneration
        viewModelScope.launch {
            try {
                val draft = draftRepository.load()
                _draftCount.value = draft?.images?.size ?: 0
                if (draft == null || draft.images.isEmpty() || generation != sessionGeneration) return@launch
                updateSettings { draft.settings }
                updateImages { draft.images }
                savedStateHandle[KEY_FROM_DRAFT] = true
                recheckRestoredImages()
                _events.trySend(SessionEvent.DraftOpened)
            } finally {
                isOpeningDraft = false
            }
        }
    }

    /** The notice from [draftSavedNotice] was shown. */
    fun onDraftSavedNoticeShown() {
        _draftSavedNotice.value = false
    }

    /** The restore notice from [unreadableAfterRestore] was shown. */
    fun onRestoreNoticeShown() {
        _unreadableAfterRestore.value = 0
    }

    private fun finishLoad() {
        activeLoads--
        _state.update { it.copy(isLoading = activeLoads > 0) }
        // One event per burst of overlapping imports, so no stale event is left behind. A burst that
        // hit the image limit also sends one, even when nothing was added: Beranda then opens Kelola,
        // which shows the notice.
        if (activeLoads == 0 && (addedWhileLoading > 0 || limitHitWhileLoading)) {
            _events.trySend(SessionEvent.ImportFinished(addedWhileLoading))
            addedWhileLoading = 0
            limitHitWhileLoading = false
        }
    }

    /** The camera screen opened (not recreated): [cameraShotCount] starts again from 0. */
    fun startCameraVisit() {
        setCameraShotCount(0)
    }

    /**
     * Creates the output file `cache/camera/IMG_<timestamp>.jpg` for one capture and returns its
     * URI, or null if it could not be created. Then call [addCapturedPhoto] with the result.
     * The URI is remembered as pending, so a capture cut short by process death is cleaned up.
     */
    suspend fun prepareCapture(): String? {
        cleanupJob?.join() // A running cleanup must not delete the new file.
        val uri = tempFiles.createCameraFile() ?: return null
        savedStateHandle[KEY_PENDING_CAPTURES] = ArrayList(pendingCaptures() + uri)
        return uri
    }

    /**
     * Result of the capture into [uri] (from [prepareCapture]). A [saved], non-empty photo joins
     * the end of the session as a temp file and [cameraShotCount] goes up; otherwise the file is
     * deleted. Photos join in the order of these calls, even if reading their metadata takes
     * different times. Unknown URIs (e.g. after [startNew]) are deleted.
     */
    fun addCapturedPhoto(uri: String, saved: Boolean) {
        val pending = pendingCaptures()
        val wasPending = uri in pending
        if (wasPending) savedStateHandle[KEY_PENDING_CAPTURES] = ArrayList(pending - uri)
        val generation = sessionGeneration
        activeLoads++
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                captureMutex.withLock {
                    if (!wasPending || !saved || generation != sessionGeneration || tempFiles.fileSize(uri) <= 0) {
                        tempFiles.deleteFile(uri)
                        return@withLock
                    }
                    val items = loadImages(listOf(uri), isTemp = true)
                    if (generation == sessionGeneration) {
                        // At the image limit the photo is dropped and its file deleted; the counter does not go up.
                        val added = addWithinLimit(items)
                        addedWhileLoading += added
                        setCameraShotCount(_cameraShotCount.value + added)
                    } else {
                        items.forEach { tempFiles.deleteFile(it.uri) }
                    }
                }
            } finally {
                finishLoad()
            }
        }
    }

    private fun pendingCaptures(): List<String> =
        savedStateHandle.get<ArrayList<String>>(KEY_PENDING_CAPTURES).orEmpty()

    private fun setCameraShotCount(count: Int) {
        _cameraShotCount.value = count
        savedStateHandle[KEY_CAMERA_SHOTS] = count
    }

    /**
     * Removes image [id] and emits [SessionEvent.ImageRemoved]. A camera temp file is kept
     * until the removal is final, so [undoRemove] can still bring it back.
     */
    fun removeImage(id: String) {
        val images = _state.value.images
        val index = images.indexOfFirst { it.id == id }
        if (index < 0) return // Stale tap on an item that is already gone.
        finalizeRemoval()
        lastRemoved = RemovedImage(images[index], index)
        updateImages { ImageListOps.remove(it, id) }
        _events.trySend(SessionEvent.ImageRemoved(id))
    }

    /** Puts image [id] back at its old position (clamped if the list got shorter). */
    fun undoRemove(id: String) {
        val removed = lastRemoved?.takeIf { it.item.id == id } ?: return
        lastRemoved = null
        updateImages { ImageListOps.add(it, listOf(removed.item), removed.index) }
    }

    /** The undo Snackbar for [id] closed without Undo: the removal is final. */
    fun confirmRemove(id: String) {
        if (lastRemoved?.item?.id == id) finalizeRemoval()
    }

    /**
     * Moves the image at [from] so it ends up at index [to]. Called once per drag, when the
     * item is dropped. Invalid or equal indices are ignored.
     */
    fun moveImage(from: Int, to: Int) {
        if (from == to) return
        updateImages { ImageListOps.move(it, from, to) }
    }

    /**
     * Rotates image [id] a further 90° clockwise (`userRotation` 0 → 90 → 180 → 270 → 0).
     * Unknown ids are ignored.
     */
    fun rotateImage(id: String) {
        updateImages { ImageListOps.rotate(it, id) }
    }

    /** Rotates image [id] 90° counter-clockwise (`userRotation` + 270). Unknown ids are ignored. */
    fun rotateLeft(id: String) {
        updateImages { ImageListOps.rotate(it, id, 270) }
    }

    /**
     * Sets the crop of image [id] in raw image coordinates (before rotation, see [CropRect]).
     * `null` or the whole image removes the crop. Invalid images and unknown ids are ignored.
     */
    fun setCrop(id: String, crop: CropRect?) {
        if (_state.value.images.none { it.id == id && it.isValid }) return
        updateImages { ImageListOps.setCrop(it, id, crop) }
    }

    /**
     * Replaces the settings with [transform] of the current value; equal results are a no-op.
     * Valid results are also saved for the next session.
     */
    fun updateSettings(transform: (PdfSettings) -> PdfSettings) {
        val old = _settings.value
        val new = _settings.updateAndGet(transform)
        if (new == old) return
        hasSessionSettings = true
        savedStateHandle[KEY_SETTINGS] = PdfSettingsCodec.encode(new)
        if (SettingsValidator.validate(new).isEmpty()) pdfSettingsToSave.value = new
    }

    /** Sets the export mode; it is also saved for the next session. */
    fun updateExportMode(mode: ExportMode) {
        if (mode == _exportMode.value) return
        hasSessionExportMode = true
        setExportMode(mode)
        exportChoiceChanged.trySend(Unit)
    }

    /** Sets the export quality; it is also saved for the next session. */
    fun updateQuality(quality: Quality) {
        if (quality == _quality.value) return
        hasSessionQuality = true
        setQuality(quality)
        exportChoiceChanged.trySend(Unit)
    }

    /**
     * What the last successful export of this project saved to Documents, or null. Kept here, not
     * in the export screen, so it lasts as long as the project: leaving that screen keeps it,
     * [startNew] forgets it. Survives process death.
     */
    val lastSavedExport: SavedExport?
        get() {
            val fields = savedStateHandle.get<ArrayList<String>>(KEY_LAST_SAVED) ?: return null
            val quality = Quality.entries.firstOrNull { it.name == fields.getOrNull(0) } ?: return null
            if (fields.size < 3) return null
            return SavedExport(quality, subfolder = fields[1].ifEmpty { null }, fileNames = fields.drop(2))
        }

    fun rememberSavedExport(export: SavedExport) {
        savedStateHandle[KEY_LAST_SAVED] =
            ArrayList(listOf(export.quality.name, export.subfolder.orEmpty()) + export.fileNames)
    }

    /** The remembered export was deleted. */
    fun forgetSavedExport() {
        savedStateHandle.remove<ArrayList<String>>(KEY_LAST_SAVED)
    }

    /**
     * Empties the session (images only; settings, export mode and quality stay)
     * and deletes every temp file (`camera/`, `preview/`, `export/`). Imports still running are
     * dropped when they finish, and a pending undo or camera capture is discarded.
     */
    fun startNew() {
        // Picker URIs of this project (including a removal that could still be undone) lose
        // their permission unless the saved draft still lists them.
        releaseUnusedLater(_state.value.images + listOfNotNull(lastRemoved?.item))
        sessionGeneration++
        addedWhileLoading = 0
        limitHitWhileLoading = false
        lastRemoved = null
        _unreadableAfterRestore.value = 0
        _imageLimitNotice.value = false
        savedStateHandle.remove<ArrayList<String>>(KEY_PENDING_CAPTURES)
        savedStateHandle.remove<Boolean>(KEY_FROM_DRAFT)
        forgetSavedExport()
        updateImages { emptyList() }
        clearTempFiles()
    }

    /**
     * **Ya (hapus)** in the leave dialog of Kelola: the project is thrown away. Same as
     * [startNew]. A saved draft is not touched, unless this session was opened from it
     * ([openDraft]): then the draft and its photos are deleted too.
     */
    fun discardProject() {
        val fromDraft = savedStateHandle.get<Boolean>(KEY_FROM_DRAFT) == true
        startNew()
        if (fromDraft) clearSavedDraft()
    }

    /**
     * **Buat baru** (after the export was saved to Documents): like [startNew], and the saved draft
     * and its photos are deleted whatever its origin, since the project is finished.
     */
    fun startNewAndClearDraft() {
        startNew()
        clearSavedDraft()
    }

    private fun clearSavedDraft() {
        viewModelScope.launch {
            val oldDraftImages = draftRepository.load()?.images.orEmpty()
            draftRepository.clear()
            tempFiles.deleteDraftPhotosExcept(emptySet())
            _draftCount.value = 0
            // Nothing in a draft any more: its picker URIs are free unless the session uses them.
            releaseIfUnused(oldDraftImages, draftImages = emptyList())
        }
    }

    /** Launches [releaseIfUnused] for [candidates] against the draft as it is saved. */
    private fun releaseUnusedLater(candidates: List<ImageItem>) {
        if (candidates.none { !it.isTempFile }) return
        viewModelScope.launch {
            releaseIfUnused(candidates, draftRepository.load()?.images.orEmpty())
        }
    }

    /**
     * Releases the picker permission of those [candidates] that neither the session (as it is
     * now) nor the draft ([draftImages]) lists. Temp files are never touched.
     */
    private suspend fun releaseIfUnused(candidates: List<ImageItem>, draftImages: List<ImageItem>) {
        val inUse = UriPermissionPolicy.inUse(_state.value.images, draftImages)
        val uris = UriPermissionPolicy.releasable(candidates, inUse)
        if (uris.isEmpty()) return
        try {
            uriPermissions.release(uris)
        } catch (e: CancellationException) {
            throw e
        } catch (_: RuntimeException) {
            // Releasing is housekeeping: a failure must never crash the app or block the caller.
        }
    }

    /**
     * **Simpan draft** (leaving Kelola): saves the valid images with their order and rotation,
     * and the PDF settings, as the single draft (replacing the old one). Camera photos are
     * copied to permanent storage first. On success the session is emptied like [startNew] and
     * [SessionEvent.DraftSaved] is emitted; on failure nothing changes and
     * [SessionEvent.DraftSaveFailed] is emitted. Does nothing without a valid image.
     */
    fun saveDraft() {
        val images = _state.value.images.filter { it.isValid }
        if (images.isEmpty() || isSavingDraft) return
        isSavingDraft = true
        val settings = _settings.value
        viewModelScope.launch {
            // Copies made by this call only: the only ones to remove if it fails.
            val copies = mutableListOf<String>()
            try {
                val replacedDraftImages = draftRepository.load()?.images.orEmpty()
                val stored = images.map { image ->
                    if (!image.isTempFile) return@map image
                    val uri = tempFiles.copyToDraft(image.uri)
                    if (uri == null) {
                        copies.forEach { tempFiles.deleteFile(it) }
                        _events.trySend(SessionEvent.DraftSaveFailed)
                        return@launch
                    }
                    if (uri != image.uri) copies += uri
                    image.copy(uri = uri)
                }
                if (!draftRepository.save(Draft(stored, settings))) {
                    copies.forEach { tempFiles.deleteFile(it) }
                    _events.trySend(SessionEvent.DraftSaveFailed)
                    return@launch
                }
                // Photos of the replaced draft that this one no longer uses.
                tempFiles.deleteDraftPhotosExcept(stored.filter { it.isTempFile }.map { it.uri }.toSet())
                startNew()
                // Picker URIs of the replaced draft that the new draft no longer lists.
                releaseIfUnused(replacedDraftImages, stored)
                _draftCount.value = stored.size
                _draftSavedNotice.value = true
                _events.trySend(SessionEvent.DraftSaved)
            } finally {
                isSavingDraft = false
            }
        }
    }

    private fun clearTempFiles() {
        val previous = cleanupJob
        cleanupJob = viewModelScope.launch {
            previous?.join()
            tempFiles.clearAll()
        }
    }

    private fun setExportMode(mode: ExportMode) {
        _exportMode.value = mode
        savedStateHandle[KEY_EXPORT_MODE] = mode.name
    }

    private fun setQuality(quality: Quality) {
        _quality.value = quality
        savedStateHandle[KEY_QUALITY] = quality.name
    }

    /**
     * Makes the pending removal final and deletes its camera temp file, if any. A photo that the
     * saved draft still lists (session opened from a draft) is kept: the draft owns that file
     * and it is cleaned up when the draft is replaced or discarded.
     */
    private fun finalizeRemoval() {
        val removed = lastRemoved ?: return
        lastRemoved = null
        val item = removed.item
        viewModelScope.launch {
            val draftImages = draftRepository.load()?.images.orEmpty()
            if (item.isTempFile) {
                if (draftImages.none { it.uri == item.uri }) tempFiles.deleteFile(item.uri)
            } else {
                releaseIfUnused(listOf(item), draftImages)
            }
        }
    }

    private fun updateImages(transform: (List<ImageItem>) -> List<ImageItem>) {
        val newState = _state.updateAndGet { it.copy(images = transform(it.images)) }
        savedStateHandle[KEY_IMAGES] = ImageItemsCodec.encode(newState.images)
    }

    private companion object {
        const val KEY_IMAGES = "session_images"
        const val KEY_PENDING_CAPTURES = "pending_camera_captures"
        const val KEY_CAMERA_SHOTS = "camera_shot_count"
        const val KEY_FLASH_MODE = "camera_flash_mode"
        const val KEY_SETTINGS = "session_settings"
        const val KEY_EXPORT_MODE = "session_export_mode"
        const val KEY_QUALITY = "session_quality"
        const val KEY_FROM_DRAFT = "session_from_draft"
        const val KEY_VIEW_MODE = "session_view_mode"
        const val KEY_LAST_SAVED = "session_last_saved_export"
    }
}

/**
 * Manual, dependency-free serialization of [PdfSettings] for [SavedStateHandle].
 *
 * A fixed list of `|`-separated fields (enum names and floats only, so no escaping is needed),
 * starting with a format version. Floats round-trip exactly, including `NaN`.
 * Unknown versions or corrupt data decode to `null` instead of crashing.
 */
internal object PdfSettingsCodec {

    private const val VERSION = "1"
    private const val SEPARATOR = "|"
    private const val FIELD_COUNT = 13
    private const val KIND_PRESET = "PRESET"
    private const val KIND_FIT = "FIT"
    private const val KIND_CUSTOM = "CUSTOM"
    private const val NONE = "-"

    fun encode(settings: PdfSettings): String {
        val size = settings.pageSize
        val (kind, paper) = when (size) {
            is PageSize.Preset -> KIND_PRESET to size.type.name
            PageSize.FitToImage -> KIND_FIT to NONE
            is PageSize.Custom -> KIND_CUSTOM to NONE
        }
        val custom = size as? PageSize.Custom
        val m = settings.margins
        return listOf(
            VERSION, kind, paper,
            (custom?.widthMm ?: 0f).toString(), (custom?.heightMm ?: 0f).toString(),
            settings.orientation.name, settings.layout.name, settings.marginPreset.name,
            m.topMm.toString(), m.bottomMm.toString(), m.leftMm.toString(), m.rightMm.toString(),
            settings.fitMode.name
        ).joinToString(SEPARATOR)
    }

    fun decode(data: String): PdfSettings? = try {
        val f = data.split(SEPARATOR)
        if (f.size != FIELD_COUNT || f[0] != VERSION) {
            null
        } else {
            PdfSettings(
                pageSize = when (f[1]) {
                    KIND_PRESET -> PageSize.Preset(PaperType.valueOf(f[2]))
                    KIND_FIT -> PageSize.FitToImage
                    KIND_CUSTOM -> PageSize.Custom(f[3].toFloat(), f[4].toFloat())
                    else -> return null
                },
                // Old values are still validated (corrupt data → null) but forced to the fixed
                // AUTO / ONE, which are no longer choosable (T8.9).
                orientation = Orientation.AUTO.also { Orientation.valueOf(f[5]) },
                layout = LayoutPreset.ONE.also { LayoutPreset.valueOf(f[6]) },
                marginPreset = MarginPreset.valueOf(f[7]),
                margins = Margins(f[8].toFloat(), f[9].toFloat(), f[10].toFloat(), f[11].toFloat()),
                fitMode = FitMode.valueOf(f[12])
            )
        }
    } catch (_: RuntimeException) {
        // NumberFormatException, IllegalArgumentException from valueOf.
        null
    }
}

/**
 * Manual, dependency-free serialization of the image list for [SavedStateHandle].
 *
 * Every field is written as a token: `~` for null, otherwise `<length>:<text>`.
 * Length prefixes make the format safe for any character in URIs or file names.
 * The string starts with a format version; unknown versions or corrupt data decode
 * to an empty list instead of crashing. Version 2 adds the crop (`left,top,right,bottom`,
 * or null); version 1 data (no crop) is still read.
 */
internal object ImageItemsCodec {

    private const val VERSION = "2"
    private const val VERSION_1 = "1"
    private const val NULL_TOKEN = '~'
    private const val FIELDS_PER_ITEM = 13
    private const val FIELDS_PER_ITEM_V1 = 12
    private const val CROP_SEPARATOR = ","

    fun encode(items: List<ImageItem>): String = buildString {
        writeToken(VERSION)
        for (item in items) {
            writeToken(item.id)
            writeToken(item.uri)
            writeToken(item.displayName)
            writeToken(item.dateTaken?.toString())
            writeToken(item.widthPx.toString())
            writeToken(item.heightPx.toString())
            writeToken(item.sizeBytes?.toString())
            writeToken(item.mimeType)
            writeToken(item.exifRotation.toString())
            writeToken(item.userRotation.toString())
            writeToken(item.isValid.toString())
            writeToken(item.isTempFile.toString())
            writeToken(item.crop?.let { listOf(it.left, it.top, it.right, it.bottom).joinToString(CROP_SEPARATOR) })
        }
    }

    fun decode(data: String): List<ImageItem> = try {
        val tokens = readTokens(data)
        val fieldCount = when (tokens.firstOrNull()) {
            VERSION -> FIELDS_PER_ITEM
            VERSION_1 -> FIELDS_PER_ITEM_V1
            else -> 0
        }
        if (fieldCount == 0 || (tokens.size - 1) % fieldCount != 0) {
            emptyList()
        } else {
            tokens.drop(1).chunked(fieldCount).map { f ->
                ImageItem(
                    id = f[0]!!,
                    uri = f[1]!!,
                    displayName = f[2],
                    dateTaken = f[3]?.toLong(),
                    widthPx = f[4]!!.toInt(),
                    heightPx = f[5]!!.toInt(),
                    sizeBytes = f[6]?.toLong(),
                    mimeType = f[7],
                    exifRotation = f[8]!!.toInt(),
                    userRotation = f[9]!!.toInt(),
                    isValid = f[10]!!.toBooleanStrict(),
                    isTempFile = f[11]!!.toBooleanStrict(),
                    crop = f.getOrNull(12)?.let(::decodeCrop)
                )
            }
        }
    } catch (_: RuntimeException) {
        // NullPointerException, NumberFormatException, IllegalArgumentException, index errors.
        emptyList()
    }

    private fun decodeCrop(text: String): CropRect? {
        val v = text.split(CROP_SEPARATOR).map { it.toFloat() }
        require(v.size == 4) { "Bad crop" }
        return CropMath.sanitize(CropRect(v[0], v[1], v[2], v[3]))
    }

    private fun StringBuilder.writeToken(value: String?) {
        if (value == null) {
            append(NULL_TOKEN)
        } else {
            append(value.length).append(':').append(value)
        }
    }

    private fun readTokens(data: String): List<String?> {
        val tokens = mutableListOf<String?>()
        var i = 0
        while (i < data.length) {
            if (data[i] == NULL_TOKEN) {
                tokens += null
                i++
            } else {
                val colon = data.indexOf(':', i)
                require(colon > i) { "Missing length prefix at $i" }
                val length = data.substring(i, colon).toInt()
                val end = colon + 1 + length
                require(length >= 0 && end <= data.length) { "Token overflows data at $i" }
                tokens += data.substring(colon + 1, end)
                i = end
            }
        }
        return tokens
    }
}
