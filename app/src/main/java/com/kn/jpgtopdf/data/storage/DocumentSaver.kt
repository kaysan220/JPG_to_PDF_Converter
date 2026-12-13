package com.kn.jpgtopdf.data.storage

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import com.kn.jpgtopdf.domain.model.PublicPathFormatter
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream

/**
 * True if the canonical path [candidate] is the canonical path [root] or lies inside it (T9.3).
 * Pure string check, so it can be unit-tested on the JVM. Android canonical paths always use `/`.
 */
internal fun isWithinDirectory(root: String, candidate: String): Boolean {
    val prefix = if (root.endsWith('/')) root else "$root/"
    return candidate == root || candidate.startsWith(prefix)
}

/**
 * Writes export files into the public `Documents/JPG to PDF` folder (spec 03 §6, D30).
 *
 * - API 29+: a MediaStore.Files row with RELATIVE_PATH. The row is created pending
 *   (IS_PENDING = 1) and published by [finish]; no runtime permission is needed for our own rows.
 * - API 26–28: plain files under the external storage root. The caller must hold
 *   WRITE_EXTERNAL_STORAGE.
 *
 * Directories are given relative to the storage root with a trailing slash, e.g.
 * `Documents/JPG to PDF/Laporan/`. Blocking: call from a background dispatcher.
 *
 * @param context the application context (never an Activity).
 */
class DocumentSaver(private val context: Context) {

    private val resolver get() = context.contentResolver

    /** A new, empty document. On API 26–28 [uri] is a `file://` URI. */
    data class Target(val uri: Uri, val displayName: String)

    /** True if a file called [displayName] already exists in [relativeDir]. */
    fun hasFile(relativeDir: String, displayName: String): Boolean =
        if (isQ) {
            mediaStoreCount(RELATIVE_PATH_EQ, arrayOf(relativeDir, displayName), DISPLAY_NAME_EQ) > 0
        } else {
            File(storageRoot, relativeDir + displayName).exists()
        }

    /** True if [relativeDir] already holds at least one file (used to pick a free folder name). */
    fun hasEntries(relativeDir: String): Boolean =
        if (isQ) {
            mediaStoreCount(RELATIVE_PATH_EQ, arrayOf(relativeDir), null) > 0
        } else {
            File(storageRoot, relativeDir).list()?.isNotEmpty() == true
        }

    /**
     * Creates an empty document [displayName] in [relativeDir], creating the folder if needed.
     * The name must be free (see [hasFile]); if the system refuses it, null is returned.
     *
     * @throws IOException if the folder cannot be created or the file cannot be created.
     */
    fun create(relativeDir: String, displayName: String, mimeType: String): Target? =
        if (isQ) createPending(relativeDir, displayName, mimeType) else createFile(relativeDir, displayName)

    /**
     * Copies [source] into [target] with a fixed-size buffer, so large files never sit in memory.
     * [onChunk] runs before every chunk; it may throw (e.g. `ensureActive()`) to stop the copy.
     *
     * @throws IOException if the target cannot be opened or written, or the source read.
     * @throws SecurityException if the permission for the target was revoked.
     */
    fun copy(source: File, target: Uri, onChunk: () -> Unit = {}) {
        val output: OutputStream = if (target.scheme == "file") {
            FileOutputStream(File(target.path ?: throw IOException("Bad file URI")))
        } else {
            resolver.openOutputStream(target, "w") ?: throw IOException("Cannot open output stream")
        }
        output.use { out ->
            FileInputStream(source).use { input ->
                val buffer = ByteArray(BUFFER_SIZE)
                while (true) {
                    onChunk()
                    val read = input.read(buffer)
                    if (read < 0) break
                    out.write(buffer, 0, read)
                }
                out.flush()
            }
        }
    }

    /** Makes a [copy]-ied document visible to other apps (API 29+: clears IS_PENDING). */
    fun finish(target: Target) {
        if (isQ) publishPending(target.uri)
    }

    /** Deletes [target] if the system allows it; any failure is ignored. */
    fun discard(target: Target) {
        try {
            if (target.uri.scheme == "file") {
                target.uri.path?.let { File(it).delete() }
            } else {
                resolver.delete(target.uri, null, null)
            }
        } catch (_: Exception) {
            // Best effort: the row or file may already be gone, or the provider may refuse.
        }
    }

    /** Deletes the file [displayName] in [relativeDir]. False if it is gone or cannot be deleted. */
    fun delete(relativeDir: String, displayName: String): Boolean =
        try {
            if (isQ) {
                deleteRows(relativeDir, displayName)
            } else {
                File(storageRoot, relativeDir + displayName).delete()
            }
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }

    /** Removes the folder [relativeDir] if nothing is left in it; any failure is ignored. */
    fun deleteFolderIfEmpty(relativeDir: String) {
        try {
            // File.delete() never removes a folder that still has content.
            File(storageRoot, relativeDir).delete()
        } catch (_: SecurityException) {
            // An empty folder stays behind.
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun deleteRows(relativeDir: String, displayName: String): Boolean {
        val ids = mutableListOf<Long>()
        resolver.query(
            mediaCollection,
            arrayOf(MediaStore.MediaColumns._ID),
            "$RELATIVE_PATH_EQ AND $DISPLAY_NAME_EQ",
            arrayOf(relativeDir, displayName),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) ids += cursor.getLong(0)
        }
        val deleted = ids.sumOf { resolver.delete(ContentUris.withAppendedId(mediaCollection, it), null, null) }
        return deleted > 0
    }

    private fun createFile(relativeDir: String, displayName: String): Target? {
        val dir = File(storageRoot, relativeDir)
        val file = File(dir, displayName)
        // Checked before anything is created. This path is built by hand, so a folder or file
        // name such as ".." would otherwise land outside Documents/JPG to PDF (T9.3).
        val exportRoot = File(storageRoot, PublicPathFormatter.RELATIVE_ROOT).canonicalPath
        if (!isWithinDirectory(exportRoot, dir.canonicalPath) || !isWithinDirectory(exportRoot, file.canonicalPath)) {
            throw IOException("Path outside the export folder: $relativeDir$displayName")
        }
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Cannot create $relativeDir")
        return if (file.createNewFile()) Target(Uri.fromFile(file), displayName) else null
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun createPending(relativeDir: String, displayName: String, mimeType: String): Target? {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(mediaCollection, values) ?: return null
        return Target(uri, displayName)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun publishPending(uri: Uri) {
        val values = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
        resolver.update(uri, values, null, null)
    }

    /** Rows matching RELATIVE_PATH [args][0] (and DISPLAY_NAME [args][1] if [nameClause] is set). */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun mediaStoreCount(selection: String, args: Array<String>, nameClause: String?): Int {
        val where = if (nameClause == null) selection else "$selection AND $nameClause"
        val cursor = resolver.query(
            mediaCollection,
            arrayOf(MediaStore.MediaColumns._ID),
            where,
            args,
            null
        ) ?: return 0
        return cursor.use { it.count }
    }

    private val isQ get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    private val storageRoot: File
        get() = android.os.Environment.getExternalStorageDirectory()

    private val mediaCollection: Uri
        get() = if (isQ) MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY) else Uri.EMPTY

    private companion object {
        const val BUFFER_SIZE = 64 * 1024
        const val RELATIVE_PATH_EQ = "${MediaStore.MediaColumns.RELATIVE_PATH} = ?"
        const val DISPLAY_NAME_EQ = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
    }
}
