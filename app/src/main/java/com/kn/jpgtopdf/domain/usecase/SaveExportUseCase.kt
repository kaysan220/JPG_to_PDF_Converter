package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.repository.ExportRepository

/**
 * Saves a finished export where the user chooses (spec 03 §6 step 2):
 * - SINGLE_PDF → the PDF as one document, SEPARATE_TO_ZIP → the ZIP as one document;
 * - SEPARATE_TO_FOLDER → every PDF as a new document in one folder.
 */
class SaveExportUseCase(private val exportRepository: ExportRepository) {

    /**
     * One cache file to save.
     *
     * @param fileName plain file name in `cache/export/`, also the suggested document name.
     * @param mimeType type of the document to create.
     */
    data class Document(val fileName: String, val mimeType: String)

    /** Outcome of [saveToFolder]: how many files were written and how many failed. */
    data class FolderResult(val saved: Int, val failed: Int)

    /**
     * The document to ask the user for, or null if [cacheFiles] (absolute paths of the export
     * result) cannot be saved as a single document in [mode].
     */
    fun documentFor(mode: ExportMode, cacheFiles: List<String>): Document? {
        if (mode == ExportMode.SEPARATE_TO_FOLDER) return null
        val fileName = cacheFiles.singleOrNull()?.let(::fileNameOf) ?: return null
        val mimeType = if (mode == ExportMode.SEPARATE_TO_ZIP) MIME_ZIP else MIME_PDF
        return Document(fileName, mimeType)
    }

    /**
     * The PDFs to save into a folder, in result order, or null unless [mode] is
     * SEPARATE_TO_FOLDER and every path in [cacheFiles] has a file name.
     */
    fun folderFilesFor(mode: ExportMode, cacheFiles: List<String>): List<Document>? {
        if (mode != ExportMode.SEPARATE_TO_FOLDER || cacheFiles.isEmpty()) return null
        return cacheFiles.map { path -> Document(fileNameOf(path) ?: return null, MIME_PDF) }
    }

    /** Copies [document] to [targetUri]. @return true on success. */
    suspend operator fun invoke(document: Document, targetUri: String): Boolean =
        exportRepository.copyToDocument(document.fileName, targetUri)

    /**
     * Writes every one of [files] as a new document in the folder [treeUri], one after another.
     * A failed file does not stop the others. [onProgress] is called with (finished, total) before
     * the first file and after each one.
     */
    suspend fun saveToFolder(
        files: List<Document>,
        treeUri: String,
        onProgress: (finished: Int, total: Int) -> Unit = { _, _ -> }
    ): FolderResult {
        var failed = 0
        onProgress(0, files.size)
        files.forEachIndexed { index, file ->
            if (!exportRepository.copyToFolder(file.fileName, treeUri, file.mimeType)) failed++
            onProgress(index + 1, files.size)
        }
        return FolderResult(saved = files.size - failed, failed = failed)
    }

    private fun fileNameOf(path: String): String? =
        path.substringAfterLast('/').substringAfterLast('\\').takeIf { it.isNotBlank() }

    companion object {
        const val MIME_PDF = "application/pdf"
        const val MIME_ZIP = "application/zip"
    }
}
