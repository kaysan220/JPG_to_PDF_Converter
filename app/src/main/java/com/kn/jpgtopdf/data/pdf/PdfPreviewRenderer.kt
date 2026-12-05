package com.kn.jpgtopdf.data.pdf

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.kn.jpgtopdf.domain.repository.PreviewPage
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

/**
 * Renders one page of the preview PDF with [PdfRenderer] (spec 03 §5).
 *
 * [PdfRenderer] is not thread-safe, so every access goes through one [Mutex]. The same lock is
 * offered to the code that rewrites the preview file ([withExclusiveAccess]), so a page is never
 * read while the file is being replaced. Every call opens and closes the descriptor, renderer
 * and page; nothing stays open between calls.
 */
class PdfPreviewRenderer {

    private val mutex = Mutex()

    /** Runs [block] (e.g. writing the preview file) while no page is being rendered. Not reentrant. */
    suspend fun <T> withExclusiveAccess(block: suspend () -> T): T = mutex.withLock { block() }

    /**
     * Renders page [pageIndex] (clamped to the existing pages) of [file] on a white background,
     * scaled to fit inside [maxWidthPx] × [maxHeightPx]. Blocking: call from a background dispatcher.
     *
     * @return the page pixels, or null if the file is missing, empty, unreadable or too big for memory.
     */
    suspend fun render(file: File, pageIndex: Int, maxWidthPx: Int, maxHeightPx: Int): PreviewPage? =
        mutex.withLock { renderLocked(file, pageIndex, maxWidthPx, maxHeightPx) }

    private fun renderLocked(file: File, pageIndex: Int, maxWidthPx: Int, maxHeightPx: Int): PreviewPage? {
        if (maxWidthPx <= 0 || maxHeightPx <= 0 || !file.isFile) return null

        var descriptor: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        var page: PdfRenderer.Page? = null
        var bitmap: Bitmap? = null
        try {
            descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(descriptor)
            val pageCount = renderer.pageCount
            if (pageCount <= 0) return null
            val index = pageIndex.coerceIn(0, pageCount - 1)

            page = renderer.openPage(index)
            val pageW = page.width.toFloat() // points
            val pageH = page.height.toFloat()
            if (pageW <= 0f || pageH <= 0f) return null
            val scale = minOf(
                maxWidthPx / pageW, maxHeightPx / pageH,
                MAX_SIDE_PX / pageW, MAX_SIDE_PX / pageH
            )
            val w = (pageW * scale).roundToInt().coerceAtLeast(1)
            val h = (pageH * scale).roundToInt().coerceAtLeast(1)

            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bitmap = it }
            bmp.eraseColor(Color.WHITE) // PdfRenderer draws onto the bitmap as is.
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            val pixels = IntArray(w * h)
            bmp.getPixels(pixels, 0, w, 0, 0, w, h)
            return PreviewPage(index, pageCount, w, h, pixels)
        } catch (_: IOException) {
            // Missing or corrupt file.
            return null
        } catch (_: SecurityException) {
            // Password-protected PDF (never produced by our writer).
            return null
        } catch (_: IllegalArgumentException) {
            return null
        } catch (_: IllegalStateException) {
            return null
        } catch (_: OutOfMemoryError) {
            return null
        } finally {
            bitmap?.recycle()
            page?.close()
            if (renderer != null) {
                renderer.close() // Also closes the descriptor it owns.
            } else {
                try {
                    descriptor?.close()
                } catch (_: IOException) {
                    // Nothing else to do.
                }
            }
        }
    }

    private companion object {
        /** Upper bound for either side, against absurd view sizes. */
        const val MAX_SIDE_PX = 4096f
    }
}
