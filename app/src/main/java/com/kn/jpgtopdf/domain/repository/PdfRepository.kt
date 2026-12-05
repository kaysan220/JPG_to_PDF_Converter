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
}
