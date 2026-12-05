package com.kn.jpgtopdf.domain.repository

import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings

/** Where a generated PDF is written. Both live in the app cache. */
sealed interface PdfOutput {
    /** `cache/export/<fileName>`; [fileName] includes the extension and must not contain a path. */
    data class Export(val fileName: String) : PdfOutput

    /** `cache/preview/preview.pdf`, overwritten on every call. */
    data object Preview : PdfOutput
}

/**
 * One rendered page of the preview PDF, as platform-independent pixels (the domain has no
 * Android types). The UI turns it into a bitmap; it is held in memory only, never saved.
 *
 * Not a data class on purpose: equality is by reference, so a new render is always a new value.
 *
 * @param pageIndex 0-based index of this page (clamped to the pages that exist).
 * @param pageCount number of pages in the preview PDF.
 * @param pixels `widthPx * heightPx` colors, row by row, `0xAARRGGBB`.
 */
class PreviewPage(
    val pageIndex: Int,
    val pageCount: Int,
    val widthPx: Int,
    val heightPx: Int,
    val pixels: IntArray
)

interface PdfRepository {
    /**
     * Builds one PDF from the valid [images] (invalid ones are skipped).
     *
     * @param maxDpi maximum effective resolution of the images on the page (spec 02 §7).
     * @param jpegQuality JPEG quality 0–100 used for every image (spec 02 §7).
     * @param forceOnePerPage `true` forces one image per page whatever `settings.layout` says.
     * @param onProgress called after each finished page with (page, totalPages), off the main thread.
     * @return [ExportResult.Success] with one file, or [ExportResult.Failure]. Nothing is left on
     *   disk on failure. Cancellation is propagated as a `CancellationException` (the partial file
     *   is deleted first); mapping it to [ExportResult.Cancelled] is up to the caller.
     */
    suspend fun generate(
        images: List<ImageItem>,
        settings: PdfSettings,
        maxDpi: Int,
        jpegQuality: Int,
        forceOnePerPage: Boolean,
        output: PdfOutput,
        onProgress: (page: Int, total: Int) -> Unit = { _, _ -> }
    ): ExportResult

    /**
     * Renders page [pageIndex] of the last [PdfOutput.Preview] PDF, scaled to fit inside
     * [maxWidthPx] × [maxHeightPx] (aspect ratio kept). An index past the last page renders the
     * last page. Never runs at the same time as a preview generation, so it never reads a
     * half-written file.
     *
     * @return the page, or null if there is no preview PDF or it cannot be rendered.
     */
    suspend fun renderPreviewPage(pageIndex: Int, maxWidthPx: Int, maxHeightPx: Int): PreviewPage?
}
