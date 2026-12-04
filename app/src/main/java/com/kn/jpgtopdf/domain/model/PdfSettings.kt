package com.kn.jpgtopdf.domain.model

/** Paper presets, portrait dimensions in millimetres. Landscape swaps width and height. */
enum class PaperType(val widthMm: Float, val heightMm: Float) {
    A3(297f, 420f), A4(210f, 297f), A5(148f, 210f),
    F4(215f, 330f), LETTER(215.9f, 279.4f), LEGAL(215.9f, 355.6f)
}

sealed interface PageSize {
    data class Preset(val type: PaperType) : PageSize

    /** One image per page; the page follows the (rotated) image ratio. */
    data object FitToImage : PageSize

    /** Entered in portrait form; orientation still applies. */
    data class Custom(val widthMm: Float, val heightMm: Float) : PageSize
}

enum class Orientation { PORTRAIT, LANDSCAPE, AUTO }

enum class LayoutPreset(val perPage: Int) { ONE(1), TWO(2), FOUR(4) }

enum class FitMode { CONTAIN, COVER }

/** [mm] is null only for [CUSTOM], whose values come from [PdfSettings.margins]. */
enum class MarginPreset(val mm: Float?) { NONE(0f), NARROW(5f), NORMAL(10f), WIDE(20f), CUSTOM(null) }

data class Margins(val topMm: Float, val bottomMm: Float, val leftMm: Float, val rightMm: Float) {
    companion object {
        fun all(mm: Float) = Margins(mm, mm, mm, mm)
    }
}

data class PdfSettings(
    val pageSize: PageSize = PageSize.Preset(PaperType.A4),
    val orientation: Orientation = Orientation.AUTO,
    val layout: LayoutPreset = LayoutPreset.ONE,
    val marginPreset: MarginPreset = MarginPreset.NORMAL,
    val margins: Margins = Margins(10f, 10f, 10f, 10f),
    val fitMode: FitMode = FitMode.CONTAIN
) {
    /**
     * Margins actually applied to the page: the preset value on every side,
     * or [margins] when the preset is [MarginPreset.CUSTOM].
     */
    val effectiveMargins: Margins
        get() = marginPreset.mm?.let { Margins.all(it) } ?: margins
}
