package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveExportUseCaseTest {

    private val disk = FakeExportRepository()
    private val useCase = SaveExportUseCase(disk)

    @Test
    fun documentFor_singlePdf_isPdfNamedLikeTheCacheFile() {
        val doc = useCase.documentFor(ExportMode.SINGLE_PDF, listOf("/data/cache/export/Laporan.pdf"))
        assertEquals(SaveExportUseCase.Document("Laporan.pdf", "application/pdf"), doc)
    }

    @Test
    fun documentFor_zip_isZip() {
        val doc = useCase.documentFor(ExportMode.SEPARATE_TO_ZIP, listOf("/data/cache/export/Laporan.zip"))
        assertEquals(SaveExportUseCase.Document("Laporan.zip", "application/zip"), doc)
    }

    @Test
    fun documentFor_windowsSeparator_keepsOnlyTheName() {
        val doc = useCase.documentFor(ExportMode.SINGLE_PDF, listOf("C:\\cache\\export\\A B.pdf"))
        assertEquals("A B.pdf", doc?.fileName)
    }

    @Test
    fun documentFor_folderModeOrNotExactlyOneFile_isNull() {
        assertNull(useCase.documentFor(ExportMode.SEPARATE_TO_FOLDER, listOf("/c/a_001.pdf")))
        assertNull(useCase.documentFor(ExportMode.SINGLE_PDF, emptyList()))
        assertNull(useCase.documentFor(ExportMode.SINGLE_PDF, listOf("/c/a.pdf", "/c/b.pdf")))
        assertNull(useCase.documentFor(ExportMode.SINGLE_PDF, listOf("/c/export/")))
    }

    @Test
    fun invoke_copiesTheCacheFileToTheUri() = runTest {
        disk.files += "Laporan.pdf"
        val ok = useCase(SaveExportUseCase.Document("Laporan.pdf", "application/pdf"), "content://docs/1")
        assertTrue(ok)
        assertEquals(listOf("Laporan.pdf" to "content://docs/1"), disk.copyCalls)
    }

    @Test
    fun invoke_failureIsReported() = runTest {
        disk.files += "Laporan.pdf"
        disk.failCopy = true
        assertFalse(useCase(SaveExportUseCase.Document("Laporan.pdf", "application/pdf"), "content://docs/1"))
    }

    // --- folder ---

    private fun pdf(name: String) = SaveExportUseCase.Document(name, "application/pdf")

    @Test
    fun folderFilesFor_folderMode_listsEveryPdfInOrder() {
        val files = useCase.folderFilesFor(
            ExportMode.SEPARATE_TO_FOLDER,
            listOf("/c/export/A_001.pdf", "/c/export/A_002.pdf", "C:\\c\\A_003.pdf")
        )
        assertEquals(listOf(pdf("A_001.pdf"), pdf("A_002.pdf"), pdf("A_003.pdf")), files)
    }

    @Test
    fun folderFilesFor_otherModesNoFilesOrBlankName_isNull() {
        assertNull(useCase.folderFilesFor(ExportMode.SINGLE_PDF, listOf("/c/a.pdf")))
        assertNull(useCase.folderFilesFor(ExportMode.SEPARATE_TO_ZIP, listOf("/c/a.zip")))
        assertNull(useCase.folderFilesFor(ExportMode.SEPARATE_TO_FOLDER, emptyList()))
        assertNull(useCase.folderFilesFor(ExportMode.SEPARATE_TO_FOLDER, listOf("/c/a_001.pdf", "/c/export/")))
    }

    @Test
    fun saveToFolder_writesEveryFileWithProgress() = runTest {
        disk.files += listOf("A_001.pdf", "A_002.pdf", "A_003.pdf")
        val progress = mutableListOf<Pair<Int, Int>>()
        val result = useCase.saveToFolder(
            listOf(pdf("A_001.pdf"), pdf("A_002.pdf"), pdf("A_003.pdf")), "content://tree/1"
        ) { finished, total -> progress += finished to total }

        assertEquals(SaveExportUseCase.FolderResult(saved = 3, failed = 0), result)
        assertEquals(listOf(0 to 3, 1 to 3, 2 to 3, 3 to 3), progress)
        assertEquals(
            listOf("A_001.pdf", "A_002.pdf", "A_003.pdf").map { Triple(it, "content://tree/1", "application/pdf") },
            disk.folderCalls
        )
    }

    @Test
    fun saveToFolder_failedFileDoesNotStopTheOthers() = runTest {
        disk.files += listOf("A_001.pdf", "A_002.pdf", "A_003.pdf")
        disk.failFolderFiles += "A_002.pdf"
        val result = useCase.saveToFolder(
            listOf(pdf("A_001.pdf"), pdf("A_002.pdf"), pdf("A_003.pdf")), "content://tree/1"
        )
        assertEquals(SaveExportUseCase.FolderResult(saved = 2, failed = 1), result)
        assertEquals(3, disk.folderCalls.size)
    }

    @Test
    fun saveToFolder_allFail_reportsZeroSaved() = runTest {
        val result = useCase.saveToFolder(listOf(pdf("A_001.pdf"), pdf("A_002.pdf")), "content://tree/1")
        assertEquals(SaveExportUseCase.FolderResult(saved = 0, failed = 2), result)
    }
}
