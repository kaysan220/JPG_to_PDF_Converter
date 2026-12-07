package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.PublishResult
import com.kn.jpgtopdf.domain.model.SavedExport
import com.kn.jpgtopdf.domain.repository.ExportRepository

/**
 * Saves a finished export to `Documents/JPG to PDF` (D30, spec 03 §6):
 * - SINGLE_PDF / SEPARATE_TO_ZIP → the one file, under a unique name in the export folder;
 * - SEPARATE_TO_FOLDER → every PDF into a new folder named [baseName].
 */
class SaveExportUseCase(private val exportRepository: ExportRepository) {

    /**
     * @param cacheFiles absolute paths of the export result in `cache/export/`.
     * @param baseName file name without extension, used as the folder name in folder mode.
     */
    suspend operator fun invoke(mode: ExportMode, cacheFiles: List<String>, baseName: String): PublishResult {
        val names = cacheFiles.map { path ->
            fileNameOf(path) ?: return PublishResult.Failure(ExportError.WRITE_FAILED)
        }
        if (names.isEmpty()) return PublishResult.Failure(ExportError.WRITE_FAILED)
        return if (mode == ExportMode.SEPARATE_TO_FOLDER) {
            exportRepository.publish(names, baseName)
        } else {
            exportRepository.publish(names, folderName = null)
        }
    }

    /** Deletes what an earlier export saved. False if not everything could be deleted. */
    suspend fun deleteSaved(previous: SavedExport): Boolean =
        exportRepository.deleteSaved(previous.subfolder, previous.fileNames)

    private fun fileNameOf(path: String): String? =
        path.substringAfterLast('/').substringAfterLast('\\').takeIf { it.isNotBlank() }

    companion object {
        const val MIME_PDF = "application/pdf"
        const val MIME_ZIP = "application/zip"
    }
}
