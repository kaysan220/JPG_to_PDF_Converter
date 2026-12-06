package com.kn.jpgtopdf.data.storage

import android.content.Context
import androidx.core.net.toUri
import androidx.core.content.FileProvider
import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.domain.repository.TempFileRepository
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Temporary files in the app cache, shared with other apps through [FileProvider].
 *
 * Camera photos live in `cache/camera/IMG_<timestamp>.jpg` and are exposed as
 * `content://<applicationId>.fileprovider/camera/<name>` (see `res/xml/file_paths.xml`).
 * Generated PDFs live in `cache/export/` and `cache/preview/` (spec 03 §9).
 *
 * Camera photos of the saved draft live in `files/draft/photos/` (exposed as
 * `content://<applicationId>.fileprovider/draft_photos/<name>`); they are not cache, so
 * [clearAll] leaves them alone.
 */
class TempFileManager(
    context: Context,
    private val dispatchers: DispatcherProvider
) : TempFileRepository {

    private val appContext: Context = context.applicationContext

    // packageName equals applicationId, matching `${applicationId}.fileprovider` in the manifest.
    private val authority = "${appContext.packageName}.fileprovider"

    private val cameraDir: File get() = File(appContext.cacheDir, CAMERA_DIR)
    private val exportDir: File get() = File(appContext.cacheDir, EXPORT_DIR)
    private val previewDir: File get() = File(appContext.cacheDir, PREVIEW_DIR)
    private val draftPhotosDir: File get() = File(appContext.filesDir, DRAFT_PHOTOS_PATH)

    /**
     * File `cache/export/<fileName>` for a generated PDF, creating the folder if needed.
     * Returns null if [fileName] is not a plain file name or the folder cannot be created.
     * Blocking: call from a background dispatcher.
     */
    fun exportFile(fileName: String): File? {
        if (fileName.isBlank() || fileName == "." || fileName == ".." ||
            fileName.contains('/') || fileName.contains('\\')
        ) return null
        val dir = ensureDir(exportDir) ?: return null
        val file = File(dir, fileName)
        return try {
            if (file.canonicalFile.parentFile == dir.canonicalFile) file else null
        } catch (_: IOException) {
            null
        }
    }

    /**
     * The single preview file `cache/preview/preview.pdf` (overwritten on each preview),
     * creating the folder if needed. Blocking: call from a background dispatcher.
     */
    fun previewFile(): File? = ensureDir(previewDir)?.let { File(it, PREVIEW_FILE_NAME) }

    /** Deletes every file in `cache/export/`. Blocking: call from a background dispatcher. */
    fun clearExportFiles() {
        exportDir.listFiles()?.forEach(::deleteQuietly)
    }

    private fun ensureDir(dir: File): File? = try {
        if (dir.isDirectory || dir.mkdirs()) dir else null
    } catch (_: SecurityException) {
        null
    }

    override suspend fun createCameraFile(): String? = withContext(dispatchers.io) {
        try {
            val dir = cameraDir
            if (!dir.isDirectory && !dir.mkdirs()) return@withContext null
            val timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT)
            val file = generateSequence(0) { it + 1 }
                .take(MAX_NAME_ATTEMPTS)
                .map { n -> File(dir, if (n == 0) "IMG_$timestamp.jpg" else "IMG_${timestamp}_$n.jpg") }
                .firstOrNull { it.createNewFile() }
                ?: return@withContext null
            FileProvider.getUriForFile(appContext, authority, file).toString()
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            // FileProvider path not configured.
            null
        } catch (_: SecurityException) {
            null
        }
    }

    override suspend fun fileSize(uri: String): Long = withContext(dispatchers.io) {
        photoFileFor(uri)?.length() ?: 0L
    }

    override suspend fun deleteFile(uri: String) = withContext(dispatchers.io) {
        photoFileFor(uri)?.let(::deleteQuietly)
        Unit
    }

    /** Empties `cache/camera/`, `cache/preview/` and `cache/export/` (spec 03 §9). */
    override suspend fun clearAll() = withContext(dispatchers.io) {
        for (dir in listOf(cameraDir, previewDir, exportDir)) {
            dir.listFiles()?.forEach(::deleteQuietly)
        }
    }

    override suspend fun copyToDraft(uri: String): String? = withContext(dispatchers.io) {
        val source = photoFileFor(uri, PHOTO_CAMERA) ?: run {
            // Already a draft photo (still there) is fine as is.
            return@withContext uri.takeIf { photoFileFor(it, PHOTO_DRAFT)?.isFile == true }
        }
        try {
            val dir = ensureDir(draftPhotosDir) ?: return@withContext null
            val target = File(dir, source.name)
            source.copyTo(target, overwrite = true)
            FileProvider.getUriForFile(appContext, authority, target).toString()
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    override suspend fun deleteDraftPhotosExcept(keep: Set<String>) = withContext(dispatchers.io) {
        val keepNames = keep.mapNotNull { photoFileFor(it, PHOTO_DRAFT)?.name }.toSet()
        draftPhotosDir.listFiles()?.filter { it.name !in keepNames }?.forEach(::deleteQuietly)
        Unit
    }

    /**
     * Maps one of our FileProvider URIs back to its file in `cache/camera/` or, with
     * [PHOTO_ANY], `files/draft/photos/`. Anything else (other authorities, other folders,
     * `..` tricks) returns null.
     */
    private fun photoFileFor(uri: String, kinds: Int = PHOTO_ANY): File? {
        val parsed = uri.toUri()
        if (parsed.scheme != "content" || parsed.authority != authority) return null
        val segments = parsed.pathSegments
        if (segments.size != 2) return null
        val dir = when {
            segments[0] == CAMERA_DIR && kinds and PHOTO_CAMERA != 0 -> cameraDir
            segments[0] == DRAFT_PHOTOS_NAME && kinds and PHOTO_DRAFT != 0 -> draftPhotosDir
            else -> return null
        }
        val name = segments[1]
        if (name.isEmpty() || name == "." || name == ".." || name.contains('/')) return null
        val file = File(dir, name)
        return try {
            if (file.canonicalFile.parentFile == dir.canonicalFile) file else null
        } catch (_: IOException) {
            null
        }
    }

    private fun deleteQuietly(file: File) {
        try {
            file.delete()
        } catch (_: SecurityException) {
            // Nothing else to do; the cache can be cleared by the system.
        }
    }

    private companion object {
        /** Must match the `path` of the camera entry in `res/xml/file_paths.xml`. */
        const val CAMERA_DIR = "camera"
        const val EXPORT_DIR = "export"
        const val PREVIEW_DIR = "preview"

        /** Must match the `name` and `path` of the draft entry in `res/xml/file_paths.xml`. */
        const val DRAFT_PHOTOS_NAME = "draft_photos"
        const val DRAFT_PHOTOS_PATH = "draft/photos"

        // Which photo folders a URI may point to.
        const val PHOTO_CAMERA = 1
        const val PHOTO_DRAFT = 2
        const val PHOTO_ANY = PHOTO_CAMERA or PHOTO_DRAFT
        const val PREVIEW_FILE_NAME = "preview.pdf"
        const val MAX_NAME_ATTEMPTS = 100
        val TIMESTAMP_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS", Locale.US)
    }
}
