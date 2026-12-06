package com.kn.jpgtopdf.domain.repository

/**
 * Temporary files owned by the app: camera photos, the preview PDF and export results,
 * plus the camera photos kept by the saved draft.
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

    /** Deletes the temp file at [uri] (a camera photo or a draft photo), if it is one. */
    suspend fun deleteFile(uri: String)

    /**
     * Deletes every cache file: camera photos, the preview PDF and export results.
     * Draft photos are not touched.
     */
    suspend fun clearAll()

    /**
     * Copies the camera photo at [uri] to permanent storage for the draft and returns the URI
     * of the copy. A photo that is already a draft photo is returned as is. Returns null if
     * [uri] is not an app photo or the copy failed.
     */
    suspend fun copyToDraft(uri: String): String?

    /** Deletes every draft photo whose URI is not in [keep] (all of them for an empty set). */
    suspend fun deleteDraftPhotosExcept(keep: Set<String>)
}
