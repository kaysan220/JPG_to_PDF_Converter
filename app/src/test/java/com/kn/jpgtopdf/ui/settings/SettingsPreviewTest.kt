package com.kn.jpgtopdf.ui.settings

import androidx.lifecycle.SavedStateHandle
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.repository.ImageRepository
import com.kn.jpgtopdf.domain.repository.PdfOutput
import com.kn.jpgtopdf.domain.repository.PdfRepository
import com.kn.jpgtopdf.domain.repository.PreviewPage
import com.kn.jpgtopdf.domain.repository.TempFileRepository
import com.kn.jpgtopdf.domain.usecase.GeneratePreviewUseCase
import com.kn.jpgtopdf.domain.usecase.LoadImagesUseCase
import com.kn.jpgtopdf.ui.FakeSettingsRepository
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * The preview pipeline of [SettingsViewModel] (T4.3): debounce, validation, generation,
 * page rendering, navigation and errors. Uses a fake [PdfRepository] and virtual time.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsPreviewTest {

    /** Records calls; results are configurable per test. */
    private class FakePdfRepository : PdfRepository {
        class GenerateCall(
            val images: List<ImageItem>,
            val settings: PdfSettings,
            val maxDpi: Int,
            val jpegQuality: Int,
            val forceOnePerPage: Boolean,
            val output: PdfOutput
        )

        class RenderCall(val pageIndex: Int, val maxWidthPx: Int, val maxHeightPx: Int)

        val generateCalls = mutableListOf<GenerateCall>()
        var completedGenerations = 0
        val renderCalls = mutableListOf<RenderCall>()

        /** Pages of the next successful generation. */
        var pageCount = 1

        /** Result of the next generation; null → success with [pageCount] pages. */
        var failure: ExportResult.Failure? = null

        /** Simulated generation time (virtual). */
        var generateMillis = 0L

        var renderReturnsNull = false

        private var pagesOnDisk = 0

        override suspend fun generate(
            images: List<ImageItem>,
            settings: PdfSettings,
            maxDpi: Int,
            jpegQuality: Int,
            forceOnePerPage: Boolean,
            output: PdfOutput,
            onProgress: (page: Int, total: Int) -> Unit
        ): ExportResult {
            generateCalls += GenerateCall(images, settings, maxDpi, jpegQuality, forceOnePerPage, output)
            if (generateMillis > 0) delay(generateMillis)
            completedGenerations++
            failure?.let { return it }
            pagesOnDisk = pageCount
            return ExportResult.Success(listOf("preview.pdf"), pageCount, 1000L)
        }

        override suspend fun renderPreviewPage(pageIndex: Int, maxWidthPx: Int, maxHeightPx: Int): PreviewPage? {
            renderCalls += RenderCall(pageIndex, maxWidthPx, maxHeightPx)
            if (renderReturnsNull || pagesOnDisk == 0) return null
            val index = pageIndex.coerceIn(0, pagesOnDisk - 1)
            return PreviewPage(index, pagesOnDisk, 2, 3, IntArray(6))
        }
    }

    /** Every URI becomes a valid 100×100 image named after it. */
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
    private lateinit var pdf: FakePdfRepository
    private lateinit var session: SessionViewModel
    private lateinit var vm: SettingsViewModel

    private val preview get() = vm.preview.value

    @Before
    fun setUp() {
        val dispatcher = UnconfinedTestDispatcher()
        scheduler = dispatcher.scheduler
        Dispatchers.setMain(dispatcher)
        pdf = FakePdfRepository()
        session = SessionViewModel(SavedStateHandle(), LoadImagesUseCase(FakeImages), NoTempFiles, FakeSettingsRepository())
        session.addImages(listOf("a.jpg", "b.jpg", "c.jpg"), isTemp = false)
        vm = SettingsViewModel(session, GeneratePreviewUseCase(pdf))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun advance(millis: Long) {
        scheduler.advanceTimeBy(millis)
        scheduler.runCurrent()
    }

    /** Lets the debounce pass and the generation finish. */
    private fun settle() = advance(DEBOUNCE + pdf.generateMillis + 1)

    // --- Generation & debounce ---

    @Test
    fun generation_waitsForDebounce_thenUsesPreviewQuality() {
        assertTrue(preview.isLoading)
        advance(DEBOUNCE - 1)
        assertTrue(pdf.generateCalls.isEmpty())

        advance(1)
        val call = pdf.generateCalls.single()
        assertEquals(listOf("a.jpg", "b.jpg", "c.jpg"), call.images.map { it.uri })
        assertEquals(PdfSettings(), call.settings)
        assertEquals(GeneratePreviewUseCase.PREVIEW_DPI, call.maxDpi)
        assertEquals(72, call.maxDpi)
        assertEquals(80, call.jpegQuality)
        assertFalse(call.forceOnePerPage)
        assertEquals(PdfOutput.Preview, call.output)
    }

    @Test
    fun rapidChanges_generateOnceWithLastSettings() {
        settle()
        pdf.generateCalls.clear()

        val margins = listOf(MarginPreset.NARROW, MarginPreset.WIDE, MarginPreset.NONE, MarginPreset.NARROW)
        for (margin in margins) {
            vm.onMarginPresetSelected(margin)
            advance(100)
        }
        vm.onFitModeSelected(FitMode.COVER)
        assertTrue(pdf.generateCalls.isEmpty())

        settle()
        val call = pdf.generateCalls.single()
        assertEquals(MarginPreset.NARROW, call.settings.marginPreset)
        assertEquals(FitMode.COVER, call.settings.fitMode)
    }

    @Test
    fun changeDuringGeneration_cancelsOldGeneration() {
        pdf.generateMillis = 1000
        advance(DEBOUNCE + 500) // First generation half done.
        assertEquals(1, pdf.generateCalls.size)

        vm.onMarginPresetSelected(MarginPreset.WIDE)
        settle()

        assertEquals(2, pdf.generateCalls.size)
        assertEquals(1, pdf.completedGenerations)
        assertEquals(MarginPreset.WIDE, pdf.generateCalls.last().settings.marginPreset)
    }

    @Test
    fun invalidSettings_doNotGenerate_andKeepLastPreview() {
        vm.onPreviewSizeChanged(100, 200)
        settle()
        val shown = preview.page
        pdf.generateCalls.clear()

        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        settle()
        assertEquals(1, pdf.generateCalls.size) // Custom 210×297 is valid.
        pdf.generateCalls.clear()
        val validPage = preview.page

        vm.onCustomWidthChanged("10") // Below 50 mm.
        settle()
        assertTrue(pdf.generateCalls.isEmpty())
        assertSame(validPage, preview.page)
        assertFalse(preview.isLoading)
        assertTrue(shown != null)
    }

    @Test
    fun sameSettingsAgain_doNotRegenerate() {
        settle()
        pdf.generateCalls.clear()

        vm.onMarginPresetSelected(MarginPreset.NORMAL) // Already the default.
        vm.onFitModeSelected(FitMode.CONTAIN)
        settle()

        assertTrue(pdf.generateCalls.isEmpty())
    }

    @Test
    fun imageChange_regenerates() {
        settle()
        pdf.generateCalls.clear()

        session.addImages(listOf("d.jpg"), isTemp = false)
        settle()

        assertEquals(4, pdf.generateCalls.single().images.size)
    }

    // --- Rendering ---

    @Test
    fun success_rendersFirstPageAtViewSize() {
        pdf.pageCount = 3
        vm.onPreviewSizeChanged(400, 600)
        settle()

        val call = pdf.renderCalls.single()
        assertEquals(0, call.pageIndex)
        assertEquals(400, call.maxWidthPx)
        assertEquals(600, call.maxHeightPx)
        assertEquals(0, preview.pageIndex)
        assertEquals(3, preview.pageCount)
        assertFalse(preview.isLoading)
        assertNull(preview.error)
    }

    @Test
    fun noViewSize_staysLoading_untilSizeArrives() {
        settle()
        assertTrue(pdf.renderCalls.isEmpty())
        assertTrue(preview.isLoading)
        assertNull(preview.page)

        vm.onPreviewSizeChanged(0, 500) // Not laid out yet: ignored.
        assertTrue(pdf.renderCalls.isEmpty())

        vm.onPreviewSizeChanged(300, 500)
        assertEquals(1, pdf.renderCalls.size)
        assertFalse(preview.isLoading)
    }

    @Test
    fun newViewSize_rendersAgain_samePage() {
        pdf.pageCount = 3
        vm.onPreviewSizeChanged(400, 600)
        settle()
        vm.onNextPage()

        vm.onPreviewSizeChanged(800, 300) // e.g. rotation
        val call = pdf.renderCalls.last()
        assertEquals(1, call.pageIndex)
        assertEquals(800, call.maxWidthPx)
        assertEquals(1, preview.pageIndex)
    }

    @Test
    fun oldPage_staysVisibleWhileNewPreviewLoads() {
        vm.onPreviewSizeChanged(400, 600)
        settle()
        val shown = preview.page

        vm.onMarginPresetSelected(MarginPreset.WIDE)
        assertTrue(preview.isLoading)
        assertSame(shown, preview.page)
    }

    // --- Navigation ---

    @Test
    fun navigation_movesWithinPages_andStopsAtEnds() {
        pdf.pageCount = 3
        vm.onPreviewSizeChanged(400, 600)
        settle()
        assertFalse(preview.canGoPrevious)
        assertTrue(preview.canGoNext)

        vm.onPreviousPage()
        assertEquals(0, preview.pageIndex)

        vm.onNextPage()
        vm.onNextPage()
        assertEquals(2, preview.pageIndex)
        assertTrue(preview.canGoPrevious)
        assertFalse(preview.canGoNext)

        vm.onNextPage() // Past the end: ignored.
        assertEquals(2, preview.pageIndex)
        assertEquals(2, pdf.renderCalls.last().pageIndex)

        vm.onPreviousPage()
        assertEquals(1, preview.pageIndex)
    }

    @Test
    fun nextPage_beforeAnyPreview_isIgnored() {
        vm.onNextPage()
        vm.onPreviewSizeChanged(400, 600)
        settle()
        assertEquals(0, preview.pageIndex)
    }

    @Test
    fun fewerPages_movesToLastPage() {
        pdf.pageCount = 5
        vm.onPreviewSizeChanged(400, 600)
        settle()
        repeat(4) { vm.onNextPage() }
        assertEquals(4, preview.pageIndex)

        pdf.pageCount = 2
        vm.onMarginPresetSelected(MarginPreset.WIDE)
        settle()

        assertEquals(1, preview.pageIndex)
        assertEquals(2, preview.pageCount)
        assertEquals(1, pdf.renderCalls.last().pageIndex)
        // Navigation continues from the corrected page.
        vm.onPreviousPage()
        assertEquals(0, preview.pageIndex)
    }

    // --- Errors ---

    @Test
    fun generationFailure_showsError_withDetail() {
        vm.onPreviewSizeChanged(400, 600)
        settle()
        pdf.failure = ExportResult.Failure(ExportError.IMAGE_UNREADABLE, "b.jpg")

        vm.onMarginPresetSelected(MarginPreset.WIDE)
        settle()

        assertEquals(ExportError.IMAGE_UNREADABLE, preview.error)
        assertEquals("b.jpg", preview.errorDetail)
        assertNull(preview.page)
        assertFalse(preview.isLoading)
        assertEquals(0, preview.pageCount)
        assertFalse(preview.canGoNext)
    }

    @Test
    fun recoveryAfterFailure_clearsError() {
        vm.onPreviewSizeChanged(400, 600)
        pdf.failure = ExportResult.Failure(ExportError.NO_VALID_IMAGES)
        settle()
        assertEquals(ExportError.NO_VALID_IMAGES, preview.error)

        pdf.failure = null
        vm.onMarginPresetSelected(MarginPreset.WIDE)
        settle()

        assertNull(preview.error)
        assertTrue(preview.page != null)
    }

    @Test
    fun renderFailure_showsUnknownError() {
        pdf.renderReturnsNull = true
        vm.onPreviewSizeChanged(400, 600)
        settle()

        assertEquals(ExportError.UNKNOWN, preview.error)
        assertNull(preview.page)
        assertFalse(preview.isLoading)
    }

    @Test
    fun fitToImage_isGenerated_withItsOwnPageSize() {
        settle()
        pdf.generateCalls.clear()

        vm.onPageSizeSelected(PageSizeOption.FIT_TO_IMAGE)
        settle()

        assertEquals(PageSize.FitToImage, pdf.generateCalls.single().settings.pageSize)
    }

    private companion object {
        const val DEBOUNCE = 300L
    }
}
