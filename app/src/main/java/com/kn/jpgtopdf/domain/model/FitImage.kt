package com.kn.jpgtopdf.domain.model

/**
 * Destination rectangle of an image of [imgW] × [imgH] (dimensions **after rotation**, any unit)
 * placed inside [cell], centred in the cell.
 *
 * - [FitMode.CONTAIN]: scale = `min(cellW / imgW, cellH / imgH)`; the whole image is visible.
 * - [FitMode.COVER]: scale = `max(cellW / imgW, cellH / imgH)`; the cell is filled and the result
 *   may extend beyond the cell, so the PDF generator must `clipRect` to [cell].
 *
 * Non-positive image dimensions cannot be scaled; the cell itself is returned.
 */
fun fitImage(imgW: Float, imgH: Float, cell: RectPt, mode: FitMode): RectPt {
    if (!(imgW > 0f && imgH > 0f)) return cell
    val scaleX = cell.width / imgW
    val scaleY = cell.height / imgH
    val scale = when (mode) {
        FitMode.CONTAIN -> minOf(scaleX, scaleY)
        FitMode.COVER -> maxOf(scaleX, scaleY)
    }
    val width = imgW * scale
    val height = imgH * scale
    return RectPt(
        left = cell.left + (cell.width - width) / 2f,
        top = cell.top + (cell.height - height) / 2f,
        width = width,
        height = height
    )
}
