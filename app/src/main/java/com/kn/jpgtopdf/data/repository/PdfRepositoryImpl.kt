package com.kn.jpgtopdf.data.repository

import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.data.pdf.PdfGenerator
import com.kn.jpgtopdf.data.pdf.PdfPreviewRenderer
import com.kn.jpgtopdf.data.storage.TempFileManager
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.repository.PdfOutput
import com.kn.jpgtopdf.domain.repository.PdfRepository
import com.kn.jpgtopdf.domain.repository.PreviewPage
import kotlinx.coroutines.withContext

class PdfRepositoryImpl(
    private val pdfGenerator: PdfGenerator,
    private val previewRenderer: PdfPreviewRenderer,
    private val tempFileManager: TempFileManager,
    private val dispatchers: DispatcherProvider
) : PdfRepository {

    // Runs on Default (spec 03 §4); decoding inside may do I/O.
    override suspend fun generate(
        images: List<ImageItem>,
        settings: PdfSettings,
        maxDpi: Int,
        jpegQuality: Int,
        forceOnePerPage: Boolean,
        output: PdfOutput,
        onProgress: (page: Int, total: Int) -> Unit
    ): ExportResult = withContext(dispatchers.default) {
        when (output) {
            is PdfOutput.Export -> {
                val outFile = tempFileManager.exportFile(output.fileName) ?: return@withContext cannotCreate()
                pdfGenerator.generate(images, settings, maxDpi, jpegQuality, forceOnePerPage, outFile, onProgress)
            }
            // The preview file is rewritten in place: keep the renderer off it meanwhile.
            PdfOutput.Preview -> previewRenderer.withExclusiveAccess {
                val outFile = tempFileManager.previewFile() ?: return@withExclusiveAccess cannotCreate()
                pdfGenerator.generate(images, settings, maxDpi, jpegQuality, forceOnePerPage, outFile, onProgress)
            }
        }
    }

    override suspend fun renderPreviewPage(pageIndex: Int, maxWidthPx: Int, maxHeightPx: Int): PreviewPage? =
        withContext(dispatchers.default) {
            val file = tempFileManager.previewFile() ?: return@withContext null
            previewRenderer.render(file, pageIndex, maxWidthPx, maxHeightPx)
        }

    private fun cannotCreate() = ExportResult.Failure(ExportError.WRITE_FAILED, "Cannot create output file")
}
