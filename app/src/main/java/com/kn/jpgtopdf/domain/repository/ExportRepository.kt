package com.kn.jpgtopdf.domain.repository

import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.PublishResult

/**
 * Files of one export in `cache/export/` (spec 03 §9), and their copy to `Documents/JPG to PDF`
 * (D30). Files are addressed by plain file name, the same name given to [PdfOutput.Export].
 * No method throws except for coroutine cancellation.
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
     * Copies the cache files [fileNames] into `Documents/JPG to PDF`.
     *
     * - [folderName] null: exactly one file, saved directly in the export folder under a unique name.
     * - [folderName] set: a new folder with a unique name based on it, holding every file under its
     *   own name.
     *
     * @return [PublishResult.Success] with the names actually used, or [PublishResult.Failure].
     *   On failure (or cancellation, which is then rethrown) every file written by this call is
     *   deleted where the system allows it.
     */
    suspend fun publish(fileNames: List<String>, folderName: String?): PublishResult

    /**
     * Deletes files saved earlier by [publish]: [fileNames] in `Documents/JPG to PDF`, or in its
     * folder [subfolder], which is then removed too if it is empty.
     *
     * @return false if at least one file could not be deleted (e.g. the user moved or removed it).
     */
    suspend fun deleteSaved(subfolder: String?, fileNames: List<String>): Boolean
}
