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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    private fun done() = phase as ExportPhase.Done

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

    // --- create PDF ---

    @Test
    fun generate_untouchedNameUsesTheTimeOfTheClick() {
        clock = LocalDateTime.of(2026, 12, 1, 19, 20, 0)
        vm.onGenerateClicked()
        assertEquals(listOf("JPG to PDF-20261201-192000.pdf"), pdf.calls.map { it.fileName })
        val result = done()
        assertEquals(3, result.pageCount)
        assertEquals(1, result.fileCount)
        assertEquals(3000L, result.totalBytes)
    }

    @Test
    fun generate_typedNameIsSanitizedAndKeptAfterEmptyFallsBack() {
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
    fun generate_separateFolderGivesOneFilePerImage() {
        vm.onModeSelected(ExportMode.SEPARATE_TO_FOLDER)
        vm.onGenerateClicked()
        assertEquals(3, pdf.calls.size)
        assertTrue(pdf.calls.all { it.forceOnePerPage })
        assertEquals(3, done().fileCount)
        assertEquals(3, done().pageCount)
    }

    @Test
    fun generate_zipGivesOneArchive() {
        vm.onModeSelected(ExportMode.SEPARATE_TO_ZIP)
        vm.onGenerateClicked()
        assertEquals(1, done().fileCount)
        assertTrue(done().filePaths.single().endsWith("$autoName.zip"))
        assertEquals(FakeExportRepository.ZIP_BYTES, done().totalBytes)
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
    }

    @Test
    fun generate_failureShowsErrorAndLeavesNoFiles() {
        pdf.failOnCall = 1
        vm.onGenerateClicked()
        val failed = phase as ExportPhase.Failed
        assertEquals(ExportError.IMAGE_UNREADABLE, failed.error)
        assertEquals("broken.jpg", failed.detail)
        assertTrue(disk.files.isEmpty())
        assertTrue(state.optionsEnabled)
    }

    @Test
    fun generate_canBeRetriedAfterFailure() {
        pdf.failOnCall = 1
        vm.onGenerateClicked()
        pdf.failOnCall = 0
        vm.onGenerateClicked()
        assertTrue(phase is ExportPhase.Done)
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
        assertTrue(phase is ExportPhase.Done)
    }

    @Test
    fun cancel_setsCancelledAndLeavesNoFiles() {
        pdf.millisPerPage = 1000
        vm.onGenerateClicked()
        scheduler.advanceTimeBy(1500)
        scheduler.runCurrent()
        assertTrue(disk.files.isNotEmpty())

        vm.onCancelClicked()
        scheduler.runCurrent()

        assertEquals(ExportPhase.Cancelled, phase)
        assertTrue(disk.files.isEmpty())
        assertTrue(state.optionsEnabled)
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
        assertTrue(phase is ExportPhase.Done)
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

    // --- discarding a result ---

    @Test
    fun changingModeAfterResultDiscardsItAndDeletesFiles() {
        vm.onGenerateClicked()
        assertTrue(phase is ExportPhase.Done)
        vm.onModeSelected(ExportMode.SEPARATE_TO_FOLDER)
        assertEquals(ExportPhase.Idle, phase)
        assertTrue(disk.files.isEmpty())
    }

    @Test
    fun changingQualityAfterResultDiscardsIt() {
        vm.onGenerateClicked()
        vm.onQualitySelected(Quality.SMALL)
        assertEquals(ExportPhase.Idle, phase)
    }

    @Test
    fun changingNameAfterResultDiscardsIt() {
        vm.onGenerateClicked()
        vm.onNameChanged("Baru")
        assertEquals(ExportPhase.Idle, phase)
        assertTrue(disk.files.isEmpty())
    }

    @Test
    fun changingOptionAfterFailureOrCancelClearsTheMessage() {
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
        assertTrue(phase is ExportPhase.Done)
        assertEquals(1, disk.files.size)
    }

    // --- save ---

    @Test
    fun save_notAvailableBeforeAResult() {
        val events = collectEvents()
        assertFalse(state.canSave)
        vm.onSaveClicked()
        vm.onSaveTargetChosen("content://docs/1")
        vm.onFolderChosen("content://tree/1")
        assertTrue(events.isEmpty())
        assertTrue(disk.copyCalls.isEmpty())
        assertTrue(disk.folderCalls.isEmpty())
    }

    // --- save to folder ---

    private fun generateFolder() {
        vm.onModeSelected(ExportMode.SEPARATE_TO_FOLDER)
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
    }

    private val folderNames = listOf("Laporan_001.pdf", "Laporan_002.pdf", "Laporan_003.pdf")

    @Test
    fun folder_saveOpensFolderPicker() {
        val events = collectEvents()
        generateFolder()
        assertTrue(phase is ExportPhase.Done)
        assertTrue(state.canSave)
        vm.onSaveClicked()
        assertEquals(listOf<ExportEvent>(ExportEvent.OpenFolder), events)
        // A document chosen for some other reason is not used in folder mode.
        vm.onSaveTargetChosen("content://docs/1")
        assertTrue(disk.copyCalls.isEmpty())
    }

    @Test
    fun folder_chosen_writesEveryFileAndReportsSuccess() {
        val events = collectEvents()
        generateFolder()
        vm.onFolderChosen("content://tree/1")
        assertEquals(folderNames.map { Triple(it, "content://tree/1", "application/pdf") }, disk.folderCalls)
        assertEquals(listOf<ExportEvent>(ExportEvent.FolderSaved(saved = 3, failed = 0)), events)
        assertFalse(state.isSaving)
        assertTrue(phase is ExportPhase.Done)
    }

    @Test
    fun folder_someFail_othersContinueAndFailuresAreCounted() {
        val events = collectEvents()
        disk.failFolderFiles += "Laporan_002.pdf"
        generateFolder()
        vm.onFolderChosen("content://tree/1")
        assertEquals(3, disk.folderCalls.size)
        assertEquals(listOf<ExportEvent>(ExportEvent.FolderSaved(saved = 2, failed = 1)), events)
    }

    @Test
    fun folder_allFail_reportsSaveFailed() {
        val events = collectEvents()
        disk.failFolderFiles += folderNames
        generateFolder()
        vm.onFolderChosen("content://tree/1")
        assertEquals(listOf<ExportEvent>(ExportEvent.SaveFailed), events)
    }

    @Test
    fun folder_progressIsShownAndOptionsBlockedWhileSaving() {
        val events = collectEvents()
        disk.copyMillis = 1_000
        generateFolder()
        vm.onFolderChosen("content://tree/1")
        assertEquals(SaveProgress(0, 3), state.saveProgress)
        assertFalse(state.optionsEnabled)

        scheduler.advanceTimeBy(1_500)
        assertEquals(SaveProgress(1, 3), state.saveProgress)
        vm.onFolderChosen("content://tree/2")
        vm.onSaveClicked()
        vm.onModeSelected(ExportMode.SINGLE_PDF)
        assertEquals(ExportMode.SEPARATE_TO_FOLDER, state.mode)

        scheduler.advanceUntilIdle()
        assertEquals(null, state.saveProgress)
        assertTrue(state.optionsEnabled)
        assertTrue(disk.folderCalls.all { it.second == "content://tree/1" })
        assertEquals(listOf<ExportEvent>(ExportEvent.FolderSaved(3, 0)), events)
    }

    @Test
    fun folder_pickerDismissedOrResultDiscarded_doesNothing() {
        generateFolder()
        vm.onFolderChosen(null)
        vm.onQualitySelected(Quality.SMALL)
        vm.onFolderChosen("content://tree/1")
        assertTrue(disk.folderCalls.isEmpty())
    }

    @Test
    fun singleMode_ignoresFolderResult() {
        vm.onGenerateClicked()
        vm.onFolderChosen("content://tree/1")
        assertTrue(disk.folderCalls.isEmpty())
    }

    @Test
    fun save_singlePdf_opensPickerWithPdfNameAndType() {
        val events = collectEvents()
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
        assertTrue(state.canSave)
        vm.onSaveClicked()
        assertEquals(listOf(ExportEvent.CreateDocument("Laporan.pdf", "application/pdf")), events)
    }

    @Test
    fun save_zip_opensPickerWithZipNameAndType() {
        val events = collectEvents()
        vm.onModeSelected(ExportMode.SEPARATE_TO_ZIP)
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
        vm.onSaveClicked()
        assertEquals(listOf(ExportEvent.CreateDocument("Laporan.zip", "application/zip")), events)
    }

    @Test
    fun save_targetChosen_copiesAndReportsSuccess() {
        val events = collectEvents()
        vm.onNameChanged("Laporan")
        vm.onGenerateClicked()
        vm.onSaveTargetChosen("content://docs/1")
        assertEquals(listOf("Laporan.pdf" to "content://docs/1"), disk.copyCalls)
        assertEquals(listOf<ExportEvent>(ExportEvent.Saved), events)
        assertFalse(state.isSaving)
        // The result stays, so it can be saved again or shared.
        assertTrue(phase is ExportPhase.Done)
        assertTrue(state.canSave)
    }

    @Test
    fun save_failureIsReported() {
        val events = collectEvents()
        disk.failCopy = true
        vm.onGenerateClicked()
        vm.onSaveTargetChosen("content://docs/1")
        assertEquals(listOf<ExportEvent>(ExportEvent.SaveFailed), events)
        assertFalse(state.isSaving)
    }

    @Test
    fun save_pickerDismissed_doesNothing() {
        val events = collectEvents()
        vm.onGenerateClicked()
        vm.onSaveTargetChosen(null)
        assertTrue(disk.copyCalls.isEmpty())
        assertTrue(events.isEmpty())
    }

    @Test
    fun save_whileSaving_optionsAndNewSavesAreBlocked() {
        val events = collectEvents()
        disk.copyMillis = 1_000
        vm.onGenerateClicked()
        vm.onSaveTargetChosen("content://docs/1")
        assertTrue(state.isSaving)
        assertFalse(state.optionsEnabled)

        vm.onSaveTargetChosen("content://docs/2")
        vm.onSaveClicked()
        vm.onModeSelected(ExportMode.SEPARATE_TO_ZIP)
        vm.onNameChanged("Lain")
        vm.onGenerateClicked()
        assertEquals(1, disk.copyCalls.size)
        assertEquals(ExportMode.SINGLE_PDF, state.mode)
        assertEquals(1, pdf.calls.size)
        assertTrue(phase is ExportPhase.Done)

        scheduler.advanceUntilIdle()
        assertFalse(state.isSaving)
        assertTrue(state.optionsEnabled)
        assertEquals(listOf<ExportEvent>(ExportEvent.Saved), events)
    }

    @Test
    fun save_afterResultDiscarded_isIgnored() {
        vm.onGenerateClicked()
        vm.onQualitySelected(Quality.SMALL)
        vm.onSaveTargetChosen("content://docs/1")
        assertTrue(disk.copyCalls.isEmpty())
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
        assertEquals(listOf(ExportEvent.Share(done().filePaths, "application/pdf")), events)
        assertEquals(1, done().filePaths.size)
    }

    @Test
    fun share_folder_sharesEveryPdfInOrder() {
        val events = collectEvents()
        generateFolder()
        assertTrue(state.canShare)
        vm.onShareClicked()
        val share = events.single() as ExportEvent.Share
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
        val share = events.single() as ExportEvent.Share
        assertEquals("application/zip", share.mimeType)
        assertEquals(listOf("Laporan.zip"), share.filePaths.map { it.substringAfterLast('/').substringAfterLast('\\') })
    }

    @Test
    fun share_afterResultDiscardedOrWhileGenerating_isIgnored() {
        val events = collectEvents()
        vm.onGenerateClicked()
        vm.onQualitySelected(Quality.SMALL)
        assertFalse(state.canShare)
        vm.onShareClicked()

        pdf.millisPerPage = 1000
        vm.onGenerateClicked()
        assertTrue(state.isGenerating)
        assertFalse(state.canShare)
        vm.onShareClicked()
        assertTrue(events.isEmpty())
    }
}
