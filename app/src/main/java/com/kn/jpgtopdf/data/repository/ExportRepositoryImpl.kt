package com.kn.jpgtopdf.data.repository

import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.data.storage.TempFileManager
import com.kn.jpgtopdf.data.storage.ZipWriter
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.repository.ExportRepository
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class ExportRepositoryImpl(
    private val tempFileManager: TempFileManager,
    private val zipWriter: ZipWriter,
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

    private fun cannotCreate() = ExportResult.Failure(ExportError.WRITE_FAILED, "Cannot create output file")

    private fun deleteQuietly(file: File) {
        try {
            file.delete()
        } catch (_: SecurityException) {
            // Nothing else to do; the cache can be cleared by the system.
        }
    }
}
