package com.kn.jpgtopdf.domain.model

/**
 * One image in the current session.
 *
 * [uri] is stored as a String so the domain layer stays free of Android types.
 * [widthPx]/[heightPx] are the raw decoded dimensions, before any rotation.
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
    val isTempFile: Boolean    // true for camera photos stored in cache
) {
    val totalRotation: Int get() = (exifRotation + userRotation) % 360

    // Dimensions after rotation, used by the page layout.
    val orientedWidth: Int get() = if (totalRotation % 180 == 0) widthPx else heightPx
    val orientedHeight: Int get() = if (totalRotation % 180 == 0) heightPx else widthPx
}
