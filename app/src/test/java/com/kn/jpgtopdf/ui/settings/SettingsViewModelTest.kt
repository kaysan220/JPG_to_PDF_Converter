package com.kn.jpgtopdf.ui.settings

import androidx.lifecycle.SavedStateHandle
import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Margins
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PaperType
import com.kn.jpgtopdf.domain.model.SettingsError
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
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
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    // The session is only used for its settings; images and temp files are never touched.
    private object NoImages : ImageRepository {
        override suspend fun loadMetadata(uris: List<String>, isTemp: Boolean): List<ImageItem> = emptyList()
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

    // These tests cover settings only; the preview pipeline never gets past its debounce here.
    private object NoPdf : PdfRepository {
        override suspend fun generate(
            images: List<ImageItem>,
            settings: PdfSettings,
            maxDpi: Int,
            jpegQuality: Int,
            forceOnePerPage: Boolean,
            output: PdfOutput,
            onProgress: (page: Int, total: Int) -> Unit
        ): ExportResult = ExportResult.Failure(ExportError.NO_VALID_IMAGES)

        override suspend fun renderPreviewPage(pageIndex: Int, maxWidthPx: Int, maxHeightPx: Int): PreviewPage? = null
    }

    private lateinit var session: SessionViewModel
    private lateinit var vm: SettingsViewModel
    private lateinit var savedLocale: Locale

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        savedLocale = Locale.getDefault()
        session = SessionViewModel(SavedStateHandle(), LoadImagesUseCase(NoImages), NoTempFiles, FakeSettingsRepository())
        vm = SettingsViewModel(session, GeneratePreviewUseCase(NoPdf))
    }

    @After
    fun tearDown() {
        Locale.setDefault(savedLocale)
        Dispatchers.resetMain()
    }

    private val settings get() = session.settings.value
    private val state get() = vm.state.value

    // --- MmText.parse ---

    @Test
    fun parse_acceptsDotAndCommaDecimal() {
        assertEquals(215.9f, MmText.parse("215.9"))
        assertEquals(215.9f, MmText.parse("215,9"))
        assertEquals(10f, MmText.parse("10"))
        assertEquals(10f, MmText.parse("010"))
        assertEquals(10f, MmText.parse("10.")) // half-typed decimal still reads as 10
        assertEquals(0.5f, MmText.parse(",5"))
        assertEquals(12.5f, MmText.parse("  12,5 "))
    }

    @Test
    fun parse_emptyOrNotANumber_isNaN() {
        for (text in listOf(null, "", "   ", ",", ".", "1,2,3", "1.2.3", "abc", "1,2.3")) {
            assertTrue("for \"$text\"", MmText.parse(text).isNaN())
        }
    }

    // --- MmText.format / shows ---

    @Test
    fun format_usesDeviceDecimalSeparator_andDropsTrailingZeros() {
        Locale.setDefault(Locale.US)
        assertEquals("210", MmText.format(210f))
        assertEquals("215.9", MmText.format(215.9f))
        assertEquals("12.25", MmText.format(12.25f))
        assertEquals("1000", MmText.format(1000f)) // no grouping separator

        Locale.setDefault(Locale.forLanguageTag("id-ID"))
        assertEquals("215,9", MmText.format(215.9f))
        assertEquals("210", MmText.format(210f))
    }

    @Test
    fun format_NaN_isEmpty() {
        assertEquals("", MmText.format(Float.NaN))
    }

    @Test
    fun format_thenParse_roundTrips_inBothLocales() {
        for (locale in listOf(Locale.US, Locale.forLanguageTag("id-ID"))) {
            Locale.setDefault(locale)
            for (mm in listOf(0f, 5f, 12.5f, 215.9f, 355.6f, 1000f)) {
                assertEquals("$mm in $locale", mm, MmText.parse(MmText.format(mm)))
            }
        }
    }

    @Test
    fun shows_comparesValues_notText() {
        assertTrue(MmText.shows("10", 10f))
        assertTrue(MmText.shows("10.", 10f))
        assertTrue(MmText.shows("010", 10f))
        assertTrue(MmText.shows("215,9", 215.9f))
        assertTrue(MmText.shows("", Float.NaN))
        assertTrue(MmText.shows("abc", Float.NaN))
        assertFalse(MmText.shows("", 10f))
        assertFalse(MmText.shows("11", 10f))
        assertFalse(MmText.shows("10", Float.NaN))
    }

    // --- Page size ---

    @Test
    fun initialState_isDefault() {
        assertEquals(PageSizeOption.A4, state.pageSizeOption)
        assertNull(state.customSize)
        assertFalse(state.showCustomMargins)
        assertTrue(state.errors.isEmpty())
    }

    @Test
    fun selectPreset_andFitToImage() {
        vm.onPageSizeSelected(PageSizeOption.LEGAL)
        assertEquals(PageSize.Preset(PaperType.LEGAL), settings.pageSize)
        assertEquals(PageSizeOption.LEGAL, state.pageSizeOption)

        vm.onPageSizeSelected(PageSizeOption.FIT_TO_IMAGE)
        assertEquals(PageSize.FitToImage, settings.pageSize)
        assertEquals(PageSizeOption.FIT_TO_IMAGE, state.pageSizeOption)
    }

    @Test
    fun everyOption_mapsBackToItself() {
        for (option in PageSizeOption.entries) {
            vm.onPageSizeSelected(option)
            assertEquals(option, state.pageSizeOption)
        }
    }

    @Test
    fun selectCustom_startsFromCurrentPreset() {
        vm.onPageSizeSelected(PageSizeOption.LETTER)
        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        assertEquals(PageSize.Custom(215.9f, 279.4f), settings.pageSize)
        assertEquals(PageSize.Custom(215.9f, 279.4f), state.customSize)
    }

    @Test
    fun selectCustom_fromFitToImage_startsFromA4() {
        vm.onPageSizeSelected(PageSizeOption.FIT_TO_IMAGE)
        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        assertEquals(PageSize.Custom(210f, 297f), settings.pageSize)
    }

    @Test
    fun selectCustomAgain_keepsExistingCustomSize() {
        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        vm.onCustomWidthChanged("305")
        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        assertEquals(PageSize.Custom(305f, 297f), settings.pageSize)
    }

    @Test
    fun customSizeText_isParsed_withCommaOrDot() {
        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        vm.onCustomWidthChanged("100,5")
        vm.onCustomHeightChanged("200.25")
        assertEquals(PageSize.Custom(100.5f, 200.25f), settings.pageSize)
        assertTrue(state.errors.isEmpty())
    }

    @Test
    fun customSizeText_emptyOrOutOfRange_showsFieldError() {
        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        vm.onCustomWidthChanged("")
        vm.onCustomHeightChanged("30")
        assertTrue((settings.pageSize as PageSize.Custom).widthMm.isNaN())
        assertEquals(
            setOf(SettingsError.CUSTOM_WIDTH_OUT_OF_RANGE, SettingsError.CUSTOM_HEIGHT_OUT_OF_RANGE),
            state.errors
        )

        vm.onCustomWidthChanged("210")
        vm.onCustomHeightChanged("297")
        assertTrue(state.errors.isEmpty())
    }

    @Test
    fun customSizeText_ignoredUnlessCustom() {
        vm.onCustomWidthChanged("500")
        vm.onCustomHeightChanged("")
        assertEquals(PageSize.Preset(PaperType.A4), settings.pageSize)
        assertTrue(state.errors.isEmpty())
    }

    // --- Margins ---

    @Test
    fun selectCustomMargins_showsFields_withStoredMargins() {
        vm.onMarginPresetSelected(MarginPreset.CUSTOM)
        assertTrue(state.showCustomMargins)
        assertEquals(Margins.all(10f), settings.effectiveMargins)
    }

    @Test
    fun marginText_updatesOnlyThatSide() {
        vm.onMarginPresetSelected(MarginPreset.CUSTOM)
        vm.onMarginChanged(MarginSide.TOP, "1")
        vm.onMarginChanged(MarginSide.BOTTOM, "2,5")
        vm.onMarginChanged(MarginSide.LEFT, "3.5")
        vm.onMarginChanged(MarginSide.RIGHT, "4")
        assertEquals(Margins(1f, 2.5f, 3.5f, 4f), settings.margins)
    }

    @Test
    fun marginText_emptyOrOutOfRange_showsFieldError() {
        vm.onMarginPresetSelected(MarginPreset.CUSTOM)
        vm.onMarginChanged(MarginSide.RIGHT, "")
        vm.onMarginChanged(MarginSide.TOP, "60")
        assertEquals(
            setOf(SettingsError.MARGIN_TOP_OUT_OF_RANGE, SettingsError.MARGIN_RIGHT_OUT_OF_RANGE),
            state.errors
        )
    }

    @Test
    fun marginText_ignoredUnlessCustom() {
        vm.onMarginChanged(MarginSide.TOP, "40")
        assertEquals(Margins.all(10f), settings.margins)
        assertEquals(MarginPreset.NORMAL, settings.marginPreset)
    }

    @Test
    fun customMargins_areKept_whenSwitchingPresetAndBack() {
        vm.onMarginPresetSelected(MarginPreset.CUSTOM)
        vm.onMarginChanged(MarginSide.LEFT, "25")
        vm.onMarginPresetSelected(MarginPreset.WIDE)
        assertFalse(state.showCustomMargins)
        assertEquals(Margins.all(20f), settings.effectiveMargins)

        vm.onMarginPresetSelected(MarginPreset.CUSTOM)
        assertEquals(Margins(10f, 10f, 25f, 10f), settings.effectiveMargins)
    }

    @Test
    fun contentTooSmall_isReported() {
        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        vm.onCustomWidthChanged("50")
        vm.onMarginPresetSelected(MarginPreset.WIDE) // 50 − 2 × 20 = 10 mm < 20 mm
        assertTrue(state.isContentTooSmall)

        vm.onMarginPresetSelected(MarginPreset.NARROW) // 50 − 2 × 5 = 40 mm
        assertFalse(state.isContentTooSmall)
    }

    // --- Toggles ---

    @Test
    fun toggles_updateSettings() {
        vm.onOrientationSelected(Orientation.LANDSCAPE)
        vm.onLayoutSelected(LayoutPreset.TWO)
        vm.onFitModeSelected(FitMode.COVER)
        assertEquals(Orientation.LANDSCAPE, settings.orientation)
        assertEquals(LayoutPreset.TWO, settings.layout)
        assertEquals(FitMode.COVER, settings.fitMode)
        assertEquals(settings, state.settings)
    }

    // --- Disabled options & validity (T4.2) ---

    @Test
    fun orientationAndLayout_enabled_forEveryOptionExceptFitToImage() {
        PageSizeOption.entries.forEach { option ->
            vm.onPageSizeSelected(option)
            val expected = option != PageSizeOption.FIT_TO_IMAGE
            assertEquals(option.name, expected, state.isOrientationEnabled)
            assertEquals(option.name, expected, state.isLayoutEnabled)
            assertEquals(option.name, !expected, state.isFitToImage)
        }
    }

    @Test
    fun fitToImage_keepsStoredOrientationAndLayout() {
        vm.onOrientationSelected(Orientation.LANDSCAPE)
        vm.onLayoutSelected(LayoutPreset.FOUR)
        vm.onPageSizeSelected(PageSizeOption.FIT_TO_IMAGE)
        vm.onPageSizeSelected(PageSizeOption.A5)
        assertEquals(Orientation.LANDSCAPE, settings.orientation)
        assertEquals(LayoutPreset.FOUR, settings.layout)
        assertTrue(state.isOrientationEnabled)
    }

    @Test
    fun canContinue_onlyWithoutErrors() {
        assertTrue(state.canContinue)

        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        vm.onCustomWidthChanged("30")
        assertFalse(state.canContinue)
        vm.onCustomWidthChanged("")
        assertFalse(state.canContinue)
        vm.onCustomWidthChanged("210")
        assertTrue(state.canContinue)

        vm.onMarginPresetSelected(MarginPreset.CUSTOM)
        vm.onMarginChanged(MarginSide.LEFT, "60")
        assertFalse(state.canContinue)
        vm.onMarginChanged(MarginSide.LEFT, "10")
        assertTrue(state.canContinue)

        vm.onCustomWidthChanged("50")
        vm.onMarginPresetSelected(MarginPreset.WIDE) // content 10 mm < 20 mm
        assertFalse(state.canContinue)
        vm.onMarginPresetSelected(MarginPreset.NORMAL)
        assertTrue(state.canContinue)
    }

    @Test
    fun canContinue_afterLeavingInvalidCustomSize() {
        vm.onPageSizeSelected(PageSizeOption.CUSTOM)
        vm.onCustomHeightChanged("2000")
        assertFalse(state.canContinue)
        vm.onPageSizeSelected(PageSizeOption.FIT_TO_IMAGE) // custom size no longer applies
        assertTrue(state.canContinue)
    }
}
