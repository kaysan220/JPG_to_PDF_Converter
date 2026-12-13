package com.kn.jpgtopdf.ui

import androidx.lifecycle.SavedStateHandle
import com.kn.jpgtopdf.domain.model.Draft
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.FlashMode
import com.kn.jpgtopdf.domain.model.CropRect
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.ImageLimits
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Margins
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PaperType
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.domain.repository.DraftRepository
import com.kn.jpgtopdf.domain.repository.ImageRepository
import com.kn.jpgtopdf.domain.repository.StoredSettings
import com.kn.jpgtopdf.domain.repository.TempFileRepository
import com.kn.jpgtopdf.domain.repository.UriPermissionReleaser
import com.kn.jpgtopdf.domain.usecase.LoadImagesUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    /** Suspends until [gate] completes, so tests can observe the loading state. */
    private class FakeImageRepository : ImageRepository {
        var gate = CompletableDeferred(Unit)

        /** URIs whose metadata says the image is invalid (e.g. over an image limit). */
        var invalid = emptySet<String>()

        override suspend fun loadMetadata(uris: List<String>, isTemp: Boolean): List<ImageItem> {
            gate.await()
            return uris.map { sampleItem(id = "", uri = it).copy(isTempFile = isTemp, isValid = it !in invalid) }
        }

        var unreadable = emptySet<String>()
        var checkGate = CompletableDeferred(Unit)

        override suspend fun findUnreadable(uris: List<String>): Set<String> {
            checkGate.await()
            return uris.filterTo(HashSet()) { it in unreadable }
        }
    }

    private val repository = FakeImageRepository()
    private var nextId = 0
    private val useCase = LoadImagesUseCase(repository) { "id-${nextId++}" }

    /** In-memory temp files: URI → size in bytes. */
    private class FakeTempFileRepository : TempFileRepository {
        val files = mutableMapOf<String, Long>()
        var failCreate = false
        private var counter = 0

        override suspend fun createCameraFile(): String? {
            if (failCreate) return null
            return "content://app.fileprovider/camera/IMG_${counter++}.jpg".also { files[it] = 0L }
        }

        override suspend fun fileSize(uri: String): Long = files[uri] ?: 0L
        override suspend fun deleteFile(uri: String) { files.remove(uri) }
        var clearCount = 0
        override suspend fun clearAll() {
            clearCount++
            // Draft photos are not cache.
            files.keys.removeAll { "/draft_photos/" !in it }
        }

        var failCopy = false

        override suspend fun copyToDraft(uri: String): String? {
            if (failCopy || uri !in files) return null
            if ("/draft_photos/" in uri) return uri
            val copy = uri.replace("/camera/", "/draft_photos/")
            files[copy] = files.getValue(uri)
            return copy
        }

        override suspend fun deleteDraftPhotosExcept(keep: Set<String>) {
            files.keys.removeAll { "/draft_photos/" in it && it !in keep }
        }
    }

    private class FakeDraftRepository : DraftRepository {
        var draft: Draft? = null
        var failSave = false
        var clearCount = 0

        override suspend fun load(): Draft? = draft
        override suspend fun save(draft: Draft): Boolean {
            if (failSave) return false
            this.draft = draft
            return true
        }
        override suspend fun clear() {
            clearCount++
            draft = null
        }
    }

    private val draftRepo = FakeDraftRepository()

    private val tempFiles = FakeTempFileRepository()
    private val settingsRepo = FakeSettingsRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun initialState_isEmptyAndNotLoading() {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        assertEquals(SessionState(), vm.state.value)
    }

    @Test
    fun addImages_appendsInOrder_andTogglesLoading() = runTest(dispatcher) {
        repository.gate = CompletableDeferred()
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)

        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()
        assertTrue(vm.state.value.isLoading)

        repository.gate.complete(Unit)
        advanceUntilIdle()
        val state = vm.state.value
        assertFalse(state.isLoading)
        assertEquals(listOf("content://x/1", "content://x/2"), state.images.map { it.uri })
        assertEquals(listOf("id-0", "id-1"), state.images.map { it.id })

        vm.addImages(listOf("content://x/3"), isTemp = true)
        advanceUntilIdle()
        assertEquals(listOf("content://x/1", "content://x/2", "content://x/3"), vm.state.value.images.map { it.uri })
        assertTrue(vm.state.value.images.last().isTempFile)
    }

    @Test
    fun addImages_afterEdits_appendsAtEnd_andKeepsEarlierEdits() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()
        val first = vm.state.value.images[0].id
        vm.rotateLeft(first)
        val rotated = vm.state.value.images[0]

        // Photos added from the editor's last page (gallery/file, then camera).
        vm.addImages(listOf("content://x/3"), isTemp = false)
        vm.addImages(listOf("content://x/4"), isTemp = true)
        advanceUntilIdle()

        val images = vm.state.value.images
        assertEquals(
            listOf("content://x/1", "content://x/2", "content://x/3", "content://x/4"),
            images.map { it.uri }
        )
        assertEquals(rotated, images[0])
        assertEquals(4, images.map { it.id }.toSet().size)
        assertTrue(images.last().isTempFile)
    }

    @Test
    fun addImages_emptyList_doesNothing() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.addImages(emptyList(), isTemp = false)
        assertFalse(vm.state.value.isLoading)
        advanceUntilIdle()
        assertTrue(vm.state.value.images.isEmpty())
    }

    @Test
    fun overlappingLoads_stayLoadingUntilAllFinish() = runTest(dispatcher) {
        repository.gate = CompletableDeferred()
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.addImages(listOf("content://x/1"), isTemp = false)
        vm.addImages(listOf("content://x/2"), isTemp = false)
        advanceUntilIdle()
        assertTrue(vm.state.value.isLoading)

        repository.gate.complete(Unit)
        advanceUntilIdle()
        assertFalse(vm.state.value.isLoading)
        assertEquals(2, vm.state.value.images.size)
    }

    @Test
    fun images_surviveRecreationThroughSavedStateHandle() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val first = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        first.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()

        // Simulates process death: new ViewModel, same saved state.
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertEquals(first.state.value.images, restored.state.value.images)
        advanceUntilIdle() // Readability re-check.
        assertEquals(first.state.value.images, restored.state.value.images)
        assertFalse(restored.state.value.isLoading)
        assertEquals(0, restored.unreadableAfterRestore.value)
    }

    // --- Restore: re-check readability ---

    private fun TestScope.sessionHandleWith(vararg uris: String): SavedStateHandle {
        val handle = SavedStateHandle()
        SessionViewModel(handle, useCase, tempFiles, settingsRepo).addImages(uris.toList(), isTemp = false)
        advanceUntilIdle()
        return handle
    }

    @Test
    fun restore_marksUnreadableImagesInvalid_andReportsCount() = runTest(dispatcher) {
        val handle = sessionHandleWith("content://x/1", "content://x/2", "content://x/3")
        repository.unreadable = setOf("content://x/1", "content://x/3")
        repository.checkGate = CompletableDeferred()

        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        // Loading while checking, so Lanjut waits for the result.
        assertTrue(restored.state.value.isLoading)

        repository.checkGate.complete(Unit)
        advanceUntilIdle()
        assertFalse(restored.state.value.isLoading)
        assertEquals(listOf(false, true, false), restored.state.value.images.map { it.isValid })
        assertEquals(2, restored.unreadableAfterRestore.value)

        restored.onRestoreNoticeShown()
        assertEquals(0, restored.unreadableAfterRestore.value)

        // The marks are saved too, so a second process death keeps them.
        repository.unreadable = emptySet()
        val again = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(listOf(false, true, false), again.state.value.images.map { it.isValid })
        assertEquals(0, again.unreadableAfterRestore.value)
    }

    @Test
    fun restore_keepsChangesMadeWhileChecking() = runTest(dispatcher) {
        val handle = sessionHandleWith("content://x/1", "content://x/2", "content://x/3")
        repository.unreadable = setOf("content://x/1", "content://x/2")
        repository.checkGate = CompletableDeferred()

        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        val ids = restored.state.value.images.map { it.id }
        restored.moveImage(0, 2)
        restored.removeImage(ids[1])

        repository.checkGate.complete(Unit)
        advanceUntilIdle()
        val images = restored.state.value.images
        assertEquals(listOf(ids[2], ids[0]), images.map { it.id })
        assertEquals(listOf(true, false), images.map { it.isValid })
        // Only images still in the list are counted.
        assertEquals(1, restored.unreadableAfterRestore.value)
    }

    @Test
    fun restore_resultArrivingAfterStartNew_isDropped() = runTest(dispatcher) {
        val handle = sessionHandleWith("content://x/1")
        repository.unreadable = setOf("content://x/1")
        repository.checkGate = CompletableDeferred()

        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        restored.startNew()
        repository.checkGate.complete(Unit)
        advanceUntilIdle()
        assertTrue(restored.state.value.images.isEmpty())
        assertFalse(restored.state.value.isLoading)
        assertEquals(0, restored.unreadableAfterRestore.value)
    }

    @Test
    fun restore_importDuringCheck_stillEmitsImportFinished() = runTest(dispatcher) {
        val handle = sessionHandleWith("content://x/1")
        repository.checkGate = CompletableDeferred()
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        val events = collectEvents(restored)

        restored.addImages(listOf("content://x/2"), isTemp = false)
        advanceUntilIdle()
        // The import is done but the check is not: still loading, event waits for both.
        assertTrue(restored.state.value.isLoading)
        assertTrue(events.isEmpty())

        repository.checkGate.complete(Unit)
        advanceUntilIdle()
        assertFalse(restored.state.value.isLoading)
        assertEquals(listOf(SessionEvent.ImportFinished(1)), events)
    }

    @Test
    fun freshSession_doesNotCheckReadability() = runTest(dispatcher) {
        repository.checkGate = CompletableDeferred() // Would keep loading forever if checked.
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertFalse(vm.state.value.isLoading)
    }

    // --- One-time events ---

    private fun TestScope.collectEvents(vm: SessionViewModel): MutableList<SessionEvent> {
        val events = mutableListOf<SessionEvent>()
        // Unconfined: advanceUntilIdle() does not run backgroundScope tasks on its own.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        return events
    }

    @Test
    fun addImages_emitsImportFinishedOnce() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        val events = collectEvents(vm)

        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()
        assertEquals(listOf(SessionEvent.ImportFinished(2)), events)
    }

    @Test
    fun overlappingLoads_emitSingleEventWithTotal() = runTest(dispatcher) {
        repository.gate = CompletableDeferred()
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        val events = collectEvents(vm)

        vm.addImages(listOf("content://x/1"), isTemp = false)
        vm.addImages(listOf("content://x/2", "content://x/3"), isTemp = false)
        advanceUntilIdle()
        assertTrue(events.isEmpty())

        repository.gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(listOf(SessionEvent.ImportFinished(3)), events)
    }

    @Test
    fun emptyInput_emitsNoEvent() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        val events = collectEvents(vm)
        vm.addImages(emptyList(), isTemp = false)
        advanceUntilIdle()
        assertTrue(events.isEmpty())
    }

    @Test
    fun event_isBufferedUntilCollected() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.addImages(listOf("content://x/1"), isTemp = false)
        advanceUntilIdle()

        // Simulates the view coming back to STARTED after the import finished.
        val events = collectEvents(vm)
        advanceUntilIdle()
        assertEquals(listOf(SessionEvent.ImportFinished(1)), events)
    }

    // --- Camera ---

    /** One shot: create the file, "write" [size] bytes, report the result. Returns the URI. */
    private suspend fun TestScope.capture(vm: SessionViewModel, saved: Boolean = true, size: Long = 1_000L): String {
        val uri = vm.prepareCapture()!!
        tempFiles.files[uri] = size
        vm.addCapturedPhoto(uri, saved)
        advanceUntilIdle()
        return uri
    }

    @Test
    fun addCapturedPhoto_fiveShots_joinInOrder_andCountGoesUp() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/gallery")
        vm.startCameraVisit()
        assertEquals(0, vm.cameraShotCount.value)

        val uris = (1..5).map { n ->
            capture(vm).also { assertEquals(n, vm.cameraShotCount.value) }
        }
        assertEquals(listOf("content://x/gallery") + uris, vm.uris())
        assertTrue(vm.state.value.images.drop(1).all { it.isTempFile })
    }

    @Test
    fun addCapturedPhoto_keepsShotOrder_whenMetadataFinishesLate() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        repository.gate = CompletableDeferred()
        val first = vm.prepareCapture()!!
        val second = vm.prepareCapture()!!
        tempFiles.files[first] = 1_000L
        tempFiles.files[second] = 1_000L
        vm.addCapturedPhoto(first, saved = true)
        vm.addCapturedPhoto(second, saved = true)
        advanceUntilIdle()
        assertTrue(vm.state.value.isLoading)

        repository.gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(listOf(first, second), vm.uris())
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun addCapturedPhoto_emitsImportFinished_forHomeToOpenKelola() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        val events = collectEvents(vm)
        capture(vm)
        assertEquals(listOf(SessionEvent.ImportFinished(1)), events)
    }

    @Test
    fun addCapturedPhoto_failedOrEmpty_deletesFile_andCountStays() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        vm.startCameraVisit()

        capture(vm, saved = false)
        capture(vm, saved = true, size = 0L)
        assertTrue(tempFiles.files.isEmpty())
        assertTrue(vm.state.value.images.isEmpty())
        assertEquals(0, vm.cameraShotCount.value)
    }

    @Test
    fun prepareCapture_creationFails_returnsNull() = runTest(dispatcher) {
        tempFiles.failCreate = true
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        assertNull(vm.prepareCapture())
    }

    @Test
    fun addCapturedPhoto_unknownUri_isDeletedAndIgnored() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        val stray = "content://app.fileprovider/camera/stray.jpg"
        tempFiles.files[stray] = 1_000L
        vm.addCapturedPhoto(stray, saved = true)
        advanceUntilIdle()
        assertTrue(vm.state.value.images.isEmpty())
        assertFalse(stray in tempFiles.files)
    }

    @Test
    fun flashMode_startsAuto_andCyclesAutoOnOff() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        assertEquals(FlashMode.AUTO, vm.flashMode.value)

        val seen = (1..3).map {
            vm.cycleFlashMode()
            vm.flashMode.value
        }
        assertEquals(listOf(FlashMode.ON, FlashMode.OFF, FlashMode.AUTO), seen)
    }

    @Test
    fun flashMode_survivesRecreation_andNewCameraVisit() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val first = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        first.cycleFlashMode()
        first.cycleFlashMode()

        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(FlashMode.OFF, restored.flashMode.value)
        restored.startCameraVisit()
        assertEquals(FlashMode.OFF, restored.flashMode.value)
    }

    @Test
    fun capturedPhotosAndCount_surviveRecreation() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val first = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        first.startCameraVisit()
        val uris = (1..3).map { capture(first) }

        // Process death with the camera open.
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(uris, restored.uris())
        assertEquals(3, restored.cameraShotCount.value)
        assertTrue(uris.all { it in tempFiles.files })

        // A new visit counts from 0; the photos stay.
        restored.startCameraVisit()
        assertEquals(0, restored.cameraShotCount.value)
        assertEquals(uris, restored.uris())
    }

    @Test
    fun captureInterruptedByProcessDeath_isDeleted_photosKept() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val first = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        val taken = capture(first)
        val unfinished = first.prepareCapture()!!
        tempFiles.files[unfinished] = 10L // Half written.

        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(listOf(taken), restored.uris())
        assertEquals(setOf(taken), tempFiles.files.keys)
        // A late result for it is ignored.
        restored.addCapturedPhoto(unfinished, saved = true)
        advanceUntilIdle()
        assertEquals(listOf(taken), restored.uris())
    }

    // --- startNew & temp-file cleanup ---

    @Test
    fun freshSession_clearsLeftoverTempFiles() = runTest(dispatcher) {
        tempFiles.files["content://app.fileprovider/camera/old.jpg"] = 1_000L
        SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(1, tempFiles.clearCount)
        assertTrue(tempFiles.files.isEmpty())
    }

    @Test
    fun freshSession_notFirstInProcess_keepsTempFiles() = runTest(dispatcher) {
        // A second MainActivity in a running process: its empty ViewModel must not clear the
        // photos that belong to the first one.
        val photo = "content://app.fileprovider/camera/IMG_1.jpg"
        tempFiles.files[photo] = 1_000L
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo, cleanStaleTempFiles = false)
        advanceUntilIdle()
        assertEquals(0, tempFiles.clearCount)
        assertEquals(setOf(photo), tempFiles.files.keys)

        // Explicit clean-up (Buat baru / buang proyek) still works.
        vm.startNew()
        advanceUntilIdle()
        assertEquals(1, tempFiles.clearCount)
        assertTrue(tempFiles.files.isEmpty())
    }

    @Test
    fun restoredSession_keepsTempFiles() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val first = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        first.addImages(listOf("content://app.fileprovider/camera/IMG_9.jpg"), isTemp = true)
        tempFiles.files["content://app.fileprovider/camera/IMG_9.jpg"] = 1_000L
        advanceUntilIdle()
        val clearsBefore = tempFiles.clearCount

        SessionViewModel(handle, useCase, tempFiles, settingsRepo) // Process death.
        advanceUntilIdle()
        assertEquals(clearsBefore, tempFiles.clearCount)
        assertEquals(1, tempFiles.files.size)
    }

    @Test
    fun startNew_emptiesImages_keepsSettings_andClearsTempFiles() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        vm.updateSettings { it.copy(fitMode = FitMode.COVER) }
        vm.updateExportMode(ExportMode.SEPARATE_TO_ZIP)
        vm.updateQuality(Quality.HIGH)
        advanceUntilIdle()
        tempFiles.files["content://app.fileprovider/camera/a.jpg"] = 1_000L

        vm.startNew()
        advanceUntilIdle()
        assertTrue(vm.state.value.images.isEmpty())
        assertTrue(tempFiles.files.isEmpty())
        assertEquals(FitMode.COVER, vm.settings.value.fitMode)
        assertEquals(ExportMode.SEPARATE_TO_ZIP, vm.exportMode.value)
        assertEquals(Quality.HIGH, vm.quality.value)
        // The empty list is what a recreated ViewModel restores.
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertTrue(restored.state.value.images.isEmpty())
        assertEquals(FitMode.COVER, restored.settings.value.fitMode)
    }

    @Test
    fun startNew_dropsImportStillRunning() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        val events = collectEvents(vm)
        repository.gate = CompletableDeferred()
        vm.addImages(listOf("content://x/1"), isTemp = false)
        advanceUntilIdle()

        vm.startNew()
        repository.gate.complete(Unit)
        advanceUntilIdle()
        assertTrue(vm.state.value.images.isEmpty())
        assertFalse(vm.state.value.isLoading)
        assertTrue(events.none { it is SessionEvent.ImportFinished })
    }

    @Test
    fun startNew_discardsPendingUndoAndCameraCapture() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1")
        vm.removeImage(vm.state.value.images.single().id)
        val uri = vm.prepareCapture()!!
        tempFiles.files[uri] = 1_000L

        vm.startNew()
        vm.undoRemove("id-0")
        vm.addCapturedPhoto(uri, saved = true)
        advanceUntilIdle()
        assertTrue(vm.state.value.images.isEmpty())
        assertTrue(tempFiles.files.isEmpty())
    }

    @Test
    fun cameraFileCreatedAfterCleanup_isKept() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.startNew()
        vm.prepareCapture() // Waits for the cleanup that startNew started.
        advanceUntilIdle()
        assertEquals(1, tempFiles.files.size)
    }

    // --- Image limits (D43) ---

    private fun imageUris(count: Int) = List(count) { "content://x/img$it" }

    @Test
    fun addImages_exactlyAtLimit_isAccepted_withoutNotice() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        val events = collectEvents(vm)
        vm.addImages(imageUris(ImageLimits.MAX_IMAGES), isTemp = false)
        advanceUntilIdle()
        assertEquals(ImageLimits.MAX_IMAGES, vm.state.value.images.size)
        assertFalse(vm.imageLimitNotice.value)
        assertEquals(listOf(SessionEvent.ImportFinished(ImageLimits.MAX_IMAGES)), events)
    }

    @Test
    fun addImages_overLimit_addsFirstUpToLimit_dropsRest_andRaisesNotice() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        val events = collectEvents(vm)
        val batch = imageUris(ImageLimits.MAX_IMAGES + 3)
        vm.addImages(batch, isTemp = false)
        advanceUntilIdle()
        assertEquals(batch.take(ImageLimits.MAX_IMAGES), vm.uris())
        assertTrue(vm.imageLimitNotice.value)
        assertEquals(listOf(SessionEvent.ImportFinished(ImageLimits.MAX_IMAGES)), events)
    }

    @Test
    fun addImages_atLimit_dropsWholeBatch_andStillEmitsImportFinished() = runTest(dispatcher) {
        val vm = vmWithImages(*imageUris(ImageLimits.MAX_IMAGES).toTypedArray())
        val events = collectEvents(vm)
        events.clear() // Drop the buffered ImportFinished of the first batch.
        vm.addImages(listOf("content://x/extra"), isTemp = false)
        advanceUntilIdle()
        assertEquals(imageUris(ImageLimits.MAX_IMAGES), vm.uris())
        assertTrue(vm.imageLimitNotice.value)
        // Home opens Kelola on this event, and Kelola shows the notice.
        assertEquals(listOf(SessionEvent.ImportFinished(0)), events)
    }

    @Test
    fun addImages_mixedValidAndInvalid_withinLimit_areAllAdded_withoutNotice() = runTest(dispatcher) {
        repository.invalid = setOf("content://x/broken")
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.addImages(listOf("content://x/ok1", "content://x/broken", "content://x/ok2"), isTemp = false)
        advanceUntilIdle()
        assertEquals(listOf("content://x/ok1", "content://x/broken", "content://x/ok2"), vm.uris())
        assertEquals(listOf(true, false, true), vm.state.value.images.map { it.isValid })
        assertFalse(vm.imageLimitNotice.value)
    }

    @Test
    fun addImages_invalidImagesCountAgainstLimit_andStayInTheList() = runTest(dispatcher) {
        repository.invalid = setOf("content://x/broken")
        val vm = vmWithImages(*imageUris(ImageLimits.MAX_IMAGES - 2).toTypedArray())
        vm.addImages(listOf("content://x/ok", "content://x/broken", "content://x/dropped"), isTemp = false)
        advanceUntilIdle()
        val tail = vm.state.value.images.takeLast(2)
        assertEquals(ImageLimits.MAX_IMAGES, vm.state.value.images.size)
        assertEquals(listOf("content://x/ok", "content://x/broken"), tail.map { it.uri })
        assertEquals(listOf(true, false), tail.map { it.isValid })
        assertTrue(vm.imageLimitNotice.value)
    }

    @Test
    fun addImages_overLimit_deletesRejectedCameraFiles_andKeepsAcceptedOnes() = runTest(dispatcher) {
        val vm = vmWithImages(*imageUris(ImageLimits.MAX_IMAGES - 1).toTypedArray())
        val kept = "content://x/cache/a.jpg"
        val dropped = "content://x/cache/b.jpg"
        tempFiles.files[kept] = 1_000L
        tempFiles.files[dropped] = 1_000L
        vm.addImages(listOf(kept, dropped), isTemp = true)
        advanceUntilIdle()
        assertEquals(ImageLimits.MAX_IMAGES, vm.state.value.images.size)
        assertTrue(tempFiles.files.containsKey(kept))
        assertFalse(tempFiles.files.containsKey(dropped))
    }

    @Test
    fun addImages_overLimit_releasesRejectedPickerPermissions() = runTest(dispatcher) {
        val vm = SessionViewModel(
            SavedStateHandle(), useCase, tempFiles, settingsRepo, draftRepo, uriPermissions = releaser
        )
        vm.addImages(imageUris(ImageLimits.MAX_IMAGES - 1), isTemp = false)
        advanceUntilIdle()
        vm.addImages(listOf("content://x/kept", "content://x/rejected"), isTemp = false)
        advanceUntilIdle()
        assertEquals(listOf("content://x/rejected"), releaser.released)
    }

    @Test
    fun addCapturedPhoto_atLimit_deletesPhoto_countStays_andRaisesNotice() = runTest(dispatcher) {
        val vm = vmWithImages(*imageUris(ImageLimits.MAX_IMAGES).toTypedArray())
        vm.startCameraVisit()
        val uri = capture(vm)
        assertEquals(ImageLimits.MAX_IMAGES, vm.state.value.images.size)
        assertEquals(0, vm.cameraShotCount.value)
        assertFalse(tempFiles.files.containsKey(uri))
        assertTrue(vm.imageLimitNotice.value)
    }

    @Test
    fun addCapturedPhoto_oneBelowLimit_isAdded_withoutNotice() = runTest(dispatcher) {
        val vm = vmWithImages(*imageUris(ImageLimits.MAX_IMAGES - 1).toTypedArray())
        vm.startCameraVisit()
        val uri = capture(vm)
        assertEquals(ImageLimits.MAX_IMAGES, vm.state.value.images.size)
        assertEquals(uri, vm.state.value.images.last().uri)
        assertEquals(1, vm.cameraShotCount.value)
        assertTrue(tempFiles.files.containsKey(uri))
        assertFalse(vm.imageLimitNotice.value)
    }

    @Test
    fun imageLimitNotice_isClearedWhenShown_andByStartNew() = runTest(dispatcher) {
        val vm = vmWithImages(*imageUris(ImageLimits.MAX_IMAGES).toTypedArray())
        vm.addImages(listOf("content://x/extra"), isTemp = false)
        advanceUntilIdle()
        assertTrue(vm.imageLimitNotice.value)
        vm.onImageLimitNoticeShown()
        assertFalse(vm.imageLimitNotice.value)
        vm.addImages(listOf("content://x/extra2"), isTemp = false)
        advanceUntilIdle()
        assertTrue(vm.imageLimitNotice.value)
        vm.startNew()
        assertFalse(vm.imageLimitNotice.value)
    }

    // --- Remove & undo ---

    private fun TestScope.vmWithImages(vararg uris: String, isTemp: Boolean = false): SessionViewModel {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.addImages(uris.toList(), isTemp)
        advanceUntilIdle()
        return vm
    }

    private fun SessionViewModel.uris() = state.value.images.map { it.uri }

    @Test
    fun removeImage_removesItem_andEmitsImageRemoved() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1", "content://x/2", "content://x/3")
        val events = collectEvents(vm)
        events.clear() // Drop the buffered ImportFinished.
        val id = vm.state.value.images[1].id

        vm.removeImage(id)
        assertEquals(listOf("content://x/1", "content://x/3"), vm.uris())
        assertEquals(listOf(SessionEvent.ImageRemoved(id)), events)
    }

    @Test
    fun removeImage_unknownId_doesNothing() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1")
        val events = collectEvents(vm)
        events.clear()

        vm.removeImage("nope")
        assertEquals(listOf("content://x/1"), vm.uris())
        assertTrue(events.isEmpty())
    }

    @Test
    fun undoRemove_restoresOriginalPosition() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1", "content://x/2", "content://x/3")
        val before = vm.state.value.images

        vm.removeImage(before[1].id)
        vm.undoRemove(before[1].id)
        assertEquals(before, vm.state.value.images)
    }

    @Test
    fun undoRemove_afterConfirm_doesNothing() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1", "content://x/2")
        val id = vm.state.value.images[0].id

        vm.removeImage(id)
        vm.confirmRemove(id)
        vm.undoRemove(id)
        assertEquals(listOf("content://x/2"), vm.uris())
    }

    @Test
    fun newerRemoval_makesPreviousOneFinal() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1", "content://x/2", "content://x/3")
        val (a, b) = vm.state.value.images

        vm.removeImage(a.id)
        vm.removeImage(b.id)
        vm.undoRemove(a.id) // Too late: only the last removal is undoable.
        assertEquals(listOf("content://x/3"), vm.uris())

        vm.undoRemove(b.id)
        assertEquals(listOf("content://x/2", "content://x/3"), vm.uris())
    }

    @Test
    fun removeTempFile_deletesFileOnlyWhenFinal() = runTest(dispatcher) {
        val uri = "content://app.fileprovider/camera/IMG_9.jpg"
        val vm = vmWithImages(uri, isTemp = true)
        tempFiles.files[uri] = 1_000L // After the start-up cleanup.
        val id = vm.state.value.images.single().id

        vm.removeImage(id)
        advanceUntilIdle()
        assertTrue("Kept while undo is possible", uri in tempFiles.files)

        vm.undoRemove(id)
        advanceUntilIdle()
        assertTrue(uri in tempFiles.files)
        assertEquals(listOf(uri), vm.uris())

        vm.removeImage(id)
        vm.confirmRemove(id)
        advanceUntilIdle()
        assertFalse(uri in tempFiles.files)
    }

    @Test
    fun removeTempFile_deletedWhenNewerRemovalReplacesIt() = runTest(dispatcher) {
        val uri = "content://app.fileprovider/camera/IMG_9.jpg"
        val vm = vmWithImages(uri, isTemp = true)
        tempFiles.files[uri] = 1_000L // After the start-up cleanup.
        vm.addImages(listOf("content://x/2"), isTemp = false)
        advanceUntilIdle()
        val (temp, other) = vm.state.value.images

        vm.removeImage(temp.id)
        vm.removeImage(other.id)
        advanceUntilIdle()
        assertFalse(uri in tempFiles.files)
    }

    @Test
    fun removeNonTempFile_neverDeletesFile() = runTest(dispatcher) {
        val uri = "content://x/1"
        val vm = vmWithImages(uri)
        tempFiles.files[uri] = 1_000L // Would be deleted if the temp flag were ignored.
        val id = vm.state.value.images.single().id

        vm.removeImage(id)
        vm.confirmRemove(id)
        advanceUntilIdle()
        assertTrue(uri in tempFiles.files)
    }

    @Test
    fun removal_isSavedToSavedStateHandle() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()

        vm.removeImage(vm.state.value.images[0].id)
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertEquals(listOf("content://x/2"), restored.uris())
    }

    // --- Move ---

    @Test
    fun moveImage_movesItemToTargetIndex() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1", "content://x/2", "content://x/3")

        vm.moveImage(0, 2)
        assertEquals(listOf("content://x/2", "content://x/3", "content://x/1"), vm.uris())
        vm.moveImage(2, 1)
        assertEquals(listOf("content://x/2", "content://x/1", "content://x/3"), vm.uris())
    }

    @Test
    fun moveImage_invalidIndex_doesNothing() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1", "content://x/2")
        val before = vm.state.value.images

        vm.moveImage(0, 5)
        vm.moveImage(-1, 0)
        vm.moveImage(1, 1)
        assertEquals(before, vm.state.value.images)
    }

    @Test
    fun moveImage_isSavedToSavedStateHandle() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()

        vm.moveImage(1, 0)
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertEquals(listOf("content://x/2", "content://x/1"), restored.uris())
    }

    // --- View mode ---

    @Test
    fun viewMode_startsAsGrid_andToggles() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        assertEquals(ViewMode.GRID, vm.viewMode.value)

        vm.toggleViewMode()
        assertEquals(ViewMode.LIST, vm.viewMode.value)
        vm.toggleViewMode()
        assertEquals(ViewMode.GRID, vm.viewMode.value)
    }

    @Test
    fun viewMode_isSavedToSavedStateHandle() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        vm.toggleViewMode()

        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertEquals(ViewMode.LIST, restored.viewMode.value)
    }

    @Test
    fun viewMode_unknownSavedValue_fallsBackToGrid() = runTest(dispatcher) {
        val handle = SavedStateHandle(mapOf("session_view_mode" to "CAROUSEL"))
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertEquals(ViewMode.GRID, vm.viewMode.value)
    }

    // --- Rotate ---

    @Test
    fun rotateImage_fourTimes_returnsToOriginal_andKeepsExif() = runTest(dispatcher) {
        val items = listOf(
            sampleItem(id = "a", uri = "content://x/1").copy(exifRotation = 90),
            sampleItem(id = "b", uri = "content://x/2")
        )
        val handle = SavedStateHandle(mapOf("session_images" to ImageItemsCodec.encode(items)))
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)

        val seen = mutableListOf<Int>()
        repeat(4) {
            vm.rotateImage("a")
            seen += vm.state.value.images[0].totalRotation
        }
        assertEquals(listOf(180, 270, 0, 90), seen)
        assertEquals(items, vm.state.value.images)
    }

    @Test
    fun rotateImage_unknownId_doesNothing() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1")
        val before = vm.state.value.images
        vm.rotateImage("nope")
        assertEquals(before, vm.state.value.images)
    }

    @Test
    fun rotateImage_isSavedToSavedStateHandle() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        vm.addImages(listOf("content://x/1"), isTemp = false)
        advanceUntilIdle()

        vm.rotateImage(vm.state.value.images[0].id)
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertEquals(90, restored.state.value.images[0].userRotation)
    }

    @Test
    fun rotateLeft_adds270_fourTimesBackToOriginal() = runTest(dispatcher) {
        val items = listOf(sampleItem(id = "a", uri = "content://x/1").copy(exifRotation = 90))
        val handle = SavedStateHandle(mapOf("session_images" to ImageItemsCodec.encode(items)))
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)

        val seen = mutableListOf<Int>()
        repeat(4) {
            vm.rotateLeft("a")
            seen += vm.state.value.images[0].userRotation
        }
        assertEquals(listOf(270, 180, 90, 0), seen)
        assertEquals(items, vm.state.value.images)
    }

    @Test
    fun rotateLeft_thenRight_cancelsOut_andUnknownIdIgnored() = runTest(dispatcher) {
        val vm = vmWithImages("content://x/1")
        val before = vm.state.value.images
        vm.rotateLeft(before[0].id)
        vm.rotateImage(before[0].id)
        vm.rotateLeft("nope")
        assertEquals(before, vm.state.value.images)
    }

    // --- Crop ---

    @Test
    fun setCrop_storesSanitizedCrop_andSurvivesRecreate() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        vm.addImages(listOf("content://x/1"), isTemp = false)
        advanceUntilIdle()
        val id = vm.state.value.images[0].id

        // Edges given in the wrong order are normalized.
        vm.setCrop(id, CropRect(0.75f, 0.5f, 0.25f, 0f))
        val expected = CropRect(0.25f, 0f, 0.75f, 0.5f)
        assertEquals(expected, vm.state.value.images[0].crop)

        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertEquals(expected, restored.state.value.images[0].crop)
    }

    @Test
    fun setCrop_nullOrFull_removesCrop() = runTest(dispatcher) {
        val items = listOf(sampleItem(id = "a", uri = "content://x/1").copy(crop = CropRect(0.1f, 0.1f, 0.9f, 0.9f)))
        val vm = SessionViewModel(
            SavedStateHandle(mapOf("session_images" to ImageItemsCodec.encode(items))), useCase, tempFiles, settingsRepo
        )
        vm.setCrop("a", CropRect.FULL)
        assertNull(vm.state.value.images[0].crop)

        vm.setCrop("a", CropRect(0.1f, 0.1f, 0.9f, 0.9f))
        vm.setCrop("a", null)
        assertNull(vm.state.value.images[0].crop)
    }

    @Test
    fun setCrop_invalidImageOrUnknownId_ignored() = runTest(dispatcher) {
        val items = listOf(sampleItem(id = "bad", uri = "content://x/1").copy(isValid = false))
        val vm = SessionViewModel(
            SavedStateHandle(mapOf("session_images" to ImageItemsCodec.encode(items))), useCase, tempFiles, settingsRepo
        )
        vm.setCrop("bad", CropRect(0.1f, 0.1f, 0.5f, 0.5f))
        vm.setCrop("nope", CropRect(0.1f, 0.1f, 0.5f, 0.5f))
        assertNull(vm.state.value.images[0].crop)
    }

    @Test
    fun rotate_keepsCrop_orientedSizeFollowsCropAndRotation() = runTest(dispatcher) {
        val items = listOf(sampleItem(id = "a", uri = "content://x/1")) // 4000 x 3000
        val vm = SessionViewModel(
            SavedStateHandle(mapOf("session_images" to ImageItemsCodec.encode(items))), useCase, tempFiles, settingsRepo
        )
        vm.setCrop("a", CropRect(0f, 0f, 0.5f, 1f)) // 2000 x 3000
        vm.rotateImage("a")
        val image = vm.state.value.images[0]
        assertEquals(CropRect(0f, 0f, 0.5f, 1f), image.crop)
        assertEquals(3000, image.orientedWidth)
        assertEquals(2000, image.orientedHeight)
    }

    // --- ImageItemsCodec ---

    @Test
    fun codec_roundTrip_keepsCrop() {
        val items = listOf(
            sampleItem(id = "a", uri = "content://x/1").copy(crop = CropRect(0.125f, 0.2f, 0.9f, 0.75f)),
            sampleItem(id = "b", uri = "content://x/2")
        )
        assertEquals(items, ImageItemsCodec.decode(ImageItemsCodec.encode(items)))
    }

    @Test
    fun codec_version1WithoutCrop_isStillRead() {
        fun t(s: String?) = if (s == null) "~" else "${s.length}:$s"
        val v1 = listOf("1", "a", "content://x/1", null, null, "4000", "3000", null, null, "90", "0", "true", "false")
            .joinToString("") { t(it) }
        val decoded = ImageItemsCodec.decode(v1).single()
        assertEquals("a", decoded.id)
        assertEquals(90, decoded.exifRotation)
        assertNull(decoded.crop)
    }

    @Test
    fun codec_corruptCrop_decodesToEmptyList() {
        val encoded = ImageItemsCodec.encode(listOf(sampleItem(id = "a", uri = "content://x/1").copy(crop = CropRect(0.1f, 0.1f, 0.5f, 0.5f))))
        val corrupt = encoded.replace("0.1,0.1,0.5,0.5", "0.1,0.x,0.5,0.5")
        assertTrue(ImageItemsCodec.decode(corrupt).isEmpty())
    }

    @Test
    fun codec_roundTrip_keepsAllFields() {
        val items = listOf(
            sampleItem(id = "a", uri = "content://media/external/images/1"),
            sampleItem(id = "b", uri = "content://x/2").copy(
                displayName = null, dateTaken = null, sizeBytes = null, mimeType = null,
                exifRotation = 90, userRotation = 270, isValid = false, isTempFile = true
            )
        )
        assertEquals(items, ImageItemsCodec.decode(ImageItemsCodec.encode(items)))
    }

    @Test
    fun codec_roundTrip_specialCharacters() {
        val tricky = "~1:a:b\u001F,\"{}[]\n\t~ 日本語 😀 %20"
        val items = listOf(sampleItem(id = tricky, uri = "content://x/$tricky").copy(displayName = tricky))
        assertEquals(items, ImageItemsCodec.decode(ImageItemsCodec.encode(items)))
    }

    @Test
    fun codec_emptyStringFields_differFromNull() {
        val items = listOf(sampleItem(id = "a", uri = "content://x/1").copy(displayName = "", mimeType = ""))
        assertEquals(items, ImageItemsCodec.decode(ImageItemsCodec.encode(items)))
    }

    @Test
    fun codec_emptyList() {
        assertEquals(emptyList<ImageItem>(), ImageItemsCodec.decode(ImageItemsCodec.encode(emptyList())))
    }

    @Test
    fun codec_corruptData_decodesToEmptyList() {
        val valid = ImageItemsCodec.encode(listOf(sampleItem(id = "a", uri = "content://x/1")))
        assertTrue(ImageItemsCodec.decode("").isEmpty())
        assertTrue(ImageItemsCodec.decode("garbage").isEmpty())
        assertTrue(ImageItemsCodec.decode(valid.dropLast(3)).isEmpty())
        assertTrue(ImageItemsCodec.decode("9" + valid.drop(1)).isEmpty()) // unknown version
    }

    // --- Settings & PdfSettingsCodec ---

    @Test
    fun settings_defaultWhenNothingSaved() {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        assertEquals(PdfSettings(), vm.settings.value)
    }

    @Test
    fun updateSettings_isSavedAndRestored() {
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        val changed = PdfSettings(
            pageSize = PageSize.Custom(305f, 297f),
            marginPreset = MarginPreset.CUSTOM,
            margins = Margins(1f, 2f, 3f, Float.NaN),
            fitMode = FitMode.COVER
        )
        vm.updateSettings { changed }
        assertEquals(changed, vm.settings.value)

        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        assertEquals(changed, restored.settings.value)
    }

    @Test
    fun settings_corruptSavedValue_restoresDefault() {
        for (corrupt in listOf("", "garbage", "1|PRESET|B9|0.0|0.0|AUTO|ONE|NORMAL|10|10|10|10|CONTAIN")) {
            val handle = SavedStateHandle(mapOf("session_settings" to corrupt))
            val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
            assertEquals("for \"$corrupt\"", PdfSettings(), vm.settings.value)
        }
    }

    @Test
    fun settingsCodec_roundTrip_everyPageSizeKind() {
        val all = PaperType.entries.map { PdfSettings(pageSize = PageSize.Preset(it)) } + listOf(
            PdfSettings(pageSize = PageSize.FitToImage),
            PdfSettings(pageSize = PageSize.Custom(215.9f, 1000f)),
            PdfSettings(marginPreset = MarginPreset.WIDE, margins = Margins(0f, 50f, 12.5f, 7.25f)),
            PdfSettings(marginPreset = MarginPreset.NONE, fitMode = FitMode.COVER)
        )
        for (settings in all) {
            assertEquals(settings, PdfSettingsCodec.decode(PdfSettingsCodec.encode(settings)))
        }
    }

    @Test
    fun settingsCodec_oldOrientationAndLayout_forcedToAutoAndOne() {
        val old = PdfSettings(orientation = Orientation.LANDSCAPE, layout = LayoutPreset.FOUR)
        val decoded = PdfSettingsCodec.decode(PdfSettingsCodec.encode(old))!!
        assertEquals(PdfSettings(), decoded)
    }

    @Test
    fun settingsCodec_roundTrip_keepsNaN() {
        val settings = PdfSettings(
            pageSize = PageSize.Custom(Float.NaN, Float.NaN),
            marginPreset = MarginPreset.CUSTOM,
            margins = Margins(Float.NaN, 10f, Float.NaN, 0f)
        )
        val decoded = PdfSettingsCodec.decode(PdfSettingsCodec.encode(settings))!!
        assertTrue((decoded.pageSize as PageSize.Custom).widthMm.isNaN())
        assertTrue(decoded.margins.topMm.isNaN())
        assertEquals(settings, decoded) // Data class equality treats NaN == NaN.
    }

    @Test
    fun settingsCodec_corruptData_decodesToNull() {
        val valid = PdfSettingsCodec.encode(PdfSettings())
        assertNull(PdfSettingsCodec.decode(""))
        assertNull(PdfSettingsCodec.decode("garbage"))
        assertNull(PdfSettingsCodec.decode(valid.substringBeforeLast('|'))) // missing field
        assertNull(PdfSettingsCodec.decode("$valid|EXTRA")) // extra field
        assertNull(PdfSettingsCodec.decode("9" + valid.drop(1))) // unknown version
        assertNull(PdfSettingsCodec.decode(valid.replace("PRESET", "ROUND"))) // unknown page kind
        assertNull(PdfSettingsCodec.decode(valid.replace("AUTO", "SIDEWAYS"))) // unknown enum
        assertNull(PdfSettingsCodec.decode(valid.replace("10.0", "ten"))) // not a number
    }

    // --- Saving and loading settings across sessions (T4.4) ---

    private val storedChoice = PdfSettings(
        pageSize = PageSize.FitToImage,
        fitMode = FitMode.COVER
    )

    @Test
    fun newSession_usesStoredValues_afterLoad() = runTest(dispatcher) {
        settingsRepo.stored = StoredSettings(storedChoice, ExportMode.SEPARATE_TO_ZIP, Quality.HIGH)
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)

        // Defaults until the load has run.
        assertEquals(PdfSettings(), vm.settings.value)
        assertEquals(ExportMode.SINGLE_PDF, vm.exportMode.value)
        assertEquals(Quality.BALANCED, vm.quality.value)

        advanceUntilIdle()
        assertEquals(storedChoice, vm.settings.value)
        assertEquals(ExportMode.SEPARATE_TO_ZIP, vm.exportMode.value)
        assertEquals(Quality.HIGH, vm.quality.value)

        // Loading is not a user change: nothing is written back.
        assertTrue(settingsRepo.savedPdfSettings.isEmpty())
        assertTrue(settingsRepo.savedExportChoices.isEmpty())

        // The loaded values reach the SavedStateHandle, so process death restores them.
        settingsRepo.stored = StoredSettings()
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(storedChoice, restored.settings.value)
        assertEquals(ExportMode.SEPARATE_TO_ZIP, restored.exportMode.value)
        assertEquals(Quality.HIGH, restored.quality.value)
    }

    @Test
    fun nothingStored_keepsDefaults() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(PdfSettings(), vm.settings.value)
        assertEquals(ExportMode.SINGLE_PDF, vm.exportMode.value)
        assertEquals(Quality.BALANCED, vm.quality.value)
    }

    @Test
    fun userChangeBeforeLoadFinishes_isNotOverwrittenByStoredValues() = runTest(dispatcher) {
        settingsRepo.stored = StoredSettings(storedChoice, ExportMode.SEPARATE_TO_ZIP, Quality.HIGH)
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        val mine = PdfSettings(marginPreset = MarginPreset.WIDE)

        vm.updateSettings { mine }
        vm.updateQuality(Quality.SMALL)
        advanceUntilIdle()

        assertEquals(mine, vm.settings.value)
        assertEquals(Quality.SMALL, vm.quality.value)
        // The export mode was untouched, so the stored one is still loaded...
        assertEquals(ExportMode.SEPARATE_TO_ZIP, vm.exportMode.value)
        // ...and the quality change is saved together with it, not with the default mode.
        assertEquals(ExportMode.SEPARATE_TO_ZIP to Quality.SMALL, settingsRepo.savedExportChoices.last())
    }

    @Test
    fun restoredFromSavedState_ignoresStoredValues() = runTest(dispatcher) {
        val mine = PdfSettings(marginPreset = MarginPreset.WIDE)
        val handle = SavedStateHandle(
            mapOf(
                "session_settings" to PdfSettingsCodec.encode(mine),
                "session_export_mode" to ExportMode.SEPARATE_TO_FOLDER.name,
                "session_quality" to Quality.SMALL.name
            )
        )
        settingsRepo.stored = StoredSettings(storedChoice, ExportMode.SEPARATE_TO_ZIP, Quality.HIGH)
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()

        assertEquals(mine, vm.settings.value)
        assertEquals(ExportMode.SEPARATE_TO_FOLDER, vm.exportMode.value)
        assertEquals(Quality.SMALL, vm.quality.value)
    }

    @Test
    fun corruptSavedExportChoice_restoresDefaults_withoutCrash() = runTest(dispatcher) {
        val handle = SavedStateHandle(
            mapOf("session_export_mode" to "TELEPORT", "session_quality" to "")
        )
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(ExportMode.SINGLE_PDF, vm.exportMode.value)
        assertEquals(Quality.BALANCED, vm.quality.value)
    }

    @Test
    fun validSettingsChange_isSaved() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        val changed = PdfSettings(orientation = Orientation.PORTRAIT)
        vm.updateSettings { changed }
        advanceUntilIdle()
        assertEquals(listOf(changed), settingsRepo.savedPdfSettings)
    }

    @Test
    fun invalidSettingsChange_isNotSaved_butStaysInSession() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        val typing = PdfSettings(pageSize = PageSize.Custom(Float.NaN, 297f))
        vm.updateSettings { typing }
        advanceUntilIdle()
        assertEquals(typing, vm.settings.value)
        assertTrue(settingsRepo.savedPdfSettings.isEmpty())

        // Fixing the input saves the valid value.
        val fixed = PdfSettings(pageSize = PageSize.Custom(210f, 297f))
        vm.updateSettings { fixed }
        advanceUntilIdle()
        assertEquals(listOf(fixed), settingsRepo.savedPdfSettings)
    }

    @Test
    fun unchangedSettings_areNotSaved() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.updateSettings { it }
        advanceUntilIdle()
        assertTrue(settingsRepo.savedPdfSettings.isEmpty())
    }

    @Test
    fun rapidSettingsChanges_lastValueIsSavedLast() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.updateSettings { it.copy(layout = LayoutPreset.TWO) }
        vm.updateSettings { it.copy(layout = LayoutPreset.FOUR) }
        vm.updateSettings { it.copy(orientation = Orientation.LANDSCAPE) }
        advanceUntilIdle()
        val last = PdfSettings(layout = LayoutPreset.FOUR, orientation = Orientation.LANDSCAPE)
        assertEquals(last, settingsRepo.savedPdfSettings.last())
        assertEquals(last, settingsRepo.stored.pdfSettings)
    }

    @Test
    fun exportChoice_isSavedAndKeptInSavedState() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val vm = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        vm.updateExportMode(ExportMode.SEPARATE_TO_ZIP)
        vm.updateQuality(Quality.HIGH)
        advanceUntilIdle()

        assertEquals(ExportMode.SEPARATE_TO_ZIP to Quality.HIGH, settingsRepo.savedExportChoices.last())
        assertEquals(StoredSettings(PdfSettings(), ExportMode.SEPARATE_TO_ZIP, Quality.HIGH), settingsRepo.stored)

        settingsRepo.stored = StoredSettings()
        val restored = SessionViewModel(handle, useCase, tempFiles, settingsRepo)
        advanceUntilIdle()
        assertEquals(ExportMode.SEPARATE_TO_ZIP, restored.exportMode.value)
        assertEquals(Quality.HIGH, restored.quality.value)
    }

    @Test
    fun unchangedExportChoice_isNotSaved() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles, settingsRepo)
        vm.updateExportMode(ExportMode.SINGLE_PDF)
        vm.updateQuality(Quality.BALANCED)
        advanceUntilIdle()
        assertTrue(settingsRepo.savedExportChoices.isEmpty())
    }

    // ---- Draft (T8.2) ----

    private fun draftVm(handle: SavedStateHandle = SavedStateHandle()) =
        SessionViewModel(handle, useCase, tempFiles, settingsRepo, draftRepo)

    private val cameraUri = "content://app.fileprovider/camera/IMG_a.jpg"

    // Import events from the setup are not what these tests are about.
    private fun List<SessionEvent>.draftEvents() =
        filter { it == SessionEvent.DraftSaved || it == SessionEvent.DraftSaveFailed }

    @Test
    fun saveDraft_savesImagesInOrderWithRotationAndSettings_thenEmptiesSession() = runTest(dispatcher) {
        val vm = draftVm()
        advanceUntilIdle()
        val events = collectEvents(vm)
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()
        vm.rotateImage(vm.state.value.images[1].id)
        vm.updateSettings { it.copy(orientation = Orientation.LANDSCAPE) }

        vm.saveDraft()
        advanceUntilIdle()

        val draft = draftRepo.draft!!
        assertEquals(listOf("content://x/1", "content://x/2"), draft.images.map { it.uri })
        assertEquals(listOf(0, 90), draft.images.map { it.userRotation })
        assertEquals(Orientation.LANDSCAPE, draft.settings.orientation)
        assertTrue(vm.state.value.images.isEmpty())
        assertEquals(listOf<SessionEvent>(SessionEvent.DraftSaved), events.draftEvents())
    }

    @Test
    fun saveDraft_copiesCameraPhotosToDraftStorage_andKeepsThemAfterCacheIsCleared() = runTest(dispatcher) {
        val vm = draftVm()
        advanceUntilIdle()
        tempFiles.files[cameraUri] = 500L
        vm.addImages(listOf(cameraUri), isTemp = true)
        advanceUntilIdle()

        vm.saveDraft()
        advanceUntilIdle()

        val saved = draftRepo.draft!!.images.map { it.uri }
        assertEquals(listOf("content://app.fileprovider/draft_photos/IMG_a.jpg"), saved)
        assertTrue(saved[0] in tempFiles.files) // Survived the cache cleanup after saving.
        assertFalse(cameraUri in tempFiles.files)
        assertTrue(vm.state.value.images.isEmpty())
    }

    @Test
    fun saveDraft_writeFails_keepsSession_removesCopies_andReportsFailure() = runTest(dispatcher) {
        val vm = draftVm()
        advanceUntilIdle()
        val events = collectEvents(vm)
        tempFiles.files[cameraUri] = 500L
        vm.addImages(listOf(cameraUri), isTemp = true)
        advanceUntilIdle()
        val before = vm.state.value.images
        draftRepo.failSave = true

        vm.saveDraft()
        advanceUntilIdle()

        assertNull(draftRepo.draft)
        assertEquals(before, vm.state.value.images)
        assertEquals(setOf(cameraUri), tempFiles.files.keys)
        assertEquals(listOf<SessionEvent>(SessionEvent.DraftSaveFailed), events.draftEvents())

        // The user can try again.
        draftRepo.failSave = false
        vm.saveDraft()
        advanceUntilIdle()
        assertEquals(1, draftRepo.draft!!.images.size)
        assertEquals(SessionEvent.DraftSaved, events.draftEvents().last())
    }

    @Test
    fun saveDraft_photoCopyFails_keepsSessionAndOldDraft() = runTest(dispatcher) {
        val old = Draft(listOf(sampleItem("old", "content://x/old")), PdfSettings())
        draftRepo.draft = old
        val vm = draftVm()
        advanceUntilIdle()
        val events = collectEvents(vm)
        tempFiles.files[cameraUri] = 500L
        vm.addImages(listOf(cameraUri), isTemp = true)
        advanceUntilIdle()
        tempFiles.failCopy = true

        vm.saveDraft()
        advanceUntilIdle()

        assertEquals(old, draftRepo.draft)
        assertEquals(1, vm.state.value.images.size)
        assertEquals(listOf<SessionEvent>(SessionEvent.DraftSaveFailed), events.draftEvents())
    }

    @Test
    fun saveDraft_replacesOldDraft_andDeletesItsUnusedPhotos() = runTest(dispatcher) {
        val oldPhoto = "content://app.fileprovider/draft_photos/IMG_old.jpg"
        tempFiles.files[oldPhoto] = 300L
        draftRepo.draft = Draft(listOf(sampleItem("old", oldPhoto).copy(isTempFile = true)), PdfSettings())
        val vm = draftVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/new"), isTemp = false)
        advanceUntilIdle()

        vm.saveDraft()
        advanceUntilIdle()

        assertEquals(listOf("content://x/new"), draftRepo.draft!!.images.map { it.uri })
        assertFalse(oldPhoto in tempFiles.files)
    }

    @Test
    fun saveDraft_skipsInvalidImages_andNeedsAtLeastOneValid() = runTest(dispatcher) {
        val valid = sampleItem("v", "content://x/ok")
        val invalid = sampleItem("i", "content://x/bad").copy(isValid = false)
        val handle = SavedStateHandle(mapOf("session_images" to ImageItemsCodec.encode(listOf(invalid, valid))))
        val vm = draftVm(handle)
        advanceUntilIdle()

        vm.saveDraft()
        advanceUntilIdle()
        assertEquals(listOf("v"), draftRepo.draft!!.images.map { it.id })

        // Only an unreadable image left: nothing to save, session untouched.
        draftRepo.draft = null
        val onlyInvalid = SavedStateHandle(mapOf("session_images" to ImageItemsCodec.encode(listOf(invalid))))
        val vm2 = draftVm(onlyInvalid)
        advanceUntilIdle()
        val events = collectEvents(vm2)
        vm2.saveDraft()
        advanceUntilIdle()
        assertNull(draftRepo.draft)
        assertEquals(1, vm2.state.value.images.size)
        assertTrue(events.isEmpty())
    }

    @Test
    fun discardProject_emptiesSession_clearsTempFiles_andKeepsSavedDraft() = runTest(dispatcher) {
        val saved = Draft(listOf(sampleItem("old", "content://x/old")), PdfSettings())
        draftRepo.draft = saved
        val handle = SavedStateHandle()
        val vm = draftVm(handle)
        advanceUntilIdle()
        vm.addImages(listOf("content://x/1"), isTemp = false)
        advanceUntilIdle()
        val clearsBefore = tempFiles.clearCount

        vm.discardProject()
        advanceUntilIdle()

        assertTrue(vm.state.value.images.isEmpty())
        assertEquals(clearsBefore + 1, tempFiles.clearCount)
        assertEquals(saved, draftRepo.draft)
        assertTrue(draftVm(handle).state.value.images.isEmpty())
    }

    // ---- Removing photos of a session opened from a draft (T8.4) ----

    @Test
    fun removeDraftPhoto_ofSessionFromDraft_keepsFileUsedBySavedDraft() = runTest(dispatcher) {
        val kept = "content://app.fileprovider/draft_photos/IMG_k.jpg"
        val other = "content://app.fileprovider/draft_photos/IMG_o.jpg"
        tempFiles.files[kept] = 300L
        tempFiles.files[other] = 300L
        draftRepo.draft = Draft(
            listOf(
                sampleItem("k", kept).copy(isTempFile = true),
                sampleItem("o", other).copy(isTempFile = true)
            ),
            PdfSettings()
        )
        val vm = draftVm()
        advanceUntilIdle()
        vm.openDraft()
        advanceUntilIdle()

        vm.removeImage("k")
        vm.confirmRemove("k")
        advanceUntilIdle()

        assertTrue("The saved draft still lists it", kept in tempFiles.files)
        assertEquals(listOf("o"), vm.state.value.images.map { it.id })
        assertEquals(2, draftRepo.draft!!.images.size)
    }

    @Test
    fun removeDraftPhoto_thenUndo_putsItBack() = runTest(dispatcher) {
        val photo = "content://app.fileprovider/draft_photos/IMG_u.jpg"
        tempFiles.files[photo] = 300L
        draftRepo.draft = Draft(listOf(sampleItem("u", photo).copy(isTempFile = true)), PdfSettings())
        val vm = draftVm()
        advanceUntilIdle()
        vm.openDraft()
        advanceUntilIdle()

        vm.removeImage("u")
        vm.undoRemove("u")
        advanceUntilIdle()

        assertEquals(listOf("u"), vm.state.value.images.map { it.id })
        assertTrue(photo in tempFiles.files)
    }

    @Test
    fun removeCameraPhoto_notInSavedDraft_isStillDeleted() = runTest(dispatcher) {
        val draftPhoto = "content://app.fileprovider/draft_photos/IMG_d.jpg"
        tempFiles.files[draftPhoto] = 300L
        draftRepo.draft = Draft(listOf(sampleItem("d", draftPhoto).copy(isTempFile = true)), PdfSettings())
        val vm = draftVm()
        advanceUntilIdle()
        val photo = "content://app.fileprovider/camera/IMG_new.jpg"
        vm.addImages(listOf(photo), isTemp = true)
        advanceUntilIdle()
        tempFiles.files[photo] = 500L // After the start-up cleanup.
        val id = vm.state.value.images.single().id

        vm.removeImage(id)
        vm.confirmRemove(id)
        advanceUntilIdle()

        assertFalse(photo in tempFiles.files)
        assertTrue(draftPhoto in tempFiles.files)
    }

    // ---- Draft button (T8.1) ----

    private fun storedDraft(count: Int) = Draft(
        List(count) { sampleItem("d$it", "content://x/d$it").copy(userRotation = 90) },
        PdfSettings(orientation = Orientation.LANDSCAPE)
    )

    @Test
    fun draftCount_followsStoredDraft_saveAndDiscard() = runTest(dispatcher) {
        val none = draftVm()
        advanceUntilIdle()
        assertEquals(0, none.draftCount.value)

        draftRepo.draft = storedDraft(3)
        val vm = draftVm()
        advanceUntilIdle()
        assertEquals(3, vm.draftCount.value)

        // Saving a new draft replaces it and updates the count.
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()
        vm.saveDraft()
        advanceUntilIdle()
        assertEquals(2, vm.draftCount.value)
        assertTrue(vm.draftSavedNotice.value)
        vm.onDraftSavedNoticeShown()
        assertFalse(vm.draftSavedNotice.value)
    }

    @Test
    fun openDraft_loadsImagesAndSettings_emitsEvent_andKeepsStoredDraft() = runTest(dispatcher) {
        draftRepo.draft = storedDraft(3)
        val vm = draftVm()
        advanceUntilIdle()
        val events = collectEvents(vm)

        vm.openDraft()
        advanceUntilIdle()

        assertEquals(listOf("d0", "d1", "d2"), vm.state.value.images.map { it.id })
        assertEquals(listOf(90, 90, 90), vm.state.value.images.map { it.userRotation })
        assertEquals(Orientation.LANDSCAPE, vm.settings.value.orientation)
        assertTrue(SessionEvent.DraftOpened in events)
        assertEquals(3, vm.draftCount.value)
        assertEquals(0, draftRepo.clearCount)
    }

    @Test
    fun openDraft_marksUnreadableImagesInvalid() = runTest(dispatcher) {
        draftRepo.draft = storedDraft(2)
        repository.unreadable = setOf("content://x/d1")
        val vm = draftVm()
        advanceUntilIdle()

        vm.openDraft()
        advanceUntilIdle()

        assertEquals(listOf(true, false), vm.state.value.images.map { it.isValid })
        assertEquals(1, vm.unreadableAfterRestore.value)
    }

    @Test
    fun openDraft_withoutDraftOrWithRunningSession_doesNothing() = runTest(dispatcher) {
        val vm = draftVm()
        advanceUntilIdle()
        val events = collectEvents(vm)
        vm.openDraft()
        advanceUntilIdle()
        assertTrue(vm.state.value.images.isEmpty())
        assertTrue(events.isEmpty())

        draftRepo.draft = storedDraft(2)
        vm.addImages(listOf("content://x/1"), isTemp = false)
        advanceUntilIdle()
        events.clear()
        vm.openDraft()
        advanceUntilIdle()
        assertEquals(listOf("content://x/1"), vm.state.value.images.map { it.uri })
        assertTrue(events.none { it == SessionEvent.DraftOpened })
    }

    @Test
    fun discardProject_ofSessionFromDraft_deletesDraftAndItsPhotos() = runTest(dispatcher) {
        val photo = "content://app.fileprovider/draft_photos/IMG_d.jpg"
        tempFiles.files[photo] = 300L
        draftRepo.draft = Draft(listOf(sampleItem("d", photo).copy(isTempFile = true)), PdfSettings())
        val handle = SavedStateHandle()
        val vm = draftVm(handle)
        advanceUntilIdle()
        vm.openDraft()
        advanceUntilIdle()

        // The flag survives process death.
        val restored = draftVm(handle)
        advanceUntilIdle()
        restored.discardProject()
        advanceUntilIdle()

        assertNull(draftRepo.draft)
        assertFalse(photo in tempFiles.files)
        assertEquals(0, restored.draftCount.value)
        assertTrue(restored.state.value.images.isEmpty())
    }

    @Test
    fun discardProject_afterSavingAgainFromDraftSession_keepsNewDraft() = runTest(dispatcher) {
        draftRepo.draft = storedDraft(2)
        val vm = draftVm()
        advanceUntilIdle()
        vm.openDraft()
        advanceUntilIdle()
        vm.saveDraft() // Replaces the draft and ends the session.
        advanceUntilIdle()
        vm.addImages(listOf("content://x/new"), isTemp = false)
        advanceUntilIdle()

        vm.discardProject() // A different project: the saved draft stays.
        advanceUntilIdle()

        assertEquals(2, draftRepo.draft!!.images.size)
        assertEquals(0, draftRepo.clearCount)
    }

    // ---- Releasing persistable URI permissions (T9.2) ----

    private class FakeUriPermissionReleaser : UriPermissionReleaser {
        val released = mutableListOf<String>()
        var failWith: RuntimeException? = null

        override suspend fun release(uris: List<String>) {
            failWith?.let { throw it }
            released += uris
        }
    }

    private val releaser = FakeUriPermissionReleaser()

    private fun permVm() = SessionViewModel(
        SavedStateHandle(), useCase, tempFiles, settingsRepo, draftRepo, uriPermissions = releaser
    )

    private fun pickerItem(id: String, uri: String) = sampleItem(id, uri)

    private fun SessionViewModel.removeFinally(id: String) {
        removeImage(id)
        confirmRemove(id)
    }

    @Test
    fun release_removedPhotoUsedByAnotherPhoto_isNotReleased() = runTest(dispatcher) {
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/1", "content://x/1"), isTemp = false)
        advanceUntilIdle()

        vm.removeFinally(vm.state.value.images[0].id)
        advanceUntilIdle()

        assertTrue(releaser.released.isEmpty())
        assertEquals(1, vm.state.value.images.size)
    }

    @Test
    fun release_removedPhotoNotInDraft_isReleased() = runTest(dispatcher) {
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()

        vm.removeFinally(vm.state.value.images[0].id)
        advanceUntilIdle()

        assertEquals(listOf("content://x/1"), releaser.released)
    }

    @Test
    fun release_removedPhoto_waitsForTheUndoWindowToClose() = runTest(dispatcher) {
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/1"), isTemp = false)
        advanceUntilIdle()
        val id = vm.state.value.images[0].id

        vm.removeImage(id)
        advanceUntilIdle()
        assertTrue("Undo is still possible", releaser.released.isEmpty())

        vm.undoRemove(id)
        advanceUntilIdle()
        assertTrue(releaser.released.isEmpty())
        assertEquals(1, vm.state.value.images.size)
    }

    @Test
    fun release_removedPhotoStillInSavedDraft_isKeptUntilTheDraftIsReplaced() = runTest(dispatcher) {
        draftRepo.draft = Draft(listOf(pickerItem("a", "content://x/a"), pickerItem("b", "content://x/b")), PdfSettings())
        val vm = permVm()
        advanceUntilIdle()
        vm.openDraft()
        advanceUntilIdle()

        vm.removeFinally("b")
        advanceUntilIdle()
        assertTrue("The draft still lists it", releaser.released.isEmpty())

        vm.saveDraft() // New draft has only "a": "b" is free now, "a" is still used.
        advanceUntilIdle()

        assertEquals(listOf("content://x/b"), releaser.released)
    }

    @Test
    fun release_draftReplaced_releasesOldUrisNoLongerUsed() = runTest(dispatcher) {
        draftRepo.draft = Draft(listOf(pickerItem("old", "content://x/old")), PdfSettings())
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/new"), isTemp = false)
        advanceUntilIdle()

        vm.saveDraft()
        advanceUntilIdle()

        assertEquals(listOf("content://x/old"), releaser.released)
        assertEquals(listOf("content://x/new"), draftRepo.draft!!.images.map { it.uri })
    }

    @Test
    fun release_draftSaveFails_releasesNothing() = runTest(dispatcher) {
        draftRepo.draft = Draft(listOf(pickerItem("old", "content://x/old")), PdfSettings())
        draftRepo.failSave = true
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/new"), isTemp = false)
        advanceUntilIdle()

        vm.saveDraft()
        advanceUntilIdle()

        assertTrue(releaser.released.isEmpty())
        assertEquals(1, vm.state.value.images.size)
    }

    @Test
    fun release_savingDraft_doesNotReleaseSessionUrisTheDraftKeeps() = runTest(dispatcher) {
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()

        vm.saveDraft()
        advanceUntilIdle()

        assertTrue(releaser.released.isEmpty())
        assertEquals(2, draftRepo.draft!!.images.size)
    }

    @Test
    fun release_discardProject_keepsUrisOfTheSavedDraft_releasesTheRest() = runTest(dispatcher) {
        draftRepo.draft = Draft(listOf(pickerItem("a", "content://x/a")), PdfSettings())
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/a", "content://x/other"), isTemp = false)
        advanceUntilIdle()

        vm.discardProject() // Not from the draft: the draft stays.
        advanceUntilIdle()

        assertEquals(listOf("content://x/other"), releaser.released)
    }

    @Test
    fun release_discardProjectOpenedFromDraft_releasesEverythingTheDraftHeld() = runTest(dispatcher) {
        draftRepo.draft = Draft(listOf(pickerItem("a", "content://x/a"), pickerItem("b", "content://x/b")), PdfSettings())
        val vm = permVm()
        advanceUntilIdle()
        vm.openDraft()
        advanceUntilIdle()
        vm.removeFinally("b") // Still in the draft: kept for now.
        advanceUntilIdle()

        vm.discardProject()
        advanceUntilIdle()

        assertEquals(setOf("content://x/a", "content://x/b"), releaser.released.toSet())
        assertEquals(2, releaser.released.size)
        assertNull(draftRepo.draft)
    }

    @Test
    fun release_startNewAndClearDraft_releasesSessionAndDraftUris() = runTest(dispatcher) {
        draftRepo.draft = Draft(listOf(pickerItem("d", "content://x/d")), PdfSettings())
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/s"), isTemp = false)
        advanceUntilIdle()

        vm.startNewAndClearDraft()
        advanceUntilIdle()

        assertEquals(setOf("content://x/s", "content://x/d"), releaser.released.toSet())
    }

    @Test
    fun release_discardWithPendingUndo_releasesTheRemovedPhotoToo() = runTest(dispatcher) {
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()
        vm.removeImage(vm.state.value.images[0].id) // Undo window still open.

        vm.discardProject()
        advanceUntilIdle()

        assertEquals(setOf("content://x/1", "content://x/2"), releaser.released.toSet())
    }

    @Test
    fun release_tempFiles_areNeverReleased() = runTest(dispatcher) {
        val vm = permVm()
        advanceUntilIdle()
        tempFiles.files[cameraUri] = 500L
        vm.addImages(listOf(cameraUri), isTemp = true)
        advanceUntilIdle()
        val id = vm.state.value.images[0].id

        vm.removeFinally(id)
        advanceUntilIdle()
        vm.addImages(listOf("content://app.fileprovider/camera/IMG_b.jpg"), isTemp = true)
        advanceUntilIdle()
        vm.discardProject()
        advanceUntilIdle()

        assertTrue(releaser.released.isEmpty())
    }

    @Test
    fun release_failure_doesNotCrashOrBlockTheSession() = runTest(dispatcher) {
        releaser.failWith = IllegalStateException("boom")
        val vm = permVm()
        advanceUntilIdle()
        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()

        vm.removeFinally(vm.state.value.images[0].id)
        advanceUntilIdle()
        vm.discardProject()
        advanceUntilIdle()

        assertTrue(vm.state.value.images.isEmpty())
        // The ViewModel still works after the failed release.
        vm.addImages(listOf("content://x/3"), isTemp = false)
        advanceUntilIdle()
        assertEquals(1, vm.state.value.images.size)
    }

    private companion object {
        fun sampleItem(id: String, uri: String) = ImageItem(
            id = id,
            uri = uri,
            displayName = "photo.jpg",
            dateTaken = 1_700_000_000_000L,
            widthPx = 4000,
            heightPx = 3000,
            sizeBytes = 2_500_000L,
            mimeType = "image/jpeg",
            exifRotation = 0,
            userRotation = 0,
            isValid = true,
            isTempFile = false
        )
    }
}
