package com.kn.jpgtopdf.domain.model

/**
 * Non-destructive crop of one image (D28): a rectangle in normalized coordinates (0–1) on the
 * **raw** image, i.e. before EXIF and user rotation. `(0, 0)` is the top-left corner of the raw
 * pixels, `(1, 1)` the bottom-right one. The source file is never changed.
 *
 * Values from outside (UI, codecs) must go through [CropMath.sanitize] before they are stored.
 */
data class CropRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    companion object {
        /** The whole image; stored as "no crop" (`null`). */
        val FULL = CropRect(0f, 0f, 1f, 1f)
    }
}

/** Integer pixel rectangle, [right]/[bottom] exclusive. */
data class PixelRect(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}
