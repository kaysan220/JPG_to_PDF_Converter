package com.kn.jpgtopdf.domain.model

/** [INVALID_SETTINGS]: the PDF settings do not pass `SettingsValidator`; nothing was created. */
enum class ExportError {
    NO_VALID_IMAGES, IMAGE_UNREADABLE, OUT_OF_MEMORY, WRITE_FAILED, INVALID_SETTINGS, UNKNOWN,

    /** API 26–28: the user refused WRITE_EXTERNAL_STORAGE, so nothing was created (D30). */
    STORAGE_PERMISSION_DENIED
}

sealed interface ExportResult {
    /**
     * @param cacheFiles absolute paths of the generated files in the app cache.
     * @param pageCount total number of pages over all [cacheFiles].
     * @param totalBytes total size of all [cacheFiles].
     */
    data class Success(val cacheFiles: List<String>, val pageCount: Int, val totalBytes: Long) : ExportResult

    /** @param detail optional context, e.g. the name of the image that failed. */
    data class Failure(val error: ExportError, val detail: String? = null) : ExportResult

    data object Cancelled : ExportResult
}
