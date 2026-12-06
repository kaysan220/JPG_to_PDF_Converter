package com.kn.jpgtopdf.data.storage

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.io.FileInputStream
import java.io.IOException

/**
 * Writes cache files into documents chosen with the Storage Access Framework (spec 03 §6).
 * Blocking: call from a background dispatcher.
 *
 * @param context the application context (never an Activity).
 */
class DocumentSaver(private val context: Context) {

    private val contentResolver get() = context.contentResolver

    /**
     * Creates a new, empty document named [displayName] of type [mimeType] in the folder [treeUri]
     * (from `OpenDocumentTree`). If the name is taken, the provider may pick a unique one
     * (e.g. `name (1).pdf`).
     *
     * @return the new document, or null if the folder is unknown, gone, or refuses new files.
     */
    fun createInTree(treeUri: Uri, mimeType: String, displayName: String): Uri? {
        val folder = DocumentFile.fromTreeUri(context, treeUri) ?: return null
        // DocumentFile.createFile already catches provider exceptions and returns null.
        return folder.createFile(mimeType, displayName)?.uri
    }

    /**
     * Copies [source] into [target] with a fixed-size buffer, so large files never sit in memory.
     * [onChunk] runs before every chunk; it may throw (e.g. `ensureActive()`) to stop the copy.
     *
     * @throws IOException if the target cannot be opened or written, or the source read.
     * @throws SecurityException if the permission for [target] was revoked.
     */
    fun copy(source: File, target: Uri, onChunk: () -> Unit = {}) {
        // "w" (not "wt"): some providers, e.g. cloud ones, do not support truncate mode.
        // The document was just created (picker or createInTree), so it is empty anyway.
        val output = contentResolver.openOutputStream(target, "w")
            ?: throw IOException("Cannot open output stream")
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

    /** Deletes [target] if its provider allows it; any failure is ignored. */
    fun deleteQuietly(target: Uri) {
        try {
            DocumentsContract.deleteDocument(contentResolver, target)
        } catch (_: Exception) {
            // Best effort: not every provider supports deleting (FileNotFound, Unsupported, Security…).
        }
    }

    private companion object {
        const val BUFFER_SIZE = 64 * 1024
    }
}
