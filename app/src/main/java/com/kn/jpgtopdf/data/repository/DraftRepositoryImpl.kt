package com.kn.jpgtopdf.data.repository

import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.domain.model.Draft
import com.kn.jpgtopdf.domain.model.DraftCodec
import com.kn.jpgtopdf.domain.repository.DraftRepository
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Stores the draft as `<draftDir>/draft.json`. The file is written to `draft.json.tmp` first
 * and then renamed over the old one, so a crash never leaves a half-written draft; a corrupt
 * or unreadable file simply counts as "no draft".
 *
 * Camera photos of the draft live in `<draftDir>/photos/`, managed by `TempFileManager`.
 */
class DraftRepositoryImpl(
    private val draftDir: File,
    private val dispatchers: DispatcherProvider
) : DraftRepository {

    private val draftFile get() = File(draftDir, FILE_NAME)
    private val tempFile get() = File(draftDir, "$FILE_NAME.tmp")

    override suspend fun load(): Draft? = withContext(dispatchers.io) {
        try {
            val file = draftFile
            if (file.isFile) DraftCodec.decode(file.readText(Charsets.UTF_8)) else null
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    override suspend fun save(draft: Draft): Boolean = withContext(dispatchers.io) {
        try {
            if (!draftDir.isDirectory && !draftDir.mkdirs()) return@withContext false
            val tmp = tempFile
            tmp.writeText(DraftCodec.encode(draft), Charsets.UTF_8)
            try {
                Files.move(
                    tmp.toPath(), draftFile.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(tmp.toPath(), draftFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
            true
        } catch (_: IOException) {
            tempFile.delete()
            false
        } catch (_: SecurityException) {
            false
        }
    }

    override suspend fun clear() = withContext(dispatchers.io) {
        try {
            draftFile.delete()
            tempFile.delete()
        } catch (_: SecurityException) {
            // Nothing else to do.
        }
        Unit
    }

    private companion object {
        const val FILE_NAME = "draft.json"
    }
}
