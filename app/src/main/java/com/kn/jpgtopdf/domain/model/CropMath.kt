package com.kn.jpgtopdf.domain.model

import kotlin.math.roundToInt

/**
 * Pure crop arithmetic (D28). A [CropRect] lives on the raw image; the editor shows the image
 * rotated, so rectangles are converted with [toRotated] / [fromRotated].
 */
object CropMath {

    /** Smallest crop side, as a fraction of the image side. */
    const val DEFAULT_MIN_SIZE = 0.05f

    // Values within this distance of the image edge count as the edge (float noise from the UI).
    private const val EDGE_EPS = 1e-4f

    /**
     * Orders the edges (left < right, top < bottom) and clamps them to 0–1. Non-finite values
     * → `null`.
     */
    fun normalize(left: Float, top: Float, right: Float, bottom: Float): CropRect? {
        if (!left.isFinite() || !top.isFinite() || !right.isFinite() || !bottom.isFinite()) return null
        return CropRect(
            minOf(left, right).coerceIn(0f, 1f),
            minOf(top, bottom).coerceIn(0f, 1f),
            maxOf(left, right).coerceIn(0f, 1f),
            maxOf(top, bottom).coerceIn(0f, 1f)
        )
    }

    /**
     * Keeps [rect] inside the image and at least [minSize] wide and high. A side that is too
     * small grows around its centre and is shifted back inside the image if it would stick out.
     */
    fun clamp(rect: CropRect, minSize: Float = DEFAULT_MIN_SIZE): CropRect {
        val n = normalize(rect.left, rect.top, rect.right, rect.bottom) ?: return CropRect.FULL
        val min = minSize.coerceIn(0f, 1f)
        val (left, right) = clampSpan(n.left, n.right, min)
        val (top, bottom) = clampSpan(n.top, n.bottom, min)
        return CropRect(left, top, right, bottom)
    }

    private fun clampSpan(start: Float, end: Float, min: Float): Pair<Float, Float> {
        if (end - start >= min) return start to end
        val center = (start + end) / 2f
        val s = (center - min / 2f).coerceIn(0f, 1f - min)
        return s to s + min
    }

    /** True if [rect] covers (practically) the whole image. */
    fun isFull(rect: CropRect): Boolean =
        rect.left <= EDGE_EPS && rect.top <= EDGE_EPS && rect.right >= 1f - EDGE_EPS && rect.bottom >= 1f - EDGE_EPS

    /**
     * The value to store for a crop coming from outside: normalized, clamped to [minSize], and
     * `null` for "no crop" (null, non-finite or the whole image).
     */
    fun sanitize(rect: CropRect?, minSize: Float = DEFAULT_MIN_SIZE): CropRect? {
        if (rect == null) return null
        val n = normalize(rect.left, rect.top, rect.right, rect.bottom) ?: return null
        val c = clamp(n, minSize)
        return if (isFull(c)) null else c
    }

    /**
     * Maps [rect] from raw image coordinates to coordinates on the image rotated [degrees]
     * clockwise (0/90/180/270; other values snap to the nearest right angle).
     */
    fun toRotated(rect: CropRect, degrees: Int): CropRect = when (normalizeRotation(degrees)) {
        90 -> CropRect(1f - rect.bottom, rect.left, 1f - rect.top, rect.right)
        180 -> CropRect(1f - rect.right, 1f - rect.bottom, 1f - rect.left, 1f - rect.top)
        270 -> CropRect(rect.top, 1f - rect.right, rect.bottom, 1f - rect.left)
        else -> rect
    }

    /** Inverse of [toRotated]: from the rotated image back to raw image coordinates. */
    fun fromRotated(rect: CropRect, degrees: Int): CropRect =
        toRotated(rect, 360 - normalizeRotation(degrees))

    /**
     * Pixel rectangle of [crop] on a raw image of [width] × [height] px; the whole image for
     * `null`. Always inside the image and at least 1 × 1 px. The page layout and the decoder
     * both use this, so page proportions and decoded pixels always match.
     */
    fun toPixelRect(crop: CropRect?, width: Int, height: Int): PixelRect {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        if (crop == null) return PixelRect(0, 0, w, h)
        val left = (crop.left * w).roundToInt().coerceIn(0, w - 1)
        val top = (crop.top * h).roundToInt().coerceIn(0, h - 1)
        val right = (crop.right * w).roundToInt().coerceIn(left + 1, w)
        val bottom = (crop.bottom * h).roundToInt().coerceIn(top + 1, h)
        return PixelRect(left, top, right, bottom)
    }

    /** Clockwise rotation snapped to 0/90/180/270. */
    fun normalizeRotation(degrees: Int): Int {
        val r = ((degrees % 360) + 360) % 360
        return ((r + 45) / 90 % 4) * 90
    }
}
