package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageItemTest {

    private fun item(exif: Int = 0, user: Int = 0, width: Int = 4000, height: Int = 3000) =
        ImageItem(
            id = "id",
            uri = "content://test/1",
            displayName = "a.jpg",
            dateTaken = null,
            widthPx = width,
            heightPx = height,
            sizeBytes = 1L,
            mimeType = "image/jpeg",
            exifRotation = exif,
            userRotation = user,
            isValid = true,
            isTempFile = false
        )

    @Test
    fun totalRotation_noRotation_isZero() {
        assertEquals(0, item().totalRotation)
    }

    @Test
    fun totalRotation_sumsExifAndUser() {
        assertEquals(90, item(exif = 90).totalRotation)
        assertEquals(90, item(user = 90).totalRotation)
        assertEquals(180, item(exif = 90, user = 90).totalRotation)
        assertEquals(270, item(exif = 180, user = 90).totalRotation)
    }

    @Test
    fun totalRotation_wrapsAt360() {
        assertEquals(0, item(exif = 90, user = 270).totalRotation)
        assertEquals(0, item(exif = 180, user = 180).totalRotation)
        assertEquals(180, item(exif = 270, user = 270).totalRotation)
    }

    @Test
    fun orientedSize_rotation0or180_keepsDimensions() {
        listOf(item(), item(exif = 180), item(user = 180), item(exif = 90, user = 270)).forEach {
            assertEquals(4000, it.orientedWidth)
            assertEquals(3000, it.orientedHeight)
        }
    }

    @Test
    fun orientedSize_rotation90or270_swapsDimensions() {
        listOf(item(exif = 90), item(user = 270), item(exif = 180, user = 90)).forEach {
            assertEquals(3000, it.orientedWidth)
            assertEquals(4000, it.orientedHeight)
        }
    }

    @Test
    fun orientedSize_squareImage_unchanged() {
        val square = item(exif = 90, width = 1000, height = 1000)
        assertEquals(1000, square.orientedWidth)
        assertEquals(1000, square.orientedHeight)
    }
}
