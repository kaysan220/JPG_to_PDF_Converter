package com.kn.jpgtopdf.ui.export

import androidx.lifecycle.SavedStateHandle
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.domain.repository.ImageRepository
import com.kn.jpgtopdf.domain.repository.TempFileRepository
import com.kn.jpgtopdf.domain.usecase.FakeExportPdfRepository
import com.kn.jpgtopdf.domain.usecase.FakeExportRepository
import com.kn.jpgtopdf.domain.usecase.GeneratePdfUseCase
import com.kn.jpgtopdf.domain.usecase.LoadImagesUseCase
import com.kn.jpgtopdf.domain.usecase.SaveExportUseCase
import com.kn.jpgtopdf.ui.FakeSettingsRepository
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class ExportViewModelTest {

    private object FakeImages : ImageRepository {
        override suspend fun loadMetadata(uris: List<String>, isTemp: Boolean): List<ImageItem> =
            uris.map { ImageItem("", it, it, null, 100, 100, null, "image/jpeg", 0, 0, true, isTemp) }

        override suspend fun findUnreadable(uris: List<String>): Set<String> = emptySet()
    }

    private object NoTempFiles : TempFileRepository {
        override suspend fun createCameraFile(): String? = null
        override suspend fun fileSize(uri: String): Long = 0L
        override suspend fun deleteFile(uri: String) = Unit
        override suspend fun clearAll() = Unit
        override suspend fun copyToDraft(uri: String): String? = null
        override suspend fun deleteDraftPhotosExcept(keep: Set<String>) = Unit
    }

    private lateinit var scheduler: TestCoroutineScheduler
    private lateinit var disk: FakeExportRepository
    private lateinit var pdf: FakeExportPdfRepository
    private lateinit var session: SessionViewModel
    private lateinit var vm: ExportViewModel
    private lateinit var handle: SavedStateHandle

    private var clock = LocalDateTime.of(2026, 12, 1, 19, 10, 34)
    private val autoName = "JPG to PDF-20261201-191034"

    private val state get() = vm.state.value
    private val phase get() = state.phase

    @Before
    fun setUp() {
        val dispatcher = UnconfinedTestDispatcher()
        scheduler = dispatcher.scheduler
        Dispatchers.setMain(dispatcher)
        disk = FakeExportRepository()
        pdf = FakeExportPdfRepository(disk)
        session = SessionViewModel(SavedStateHandle(), LoadImagesUseCase(FakeImages), NoTempFiles, FakeSettingsRepository())
        session.addImages(listOf("a.jpg", "b.jpg", "c.jpg"), isTemp = false)
        handle = SavedStateHandle()
        vm = newViewModel()
    }

    private fun newViewModel() =
        ExportViewModel(session, GeneratePdfUseCase(pdf, disk), SaveExportUseCase(disk), handle, now = { clock })

    private val collectors = mutableListOf<Job>()

    private fun collectEvents(): List<ExportEvent> {
        val events = mutableListOf<ExportEvent>()
        collectors += CoroutineScope(Dispatchers.Main).launch { vm.events.collect { events += it } }
        return events
    }

    @After
    fun tearDown() {
        collectors.forEach { it.cancel() }
        Dispatchers.resetMain()
    }

    private fun saved() = phase as ExportPhase.Saved

    private val folderNames = listOf("Laporan_001.pdf", "Laporan_002.pdf", "Laporan_003.pdf")

    // --- initial state ---

    @Test
    fun initialState_usesSessionChoicesAndAutomaticName() {
        assertEquals(ExportMode.SINGLE_PDF, state.mode)
        assertEquals(Quality.BALANCED, state.quality)
        assertEquals(autoName, state.name)
        assertEquals(ExportPhase.Idle, phase)
        assertTrue(state.optionsEnabled)
    }

    @Test
    fun modeAndQualityComeFromSessionAndAreWrittenBackToIt() {
        vm.onModeSelected(ExportMode.SEPARATE_TO_ZIP)
        vm.onQualitySelected(Quality.SMALL)
        assertEquals(ExportMode.SEPARATE_TO_ZIP, session.exportMode.value)
        assertEquals(Quality.SMALL, session.quality.value)
        assertEquals(ExportMode.SEPARATE_TO_ZIP, state.mode)
        assertEquals(Quality.SMALL, state.quality)
    }

    @Test
    fun automaticNameAndTypedNameSurviveViewModelRecreation() {
        clock = clock.plusMinutes(5)
        vm.onNameChanged("Laporan")
        val recreated = newViewModel()
        assertEquals("Laporan", recreated.state.value.name)

        handle = SavedStateHandle()
        val first = newViewModel()
        clock = clock.plusHours(1)
        // Same handle → same automatic name, even though the clock moved.
        assertEquals(first.state.value.name, newViewModel().state.value.name)
    }

    // --- create and save ---

    @Test
    fun generate_untouchedNameUsesTheTimeOfTheClickAndIsSaved() {
        clock = LocalDateTime.of(2026, 12, 1, 19, 20, 0)
        vm.onGenerateClicked()
        val name = "JPG to PDF-20261201-192000.pdf"
        assertEquals(listOf(name), pdf.calls.map { it.fileName })
        assertEquals(listOf(listOf(name) to null), disk.publishCalls)
        val result = saved()
        assertEquals(3, result.pageCount)
        assertEquals(1, result.fileCount)
        assertEquals(3000L, result.totalBytes)
        assertEquals("Documents/JPG to PDF/$name", result.location)
    }

    @Test
    fun generate_typedNameIsSanitized() {
        vm.onNameChanged("Lap/or:an.pdf")
        vm.onGenerateClicked()
        assertEquals("Laporan.pdf", pdf.calls.single().fileName)
    }

    @Test
    fun generate_emptyNameFallsBackToAutomaticNameOfClickTime() {
        vm.onNameChanged("")
        clock = clock.plusSeconds(30)
        vm.onGenerateClicked()
        assertEquals("JPG to PDF-20261201-191104.pdf", pdf.calls.single().fileName)
    }

    @Test
    fun generate_separateFolderGivesOneFilePerImageSavedInANamedFolder() {
        vm.onModeSelected(ExportMode.SEPARATE_TO_FOLDER)
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
        assertEquals(3, pdf.calls.size)
        assertTrue(pdf.calls.all { it.forceOnePerPage })
        assertEquals(listOf(folderNames to "Laporan"), disk.publishCalls)
        assertEquals(3, saved().fileCount)
        assertEquals(3, saved().pageCount)
        assertEquals("Documents/JPG to PDF/Laporan/", saved().location)
    }

    @Test
    fun generate_zipGivesOneArchiveSaved() {
        vm.onModeSelected(ExportMode.SEPARATE_TO_ZIP)
        vm.onGenerateClicked()
        assertEquals(1, saved().fileCount)
        assertTrue(saved().location.endsWith("$autoName.zip"))
        assertEquals(FakeExportRepository.ZIP_BYTES, saved().totalBytes)
    }

    @Test
    fun generate_qualityIsPassedToEngine() {
        vm.onQualitySelected(Quality.HIGH)
        vm.onGenerateClicked()
        assertEquals(300, pdf.calls.single().maxDpi)
        assertEquals(90, pdf.calls.single().jpegQuality)
    }

    @Test
    fun generate_withoutImagesFails() {
        session = SessionViewModel(SavedStateHandle(), LoadImagesUseCase(FakeImages), NoTempFiles, FakeSettingsRepository())
        vm = newViewModel()
        vm.onGenerateClicked()
        assertEquals(ExportError.NO_VALID_IMAGES, (phase as ExportPhase.Failed).error)
        assertTrue(disk.publishCalls.isEmpty())
    }

    @Test
    fun generate_failureShowsErrorSavesNothingAndLeavesNoFiles() {
        pdf.failOnCall = 1
        vm.onGenerateClicked()
        val failed = phase as ExportPhase.Failed
        assertEquals(ExportError.IMAGE_UNREADABLE, failed.error)
        assertEquals("broken.jpg", failed.detail)
        assertTrue(disk.files.isEmpty())
        assertTrue(disk.publishCalls.isEmpty())
        assertTrue(state.optionsEnabled)
    }

    @Test
    fun generate_canBeRetriedAfterFailure() {
        pdf.failOnCall = 1
        vm.onGenerateClicked()
        pdf.failOnCall = 0
        vm.onGenerateClicked()
        assertTrue(phase is ExportPhase.Saved)
    }

    @Test
    fun save_writeFailureShowsWriteError() {
        disk.failPublish = true
        vm.onGenerateClicked()
        assertEquals(ExportPhase.Failed(ExportError.WRITE_FAILED, null), phase)
        assertTrue(state.optionsEnabled)
    }

    @Test
    fun storagePermissionDenied_createsNothingAndSaysWhy() {
        vm.onStoragePermissionDenied()
        assertEquals(ExportPhase.Failed(ExportError.STORAGE_PERMISSION_DENIED, null), phase)
        assertTrue(pdf.calls.isEmpty())
        assertTrue(disk.publishCalls.isEmpty())
    }

    @Test
    fun saved_emitsOneEventWithTheLocation() {
        val events = collectEvents()
        vm.onGenerateClicked()
        assertEquals(listOf<ExportEvent>(ExportEvent.SavedTo(saved().location)), events)
    }

    // --- progress & cancel ---

    @Test
    fun progress_isShownWhileGenerating() {
        pdf.millisPerPage = 1000
        vm.onGenerateClicked()
        assertEquals(ExportPhase.Generating(0, 0), phase)
        assertFalse(state.optionsEnabled)

        scheduler.advanceTimeBy(1000)
        scheduler.runCurrent()
        assertEquals(ExportPhase.Generating(1, 3), phase)
        scheduler.advanceTimeBy(1000)
        scheduler.runCurrent()
        assertEquals(ExportPhase.Generating(2, 3), phase)

        scheduler.advanceTimeBy(1000)
        scheduler.runCurrent()
        assertTrue(phase is ExportPhase.Saved)
    }

    @Test
    fun saving_isShownWhileCopyingAndOptionsStayLocked() {
        disk.publishMillis = 1000
        vm.onGenerateClicked()
        assertEquals(ExportPhase.Saving, phase)
        assertFalse(state.optionsEnabled)
        assertTrue(state.isBusy)

        scheduler.advanceUntilIdle()
        assertTrue(phase is ExportPhase.Saved)
    }

    @Test
    fun cancel_duringGenerationSetsCancelledAndLeavesNoFiles() {
        pdf.millisPerPage = 1000
        vm.onGenerateClicked()
        scheduler.advanceTimeBy(1500)
        scheduler.runCurrent()
        assertTrue(disk.files.isNotEmpty())

        vm.onCancelClicked()
        scheduler.runCurrent()

        assertEquals(ExportPhase.Cancelled, phase)
        assertTrue(disk.files.isEmpty())
        assertTrue(disk.publishCalls.isEmpty())
        assertTrue(state.optionsEnabled)
    }

    @Test
    fun cancel_duringSavingSetsCancelledAndLeavesNoFiles() {
        disk.publishMillis = 1000
        vm.onGenerateClicked()
        assertEquals(ExportPhase.Saving, phase)

        vm.onCancelClicked()
        scheduler.runCurrent()

        assertEquals(ExportPhase.Cancelled, phase)
        assertTrue(disk.files.isEmpty())
    }

    @Test
    fun cancel_thenGenerateAgainWorks() {
        pdf.millisPerPage = 1000
        vm.onGenerateClicked()
        vm.onCancelClicked()
        scheduler.runCurrent()
        assertEquals(ExportPhase.Cancelled, phase)

        pdf.millisPerPage = 0
        vm.onGenerateClicked()
        assertTrue(phase is ExportPhase.Saved)
        assertEquals(1, disk.files.size)
    }

    @Test
    fun cancel_withoutRunningJobIsIgnored() {
        vm.onCancelClicked()
        assertEquals(ExportPhase.Idle, phase)
    }

    @Test
    fun secondGenerateWhileRunningIsIgnored() {
        pdf.millisPerPage = 1000
        vm.onGenerateClicked()
        vm.onGenerateClicked()
        assertEquals(1, pdf.calls.size)
    }

    @Test
    fun optionsAreIgnoredWhileGenerating() {
        pdf.millisPerPage = 1000
        vm.onGenerateClicked()
        vm.onModeSelected(ExportMode.SEPARATE_TO_ZIP)
        vm.onQualitySelected(Quality.SMALL)
        vm.onNameChanged("Lain")
        assertEquals(ExportMode.SINGLE_PDF, state.mode)
        assertEquals(Quality.BALANCED, state.quality)
        assertEquals(autoName, state.name)
    }

    // --- after saving: Buat baru and discarding ---

    @Test
    fun generate_isIgnoredAfterSaving_becauseTheButtonIsBuatBaru() {
        vm.onGenerateClicked()
        vm.onGenerateClicked()
        assertEquals(1, pdf.calls.size)
        assertTrue(state.isSaved)
    }

    @Test
    fun newProject_notAvailableBeforeSaving() {
        val events = collectEvents()
        vm.onNewProjectClicked()
        assertTrue(events.isEmpty())
        assertEquals(3, session.state.value.images.size)
    }

    @Test
    fun newProject_afterSaving_emptiesSessionAndGoesHome() {
        val events = collectEvents()
        vm.onGenerateClicked()
        vm.onNewProjectClicked()
        assertTrue(session.state.value.images.isEmpty())
        assertEquals(ExportEvent.NewProject, events.last())
    }

    @Test
    fun changingModeAfterSavingDiscardsResultAndDeletesCacheFiles() {
        vm.onGenerateClicked()
        assertTrue(phase is ExportPhase.Saved)
        vm.onModeSelected(ExportMode.SEPARATE_TO_FOLDER)
        assertEquals(ExportPhase.Idle, phase)
        assertTrue(disk.files.isEmpty())
    }

    @Test
    fun changingQualityAfterSavingDiscardsIt() {
        vm.onGenerateClicked()
        vm.onQualitySelected(Quality.SMALL)
        assertEquals(ExportPhase.Idle, phase)
    }

    @Test
    fun changingNameAfterSavingDiscardsIt() {
        vm.onGenerateClicked()
        vm.onNameChanged("Baru")
        assertEquals(ExportPhase.Idle, phase)
        assertTrue(disk.files.isEmpty())
    }

    @Test
    fun changingOptionAfterFailureClearsTheMessage() {
        pdf.failOnCall = 1
        vm.onGenerateClicked()
        assertTrue(phase is ExportPhase.Failed)
        vm.onQualitySelected(Quality.SMALL)
        assertEquals(ExportPhase.Idle, phase)
    }

    @Test
    fun selectingTheSameOptionKeepsTheResult() {
        vm.onGenerateClicked()
        vm.onModeSelected(ExportMode.SINGLE_PDF)
        vm.onQualitySelected(Quality.BALANCED)
        vm.onNameChanged(state.name)
        assertTrue(phase is ExportPhase.Saved)
        assertEquals(1, disk.files.size)
    }

    // --- open the file location (T8.13) ---

    @Test
    fun openLocation_singlePdfPointsAtTheExportFolder() {
        val events = collectEvents()
        vm.onGenerateClicked()
        vm.onOpenLocationClicked()
        assertEquals(ExportEvent.OpenLocation(null, saved().location), events.last())
    }

    @Test
    fun openLocation_folderModePointsAtTheSubfolder() {
        val events = collectEvents()
        vm.onModeSelected(ExportMode.SEPARATE_TO_FOLDER)
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
        vm.onOpenLocationClicked()
        assertEquals(ExportEvent.OpenLocation("Laporan", "Documents/JPG to PDF/Laporan/"), events.last())
    }

    @Test
    fun openLocation_withoutASavedResultDoesNothing() {
        val events = collectEvents()
        vm.onOpenLocationClicked()
        assertTrue(events.isEmpty())
    }

    // --- delete the previous result (T8.12) ---

    /** Saves "Laporan" with Seimbang, then picks Tinggi. */
    private fun saveThenChangeQuality() {
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
        vm.onQualitySelected(Quality.HIGH)
    }

    @Test
    fun firstExport_asksNothing() {
        vm.onGenerateClicked()
        assertFalse(state.confirmDeletePrevious)
        assertTrue(state.isSaved)
    }

    @Test
    fun sameQualityAgain_asksNothing() {
        vm.onGenerateClicked()
        vm.onNameChanged("Lain")
        vm.onGenerateClicked()
        assertFalse(state.confirmDeletePrevious)
        assertEquals(2, pdf.calls.size)
    }

    @Test
    fun qualityChangedAndChangedBack_asksNothing() {
        saveThenChangeQuality()
        vm.onQualitySelected(Quality.BALANCED)
        vm.onGenerateClicked()
        assertFalse(state.confirmDeletePrevious)
        assertEquals(2, pdf.calls.size)
    }

    @Test
    fun otherQuality_asksBeforeAnythingIsCreated() {
        saveThenChangeQuality()
        vm.onGenerateClicked()
        assertTrue(state.confirmDeletePrevious)
        assertEquals(ExportPhase.Idle, phase)
        assertEquals(1, pdf.calls.size)
        assertTrue(disk.deleteCalls.isEmpty())
    }

    @Test
    fun answerYes_deletesThePreviousFileThenCreates() {
        saveThenChangeQuality()
        vm.onGenerateClicked()
        vm.onDeletePreviousAnswered(true)
        assertEquals(listOf<Pair<String?, List<String>>>(null to listOf("Laporan.pdf")), disk.deleteCalls)
        assertEquals(2, pdf.calls.size)
        assertFalse(state.confirmDeletePrevious)
        assertTrue(state.isSaved)
    }

    @Test
    fun answerYes_inFolderMode_deletesTheWholeFolder() {
        vm.onModeSelected(ExportMode.SEPARATE_TO_FOLDER)
        saveThenChangeQuality()
        vm.onGenerateClicked()
        vm.onDeletePreviousAnswered(true)
        assertEquals(listOf<Pair<String?, List<String>>>("Laporan" to folderNames), disk.deleteCalls)
    }

    @Test
    fun answerNo_keepsThePreviousFileAndCreates() {
        saveThenChangeQuality()
        vm.onGenerateClicked()
        vm.onDeletePreviousAnswered(false)
        assertTrue(disk.deleteCalls.isEmpty())
        assertEquals(2, pdf.calls.size)
        assertEquals(Quality.HIGH, session.lastSavedExport?.quality)
    }

    @Test
    fun dismiss_createsNothingAndAsksAgainNextTime() {
        saveThenChangeQuality()
        vm.onGenerateClicked()
        vm.onDeletePreviousDismissed()
        assertFalse(state.confirmDeletePrevious)
        assertEquals(ExportPhase.Idle, phase)
        assertEquals(1, pdf.calls.size)
        assertTrue(disk.deleteCalls.isEmpty())

        vm.onGenerateClicked()
        assertTrue(state.confirmDeletePrevious)
    }

    @Test
    fun deleteFails_stillCreatesAndSaysSo() {
        val events = collectEvents()
        disk.failDelete = true
        saveThenChangeQuality()
        vm.onGenerateClicked()
        vm.onDeletePreviousAnswered(true)
        assertTrue(state.isSaved)
        assertEquals(
            listOf(false, true),
            events.filterIsInstance<ExportEvent.SavedTo>().map { it.previousNotDeleted }
        )
    }

    @Test
    fun previousResultIsRememberedAfterLeavingTheScreen() {
        saveThenChangeQuality()
        handle = SavedStateHandle()
        vm = newViewModel()
        vm.onGenerateClicked()
        assertTrue(state.confirmDeletePrevious)
    }

    @Test
    fun newProject_forgetsThePreviousResult() {
        vm.onGenerateClicked()
        vm.onNewProjectClicked()
        assertNull(session.lastSavedExport)
    }

    @Test
    fun dialogAndPreviousResultAreRestoredFromSavedState() {
        val sessionHandle = SavedStateHandle()
        fun newSession() =
            SessionViewModel(sessionHandle, LoadImagesUseCase(FakeImages), NoTempFiles, FakeSettingsRepository())
        session = newSession()
        session.addImages(listOf("a.jpg"), isTemp = false)
        vm = newViewModel()
        saveThenChangeQuality()
        vm.onGenerateClicked()

        // Process death: both ViewModels are rebuilt from their saved state.
        session = newSession()
        vm = newViewModel()
        assertTrue(state.confirmDeletePrevious)
        vm.onDeletePreviousAnswered(true)
        assertEquals(listOf<Pair<String?, List<String>>>(null to listOf("Laporan.pdf")), disk.deleteCalls)
    }

    // --- share ---

    @Test
    fun share_notAvailableBeforeAResult() {
        val events = collectEvents()
        assertFalse(state.canShare)
        vm.onShareClicked()
        assertTrue(events.isEmpty())
    }

    @Test
    fun share_singlePdf_sharesThePdf() {
        val events = collectEvents()
        vm.onGenerateClicked()
        assertTrue(state.canShare)
        vm.onShareClicked()
        assertEquals(listOf(ExportEvent.Share(saved().filePaths, "application/pdf")), events.filterIsInstance<ExportEvent.Share>())
        assertEquals(1, saved().filePaths.size)
    }

    @Test
    fun share_folder_sharesEveryPdfInOrder() {
        val events = collectEvents()
        vm.onModeSelected(ExportMode.SEPARATE_TO_FOLDER)
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
        vm.onShareClicked()
        val share = events.filterIsInstance<ExportEvent.Share>().single()
        assertEquals("application/pdf", share.mimeType)
        assertEquals(folderNames, share.filePaths.map { it.substringAfterLast('/').substringAfterLast('\\') })
    }

    @Test
    fun share_zip_sharesTheArchive() {
        val events = collectEvents()
        vm.onModeSelected(ExportMode.SEPARATE_TO_ZIP)
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
        vm.onShareClicked()
        val share = events.filterIsInstance<ExportEvent.Share>().single()
        assertEquals("application/zip", share.mimeType)
        assertEquals(listOf("Laporan.zip"), share.filePaths.map { it.substringAfterLast('/').substringAfterLast('\\') })
    }

    @Test
    fun share_whileGenerating_isIgnored() {
        val events = collectEvents()
        pdf.millisPerPage = 1000
        vm.onGenerateClicked()
        assertFalse(state.canShare)
        vm.onShareClicked()
        assertTrue(events.isEmpty())
    }
}
