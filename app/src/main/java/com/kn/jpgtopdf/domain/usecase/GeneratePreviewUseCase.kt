package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.repository.PdfOutput
import com.kn.jpgtopdf.domain.repository.PdfRepository
import com.kn.jpgtopdf.domain.repository.PreviewPage

/**
 * Builds the preview PDF with the same engine as the export (DECISIONS D10), only at preview
 * resolution and quality (spec 02 §7), and renders its pages for display.
 */
class GeneratePreviewUseCase(private val repository: PdfRepository) {

    /**
     * Writes `cache/preview/preview.pdf` for [images] and [settings], replacing the previous one.
     * The layout follows [settings] exactly (no forced one image per page).
     */
    suspend operator fun invoke(images: List<ImageItem>, settings: PdfSettings): ExportResult =
        repository.generate(
            images = images,
            settings = settings,
            maxDpi = PREVIEW_DPI,
            jpegQuality = PREVIEW_JPEG_QUALITY,
            forceOnePerPage = false,
            output = PdfOutput.Preview
        )

    /** See [PdfRepository.renderPreviewPage]. */
    suspend fun renderPage(pageIndex: Int, maxWidthPx: Int, maxHeightPx: Int): PreviewPage? =
        repository.renderPreviewPage(pageIndex, maxWidthPx, maxHeightPx)

    companion object {
        /** Spec 02 §7: preview is internal and never saved, so low resolution is enough. */
        const val PREVIEW_DPI = 72
        const val PREVIEW_JPEG_QUALITY = 80
    }
}
