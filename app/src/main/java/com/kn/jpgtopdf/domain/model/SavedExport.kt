package com.kn.jpgtopdf.domain.model

/**
 * What one successful export wrote to `Documents/JPG to PDF`, kept so the next export of the same
 * project can offer to delete it (T8.12).
 *
 * @param quality the quality the files were created with.
 * @param subfolder the folder created for the export (SEPARATE_TO_FOLDER), or null.
 * @param fileNames the names the files were written under.
 */
data class SavedExport(val quality: Quality, val subfolder: String?, val fileNames: List<String>)
