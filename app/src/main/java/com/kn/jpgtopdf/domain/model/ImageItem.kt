package com.kn.jpgtopdf.domain.model

/**
 * One image in the current session.
 *
 * [uri] is stored as a String so the domain layer stays free of Android types.
 * [widthPx]/[heightPx] are the raw decoded dimensions, before any rotation or crop.
 * [crop] is a non-destructive crop on the raw image (before rotation, D28); `null` = whole image.
 */
data class ImageItem(
    val id: String,            // UUID
    val uri: String,
    val displayName: String?,
    val dateTaken: Long?,      // epoch millis
    val widthPx: Int,          // raw dimensions before rotation
    val heightPx: Int,
    val sizeBytes: Long?,
    val mimeType: String?,
    val exifRotation: Int,     // 0/90/180/270
    val userRotation: Int,     // 0/90/180/270
    val isValid: Boolean,
    val isTempFile: Boolean,   // true for camera photos stored in cache
    val crop: CropRect? = null
) {
    val totalRotation: Int get() = (exifRotation + userRotation) % 360

    /** Pixel area of the raw image that is used (the crop, or the whole image). */
    val cropPixels: PixelRect get() = CropMath.toPixelRect(crop, widthPx, heightPx)

    // Dimensions after crop and rotation, used by the page layout. 0 for an image whose size is unknown.
    val orientedWidth: Int get() = if (totalRotation % 180 == 0) croppedWidth else croppedHeight
    val orientedHeight: Int get() = if (totalRotation % 180 == 0) croppedHeight else croppedWidth

    private val croppedWidth: Int get() = if (widthPx <= 0 || heightPx <= 0) widthPx else cropPixels.width
    private val croppedHeight: Int get() = if (widthPx <= 0 || heightPx <= 0) heightPx else cropPixels.height
}
