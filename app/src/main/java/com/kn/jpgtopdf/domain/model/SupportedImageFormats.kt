package com.kn.jpgtopdf.domain.model

/**
 * Image formats the app accepts (spec 03 §1). Single source of truth for both the
 * file picker filter (UI) and metadata validation (data).
 */
object SupportedImageFormats {

    val MIME_TYPES: Set<String> = setOf("image/jpeg", "image/png", "image/webp")

    fun isSupported(mimeType: String?): Boolean = mimeType in MIME_TYPES
}
