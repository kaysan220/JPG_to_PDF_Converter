package com.kn.jpgtopdf.data.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.core.graphics.createBitmap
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
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * The single PDF engine for export and preview (spec 03 §4). Images are stored as JPEG through
 * [JpegPdfWriter] (D26).
 *
 * Blocking and CPU heavy: call from `Dispatchers.Default`. Only one large bitmap and one JPEG
 * buffer are in memory at any time; the bitmap is recycled as soon as it has been compressed and
 * the JPEG bytes are streamed straight to the file.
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
     * - [outFile] is deleted on failure and on cancellation; the file stream is always closed.
     * - Cancellation is checked after every page and rethrown as [CancellationException].
     *
     * @param maxDpi maximum effective resolution: `targetPx = destinationPt / 72 * maxDpi`
     *   (spec 02 §7).
     * @param jpegQuality JPEG quality 0–100 for every image (spec 02 §7).
     */
    suspend fun generate(
        images: List<ImageItem>,
        settings: PdfSettings,
        maxDpi: Int,
        jpegQuality: Int,
        forceOnePerPage: Boolean,
        outFile: File,
        onProgress: (page: Int, total: Int) -> Unit
    ): ExportResult {
        val layouts = calculatePageLayout(images, settings, forceOnePerPage)
        if (layouts.isEmpty()) return ExportResult.Failure(ExportError.NO_VALID_IMAGES)

        val imagesById = images.associateBy { it.id }
        val dpi = maxDpi.coerceAtLeast(1)
        val quality = jpegQuality.coerceIn(0, 100)
        // Per call, so concurrent preview and export never share a buffer; reused for all images.
        val jpegBuffer = JpegBuffer()
        var completed = false
        try {
            JpegPdfWriter(FileOutputStream(outFile)).use { writer ->
                layouts.forEachIndexed { index, layout ->
                    // Page sizes are rounded to whole points (as before D26); the page is white.
                    writer.beginPage(
                        layout.widthPt.roundToInt().coerceAtLeast(1),
                        layout.heightPt.roundToInt().coerceAtLeast(1)
                    )
                    for (placed in layout.images) {
                        val image = imagesById[placed.imageId] ?: continue
                        drawImage(writer, jpegBuffer, image, placed.cell, settings.fitMode, dpi, quality)
                    }
                    writer.endPage()
                    onProgress(index + 1, layouts.size)
                    currentCoroutineContext().ensureActive()
                }
                writer.finish()
            }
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
            // Outside a single image (e.g. while writing); the image bitmap is already released.
            return ExportResult.Failure(ExportError.OUT_OF_MEMORY)
        } catch (e: IOException) {
            return ExportResult.Failure(ExportError.WRITE_FAILED, e.message)
        } catch (e: Exception) {
            return ExportResult.Failure(ExportError.UNKNOWN, e.message)
        } finally {
            if (!completed) deleteQuietly(outFile)
        }
    }

    /**
     * Decodes one image, flattens it onto white, compresses it to JPEG and draws it into [cell],
     * clipped to the cell (needed for COVER). Decode/memory failures of this image are converted
     * to [ImageFailure] here, so the two cases stay separate; write errors propagate as-is.
     */
    private fun drawImage(
        writer: JpegPdfWriter,
        jpegBuffer: JpegBuffer,
        image: ImageItem,
        cell: RectPt,
        fitMode: FitMode,
        dpi: Int,
        quality: Int
    ) {
        val dest = fitImage(image.orientedWidth.toFloat(), image.orientedHeight.toFloat(), cell, fitMode)
        val targetW = ptToPx(dest.width, dpi)
        val targetH = ptToPx(dest.height, dpi)
        val name = image.displayName ?: image.uri

        var bitmap = try {
            // orientedWidth/Height already account for the crop, so dest has the crop's proportions.
            bitmapDecoder.decode(image.uri.toUri(), targetW, targetH, image.totalRotation, image.crop)
        } catch (_: ImageDecodeException) {
            throw ImageFailure(ExportError.IMAGE_UNREADABLE, name)
        } catch (_: OutOfMemoryError) {
            throw ImageFailure(ExportError.OUT_OF_MEMORY, name)
        }

        val pixelW: Int
        val pixelH: Int
        try {
            // JPEG has no alpha: transparent areas must become white, not black (spec 02 §7).
            bitmap = flattenOntoWhite(bitmap)
            pixelW = bitmap.width
            pixelH = bitmap.height
            jpegBuffer.reset()
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, jpegBuffer)) {
                throw ImageFailure(ExportError.UNKNOWN, name)
            }
        } catch (_: OutOfMemoryError) {
            throw ImageFailure(ExportError.OUT_OF_MEMORY, name)
        } finally {
            bitmap.recycle()
        }

        writer.drawJpeg(jpegBuffer.bytes(), jpegBuffer.size(), pixelW, pixelH, dest, cell)
    }

    /**
     * Returns an opaque version of [source] composited over white. Opaque bitmaps are returned
     * unchanged; otherwise [source] is recycled and a new bitmap is returned.
     */
    private fun flattenOntoWhite(source: Bitmap): Bitmap {
        if (!source.hasAlpha()) return source
        val result = try {
            createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        } catch (e: OutOfMemoryError) {
            source.recycle()
            throw e
        }
        Canvas(result).apply {
            drawColor(Color.WHITE)
            drawBitmap(source, 0f, 0f, null)
        }
        source.recycle()
        return result
    }

    /** Reusable JPEG output buffer whose bytes can be read without copying. */
    private class JpegBuffer : ByteArrayOutputStream(INITIAL_JPEG_BUFFER) {
        fun bytes(): ByteArray = buf
    }

    /** Failure of a single image, mapped to its [ExportError]. */
    private class ImageFailure(val error: ExportError, val detail: String?) : Exception()

    private companion object {
        const val POINTS_PER_INCH = 72f
        const val INITIAL_JPEG_BUFFER = 512 * 1024

        /** Pixels needed to show [pt] points at [dpi]; at least 1. */
        fun ptToPx(pt: Float, dpi: Int): Int =
            ceil(pt / POINTS_PER_INCH * dpi).toInt().coerceAtLeast(1)

        fun deleteQuietly(file: File) {
            try {
                file.delete()
            } catch (_: SecurityException) {
                // The cache folder can still be cleared later.
            }
        }
    }
}
