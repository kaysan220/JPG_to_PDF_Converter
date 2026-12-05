package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.repository.ExportRepository

/**
 * Saves a finished export as one document chosen by the user (spec 03 §6 step 2):
 * SINGLE_PDF → the PDF, SEPARATE_TO_ZIP → the ZIP. SEPARATE_TO_FOLDER saves several files into a
 * folder instead and is not handled here.
 */
class SaveExportUseCase(private val exportRepository: ExportRepository) {

    /**
     * One cache file to save.
     *
     * @param fileName plain file name in `cache/export/`, also the suggested document name.
     * @param mimeType type of the document to create.
     */
    data class Document(val fileName: String, val mimeType: String)

    /**
     * The document to ask the user for, or null if [cacheFiles] (absolute paths of the export
     * result) cannot be saved as a single document in [mode].
     */
    fun documentFor(mode: ExportMode, cacheFiles: List<String>): Document? {
        if (mode == ExportMode.SEPARATE_TO_FOLDER) return null
        val path = cacheFiles.singleOrNull() ?: return null
        val fileName = path.substringAfterLast('/').substringAfterLast('\\')
        if (fileName.isBlank()) return null
        val mimeType = if (mode == ExportMode.SEPARATE_TO_ZIP) MIME_ZIP else MIME_PDF
        return Document(fileName, mimeType)
    }

    /** Copies [document] to [targetUri]. @return true on success. */
    suspend operator fun invoke(document: Document, targetUri: String): Boolean =
        exportRepository.copyToDocument(document.fileName, targetUri)

    companion object {
        const val MIME_PDF = "application/pdf"
        const val MIME_ZIP = "application/zip"
    }
}
