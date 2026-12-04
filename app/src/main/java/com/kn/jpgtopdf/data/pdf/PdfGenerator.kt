package com.kn.jpgtopdf.data.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import androidx.core.graphics.withClip
import androidx.core.net.toUri
import com.kn.jpgtopdf.data.image.BitmapDecoder
import com.kn.jpgtopdf.data.image.ImageDecodeException
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.RectPt
import com.kn.jpgtopdf.domain.model.fitImage
import com.kn.jpgtopdf.domain.usecase.CalculatePageLayoutUseCase
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * The single PDF engine for export and preview (spec 03 §4), built on Android's [PdfDocument].
 *
 * Blocking and CPU heavy: call from `Dispatchers.Default`. Only one large bitmap is in memory at
 * any time; it is recycled as soon as it has been drawn.
 */
class PdfGenerator(
    private val bitmapDecoder: BitmapDecoder,
    private val calculatePageLayout: CalculatePageLayoutUseCase
) {

    /**
     * Writes a PDF of the valid [images] to [outFile] (overwritten).
     *
     * - An image that cannot be read or fully decoded, even if its size was read at import, gives
     *   [ExportError.IMAGE_UNREADABLE]; running out of memory on an image gives
     *   [ExportError.OUT_OF_MEMORY]. Both are caught per image, never crash, and carry the image
     *   name in [ExportResult.Failure.detail].
     * - [outFile] is deleted on failure and on cancellation; [PdfDocument.close] is always called.
     * - Cancellation is checked after every page and rethrown as [CancellationException].
     *
     * @param dpi maximum effective resolution: `targetPx = destinationPt / 72 * dpi` (spec 02 §7).
     */
    suspend fun generate(
        images: List<ImageItem>,
        settings: PdfSettings,
        dpi: Int,
        forceOnePerPage: Boolean,
        outFile: File,
        onProgress: (page: Int, total: Int) -> Unit
    ): ExportResult {
        val layouts = calculatePageLayout(images, settings, forceOnePerPage)
        if (layouts.isEmpty()) return ExportResult.Failure(ExportError.NO_VALID_IMAGES)

        val imagesById = images.associateBy { it.id }
        val maxDpi = dpi.coerceAtLeast(1)
        // Per call, so concurrent preview and export never share a Paint.
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        val document = PdfDocument()
        var completed = false
        try {
            layouts.forEachIndexed { index, layout ->
                val pageInfo = PdfDocument.PageInfo.Builder(
                    layout.widthPt.roundToInt().coerceAtLeast(1),
                    layout.heightPt.roundToInt().coerceAtLeast(1),
                    index + 1
                ).create()
                val page = document.startPage(pageInfo)
                try {
                    val canvas = page.canvas
                    // White page background; transparent PNGs are drawn on top of it.
                    canvas.drawColor(Color.WHITE)
                    for (placed in layout.images) {
                        val image = imagesById[placed.imageId] ?: continue
                        drawImage(canvas, paint, image, placed.cell, settings.fitMode, maxDpi)
                    }
                } finally {
                    document.finishPage(page)
                }
                onProgress(index + 1, layouts.size)
                currentCoroutineContext().ensureActive()
            }

            FileOutputStream(outFile).use { document.writeTo(it) }
            completed = true
            return ExportResult.Success(
                cacheFiles = listOf(outFile.absolutePath),
                pageCount = layouts.size,
                totalBytes = outFile.length()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: ImageFailure) {
            return ExportResult.Failure(e.error, e.detail)
        } catch (_: OutOfMemoryError) {
            // Outside a single image (e.g. while writing); the page bitmaps are already released.
            return ExportResult.Failure(ExportError.OUT_OF_MEMORY)
        } catch (e: IOException) {
            return ExportResult.Failure(ExportError.WRITE_FAILED, e.message)
        } catch (e: Exception) {
            return ExportResult.Failure(ExportError.UNKNOWN, e.message)
        } finally {
            document.close()
            if (!completed) deleteQuietly(outFile)
        }
    }

    /**
     * Decodes and draws one image into [cell], clipped to the cell (needed for COVER).
     * Failures of this image are converted to [ImageFailure] here, so the two cases stay separate.
     */
    private fun drawImage(
        canvas: Canvas,
        paint: Paint,
        image: ImageItem,
        cell: RectPt,
        fitMode: FitMode,
        dpi: Int
    ) {
        val dest = fitImage(image.orientedWidth.toFloat(), image.orientedHeight.toFloat(), cell, fitMode)
        val targetW = ptToPx(dest.width, dpi)
        val targetH = ptToPx(dest.height, dpi)
        val name = image.displayName ?: image.uri

        val bitmap = try {
            bitmapDecoder.decode(image.uri.toUri(), targetW, targetH, image.totalRotation)
        } catch (_: ImageDecodeException) {
            throw ImageFailure(ExportError.IMAGE_UNREADABLE, name)
        } catch (_: OutOfMemoryError) {
            throw ImageFailure(ExportError.OUT_OF_MEMORY, name)
        }

        try {
            canvas.withClip(cell.toRectF()) {
                drawBitmap(bitmap, null, dest.toRectF(), paint)
            }
        } catch (_: OutOfMemoryError) {
            throw ImageFailure(ExportError.OUT_OF_MEMORY, name)
        } finally {
            bitmap.recycle()
        }
    }

    /** Failure of a single image, mapped to its [ExportError]. */
    private class ImageFailure(val error: ExportError, val detail: String?) : Exception()

    private companion object {
        const val POINTS_PER_INCH = 72f

        /** Pixels needed to show [pt] points at [dpi]; at least 1. */
        fun ptToPx(pt: Float, dpi: Int): Int =
            ceil(pt / POINTS_PER_INCH * dpi).toInt().coerceAtLeast(1)

        fun RectPt.toRectF() = RectF(left, top, left + width, top + height)

        fun deleteQuietly(file: File) {
            try {
                file.delete()
            } catch (_: SecurityException) {
                // The cache folder can still be cleared later.
            }
        }
    }
}
