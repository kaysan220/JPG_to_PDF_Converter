package com.kn.jpgtopdf.domain.model

import com.kn.jpgtopdf.domain.model.SettingsError.CONTENT_HEIGHT_TOO_SMALL
import com.kn.jpgtopdf.domain.model.SettingsError.CONTENT_WIDTH_TOO_SMALL
import com.kn.jpgtopdf.domain.model.SettingsError.CUSTOM_HEIGHT_OUT_OF_RANGE
import com.kn.jpgtopdf.domain.model.SettingsError.CUSTOM_WIDTH_OUT_OF_RANGE
import com.kn.jpgtopdf.domain.model.SettingsError.MARGIN_BOTTOM_OUT_OF_RANGE
import com.kn.jpgtopdf.domain.model.SettingsError.MARGIN_LEFT_OUT_OF_RANGE
import com.kn.jpgtopdf.domain.model.SettingsError.MARGIN_RIGHT_OUT_OF_RANGE
import com.kn.jpgtopdf.domain.model.SettingsError.MARGIN_TOP_OUT_OF_RANGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsValidatorTest {

    private fun validate(s: PdfSettings) = SettingsValidator.validate(s)

    private fun custom(w: Float, h: Float, margins: MarginPreset = MarginPreset.NONE) =
        PdfSettings(pageSize = PageSize.Custom(w, h), marginPreset = margins)

    private fun customMargins(m: Margins, page: PageSize = PageSize.Preset(PaperType.A4)) =
        PdfSettings(pageSize = page, marginPreset = MarginPreset.CUSTOM, margins = m)

    @Test
    fun defaults_valid() {
        assertTrue(validate(PdfSettings()).isEmpty())
    }

    @Test
    fun allPresetsWithAllMarginPresets_valid() {
        PaperType.entries.forEach { paper ->
            MarginPreset.entries.filter { it != MarginPreset.CUSTOM }.forEach { margin ->
                val s = PdfSettings(pageSize = PageSize.Preset(paper), marginPreset = margin)
                assertTrue("$paper $margin", validate(s).isEmpty())
            }
        }
    }

    @Test
    fun customSize_boundaries_valid() {
        assertTrue(validate(custom(50f, 50f)).isEmpty())
        assertTrue(validate(custom(1000f, 1000f)).isEmpty())
        assertTrue(validate(custom(50f, 1000f)).isEmpty())
    }

    @Test
    fun customSize_belowMin_rejected() {
        assertEquals(listOf(CUSTOM_WIDTH_OUT_OF_RANGE), validate(custom(49.9f, 100f)))
        assertEquals(listOf(CUSTOM_HEIGHT_OUT_OF_RANGE), validate(custom(100f, 49.9f)))
    }

    @Test
    fun customSize_aboveMax_rejected() {
        assertEquals(listOf(CUSTOM_WIDTH_OUT_OF_RANGE), validate(custom(1000.1f, 100f)))
        assertEquals(listOf(CUSTOM_HEIGHT_OUT_OF_RANGE), validate(custom(100f, 1001f)))
    }

    @Test
    fun customSize_bothOut_reportsBothWithoutContentErrors() {
        assertEquals(
            listOf(CUSTOM_WIDTH_OUT_OF_RANGE, CUSTOM_HEIGHT_OUT_OF_RANGE),
            validate(custom(0f, 2000f, MarginPreset.WIDE))
        )
    }

    @Test
    fun customSize_nanOrNegative_rejected() {
        assertEquals(listOf(CUSTOM_WIDTH_OUT_OF_RANGE), validate(custom(Float.NaN, 100f)))
        assertEquals(listOf(CUSTOM_HEIGHT_OUT_OF_RANGE), validate(custom(100f, -10f)))
    }

    @Test
    fun customMargins_boundaries_valid() {
        assertTrue(validate(customMargins(Margins.all(0f))).isEmpty())
        assertTrue(validate(customMargins(Margins.all(50f))).isEmpty())
    }

    @Test
    fun customMargins_outOfRange_rejectedPerSide() {
        assertEquals(listOf(MARGIN_TOP_OUT_OF_RANGE), validate(customMargins(Margins(50.1f, 0f, 0f, 0f))))
        assertEquals(listOf(MARGIN_BOTTOM_OUT_OF_RANGE), validate(customMargins(Margins(0f, -1f, 0f, 0f))))
        assertEquals(listOf(MARGIN_LEFT_OUT_OF_RANGE), validate(customMargins(Margins(0f, 0f, 60f, 0f))))
        assertEquals(listOf(MARGIN_RIGHT_OUT_OF_RANGE), validate(customMargins(Margins(0f, 0f, 0f, Float.NaN))))
    }

    @Test
    fun customMarginValues_ignoredWhenPresetNotCustom() {
        val s = PdfSettings(marginPreset = MarginPreset.NORMAL, margins = Margins.all(999f))
        assertTrue(validate(s).isEmpty())
    }

    @Test
    fun contentArea_exactly20mm_valid() {
        // 60 mm page, 20 + 20 mm margins → 20 mm content.
        assertTrue(validate(custom(60f, 60f, MarginPreset.WIDE)).isEmpty())
    }

    @Test
    fun contentArea_below20mm_rejected() {
        // 55 mm page, 20 + 20 mm margins → 15 mm content on both sides.
        assertEquals(
            listOf(CONTENT_WIDTH_TOO_SMALL, CONTENT_HEIGHT_TOO_SMALL),
            validate(custom(55f, 55f, MarginPreset.WIDE))
        )
        assertEquals(listOf(CONTENT_WIDTH_TOO_SMALL), validate(custom(55f, 300f, MarginPreset.WIDE)))
        assertEquals(listOf(CONTENT_HEIGHT_TOO_SMALL), validate(custom(300f, 55f, MarginPreset.WIDE)))
    }

    @Test
    fun contentArea_customMarginsOnPreset_rejected() {
        // A5 width 148 mm − 50 − 50 = 48 mm OK; 100 mm custom page − 45 − 40 = 15 mm.
        assertTrue(validate(customMargins(Margins(50f, 50f, 50f, 50f), PageSize.Preset(PaperType.A5))).isEmpty())
        assertEquals(
            listOf(CONTENT_WIDTH_TOO_SMALL),
            validate(customMargins(Margins(0f, 0f, 45f, 40f), PageSize.Custom(100f, 200f)))
        )
    }

    @Test
    fun contentArea_orientationDoesNotMatter() {
        Orientation.entries.forEach {
            val s = custom(55f, 300f, MarginPreset.WIDE).copy(orientation = it)
            assertEquals("$it", listOf(CONTENT_WIDTH_TOO_SMALL), validate(s))
        }
    }

    @Test
    fun fieldOutOfRange_contentAreaNotChecked() {
        // 200 mm margin would also leave no content, but only the field error is reported.
        assertEquals(listOf(MARGIN_LEFT_OUT_OF_RANGE), validate(customMargins(Margins(0f, 0f, 200f, 0f))))
        // Custom margins in range but custom size out of range: content area is not checked either.
        assertEquals(
            listOf(CUSTOM_WIDTH_OUT_OF_RANGE),
            validate(customMargins(Margins.all(50f), PageSize.Custom(40f, 300f)))
        )
    }

    @Test
    fun fitToImage_onlyMarginsChecked() {
        val wide = PdfSettings(pageSize = PageSize.FitToImage, marginPreset = MarginPreset.WIDE)
        assertTrue(validate(wide).isEmpty())
        assertEquals(
            listOf(MARGIN_TOP_OUT_OF_RANGE),
            validate(customMargins(Margins(51f, 0f, 0f, 0f), PageSize.FitToImage))
        )
    }
}
