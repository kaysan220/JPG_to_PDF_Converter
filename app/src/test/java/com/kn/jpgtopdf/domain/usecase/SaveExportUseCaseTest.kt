package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.PublishResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveExportUseCaseTest {

    private val disk = FakeExportRepository()
    private val useCase = SaveExportUseCase(disk)

    @Test
    fun singlePdf_publishesTheFileIntoTheExportFolder() = runTest {
        disk.files += "Laporan.pdf"
        val result = useCase(ExportMode.SINGLE_PDF, listOf("/data/cache/export/Laporan.pdf"), "Laporan")
        assertEquals(listOf(listOf("Laporan.pdf") to null), disk.publishCalls)
        assertEquals(PublishResult.Success(subfolder = null, fileNames = listOf("Laporan.pdf")), result)
    }

    @Test
    fun zip_publishesTheArchiveIntoTheExportFolder() = runTest {
        disk.files += "Laporan.zip"
        useCase(ExportMode.SEPARATE_TO_ZIP, listOf("/data/cache/export/Laporan.zip"), "Laporan")
        assertEquals(listOf(listOf("Laporan.zip") to null), disk.publishCalls)
    }

    @Test
    fun folderMode_publishesEveryPdfIntoAFolderNamedAfterTheBase() = runTest {
        disk.files += listOf("Laporan_001.pdf", "Laporan_002.pdf")
        val result = useCase(
            ExportMode.SEPARATE_TO_FOLDER,
            listOf("/c/export/Laporan_001.pdf", "C:\\c\\Laporan_002.pdf"),
            "Laporan"
        )
        assertEquals(listOf(listOf("Laporan_001.pdf", "Laporan_002.pdf") to "Laporan"), disk.publishCalls)
        assertEquals(
            PublishResult.Success(subfolder = "Laporan", fileNames = listOf("Laporan_001.pdf", "Laporan_002.pdf")),
            result
        )
    }

    @Test
    fun windowsSeparator_keepsOnlyTheName() = runTest {
        disk.files += "A B.pdf"
        useCase(ExportMode.SINGLE_PDF, listOf("C:\\cache\\export\\A B.pdf"), "A B")
        assertEquals(listOf("A B.pdf"), disk.publishCalls.single().first)
    }

    @Test
    fun noFiles_failsWithoutPublishing() = runTest {
        val result = useCase(ExportMode.SINGLE_PDF, emptyList(), "Laporan")
        assertEquals(PublishResult.Failure(ExportError.WRITE_FAILED), result)
        assertEquals(emptyList<Pair<List<String>, String?>>(), disk.publishCalls)
    }

    @Test
    fun folderPathWithoutName_failsWithoutPublishing() = runTest {
        val result = useCase(ExportMode.SEPARATE_TO_FOLDER, listOf("/c/export/"), "Laporan")
        assertEquals(PublishResult.Failure(ExportError.WRITE_FAILED), result)
        assertEquals(emptyList<Pair<List<String>, String?>>(), disk.publishCalls)
    }

    @Test
    fun writeFailureIsReported() = runTest {
        disk.files += "Laporan.pdf"
        disk.failPublish = true
        val result = useCase(ExportMode.SINGLE_PDF, listOf("/c/Laporan.pdf"), "Laporan")
        assertEquals(PublishResult.Failure(ExportError.WRITE_FAILED), result)
    }
}
