package com.kn.jpgtopdf.data.image

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Thrown when an image cannot be read or decoded (missing file, revoked permission, corrupt or
 * unsupported data). It is deliberately separate from [OutOfMemoryError], which is never caught
 * here, so the caller can tell "unreadable image" apart from "not enough memory".
 */
class ImageDecodeException(
    val uri: Uri,
    message: String,
    cause: Throwable? = null
) : Exception("$message: $uri", cause)

/**
 * Decodes an image into a memory-friendly [Bitmap] for drawing onto a PDF page (spec 03 §4).
 *
 * Blocking: call from a background dispatcher. Only one large bitmap is alive at the end of
 * [decode]; every intermediate bitmap is recycled immediately.
 */
class BitmapDecoder(private val contentResolver: ContentResolver) {

    /**
     * Decodes [uri] so that the result, **after** applying [rotation], is at least as large as
     * [targetW] × [targetH] where possible, but never larger than needed and never upscaled.
     *
     * @param targetW target width in pixels, in the final (rotated) orientation.
     * @param targetH target height in pixels, in the final (rotated) orientation.
     * @param rotation clockwise rotation in degrees (0/90/180/270), e.g. `ImageItem.totalRotation`.
     * @throws ImageDecodeException if the image cannot be read or decoded.
     * @throws OutOfMemoryError propagated as-is so the caller can report it separately.
     */
    fun decode(uri: Uri, targetW: Int, targetH: Int, rotation: Int): Bitmap {
        val degrees = normalizeRotation(rotation)
        val reqW = targetW.coerceAtLeast(1)
        val reqH = targetH.coerceAtLeast(1)

        // Targets are given in the final orientation; the raw bitmap is still unrotated.
        val swap = degrees % 180 != 0
        val rawReqW = if (swap) reqH else reqW
        val rawReqH = if (swap) reqW else reqH

        // 1. Bounds only.
        val (srcW, srcH) = readBounds(uri)

        // 2-3. Subsampled decode in ARGB_8888.
        val sampleSize = calculateInSampleSize(srcW, srcH, rawReqW, rawReqH)
        val decoded = decodeSampled(uri, sampleSize)

        // 4-5. Downscale (never upscale) and rotate in a single Matrix pass.
        return scaleAndRotate(decoded, rawReqW, rawReqH, degrees)
    }

    private fun readBounds(uri: Uri): Pair<Int, Int> {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
        if (options.outWidth <= 0 || options.outHeight <= 0) {
            throw ImageDecodeException(uri, "Cannot read image bounds")
        }
        return options.outWidth to options.outHeight
    }

    private fun decodeSampled(uri: Uri, sampleSize: Int): Bitmap {
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = try {
            openStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
        } catch (e: ImageDecodeException) {
            throw e
        } catch (e: Exception) {
            throw ImageDecodeException(uri, "Cannot decode image", e)
        }
        return bitmap ?: throw ImageDecodeException(uri, "Image data is not decodable")
    }

    private fun openStream(uri: Uri) = try {
        contentResolver.openInputStream(uri)
            ?: throw ImageDecodeException(uri, "Cannot open image stream")
    } catch (e: ImageDecodeException) {
        throw e
    } catch (e: Exception) {
        // FileNotFoundException, SecurityException (revoked permission), etc.
        throw ImageDecodeException(uri, "Cannot open image stream", e)
    }

    private fun scaleAndRotate(source: Bitmap, reqW: Int, reqH: Int, degrees: Int): Bitmap {
        // Keep both sides >= the target (aspect ratio of source and target are normally equal),
        // and only ever shrink.
        val scale = max(reqW.toFloat() / source.width, reqH.toFloat() / source.height)
        val needsScale = scale < 1f &&
            ((source.width * scale).roundToInt() < source.width ||
                (source.height * scale).roundToInt() < source.height)

        if (!needsScale && degrees == 0) return source

        val matrix = Matrix().apply {
            if (needsScale) postScale(scale, scale)
            if (degrees != 0) postRotate(degrees.toFloat())
        }
        val result = try {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } catch (e: OutOfMemoryError) {
            source.recycle()
            throw e
        }
        if (result !== source) source.recycle()
        return result
    }

    companion object {
        /**
         * Largest power-of-two sample size whose result is still >= the requested size on both
         * sides. Returns 1 if the source is already at or below the target.
         */
        internal fun calculateInSampleSize(srcW: Int, srcH: Int, reqW: Int, reqH: Int): Int {
            var sampleSize = 1
            while (srcW / (sampleSize * 2) >= reqW && srcH / (sampleSize * 2) >= reqH) {
                sampleSize *= 2
            }
            return sampleSize
        }

        internal fun normalizeRotation(rotation: Int): Int {
            val r = ((rotation % 360) + 360) % 360
            // Only right angles are supported; snap anything else to the nearest one.
            return ((r + 45) / 90 % 4) * 90
        }
    }
}
