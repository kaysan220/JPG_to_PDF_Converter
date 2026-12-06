package com.kn.jpgtopdf.data.repository

import android.net.Uri
import androidx.core.net.toUri
import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.data.storage.DocumentSaver
import com.kn.jpgtopdf.data.storage.TempFileManager
import com.kn.jpgtopdf.data.storage.ZipWriter
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.repository.ExportRepository
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class ExportRepositoryImpl(
    private val tempFileManager: TempFileManager,
    private val zipWriter: ZipWriter,
    private val documentSaver: DocumentSaver,
    private val dispatchers: DispatcherProvider
) : ExportRepository {

    override suspend fun clear() = withContext(dispatchers.io) {
        tempFileManager.clearExportFiles()
    }

    override suspend fun delete(fileNames: List<String>) = withContext(dispatchers.io) {
        fileNames.forEach { name -> tempFileManager.exportFile(name)?.let(::deleteQuietly) }
    }

    override suspend fun zip(zipFileName: String, entryFileNames: List<String>): ExportResult =
        withContext(dispatchers.io) {
            val target = tempFileManager.exportFile(zipFileName) ?: return@withContext cannotCreate()
            val sources = entryFileNames.map { tempFileManager.exportFile(it) ?: return@withContext cannotCreate() }
            var completed = false
            try {
                zipWriter.write(target, sources) { ensureActive() }
                completed = true
                ExportResult.Success(listOf(target.absolutePath), pageCount = 0, totalBytes = target.length())
            } catch (e: IOException) {
                ExportResult.Failure(ExportError.WRITE_FAILED, e.message)
            } finally {
                // Also runs on cancellation.
                if (!completed) deleteQuietly(target)
            }
        }

    override suspend fun copyToDocument(fileName: String, targetUri: String): Boolean =
        withContext(dispatchers.io) {
            copyInto(fileName) { targetUri.toUri() }
        }

    override suspend fun copyToFolder(fileName: String, treeUri: String, mimeType: String): Boolean =
        withContext(dispatchers.io) {
            // Check the source first, so a missing cache file does not leave an empty document.
            if (tempFileManager.exportFile(fileName)?.isFile != true) return@withContext false
            copyInto(fileName) { documentSaver.createInTree(treeUri.toUri(), mimeType, fileName) }
        }

    /**
     * Copies `cache/export/<fileName>` into the document returned by [openTarget] (null = cannot be
     * created). Any failure, or cancellation, deletes that document so no empty or truncated file
     * is left behind.
     */
    private suspend fun copyInto(fileName: String, openTarget: () -> Uri?): Boolean {
        var target: Uri? = null
        var completed = false
        try {
            target = openTarget() ?: return false
            val source = tempFileManager.exportFile(fileName)?.takeIf { it.isFile } ?: return false
            val context = currentCoroutineContext()
            documentSaver.copy(source, target) { context.ensureActive() }
            completed = true
            return true
        } catch (_: IOException) {
            return false
        } catch (_: SecurityException) {
            // Permission for the document or folder was revoked.
            return false
        } catch (_: IllegalArgumentException) {
            // Not a URI this resolver understands.
            return false
        } finally {
            // Also runs on cancellation.
            if (!completed) target?.let(documentSaver::deleteQuietly)
        }
    }

    private fun cannotCreate() = ExportResult.Failure(ExportError.WRITE_FAILED, "Cannot create output file")

    private fun deleteQuietly(file: File) {
        try {
            file.delete()
        } catch (_: SecurityException) {
            // Nothing else to do; the cache can be cleared by the system.
        }
    }
}
