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
}
