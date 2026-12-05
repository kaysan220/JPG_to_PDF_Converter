package com.kn.jpgtopdf.data.pdf

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kn.jpgtopdf.data.image.BitmapDecoder
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PaperType
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.mmToPt
import com.kn.jpgtopdf.domain.usecase.CalculatePageLayoutUseCase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Instrumented tests for [PdfGenerator] (spec 05 §3, task T3.5).
 *
 * The sample images live in `androidTest/assets/sample_images` (10 JPEG photos, five of them
 * >= 12 MP, plus 2 PNGs, one of them transparent). They are copied to the app cache and passed
 * as `file://` URIs. Page count and size are read back with [PdfRenderer] (sizes in points).
 *
 * File sizes per quality are written to logcat with tag [TAG].
 */
@RunWith(AndroidJUnit4::class)
class PdfGeneratorTest {

    private lateinit var context: Context
    private lateinit var workDir: File
    private lateinit var generator: PdfGenerator
    private lateinit var allImages: List<ImageItem>

    private val photos get() = allImages.filter { it.mimeType == "image/jpeg" }

    @Before
    fun setUp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        context = instrumentation.targetContext
        workDir = File(context.cacheDir, "pdf_generator_test").apply {
            deleteRecursively()
            mkdirs()
        }
        generator = PdfGenerator(BitmapDecoder(context.contentResolver), CalculatePageLayoutUseCase())
        allImages = copySampleImages(instrumentation.context, File(workDir, "images"))
        assertTrue("need >= 10 sample images", allImages.size >= 10)
    }

    @After
    fun tearDown() {
        workDir.deleteRecursively()
    }

    // ---- Page count & page size ----

    @Test
    fun onePerPage_a4Portrait_onePageEachA4() {
        val settings = PdfSettings(orientation = Orientation.PORTRAIT, layout = LayoutPreset.ONE)
        val pages = generateAndRead(allImages, settings)

        assertEquals(allImages.size, pages.size)
        pages.forEach { assertPageSize(A4_SHORT, A4_LONG, it) }
    }

    @Test
    fun twoPerPage_a4Portrait_halfThePagesRoundedUp() {
        val settings = PdfSettings(orientation = Orientation.PORTRAIT, layout = LayoutPreset.TWO)
        val pages = generateAndRead(allImages, settings)

        assertEquals(ceilDiv(allImages.size, 2), pages.size)
        pages.forEach { assertPageSize(A4_SHORT, A4_LONG, it) }
    }

    @Test
    fun fourPerPage_a4Landscape_quarterThePagesRoundedUp() {
        val settings = PdfSettings(orientation = Orientation.LANDSCAPE, layout = LayoutPreset.FOUR)
        val pages = generateAndRead(allImages, settings)

        assertEquals(ceilDiv(allImages.size, 4), pages.size)
        pages.forEach { assertPageSize(A4_LONG, A4_SHORT, it) }
    }

    @Test
    fun onePerPage_auto_pageOrientationFollowsImage() {
        val settings = PdfSettings(orientation = Orientation.AUTO, layout = LayoutPreset.ONE)
        val pages = generateAndRead(allImages, settings)

        assertEquals(allImages.size, pages.size)
        allImages.zip(pages).forEach { (image, page) ->
            if (image.orientedWidth > image.orientedHeight) {
                assertPageSize(A4_LONG, A4_SHORT, page, image.displayName)
            } else {
                assertPageSize(A4_SHORT, A4_LONG, page, image.displayName)
            }
        }
    }

    @Test
    fun forceOnePerPage_overridesFourPerPage() {
        val settings = PdfSettings(orientation = Orientation.PORTRAIT, layout = LayoutPreset.FOUR)
        val pages = generateAndRead(allImages, settings, forceOnePerPage = true)

        assertEquals(allImages.size, pages.size)
    }

    @Test
    fun otherPaper_letterLandscape_pageSizeMatches() {
        val settings = PdfSettings(
            pageSize = PageSize.Preset(PaperType.LETTER),
            orientation = Orientation.LANDSCAPE,
            layout = LayoutPreset.TWO
        )
        val pages = generateAndRead(allImages, settings)

        assertEquals(ceilDiv(allImages.size, 2), pages.size)
        pages.forEach { assertPageSize(mmToPt(279.4f), mmToPt(215.9f), it) }
    }

    @Test
    fun fitToImage_pageFollowsImageRatio_longSide297mmPlusMargins() {
        // Layout FOUR and LANDSCAPE must both be ignored for Fit to image.
        val settings = PdfSettings(
            pageSize = PageSize.FitToImage,
            orientation = Orientation.LANDSCAPE,
            layout = LayoutPreset.FOUR,
            marginPreset = MarginPreset.NORMAL
        )
        val pages = generateAndRead(allImages, settings)

        assertEquals(allImages.size, pages.size)
        val longPt = mmToPt(297f)
        val marginPt = mmToPt(10f)
        allImages.zip(pages).forEach { (image, page) ->
            val w = image.orientedWidth.toFloat()
            val h = image.orientedHeight.toFloat()
            val areaW = if (w >= h) longPt else longPt * w / h
            val areaH = if (w >= h) longPt * h / w else longPt
            assertPageSize(areaW + 2 * marginPt, areaH + 2 * marginPt, page, image.displayName)
        }
    }

    @Test
    fun fitToImage_rotatedImage_usesSwappedDimensions() {
        val landscape = allImages.first { it.displayName == "photo_01_land_12mp.jpg" }
        val rotated = landscape.copy(userRotation = 90)
        val settings = PdfSettings(pageSize = PageSize.FitToImage, marginPreset = MarginPreset.NONE)
        val pages = generateAndRead(listOf(rotated), settings)

        // 4000x3000 rotated 90° -> 3000x4000 portrait: 222.75 x 297 mm.
        assertEquals(1, pages.size)
        assertPageSize(mmToPt(297f) * 3f / 4f, mmToPt(297f), pages[0])
    }

    // ---- Errors ----

    @Test
    fun missingImage_imageUnreadable_noFileLeft() {
        val missing = allImages.first().copy(
            id = "missing",
            uri = Uri.fromFile(File(workDir, "does_not_exist.jpg")).toString(),
            displayName = "does_not_exist.jpg"
        )
        val out = File(workDir, "missing.pdf")
        val result = runBlocking {
            generator.generate(allImages.take(2) + missing, PdfSettings(), 150, false, out) { _, _ -> }
        }

        assertEquals(ExportResult.Failure(ExportError.IMAGE_UNREADABLE, "does_not_exist.jpg"), result)
        assertFalse("partial PDF must be deleted", out.exists())
    }

    @Test
    fun noValidImages_failure() {
        val invalid = allImages.map { it.copy(isValid = false) }
        val out = File(workDir, "none.pdf")
        val result = runBlocking {
            generator.generate(invalid, PdfSettings(), 150, false, out) { _, _ -> }
        }

        assertEquals(ExportResult.Failure(ExportError.NO_VALID_IMAGES), result)
        assertFalse(out.exists())
    }

    // ---- File size per quality (spec 02 §7) ----

    @Test
    fun fileSizePerQuality_tenPhotos_defaultSettings() {
        val images = photos
        assertEquals(10, images.size)
        val settings = PdfSettings() // A4, AUTO, 1 per page, NORMAL margins, CONTAIN

        val sizes = QUALITIES.map { (name, dpi) ->
            val out = File(workDir, "quality_$name.pdf")
            val start = SystemClock.elapsedRealtime()
            val result = runBlocking { generator.generate(images, settings, dpi, false, out) { _, _ -> } }
            val millis = SystemClock.elapsedRealtime() - start

            assertTrue("$name: $result", result is ExportResult.Success)
            result as ExportResult.Success
            assertEquals(images.size, result.pageCount)
            assertEquals(out.length(), result.totalBytes)
            assertEquals(images.size, readPages(out).size)
            Log.i(
                TAG,
                String.format(
                    Locale.US, "quality=%s dpi=%d pages=%d bytes=%d (%.2f MB) time=%d ms",
                    name, dpi, result.pageCount, result.totalBytes, result.totalBytes / MB, millis
                )
            )
            out.delete()
            result.totalBytes
        }

        val sourceBytes = images.sumOf { it.sizeBytes ?: 0L }
        Log.i(TAG, String.format(Locale.US, "source jpeg total bytes=%d (%.2f MB)", sourceBytes, sourceBytes / MB))
        assertTrue("HIGH > BALANCED: $sizes", sizes[0] > sizes[1])
        assertTrue("BALANCED > SMALL: $sizes", sizes[1] > sizes[2])
    }

    @Test
    fun fileSizePerQuality_allSamplesIncludingPng_fourPerPage() {
        val settings = PdfSettings(layout = LayoutPreset.FOUR)
        QUALITIES.forEach { (name, dpi) ->
            val out = File(workDir, "quality4_$name.pdf")
            val result = runBlocking { generator.generate(allImages, settings, dpi, false, out) { _, _ -> } }
            assertTrue("$name: $result", result is ExportResult.Success)
            result as ExportResult.Success
            Log.i(
                TAG,
                String.format(
                    Locale.US, "4/page all=%d quality=%s dpi=%d pages=%d bytes=%d (%.2f MB)",
                    allImages.size, name, dpi, result.pageCount, result.totalBytes, result.totalBytes / MB
                )
            )
            out.delete()
        }
    }

    // ---- Helpers ----

    private fun generateAndRead(
        images: List<ImageItem>,
        settings: PdfSettings,
        forceOnePerPage: Boolean = false,
        dpi: Int = PREVIEW_DPI
    ): List<PageSizePt> {
        val out = File(workDir, "out.pdf")
        var lastProgress = 0 to 0
        val result = runBlocking {
            generator.generate(images, settings, dpi, forceOnePerPage, out) { page, total ->
                lastProgress = page to total
            }
        }
        assertTrue("generate failed: $result", result is ExportResult.Success)
        result as ExportResult.Success
        assertEquals(listOf(out.absolutePath), result.cacheFiles)

        val pages = readPages(out)
        assertEquals(pages.size, result.pageCount)
        assertEquals(pages.size to pages.size, lastProgress)
        out.delete()
        return pages
    }

    private fun readPages(file: File): List<PageSizePt> =
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
            PdfRenderer(fd).use { renderer ->
                (0 until renderer.pageCount).map { index ->
                    renderer.openPage(index).use { PageSizePt(it.width, it.height) }
                }
            }
        }

    /** The generator rounds page sizes to whole points, so compare with the rounded value. */
    private fun assertPageSize(expectedW: Float, expectedH: Float, actual: PageSizePt, label: String? = null) {
        val msg = "page size ${label.orEmpty()} expected ${expectedW}x$expectedH, was $actual"
        assertTrue(msg, abs(actual.width - expectedW.roundToInt()) <= 1)
        assertTrue(msg, abs(actual.height - expectedH.roundToInt()) <= 1)
    }

    private fun copySampleImages(testContext: Context, dir: File): List<ImageItem> {
        dir.mkdirs()
        val names = testContext.assets.list(ASSET_DIR).orEmpty().sorted()
        return names.mapIndexed { index, name ->
            val file = File(dir, name)
            testContext.assets.open("$ASSET_DIR/$name").use { input ->
                file.outputStream().use { input.copyTo(it) }
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            ImageItem(
                id = "img_$index",
                uri = Uri.fromFile(file).toString(),
                displayName = name,
                dateTaken = null,
                widthPx = bounds.outWidth,
                heightPx = bounds.outHeight,
                sizeBytes = file.length(),
                mimeType = bounds.outMimeType,
                exifRotation = 0,
                userRotation = 0,
                isValid = bounds.outWidth > 0 && bounds.outHeight > 0,
                isTempFile = false
            )
        }
    }

    private data class PageSizePt(val width: Int, val height: Int)

    private companion object {
        const val TAG = "PdfGeneratorTest"
        const val ASSET_DIR = "sample_images"
        const val PREVIEW_DPI = 72
        const val MB = 1024.0 * 1024.0
        val A4_SHORT = mmToPt(210f)
        val A4_LONG = mmToPt(297f)

        /** Spec 02 §7. */
        val QUALITIES = listOf("HIGH" to 300, "BALANCED" to 150, "SMALL" to 96)

        fun ceilDiv(a: Int, b: Int) = ceil(a / b.toDouble()).toInt()
    }
}
