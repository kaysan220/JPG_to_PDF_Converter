package com.kn.jpgtopdf.ui

import androidx.lifecycle.SavedStateHandle
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.repository.ImageRepository
import com.kn.jpgtopdf.domain.repository.TempFileRepository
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    /** Suspends until [gate] completes, so tests can observe the loading state. */
    private class FakeImageRepository : ImageRepository {
        var gate = CompletableDeferred(Unit)

        override suspend fun loadMetadata(uris: List<String>, isTemp: Boolean): List<ImageItem> {
            gate.await()
            return uris.map { sampleItem(id = "", uri = it).copy(isTempFile = isTemp) }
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
        override suspend fun clearCamera() = files.clear()
    }

    private val tempFiles = FakeTempFileRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun initialState_isEmptyAndNotLoading() {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        assertEquals(SessionState(), vm.state.value)
    }

    @Test
    fun addImages_appendsInOrder_andTogglesLoading() = runTest(dispatcher) {
        repository.gate = CompletableDeferred()
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)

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
    fun addImages_emptyList_doesNothing() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        vm.addImages(emptyList(), isTemp = false)
        assertFalse(vm.state.value.isLoading)
        advanceUntilIdle()
        assertTrue(vm.state.value.images.isEmpty())
    }

    @Test
    fun overlappingLoads_stayLoadingUntilAllFinish() = runTest(dispatcher) {
        repository.gate = CompletableDeferred()
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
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
        val first = SessionViewModel(handle, useCase, tempFiles)
        first.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()

        // Simulates process death: new ViewModel, same saved state.
        val restored = SessionViewModel(handle, useCase, tempFiles)
        assertEquals(first.state.value.images, restored.state.value.images)
        assertFalse(restored.state.value.isLoading)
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
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        val events = collectEvents(vm)

        vm.addImages(listOf("content://x/1", "content://x/2"), isTemp = false)
        advanceUntilIdle()
        assertEquals(listOf(SessionEvent.ImportFinished(2)), events)
    }

    @Test
    fun overlappingLoads_emitSingleEventWithTotal() = runTest(dispatcher) {
        repository.gate = CompletableDeferred()
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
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
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        val events = collectEvents(vm)
        vm.addImages(emptyList(), isTemp = false)
        advanceUntilIdle()
        assertTrue(events.isEmpty())
    }

    @Test
    fun event_isBufferedUntilCollected() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        vm.addImages(listOf("content://x/1"), isTemp = false)
        advanceUntilIdle()

        // Simulates the view coming back to STARTED after the import finished.
        val events = collectEvents(vm)
        advanceUntilIdle()
        assertEquals(listOf(SessionEvent.ImportFinished(1)), events)
    }

    // --- Camera ---

    @Test
    fun prepareCamera_createsFile_andEmitsLaunchCamera() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        val events = collectEvents(vm)

        vm.prepareCamera()
        advanceUntilIdle()
        val uri = tempFiles.files.keys.single()
        assertEquals(listOf(SessionEvent.LaunchCamera(uri)), events)
    }

    @Test
    fun prepareCamera_creationFails_emitsCameraFileFailed() = runTest(dispatcher) {
        tempFiles.failCreate = true
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        val events = collectEvents(vm)

        vm.prepareCamera()
        advanceUntilIdle()
        assertEquals(listOf(SessionEvent.CameraFileFailed), events)
    }

    @Test
    fun cameraSuccess_addsPhotoAsTempFile() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        val events = collectEvents(vm)
        vm.prepareCamera()
        advanceUntilIdle()
        val uri = tempFiles.files.keys.single()
        tempFiles.files[uri] = 3_000_000L // The camera app wrote the photo.

        vm.onCameraResult(true)
        advanceUntilIdle()
        val image = vm.state.value.images.single()
        assertEquals(uri, image.uri)
        assertTrue(image.isTempFile)
        assertTrue(uri in tempFiles.files)
        assertEquals(SessionEvent.ImportFinished(1), events.last())
    }

    @Test
    fun cameraCancelled_deletesFile() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        vm.prepareCamera()
        advanceUntilIdle()

        vm.onCameraResult(false)
        advanceUntilIdle()
        assertTrue(tempFiles.files.isEmpty())
        assertTrue(vm.state.value.images.isEmpty())
    }

    @Test
    fun cameraSuccessButEmptyFile_deletesFile() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        vm.prepareCamera()
        advanceUntilIdle()

        vm.onCameraResult(true) // File is still 0 bytes.
        advanceUntilIdle()
        assertTrue(tempFiles.files.isEmpty())
        assertTrue(vm.state.value.images.isEmpty())
    }

    @Test
    fun pendingCameraUri_survivesRecreation() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val first = SessionViewModel(handle, useCase, tempFiles)
        first.prepareCamera()
        advanceUntilIdle()
        val uri = tempFiles.files.keys.single()
        tempFiles.files[uri] = 1_000L

        // Process death while the camera app is in front.
        val restored = SessionViewModel(handle, useCase, tempFiles)
        restored.onCameraResult(true)
        advanceUntilIdle()
        assertEquals(listOf(uri), restored.state.value.images.map { it.uri })
    }

    @Test
    fun onCameraResult_withoutPendingCapture_doesNothing() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        vm.onCameraResult(true)
        advanceUntilIdle()
        assertTrue(vm.state.value.images.isEmpty())
    }

    @Test
    fun prepareCamera_deletesLeftoverPendingFile() = runTest(dispatcher) {
        val vm = SessionViewModel(SavedStateHandle(), useCase, tempFiles)
        vm.prepareCamera()
        advanceUntilIdle()
        val first = tempFiles.files.keys.single()

        vm.prepareCamera() // The first result never arrived.
        advanceUntilIdle()
        assertFalse(first in tempFiles.files)
        assertEquals(1, tempFiles.files.size)
    }

    // --- ImageItemsCodec ---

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
