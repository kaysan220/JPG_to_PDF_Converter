package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class FitImageTest {

    private val cell = RectPt(left = 10f, top = 20f, width = 100f, height = 100f)

    private fun assertRect(expected: RectPt, actual: RectPt) {
        assertEquals("left", expected.left, actual.left, EPS)
        assertEquals("top", expected.top, actual.top, EPS)
        assertEquals("width", expected.width, actual.width, EPS)
        assertEquals("height", expected.height, actual.height, EPS)
    }

    private fun assertCentered(cell: RectPt, r: RectPt) {
        assertEquals(cell.left + cell.width / 2f, r.left + r.width / 2f, EPS)
        assertEquals(cell.top + cell.height / 2f, r.top + r.height / 2f, EPS)
    }

    @Test
    fun contain_widerImage_fitsWidth_centeredVertically() {
        val r = fitImage(200f, 100f, cell, FitMode.CONTAIN)
        assertRect(RectPt(10f, 45f, 100f, 50f), r)
        assertCentered(cell, r)
    }

    @Test
    fun contain_tallerImage_fitsHeight_centeredHorizontally() {
        val r = fitImage(100f, 200f, cell, FitMode.CONTAIN)
        assertRect(RectPt(35f, 20f, 50f, 100f), r)
        assertCentered(cell, r)
    }

    @Test
    fun contain_sameRatio_fillsCell() {
        assertRect(cell, fitImage(4000f, 4000f, cell, FitMode.CONTAIN))
    }

    @Test
    fun cover_widerImage_fillsHeight_overflowsSides() {
        val r = fitImage(200f, 100f, cell, FitMode.COVER)
        assertRect(RectPt(-40f, 20f, 200f, 100f), r)
        assertCentered(cell, r)
    }

    @Test
    fun cover_tallerImage_fillsWidth_overflowsTopBottom() {
        val r = fitImage(100f, 200f, cell, FitMode.COVER)
        assertRect(RectPt(10f, -30f, 100f, 200f), r)
        assertCentered(cell, r)
    }

    @Test
    fun cover_sameRatio_fillsCell() {
        assertRect(cell, fitImage(30f, 30f, cell, FitMode.COVER))
    }

    @Test
    fun nonSquareCell_containAndCover_keepImageRatio() {
        val wide = RectPt(0f, 0f, 300f, 100f)
        val contain = fitImage(400f, 300f, wide, FitMode.CONTAIN)
        assertRect(RectPt(83.333f, 0f, 133.333f, 100f), contain)
        val cover = fitImage(400f, 300f, wide, FitMode.COVER)
        assertRect(RectPt(0f, -62.5f, 300f, 225f), cover)
        assertCentered(wide, contain)
        assertCentered(wide, cover)
    }

    @Test
    fun invalidImageDimensions_returnCell() {
        assertEquals(cell, fitImage(0f, 100f, cell, FitMode.CONTAIN))
        assertEquals(cell, fitImage(100f, -1f, cell, FitMode.COVER))
        assertEquals(cell, fitImage(Float.NaN, 100f, cell, FitMode.CONTAIN))
    }

    private companion object {
        const val EPS = 0.01f
    }
}
