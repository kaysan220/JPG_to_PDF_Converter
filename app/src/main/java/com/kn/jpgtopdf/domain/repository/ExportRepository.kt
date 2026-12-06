package com.kn.jpgtopdf.domain.repository

import com.kn.jpgtopdf.domain.model.ExportResult

/**
 * Files of one export in `cache/export/` (spec 03 §9). Files are addressed by plain file name,
 * the same name given to [PdfOutput.Export]. No method throws except for coroutine cancellation.
 */
interface ExportRepository {

    /** Deletes every file in `cache/export/`. */
    suspend fun clear()

    /** Deletes the named files from `cache/export/`; missing files are ignored. */
    suspend fun delete(fileNames: List<String>)

    /**
     * Packs the files [entryFileNames] of `cache/export/` into the new archive [zipFileName] in
     * the same folder; the entries keep their file names. The sources are left in place.
     *
     * @return [ExportResult.Success] with the archive path in `cacheFiles`, its size in
     *   `totalBytes` and `pageCount` 0 (it only knows files), or [ExportResult.Failure]. No
     *   partial archive is left on failure. Cancellation is propagated as a `CancellationException`
     *   (the partial archive is deleted first).
     */
    suspend fun zip(zipFileName: String, entryFileNames: List<String>): ExportResult

    /**
     * Copies `cache/export/<fileName>` into the document [targetUri] (a `content://` URI from the
     * system file picker, as a string), replacing its contents.
     *
     * @return true when every byte was written. On failure the target document is deleted if the
     *   provider allows it, so no empty or partial file is left behind. Cancellation is propagated
     *   as a `CancellationException` (after the same cleanup).
     */
    suspend fun copyToDocument(fileName: String, targetUri: String): Boolean

    /**
     * Creates a new document named [fileName] of type [mimeType] in the folder [treeUri] (a
     * `content://` tree URI from the system folder picker, as a string) and copies
     * `cache/export/<fileName>` into it. The provider may rename it if the name is taken.
     *
     * @return true when every byte was written. On failure the new document is deleted if the
     *   provider allows it. Cancellation is propagated as a `CancellationException` (after the same
     *   cleanup).
     */
    suspend fun copyToFolder(fileName: String, treeUri: String, mimeType: String): Boolean
}
