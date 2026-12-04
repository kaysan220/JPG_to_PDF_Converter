package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Margins
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageLayout
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.PlacedImage
import com.kn.jpgtopdf.domain.model.RectPt
import com.kn.jpgtopdf.domain.model.mmToPt

/**
 * Splits images into PDF pages and computes each page size and image cell, in points
 * (spec 02 §1–§5). Pure function; fitting inside a cell is done by `fitImage`.
 *
 * - Margins always come from [PdfSettings.effectiveMargins].
 * - Invalid images (and images without dimensions) are skipped.
 * - Page sizes are normalised: a portrait page has the short side as width, a landscape page the
 *   long side, whatever order a custom size was entered in.
 * - AUTO orientation compares landscape vs portrait images on the page; square images are neutral.
 * - Settings are expected to be validated by `SettingsValidator`; if the content area is too small,
 *   cell sizes are clamped to 0 instead of becoming negative.
 */
class CalculatePageLayoutUseCase {

    operator fun invoke(
        images: List<ImageItem>,
        settings: PdfSettings,
        forceOnePerPage: Boolean
    ): List<PageLayout> {
        val usable = images.filter { it.isValid && it.orientedWidth > 0 && it.orientedHeight > 0 }
        if (usable.isEmpty()) return emptyList()

        val margins = settings.effectiveMargins
        return when (val size = settings.pageSize) {
            PageSize.FitToImage -> usable.map { fitToImagePage(it, margins) }
            is PageSize.Preset -> gridPages(usable, settings, forceOnePerPage, size.type.widthMm, size.type.heightMm)
            is PageSize.Custom -> gridPages(usable, settings, forceOnePerPage, size.widthMm, size.heightMm)
        }
    }

    private fun gridPages(
        images: List<ImageItem>,
        settings: PdfSettings,
        forceOnePerPage: Boolean,
        widthMm: Float,
        heightMm: Float
    ): List<PageLayout> {
        val perPage = if (forceOnePerPage) 1 else settings.layout.perPage
        val shortPt = mmToPt(minOf(widthMm, heightMm))
        val longPt = mmToPt(maxOf(widthMm, heightMm))
        val margins = settings.effectiveMargins
        val gutterPt = if (settings.marginPreset == MarginPreset.NONE) 0f else mmToPt(GUTTER_MM)

        return images.chunked(perPage).map { pageImages ->
            val landscape = isLandscapePage(settings.orientation, perPage, pageImages)
            val pageW = if (landscape) longPt else shortPt
            val pageH = if (landscape) shortPt else longPt
            val (rows, cols) = grid(perPage, landscape)
            val cells = cells(pageW, pageH, margins, gutterPt, rows, cols)
            PageLayout(
                widthPt = pageW,
                heightPt = pageH,
                images = pageImages.mapIndexed { i, image -> PlacedImage(image.id, cells[i]) }
            )
        }
    }

    private fun fitToImagePage(image: ImageItem, margins: Margins): PageLayout {
        val longPt = mmToPt(FIT_TO_IMAGE_LONG_SIDE_MM)
        val w = image.orientedWidth.toFloat()
        val h = image.orientedHeight.toFloat()
        val areaW = if (w >= h) longPt else longPt * w / h
        val areaH = if (w >= h) longPt * h / w else longPt
        val left = mmToPt(margins.leftMm)
        val top = mmToPt(margins.topMm)
        return PageLayout(
            widthPt = left + areaW + mmToPt(margins.rightMm),
            heightPt = top + areaH + mmToPt(margins.bottomMm),
            images = listOf(PlacedImage(image.id, RectPt(left, top, areaW, areaH)))
        )
    }

    private fun isLandscapePage(orientation: Orientation, perPage: Int, pageImages: List<ImageItem>): Boolean =
        when (orientation) {
            Orientation.PORTRAIT -> false
            Orientation.LANDSCAPE -> true
            Orientation.AUTO -> {
                val landscapeCount = pageImages.count { it.orientedWidth > it.orientedHeight }
                val portraitCount = pageImages.count { it.orientedWidth < it.orientedHeight }
                when (perPage) {
                    // Mostly landscape images are stacked top-bottom on a portrait page, and vice versa.
                    LayoutPreset.TWO.perPage -> portraitCount > landscapeCount
                    else -> landscapeCount > portraitCount
                }
            }
        }

    /** Rows × columns for a page (spec 02 §4). */
    private fun grid(perPage: Int, landscape: Boolean): Pair<Int, Int> = when (perPage) {
        LayoutPreset.TWO.perPage -> if (landscape) 1 to 2 else 2 to 1
        LayoutPreset.FOUR.perPage -> 2 to 2
        else -> 1 to 1
    }

    /** Cells in row-major order (left to right, then top to bottom). */
    private fun cells(
        pageW: Float,
        pageH: Float,
        margins: Margins,
        gutterPt: Float,
        rows: Int,
        cols: Int
    ): List<RectPt> {
        val left = mmToPt(margins.leftMm)
        val top = mmToPt(margins.topMm)
        val contentW = pageW - left - mmToPt(margins.rightMm)
        val contentH = pageH - top - mmToPt(margins.bottomMm)
        val cellW = ((contentW - gutterPt * (cols - 1)) / cols).coerceAtLeast(0f)
        val cellH = ((contentH - gutterPt * (rows - 1)) / rows).coerceAtLeast(0f)
        return List(rows * cols) { i ->
            val row = i / cols
            val col = i % cols
            RectPt(
                left = left + col * (cellW + gutterPt),
                top = top + row * (cellH + gutterPt),
                width = cellW,
                height = cellH
            )
        }
    }

    companion object {
        /** Gap between cells; 0 when the margin preset is NONE. */
        const val GUTTER_MM = 5f

        /** Longest side of the image area for [PageSize.FitToImage]; margins are added on top. */
        const val FIT_TO_IMAGE_LONG_SIDE_MM = 297f
    }
}
