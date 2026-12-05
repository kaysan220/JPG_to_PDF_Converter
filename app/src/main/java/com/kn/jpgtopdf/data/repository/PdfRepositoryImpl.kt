package com.kn.jpgtopdf.data.repository

import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.data.pdf.PdfGenerator
import com.kn.jpgtopdf.data.storage.TempFileManager
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.repository.PdfOutput
import com.kn.jpgtopdf.domain.repository.PdfRepository
import kotlinx.coroutines.withContext

class PdfRepositoryImpl(
    private val pdfGenerator: PdfGenerator,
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
        val outFile = when (output) {
            is PdfOutput.Export -> tempFileManager.exportFile(output.fileName)
            PdfOutput.Preview -> tempFileManager.previewFile()
        } ?: return@withContext ExportResult.Failure(ExportError.WRITE_FAILED, "Cannot create output file")

        pdfGenerator.generate(images, settings, maxDpi, jpegQuality, forceOnePerPage, outFile, onProgress)
    }
}
