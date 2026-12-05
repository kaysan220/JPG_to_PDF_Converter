package com.kn.jpgtopdf.data.storage

import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Writes ZIP archives with `java.util.zip.ZipOutputStream` (spec 03 §6). Blocking. */
class ZipWriter {

    /**
     * Writes [sources] into the archive [target] (overwritten); each entry is named after its file.
     * [checkCancelled] runs before every entry and may throw to stop; the stream is closed either
     * way and [target] is left as it was (the caller deletes a partial archive).
     *
     * @throws IOException if reading or writing fails, or [sources] is empty.
     */
    @Throws(IOException::class)
    fun write(target: File, sources: List<File>, checkCancelled: () -> Unit = {}) {
        if (sources.isEmpty()) throw IOException("Nothing to zip")
        ZipOutputStream(BufferedOutputStream(FileOutputStream(target))).use { zip ->
            // PDFs hold JPEG data that does not shrink, so favour speed.
            zip.setLevel(Deflater.BEST_SPEED)
            for (source in sources) {
                checkCancelled()
                zip.putNextEntry(ZipEntry(source.name))
                source.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }
}
