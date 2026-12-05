package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.ExportOptions
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.repository.ExportRepository
import com.kn.jpgtopdf.domain.repository.PdfOutput
import com.kn.jpgtopdf.domain.repository.PdfRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

/**
 * Creates the export files in `cache/export/` for the chosen [ExportMode] (spec 02 §8, spec 03 §6).
 *
 * - SINGLE_PDF: one file, layout from the settings.
 * - SEPARATE_TO_FOLDER: one file per valid image, one image per page.
 * - SEPARATE_TO_ZIP: as above, then packed into one ZIP named by
 *   [GenerateFileNameUseCase.zipFileName]; the individual PDFs are deleted afterwards.
 */
class GeneratePdfUseCase(
    private val pdfRepository: PdfRepository,
    private val exportRepository: ExportRepository,
    private val fileNames: GenerateFileNameUseCase = GenerateFileNameUseCase()
) {

    /**
     * Empties `cache/export/`, then builds the files for [images] (invalid ones are skipped).
     *
     * @param onProgress (page, totalPages) over all files; `(0, total)` first when the total is
     *   known up front. Called off the main thread.
     * @return [ExportResult.Success] (`cacheFiles` = the files to save or share; `pageCount` over
     *   all PDFs; `totalBytes` of those files), [ExportResult.Failure], or [ExportResult.Cancelled].
     *   Nothing is left in `cache/export/` unless the result is a success.
     *
     * Cancellation is turned into [ExportResult.Cancelled] here, after the partial files have been
     * deleted: this use case is the end of the cancelled job, so its caller (the ViewModel that
     * called `cancel()`) needs a status, not an exception. A cancelled caller sees the cancellation
     * again at its next suspension point.
     */
    suspend operator fun invoke(
        images: List<ImageItem>,
        settings: PdfSettings,
        options: ExportOptions,
        onProgress: (page: Int, total: Int) -> Unit = { _, _ -> }
    ): ExportResult {
        val created = mutableListOf<String>()
        return try {
            exportRepository.clear()
            val result = build(images, settings, options, created, onProgress)
            if (result !is ExportResult.Success) deleteCreated(created)
            result
        } catch (_: CancellationException) {
            deleteCreated(created)
            ExportResult.Cancelled
        }
    }

    /** Deletes every file of the current export (a result the user no longer wants). */
    suspend fun discard() = exportRepository.clear()

    /** [created] collects every file name that may exist on disk, for cleanup on failure/cancel. */
    private suspend fun build(
        images: List<ImageItem>,
        settings: PdfSettings,
        options: ExportOptions,
        created: MutableList<String>,
        onProgress: (page: Int, total: Int) -> Unit
    ): ExportResult {
        val valid = images.filter { it.isValid }
        if (valid.isEmpty()) return ExportResult.Failure(ExportError.NO_VALID_IMAGES)

        val maxDpi = options.quality.maxDpi
        val jpegQuality = options.quality.jpegQuality

        if (options.mode == ExportMode.SINGLE_PDF) {
            val name = fileNames.fileNames(options.baseName, options.mode, valid.size).single()
            created += name
            return pdfRepository.generate(
                images = images,
                settings = settings,
                maxDpi = maxDpi,
                jpegQuality = jpegQuality,
                forceOnePerPage = false,
                output = PdfOutput.Export(name),
                onProgress = onProgress
            )
        }

        // One image, one file, one page: the total is known before the first file is written.
        val pdfNames = fileNames.fileNames(options.baseName, options.mode, valid.size)
        val paths = mutableListOf<String>()
        var pages = 0
        var bytes = 0L
        onProgress(0, valid.size)
        valid.forEachIndexed { index, image ->
            created += pdfNames[index]
            val result = pdfRepository.generate(
                images = listOf(image),
                settings = settings,
                maxDpi = maxDpi,
                jpegQuality = jpegQuality,
                forceOnePerPage = true,
                output = PdfOutput.Export(pdfNames[index])
            )
            if (result !is ExportResult.Success) return result
            paths += result.cacheFiles
            pages += result.pageCount
            bytes += result.totalBytes
            onProgress(index + 1, valid.size)
        }

        if (options.mode == ExportMode.SEPARATE_TO_FOLDER) return ExportResult.Success(paths, pages, bytes)

        val zipName = fileNames.zipFileName(options.baseName)
        created += zipName
        val zipped = exportRepository.zip(zipName, pdfNames)
        if (zipped !is ExportResult.Success) return zipped
        exportRepository.delete(pdfNames)
        return ExportResult.Success(zipped.cacheFiles, pages, zipped.totalBytes)
    }

    // Runs after a failure or cancellation, so it must not be cancellable itself.
    private suspend fun deleteCreated(created: List<String>) {
        if (created.isNotEmpty()) withContext(NonCancellable) { exportRepository.delete(created) }
    }
}
