package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CropMathTest {

    private fun assertRect(expected: CropRect, actual: CropRect?) {
        requireNotNull(actual) { "expected $expected, was null" }
        assertEquals("left", expected.left, actual.left, EPS)
        assertEquals("top", expected.top, actual.top, EPS)
        assertEquals("right", expected.right, actual.right, EPS)
        assertEquals("bottom", expected.bottom, actual.bottom, EPS)
    }

    // ---- normalize ----

    @Test
    fun normalize_ordersEdges() {
        assertRect(CropRect(0.2f, 0.1f, 0.8f, 0.9f), CropMath.normalize(0.8f, 0.9f, 0.2f, 0.1f))
    }

    @Test
    fun normalize_clampsToUnitSquare() {
        assertRect(CropRect(0f, 0f, 1f, 1f), CropMath.normalize(-0.5f, -1f, 1.5f, 2f))
    }

    @Test
    fun normalize_nonFinite_isNull() {
        assertNull(CropMath.normalize(Float.NaN, 0f, 1f, 1f))
        assertNull(CropMath.normalize(0f, 0f, Float.POSITIVE_INFINITY, 1f))
    }

    // ---- clamp & minimum size ----

    @Test
    fun clamp_bigEnough_unchanged() {
        val rect = CropRect(0.1f, 0.2f, 0.6f, 0.7f)
        assertEquals(rect, CropMath.clamp(rect))
    }

    @Test
    fun clamp_tooSmall_growsAroundCentre() {
        assertRect(CropRect(0.475f, 0.375f, 0.525f, 0.625f), CropMath.clamp(CropRect(0.5f, 0.375f, 0.5f, 0.625f)))
    }

    @Test
    fun clamp_tooSmallAtEdge_staysInside() {
        assertRect(CropRect(0.95f, 0f, 1f, 0.05f), CropMath.clamp(CropRect(0.99f, 0f, 1f, 0.01f)))
        assertRect(CropRect(0f, 0.9f, 0.1f, 1f), CropMath.clamp(CropRect(0f, 1f, 0f, 1f), minSize = 0.1f))
    }

    @Test
    fun clamp_outsideImage_clamped() {
        assertRect(CropRect(0f, 0f, 1f, 0.5f), CropMath.clamp(CropRect(-0.2f, -0.1f, 1.3f, 0.5f)))
    }

    // ---- sanitize & isFull ----

    @Test
    fun sanitize_fullOrNullOrNaN_isNull() {
        assertNull(CropMath.sanitize(null))
        assertNull(CropMath.sanitize(CropRect.FULL))
        assertNull(CropMath.sanitize(CropRect(-0.1f, 0f, 1.2f, 1f)))
        assertNull(CropMath.sanitize(CropRect(0.00001f, 0f, 0.99999f, 1f)))
        assertNull(CropMath.sanitize(CropRect(Float.NaN, 0f, 1f, 1f)))
    }

    @Test
    fun sanitize_validCrop_normalizedAndClamped() {
        assertRect(CropRect(0.2f, 0.3f, 0.7f, 0.9f), CropMath.sanitize(CropRect(0.7f, 0.9f, 0.2f, 0.3f)))
        assertRect(CropRect(0.475f, 0f, 0.525f, 1f), CropMath.sanitize(CropRect(0.5f, 0f, 0.5f, 1f)))
    }

    @Test
    fun isFull() {
        assertTrue(CropMath.isFull(CropRect.FULL))
        assertFalse(CropMath.isFull(CropRect(0f, 0f, 1f, 0.99f)))
    }

    // ---- rotation mapping ----

    // A crop in the top-left area of the raw image: x 0.1..0.4, y 0.2..0.5.
    private val raw = CropRect(0.1f, 0.2f, 0.4f, 0.5f)

    @Test
    fun toRotated_0_unchanged() {
        assertRect(raw, CropMath.toRotated(raw, 0))
    }

    @Test
    fun toRotated_90_topLeftGoesToTopRight() {
        // Rotating clockwise puts the raw left edge at the top and the raw top at the right.
        assertRect(CropRect(0.5f, 0.1f, 0.8f, 0.4f), CropMath.toRotated(raw, 90))
    }

    @Test
    fun toRotated_180_mirroredBothWays() {
        assertRect(CropRect(0.6f, 0.5f, 0.9f, 0.8f), CropMath.toRotated(raw, 180))
    }

    @Test
    fun toRotated_270_topLeftGoesToBottomLeft() {
        assertRect(CropRect(0.2f, 0.6f, 0.5f, 0.9f), CropMath.toRotated(raw, 270))
    }

    @Test
    fun fromRotated_isInverseOfToRotated_forEveryAngle() {
        for (degrees in listOf(0, 90, 180, 270, 360, -90, 450)) {
            assertRect(raw, CropMath.fromRotated(CropMath.toRotated(raw, degrees), degrees))
        }
    }

    @Test
    fun toRotated_90_swapsWidthAndHeight() {
        val wide = CropRect(0f, 0f, 0.8f, 0.2f)
        val r = CropMath.toRotated(wide, 90)
        assertEquals(0.2f, r.width, EPS)
        assertEquals(0.8f, r.height, EPS)
    }

    @Test
    fun toRotated_fourTimes90_backToStart() {
        var r = raw
        repeat(4) { r = CropMath.toRotated(r, 90) }
        assertRect(raw, r)
    }

    // ---- pixel rectangle ----

    @Test
    fun toPixelRect_nullIsWholeImage() {
        assertEquals(PixelRect(0, 0, 4000, 3000), CropMath.toPixelRect(null, 4000, 3000))
    }

    @Test
    fun toPixelRect_scalesAndRounds() {
        assertEquals(PixelRect(400, 600, 1600, 1500), CropMath.toPixelRect(raw, 4000, 3000))
    }

    @Test
    fun toPixelRect_atLeastOnePixel_andInside() {
        val tiny = CropRect(1f, 1f, 1f, 1f)
        val r = CropMath.toPixelRect(tiny, 10, 10)
        assertEquals(PixelRect(9, 9, 10, 10), r)
    }

    @Test
    fun normalizeRotation_snapsToRightAngles() {
        assertEquals(0, CropMath.normalizeRotation(360))
        assertEquals(270, CropMath.normalizeRotation(-90))
        assertEquals(90, CropMath.normalizeRotation(100))
    }

    private companion object {
        const val EPS = 1e-5f
    }
}
