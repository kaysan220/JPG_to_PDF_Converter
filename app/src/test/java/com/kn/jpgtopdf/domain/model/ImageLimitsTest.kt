package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageLimitsTest {

    private val maxFile = ImageLimits.MAX_FILE_BYTES

    // --- Count ---

    @Test
    fun slotsLeft_countsDownToZero_andNeverGoesNegative() {
        assertEquals(ImageLimits.MAX_IMAGES, ImageLimits.slotsLeft(0))
        assertEquals(1, ImageLimits.slotsLeft(ImageLimits.MAX_IMAGES - 1))
        assertEquals(0, ImageLimits.slotsLeft(ImageLimits.MAX_IMAGES))
        assertEquals(0, ImageLimits.slotsLeft(ImageLimits.MAX_IMAGES + 5))
    }

    // --- File size ---

    @Test
    fun violation_fileSizeExactlyAtLimit_passes() {
        assertNull(ImageLimits.violation(maxFile, 1000, 1000))
    }

    @Test
    fun violation_fileOneByteOverLimit_isFileSize() {
        assertEquals(ImageLimitViolation.FILE_SIZE, ImageLimits.violation(maxFile + 1, 1000, 1000))
    }

    @Test
    fun violation_unknownFileSize_isNotChecked() {
        assertNull(ImageLimits.violation(null, 1000, 1000))
    }

    @Test
    fun violation_fileSizeIsCheckedBeforePixels() {
        assertEquals(
            ImageLimitViolation.FILE_SIZE,
            ImageLimits.violation(maxFile + 1, 20_000, 20_000)
        )
    }

    // --- Resolution ---

    @Test
    fun violation_pixelsExactlyAtLimit_pass() {
        // 10 000 × 10 000 = 100 megapixels.
        assertNull(ImageLimits.violation(1_000L, 10_000, 10_000))
    }

    @Test
    fun violation_onePixelOverLimit_isResolution() {
        // 10 001 × 10 000 = 100 010 000 pixels.
        assertEquals(ImageLimitViolation.RESOLUTION, ImageLimits.violation(1_000L, 10_001, 10_000))
    }

    @Test
    fun violation_hugeDimensions_areNotHiddenByIntOverflow() {
        // 65 536 × 65 536 overflows Int to 0; the product must be computed as Long.
        assertEquals(ImageLimitViolation.RESOLUTION, ImageLimits.violation(1_000L, 65_536, 65_536))
    }

    @Test
    fun violation_unknownSizeWithTooManyPixels_isResolution() {
        assertEquals(ImageLimitViolation.RESOLUTION, ImageLimits.violation(null, 12_000, 9_000))
    }

    // --- Item ---

    @Test
    fun violationOf_readsSizeAndDimensionsOfTheItem() {
        assertNull(ImageLimits.violationOf(item(sizeBytes = 2_500_000L, widthPx = 4000, heightPx = 3000)))
        assertEquals(
            ImageLimitViolation.FILE_SIZE,
            ImageLimits.violationOf(item(sizeBytes = maxFile + 1, widthPx = 4000, heightPx = 3000))
        )
        assertEquals(
            ImageLimitViolation.RESOLUTION,
            ImageLimits.violationOf(item(sizeBytes = 1_000L, widthPx = 12_000, heightPx = 10_000))
        )
    }

    private fun item(sizeBytes: Long?, widthPx: Int, heightPx: Int) = ImageItem(
        id = "id",
        uri = "content://x/1",
        displayName = "photo.jpg",
        dateTaken = null,
        widthPx = widthPx,
        heightPx = heightPx,
        sizeBytes = sizeBytes,
        mimeType = "image/jpeg",
        exifRotation = 0,
        userRotation = 0,
        isValid = true,
        isTempFile = false
    )
}
