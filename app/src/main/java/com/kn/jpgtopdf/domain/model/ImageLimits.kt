package com.kn.jpgtopdf.domain.model

/**
 * Safety limits for the input images (D43, M9/T9.4). They keep a very large input from using up
 * memory or making the app slow; normal use stays far below them. Change the numbers here only.
 *
 * - An image over [MAX_FILE_BYTES] or [MAX_PIXELS] is marked invalid (like an unreadable image).
 * - Images beyond [MAX_IMAGES] are not added; the rest of a batch is still added.
 */
object ImageLimits {

    /** Images per project. Every image in the session counts, invalid ones included. */
    const val MAX_IMAGES = 200

    /** Size of one image file (50 MiB). Only checked when the provider reports the size. */
    const val MAX_FILE_BYTES = 50L * 1024 * 1024

    /** Pixels of one image, raw width × height (100 megapixels). */
    const val MAX_PIXELS = 100_000_000L

    /** How many more images a project with [count] images can take; never negative. */
    fun slotsLeft(count: Int): Int = (MAX_IMAGES - count).coerceAtLeast(0)

    /**
     * The first limit that [sizeBytes] and the raw dimensions break, or null if the image is within
     * the limits. An unknown [sizeBytes] is not checked. Size is checked first.
     */
    fun violation(sizeBytes: Long?, widthPx: Int, heightPx: Int): ImageLimitViolation? = when {
        sizeBytes != null && sizeBytes > MAX_FILE_BYTES -> ImageLimitViolation.FILE_SIZE
        widthPx.toLong() * heightPx.toLong() > MAX_PIXELS -> ImageLimitViolation.RESOLUTION
        else -> null
    }

    /** The limit [item] breaks, or null. Used by the UI to say why an image is invalid. */
    fun violationOf(item: ImageItem): ImageLimitViolation? =
        violation(item.sizeBytes, item.widthPx, item.heightPx)
}

/** Which [ImageLimits] an image broke. */
enum class ImageLimitViolation { FILE_SIZE, RESOLUTION }
