package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.ExportOptions
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.Quality
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GeneratePdfUseCaseTest {

    private lateinit var disk: FakeExportRepository
    private lateinit var pdf: FakeExportPdfRepository
    private lateinit var useCase: GeneratePdfUseCase

    private val settings = PdfSettings()
    private val base = "Base"

    @Before
    fun setUp() {
        disk = FakeExportRepository()
        pdf = FakeExportPdfRepository(disk)
        useCase = GeneratePdfUseCase(pdf, disk)
    }

    private fun image(id: String, valid: Boolean = true) =
        ImageItem(id, "content://x/$id", id, null, 100, 100, null, "image/jpeg", 0, 0, valid, false)

    private val three = listOf(image("a"), image("b"), image("c"))

    private fun options(mode: ExportMode, quality: Quality = Quality.BALANCED) = ExportOptions(mode, quality, base)

    // --- SINGLE_PDF ---

    @Test
    fun single_createsOneFileForAllImagesAndClearsFolderFirst() = runTest {
        disk.files += "old.pdf"
        val result = useCase(three, settings, options(ExportMode.SINGLE_PDF))

        assertEquals(1, disk.clearCount)
        assertFalse("old.pdf" in disk.files)
        assertEquals(1, pdf.calls.size)
        val call = pdf.calls.single()
        assertEquals("Base.pdf", call.fileName)
        assertEquals(listOf("a", "b", "c"), call.imageIds)
        assertFalse(call.forceOnePerPage)
        val success = result as ExportResult.Success
        assertEquals(3, success.pageCount)
        assertEquals(1, success.cacheFiles.size)
        assertEquals(3000L, success.totalBytes)
        assertEquals(setOf("Base.pdf"), disk.files)
    }

    @Test
    fun single_qualityMapsToDpiAndJpegQuality() = runTest {
        for (quality in Quality.entries) {
            useCase(three, settings, options(ExportMode.SINGLE_PDF, quality))
            val call = pdf.calls.last()
            assertEquals(quality.maxDpi, call.maxDpi)
            assertEquals(quality.jpegQuality, call.jpegQuality)
        }
    }

    @Test
    fun single_reportsProgressPerPage() = runTest {
        val progress = mutableListOf<Pair<Int, Int>>()
        useCase(three, settings, options(ExportMode.SINGLE_PDF)) { p, t -> progress += p to t }
        assertEquals(listOf(1 to 3, 2 to 3, 3 to 3), progress)
    }

    @Test
    fun single_failureReturnsItAndLeavesNothing() = runTest {
        pdf.failOnCall = 1
        val result = useCase(three, settings, options(ExportMode.SINGLE_PDF))
        val failure = result as ExportResult.Failure
        assertEquals(ExportError.IMAGE_UNREADABLE, failure.error)
        assertEquals("broken.jpg", failure.detail)
        assertTrue(disk.files.isEmpty())
    }

    // --- no valid images ---

    @Test
    fun noValidImages_failsWithoutGenerating() = runTest {
        val result = useCase(listOf(image("a", valid = false)), settings, options(ExportMode.SINGLE_PDF))
        assertEquals(ExportError.NO_VALID_IMAGES, (result as ExportResult.Failure).error)
        assertTrue(pdf.calls.isEmpty())
    }

    @Test
    fun noValidImages_separateModeAlsoFails() = runTest {
        val result = useCase(emptyList(), settings, options(ExportMode.SEPARATE_TO_FOLDER))
        assertEquals(ExportError.NO_VALID_IMAGES, (result as ExportResult.Failure).error)
        assertTrue(pdf.calls.isEmpty())
    }

    // --- SEPARATE_TO_FOLDER ---

    @Test
    fun folder_oneNumberedFilePerValidImageWithOnePerPage() = runTest {
        val images = listOf(image("a"), image("bad", valid = false), image("c"))
        val result = useCase(images, settings, options(ExportMode.SEPARATE_TO_FOLDER))

        assertEquals(listOf("Base_001.pdf", "Base_002.pdf"), pdf.calls.map { it.fileName })
        assertEquals(listOf(listOf("a"), listOf("c")), pdf.calls.map { it.imageIds })
        assertTrue(pdf.calls.all { it.forceOnePerPage })
        val success = result as ExportResult.Success
        assertEquals(2, success.cacheFiles.size)
        assertEquals(2, success.pageCount)
        assertEquals(2000L, success.totalBytes)
        assertEquals(setOf("Base_001.pdf", "Base_002.pdf"), disk.files)
    }

    @Test
    fun folder_progressStartsAtZeroAndCountsFiles() = runTest {
        val progress = mutableListOf<Pair<Int, Int>>()
        useCase(three, settings, options(ExportMode.SEPARATE_TO_FOLDER)) { p, t -> progress += p to t }
        assertEquals(listOf(0 to 3, 1 to 3, 2 to 3, 3 to 3), progress)
    }

    @Test
    fun folder_failureOnSecondImageDeletesEarlierFiles() = runTest {
        pdf.failOnCall = 2
        val result = useCase(three, settings, options(ExportMode.SEPARATE_TO_FOLDER))
        assertTrue(result is ExportResult.Failure)
        assertEquals(2, pdf.calls.size)
        assertTrue(disk.files.isEmpty())
    }

    // --- SEPARATE_TO_ZIP ---

    @Test
    fun zip_packsPdfsIntoArchiveNamedByZipFileNameAndDeletesPdfs() = runTest {
        val result = useCase(three, settings, options(ExportMode.SEPARATE_TO_ZIP))

        val (zipName, entries) = disk.zipCalls.single()
        assertEquals(GenerateFileNameUseCase().zipFileName(base), zipName)
        assertEquals("Base.zip", zipName)
        assertEquals(listOf("Base_001.pdf", "Base_002.pdf", "Base_003.pdf"), entries)
        val success = result as ExportResult.Success
        assertEquals(listOf("/cache/export/Base.zip"), success.cacheFiles)
        assertEquals(3, success.pageCount)
        assertEquals(FakeExportRepository.ZIP_BYTES, success.totalBytes)
        assertEquals(setOf("Base.zip"), disk.files)
    }

    @Test
    fun zip_failureDeletesPdfsAndArchive() = runTest {
        disk.failZip = true
        val result = useCase(three, settings, options(ExportMode.SEPARATE_TO_ZIP))
        assertEquals(ExportError.WRITE_FAILED, (result as ExportResult.Failure).error)
        assertTrue(disk.files.isEmpty())
    }

    // --- cancellation ---

    @Test
    fun cancel_returnsCancelledAndDeletesPartialFiles() = runTest {
        pdf.millisPerPage = 1000
        var result: ExportResult? = null
        val job = launch { result = useCase(three, settings, options(ExportMode.SINGLE_PDF)) }
        runCurrent()
        advanceTimeBy(1500)
        assertTrue("partial file should exist while running", disk.files.isNotEmpty())

        job.cancel()
        job.join()

        assertEquals(ExportResult.Cancelled, result)
        assertTrue(disk.files.isEmpty())
    }

    @Test
    fun cancel_betweenSeparateFilesDeletesFinishedFilesToo() = runTest {
        pdf.millisPerPage = 1000
        var result: ExportResult? = null
        val job = launch { result = useCase(three, settings, options(ExportMode.SEPARATE_TO_FOLDER)) }
        runCurrent()
        advanceTimeBy(1500) // first file done, second in progress
        assertEquals(2, disk.files.size)

        job.cancel()
        job.join()

        assertEquals(ExportResult.Cancelled, result)
        assertTrue(disk.files.isEmpty())
    }

    @Test
    fun discard_clearsFolder() = runTest {
        useCase(three, settings, options(ExportMode.SINGLE_PDF))
        useCase.discard()
        assertTrue(disk.files.isEmpty())
    }
}
