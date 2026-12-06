package com.kn.jpgtopdf.data.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kn.jpgtopdf.domain.model.CropMath
import com.kn.jpgtopdf.domain.model.CropRect
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.abs

/**
 * Instrumented tests for [BitmapDecoder] with crop (T8.8a): pixel size and content of the
 * decoded crop for rotation 0/90/180/270, plus a 12 MP sample to check memory stays bounded.
 *
 * The quadrant image is 400 × 200 px: top-left red, top-right green, bottom-left blue,
 * bottom-right yellow, so the decoded colours show which raw area was used.
 */
@RunWith(AndroidJUnit4::class)
class BitmapDecoderTest {

    private lateinit var workDir: File
    private lateinit var decoder: BitmapDecoder
    private lateinit var quadrants: Uri

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        workDir = File(context.cacheDir, "bitmap_decoder_test").apply {
            deleteRecursively()
            mkdirs()
        }
        decoder = BitmapDecoder(context.contentResolver)
        quadrants = writeQuadrants(File(workDir, "quadrants.png"))
    }

    @After
    fun tearDown() {
        workDir.deleteRecursively()
    }

    @Test
    fun noCrop_fullSize_unchangedBehaviour() {
        val bmp = decoder.decode(quadrants, 400, 200, 0)
        assertEquals(400, bmp.width)
        assertEquals(200, bmp.height)
        bmp.recycle()
    }

    @Test
    fun crop_noRotation_onlyCropAreaDecoded() {
        // Right half: green on top, yellow below; 200 x 200 px.
        val bmp = decoder.decode(quadrants, 200, 200, 0, CropRect(0.5f, 0f, 1f, 1f))
        assertEquals(200, bmp.width)
        assertEquals(200, bmp.height)
        assertColor(Color.GREEN, bmp.getPixel(100, 50))
        assertColor(Color.YELLOW, bmp.getPixel(100, 150))
        bmp.recycle()
    }

    @Test
    fun crop_topLeftQuadrant_isRed() {
        val bmp = decoder.decode(quadrants, 200, 100, 0, CropRect(0f, 0f, 0.5f, 0.5f))
        assertEquals(200, bmp.width)
        assertEquals(100, bmp.height)
        assertColor(Color.RED, bmp.getPixel(10, 10))
        assertColor(Color.RED, bmp.getPixel(190, 90))
        bmp.recycle()
    }

    @Test
    fun crop_rotated90_sizeSwapped_contentRotated() {
        // Top half (400 x 100: red | green) rotated clockwise -> 100 x 400: red on top, green below.
        val bmp = decoder.decode(quadrants, 100, 400, 90, CropRect(0f, 0f, 1f, 0.5f))
        assertEquals(100, bmp.width)
        assertEquals(400, bmp.height)
        assertColor(Color.RED, bmp.getPixel(50, 100))
        assertColor(Color.GREEN, bmp.getPixel(50, 300))
        bmp.recycle()
    }

    @Test
    fun crop_rotated180_contentMirrored() {
        val bmp = decoder.decode(quadrants, 400, 100, 180, CropRect(0f, 0f, 1f, 0.5f))
        assertEquals(400, bmp.width)
        assertEquals(100, bmp.height)
        assertColor(Color.GREEN, bmp.getPixel(100, 50))
        assertColor(Color.RED, bmp.getPixel(300, 50))
        bmp.recycle()
    }

    @Test
    fun crop_rotated270_sizeSwapped_contentRotated() {
        // Top half rotated counter-clockwise -> green on top, red below.
        val bmp = decoder.decode(quadrants, 100, 400, 270, CropRect(0f, 0f, 1f, 0.5f))
        assertEquals(100, bmp.width)
        assertEquals(400, bmp.height)
        assertColor(Color.GREEN, bmp.getPixel(50, 100))
        assertColor(Color.RED, bmp.getPixel(50, 300))
        bmp.recycle()
    }

    @Test
    fun crop_fromRotatedEditorRect_matchesExpectedArea() {
        // The editor shows the image rotated 90°; the user picks the top half of what they see.
        val raw = CropMath.fromRotated(CropRect(0f, 0f, 1f, 0.5f), 90)
        // Top half of the rotated view = left half of the raw image (red over blue), rotated.
        val bmp = decoder.decode(quadrants, 200, 200, 90, raw)
        assertEquals(200, bmp.width)
        assertEquals(200, bmp.height)
        // Rotated clockwise: raw bottom-left (blue) ends up top-left, raw top-left (red) top-right.
        assertColor(Color.BLUE, bmp.getPixel(50, 100))
        assertColor(Color.RED, bmp.getPixel(150, 100))
        bmp.recycle()
    }

    @Test
    fun crop_downscaled_neverUpscaled() {
        val small = decoder.decode(quadrants, 50, 50, 0, CropRect(0f, 0f, 0.5f, 1f))
        assertTrue("downscaled to >= target", small.width in 50..100 && small.height in 50..100)
        assertEquals(1f, small.width.toFloat() / small.height, 0.05f)
        small.recycle()

        val big = decoder.decode(quadrants, 2000, 2000, 0, CropRect(0f, 0f, 0.5f, 1f))
        assertEquals(200, big.width)
        assertEquals(200, big.height)
        big.recycle()
    }

    @Test
    fun crop_12mpPhoto_onlyNeededPixels() {
        val testContext = InstrumentationRegistry.getInstrumentation().context
        val file = File(workDir, "photo.jpg")
        testContext.assets.open("sample_images/photo_01_land_12mp.jpg").use { input ->
            file.outputStream().use { input.copyTo(it) }
        }
        val uri = Uri.fromFile(file)
        // Centre quarter of a 4000 x 3000 photo: 2000 x 1500 raw px, wanted at 1000 x 750.
        val bmp = decoder.decode(uri, 1000, 750, 0, CropRect(0.25f, 0.25f, 0.75f, 0.75f))
        assertEquals(1000, bmp.width)
        assertEquals(750, bmp.height)
        bmp.recycle()

        // Full resolution crop, rotated 90: 1500 x 2000.
        val full = decoder.decode(uri, 1500, 2000, 90, CropRect(0.25f, 0.25f, 0.75f, 0.75f))
        assertEquals(1500, full.width)
        assertEquals(2000, full.height)
        full.recycle()
    }

    // ---- Helpers ----

    private fun writeQuadrants(file: File): Uri {
        val bmp = Bitmap.createBitmap(400, 200, Bitmap.Config.ARGB_8888)
        val paint = Paint()
        Canvas(bmp).apply {
            paint.color = Color.RED; drawRect(0f, 0f, 200f, 100f, paint)
            paint.color = Color.GREEN; drawRect(200f, 0f, 400f, 100f, paint)
            paint.color = Color.BLUE; drawRect(0f, 100f, 200f, 200f, paint)
            paint.color = Color.YELLOW; drawRect(200f, 100f, 400f, 200f, paint)
        }
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        return Uri.fromFile(file)
    }

    private fun assertColor(expected: Int, actual: Int) {
        val close = abs(Color.red(expected) - Color.red(actual)) < 30 &&
            abs(Color.green(expected) - Color.green(actual)) < 30 &&
            abs(Color.blue(expected) - Color.blue(actual)) < 30
        assertTrue("expected ${Integer.toHexString(expected)}, was ${Integer.toHexString(actual)}", close)
    }
}
