package com.kn.jpgtopdf.domain.repository

/**
 * Temporary files owned by the app: camera photos, the preview PDF and export results.
 *
 * Files are addressed by the same URI string stored in `ImageItem.uri`, so callers never
 * deal with file paths. URIs that do not point to an app temp file are ignored.
 * No method throws; failures are reported through the return value or silently ignored.
 */
interface TempFileRepository {

    /** Creates a new empty file for a camera photo and returns its shareable URI, or null on failure. */
    suspend fun createCameraFile(): String?

    /** Size in bytes of the temp file at [uri]; 0 if it is missing, empty, or not a temp file. */
    suspend fun fileSize(uri: String): Long

    /** Deletes the temp file at [uri], if it is one. */
    suspend fun deleteFile(uri: String)

    /** Deletes every temp file: camera photos, the preview PDF and export results. */
    suspend fun clearAll()
}
