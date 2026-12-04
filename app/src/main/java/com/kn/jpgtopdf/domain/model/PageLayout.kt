package com.kn.jpgtopdf.domain.model

/** Rectangle in PDF points (1/72 inch), origin at the page's top-left corner. */
data class RectPt(val left: Float, val top: Float, val width: Float, val height: Float)

/** Cell on a page where one image is placed. Contain/Cover fitting is done later by `fitImage`. */
data class PlacedImage(val imageId: String, val cell: RectPt)

/** One PDF page, in points. Rounding to whole points happens only in the PDF generator. */
data class PageLayout(val widthPt: Float, val heightPt: Float, val images: List<PlacedImage>)

private const val MM_PER_INCH = 25.4f
private const val POINTS_PER_INCH = 72f

/** Converts millimetres to PDF points: `mm / 25.4 * 72`. */
fun mmToPt(mm: Float): Float = mm / MM_PER_INCH * POINTS_PER_INCH
