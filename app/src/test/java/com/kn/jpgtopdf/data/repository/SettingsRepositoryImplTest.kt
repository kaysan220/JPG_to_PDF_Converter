package com.kn.jpgtopdf.data.repository

import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Margins
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PaperType
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.Quality
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsRepositoryImplTest {

    private fun sanitize(settings: PdfSettings) = SettingsRepositoryImpl.sanitize(settings)

    private val defaultMargins = PdfSettings().margins

    // --- Quality (spec 01 §3) ---

    @Test
    fun quality_matchesSpec() {
        assertEquals(300, Quality.HIGH.maxDpi)
        assertEquals(90, Quality.HIGH.jpegQuality)
        assertEquals(150, Quality.BALANCED.maxDpi)
        assertEquals(85, Quality.BALANCED.jpegQuality)
        assertEquals(96, Quality.SMALL.maxDpi)
        assertEquals(75, Quality.SMALL.jpegQuality)
        assertEquals(3, Quality.entries.size)
    }

    // --- sanitize: valid and empty input stays untouched ---

    @Test
    fun sanitize_defaultSettings_unchanged() {
        assertEquals(PdfSettings(), sanitize(PdfSettings()))
    }

    @Test
    fun sanitize_validSettings_unchanged() {
        val settings = PdfSettings(
            pageSize = PageSize.Custom(305f, 297f),
            marginPreset = MarginPreset.CUSTOM,
            margins = Margins(0f, 50f, 12.5f, 7.25f),
            fitMode = FitMode.COVER
        )
        assertEquals(settings, sanitize(settings))
    }

    @Test
    fun sanitize_oldOrientationAndLayout_forcedToAutoAndOne() {
        val old = PdfSettings(orientation = Orientation.LANDSCAPE, layout = LayoutPreset.FOUR, fitMode = FitMode.COVER)
        assertEquals(
            PdfSettings(orientation = Orientation.AUTO, layout = LayoutPreset.ONE, fitMode = FitMode.COVER),
            sanitize(old)
        )
    }

    @Test
    fun sanitize_fitToImage_unchanged() {
        val settings = PdfSettings(pageSize = PageSize.FitToImage)
        assertEquals(settings, sanitize(settings))
    }

    // --- sanitize: broken custom margins ---

    @Test
    fun sanitize_marginOutOfRange_replacedByDefaultMargins_keepsOtherFields() {
        val broken = listOf(
            Margins(-1f, 10f, 10f, 10f),
            Margins(10f, 50.5f, 10f, 10f),
            Margins(10f, 10f, 999f, 10f),
            Margins(10f, 10f, 10f, Float.NaN),
            Margins(Float.POSITIVE_INFINITY, 10f, 10f, 10f),
            Margins(10f, Float.NEGATIVE_INFINITY, 10f, 10f)
        )
        for (margins in broken) {
            val settings = PdfSettings(
                marginPreset = MarginPreset.CUSTOM,
                margins = margins
            )
            assertEquals(
                "for $margins",
                settings.copy(margins = defaultMargins),
                sanitize(settings)
            )
        }
    }

    @Test
    fun sanitize_brokenMarginsWithOtherPreset_stillReplaced() {
        // Stored margins are only shown after picking Custom, but must not be broken then.
        val settings = PdfSettings(marginPreset = MarginPreset.WIDE, margins = Margins(-5f, 0f, 0f, 0f))
        assertEquals(PdfSettings(marginPreset = MarginPreset.WIDE), sanitize(settings))
    }

    // --- sanitize: invalid settings fall back to the defaults as a whole ---

    @Test
    fun sanitize_customSizeOutOfRange_returnsDefaults() {
        val broken = listOf(
            PageSize.Custom(49f, 297f),
            PageSize.Custom(210f, 1001f),
            PageSize.Custom(0f, 0f),
            PageSize.Custom(Float.NaN, 297f),
            PageSize.Custom(210f, Float.POSITIVE_INFINITY)
        )
        for (size in broken) {
            val settings = PdfSettings(pageSize = size, orientation = Orientation.LANDSCAPE, layout = LayoutPreset.FOUR)
            assertEquals("for $size", PdfSettings(), sanitize(settings))
        }
    }

    @Test
    fun sanitize_contentAreaTooSmall_returnsDefaults() {
        // 50 mm page with 20 mm margins on each side leaves a 10 mm content width.
        val settings = PdfSettings(
            pageSize = PageSize.Custom(50f, 100f),
            marginPreset = MarginPreset.WIDE,
            fitMode = FitMode.COVER
        )
        assertEquals(PdfSettings(), sanitize(settings))
    }

    @Test
    fun sanitize_everyPaperPreset_withEveryMarginPreset_isKept() {
        for (paper in PaperType.entries) {
            for (preset in MarginPreset.entries) {
                val settings = PdfSettings(pageSize = PageSize.Preset(paper), marginPreset = preset)
                assertEquals("$paper/$preset", settings, sanitize(settings))
            }
        }
    }
}
