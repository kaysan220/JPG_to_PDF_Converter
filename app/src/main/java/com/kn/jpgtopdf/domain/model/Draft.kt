package com.kn.jpgtopdf.domain.model

/**
 * A project saved for later ("draft"): the images in their order, with their rotation, and
 * the PDF settings. There is at most one draft; saving a new one replaces the old one.
 *
 * Camera photos in a draft live in permanent app storage, so their [ImageItem.uri] differs
 * from the one they had in the session.
 */
data class Draft(
    val images: List<ImageItem>,
    val settings: PdfSettings
)
