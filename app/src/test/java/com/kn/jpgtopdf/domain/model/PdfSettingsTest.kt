package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PdfSettingsTest {

    @Test
    fun defaults_matchSpec() {
        val s = PdfSettings()
        assertEquals(PageSize.Preset(PaperType.A4), s.pageSize)
        assertEquals(Orientation.AUTO, s.orientation)
        assertEquals(LayoutPreset.ONE, s.layout)
        assertEquals(MarginPreset.NORMAL, s.marginPreset)
        assertEquals(Margins(10f, 10f, 10f, 10f), s.margins)
        assertEquals(FitMode.CONTAIN, s.fitMode)
    }

    @Test
    fun paperTypes_portraitDimensions() {
        assertEquals(297f to 420f, PaperType.A3.widthMm to PaperType.A3.heightMm)
        assertEquals(210f to 297f, PaperType.A4.widthMm to PaperType.A4.heightMm)
        assertEquals(148f to 210f, PaperType.A5.widthMm to PaperType.A5.heightMm)
        assertEquals(215f to 330f, PaperType.F4.widthMm to PaperType.F4.heightMm)
        assertEquals(215.9f to 279.4f, PaperType.LETTER.widthMm to PaperType.LETTER.heightMm)
        assertEquals(215.9f to 355.6f, PaperType.LEGAL.widthMm to PaperType.LEGAL.heightMm)
    }

    @Test
    fun layoutPreset_perPage() {
        assertEquals(listOf(1, 2, 4), LayoutPreset.entries.map { it.perPage })
    }

    @Test
    fun marginPreset_values() {
        assertEquals(0f, MarginPreset.NONE.mm)
        assertEquals(5f, MarginPreset.NARROW.mm)
        assertEquals(10f, MarginPreset.NORMAL.mm)
        assertEquals(20f, MarginPreset.WIDE.mm)
        assertEquals(null, MarginPreset.CUSTOM.mm)
    }

    @Test
    fun effectiveMargins_preset_ignoresCustomValues() {
        val custom = Margins(1f, 2f, 3f, 4f)
        assertEquals(Margins.all(0f), PdfSettings(marginPreset = MarginPreset.NONE, margins = custom).effectiveMargins)
        assertEquals(Margins.all(5f), PdfSettings(marginPreset = MarginPreset.NARROW, margins = custom).effectiveMargins)
        assertEquals(Margins.all(20f), PdfSettings(marginPreset = MarginPreset.WIDE, margins = custom).effectiveMargins)
    }

    @Test
    fun effectiveMargins_custom_usesMargins() {
        val custom = Margins(1f, 2f, 3f, 4f)
        assertEquals(custom, PdfSettings(marginPreset = MarginPreset.CUSTOM, margins = custom).effectiveMargins)
    }

    @Test
    fun mmToPt_converts() {
        assertEquals(72f, mmToPt(25.4f), 0.001f)
        assertEquals(0f, mmToPt(0f), 0.001f)
        assertEquals(595.276f, mmToPt(210f), 0.001f)  // A4 width
        assertEquals(841.890f, mmToPt(297f), 0.001f)  // A4 height
        assertEquals(14.173f, mmToPt(5f), 0.001f)     // gutter
    }
}
