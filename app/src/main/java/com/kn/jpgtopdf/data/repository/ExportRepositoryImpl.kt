package com.kn.jpgtopdf.data.repository

import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.data.storage.DocumentSaver
import com.kn.jpgtopdf.data.storage.TempFileManager
import com.kn.jpgtopdf.data.storage.ZipWriter
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.PublicPathFormatter
import com.kn.jpgtopdf.domain.model.PublishResult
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

    override suspend fun publish(fileNames: List<String>, folderName: String?): PublishResult =
        withContext(dispatchers.io) {
            val sources = fileNames.map { name ->
                tempFileManager.exportFile(name)?.takeIf { it.isFile } ?: return@withContext failure()
            }
            if (sources.isEmpty() || (folderName == null && sources.size != 1)) return@withContext failure()

            val written = mutableListOf<DocumentSaver.Target>()
            var completed = false
            try {
                val result = if (folderName == null) {
                    publishToExportFolder(sources.single(), written)
                } else {
                    publishToNewFolder(folderName, sources, written)
                }
                completed = result is PublishResult.Success
                result
            } catch (_: IOException) {
                failure()
            } catch (_: SecurityException) {
                // Permission for the storage was revoked.
                failure()
            } catch (_: IllegalArgumentException) {
                failure()
            } finally {
                // Also runs on cancellation: nothing half-written stays in Documents.
                if (!completed) written.forEach(documentSaver::discard)
            }
        }

    override suspend fun deleteSaved(subfolder: String?, fileNames: List<String>): Boolean =
        withContext(dispatchers.io) {
            val dir = if (subfolder == null) {
                PublicPathFormatter.RELATIVE_ROOT
            } else {
                "${PublicPathFormatter.RELATIVE_ROOT}$subfolder/"
            }
            // Every file is tried, even after one of them failed.
            val failed = fileNames.count { !documentSaver.delete(dir, it) }
            if (subfolder != null) documentSaver.deleteFolderIfEmpty(dir)
            failed == 0
        }

    /** One file, directly in `Documents/JPG to PDF`, under a name no file there already has. */
    private suspend fun publishToExportFolder(
        source: File,
        written: MutableList<DocumentSaver.Target>
    ): PublishResult {
        val name = PublicPathFormatter.uniqueName(source.name) { documentSaver.hasFile(PublicPathFormatter.RELATIVE_ROOT, it) }
            ?: return failure()
        if (!writeOne(source, PublicPathFormatter.RELATIVE_ROOT, name, written)) return failure()
        return PublishResult.Success(subfolder = null, fileNames = listOf(name))
    }

    /** A new folder with a free name, holding every file under its own name. */
    private suspend fun publishToNewFolder(
        folderName: String,
        sources: List<File>,
        written: MutableList<DocumentSaver.Target>
    ): PublishResult {
        val folder = PublicPathFormatter.uniqueName(folderName) {
            documentSaver.hasEntries("${PublicPathFormatter.RELATIVE_ROOT}$it/")
        } ?: return failure()
        val dir = "${PublicPathFormatter.RELATIVE_ROOT}$folder/"
        sources.forEach { source ->
            if (!writeOne(source, dir, source.name, written)) return failure()
        }
        return PublishResult.Success(subfolder = folder, fileNames = sources.map { it.name })
    }

    /** Creates [name] in [relativeDir] and copies [source] into it. False if the system refused. */
    private suspend fun writeOne(
        source: File,
        relativeDir: String,
        name: String,
        written: MutableList<DocumentSaver.Target>
    ): Boolean {
        val mimeType = if (name.endsWith(".zip", ignoreCase = true)) MIME_ZIP else MIME_PDF
        val target = documentSaver.create(relativeDir, name, mimeType) ?: return false
        written += target
        val context = currentCoroutineContext()
        documentSaver.copy(source, target.uri) { context.ensureActive() }
        documentSaver.finish(target)
        return true
    }

    private fun failure() = PublishResult.Failure(ExportError.WRITE_FAILED)

    private fun cannotCreate() = ExportResult.Failure(ExportError.WRITE_FAILED, "Cannot create output file")

    private fun deleteQuietly(file: File) {
        try {
            file.delete()
        } catch (_: SecurityException) {
            // Nothing else to do; the cache can be cleared by the system.
        }
    }

    private companion object {
        const val MIME_PDF = "application/pdf"
        const val MIME_ZIP = "application/zip"
    }
}
