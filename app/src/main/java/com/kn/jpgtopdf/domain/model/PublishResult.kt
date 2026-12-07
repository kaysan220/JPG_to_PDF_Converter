package com.kn.jpgtopdf.domain.model

/** Outcome of saving export files to `Documents/JPG to PDF` (spec 03 §6, D30). */
sealed interface PublishResult {

    /**
     * @param subfolder the folder created for this export (SEPARATE_TO_FOLDER), or null when the
     *   files sit directly in the export folder.
     * @param fileNames the names the files were written under (already made unique).
     */
    data class Success(val subfolder: String?, val fileNames: List<String>) : PublishResult

    /** Nothing that was written is left behind. */
    data class Failure(val error: ExportError) : PublishResult
}
