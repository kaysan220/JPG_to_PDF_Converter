package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDateTime

class GenerateFileNameUseCaseTest {

    private val useCase = GenerateFileNameUseCase()
    private val time = LocalDateTime.of(2026, 12, 1, 19, 10, 34)
    private val auto = "JPG to PDF-20261201-191034"

    // --- defaultBaseName ---

    @Test
    fun defaultBaseName_usesFixedFormat() {
        assertEquals(auto, useCase.defaultBaseName(time))
    }

    @Test
    fun defaultBaseName_is24HourAndZeroPadded() {
        assertEquals("JPG to PDF-20260102-030405", useCase.defaultBaseName(LocalDateTime.of(2026, 1, 2, 3, 4, 5)))
        assertEquals("JPG to PDF-20261231-235959", useCase.defaultBaseName(LocalDateTime.of(2026, 12, 31, 23, 59, 59)))
        assertEquals("JPG to PDF-20260101-000000", useCase.defaultBaseName(LocalDateTime.of(2026, 1, 1, 0, 0, 0)))
    }

    // --- sanitize ---

    @Test
    fun sanitize_keepsValidName() {
        assertEquals("Laporan Bulanan", useCase.sanitize("Laporan Bulanan", time))
    }

    @Test
    fun sanitize_removesForbiddenCharacters() {
        assertEquals("abcdefghi", useCase.sanitize("a/b\\c:d*e?f\"g<h>i|", time))
    }

    @Test
    fun sanitize_removesControlCharacters() {
        assertEquals("ab", useCase.sanitize("a\u0000\n\tb\u007F", time))
    }

    @Test
    fun sanitize_trimsSpaces() {
        assertEquals("nama", useCase.sanitize("   nama  ", time))
    }

    @Test
    fun sanitize_emptyFallsBackToAutoName() {
        assertEquals(auto, useCase.sanitize("", time))
        assertEquals(auto, useCase.sanitize("   ", time))
    }

    @Test
    fun sanitize_onlyForbiddenCharactersFallsBackToAutoName() {
        assertEquals(auto, useCase.sanitize("/\\:*?\"<>|", time))
    }

    @Test
    fun sanitize_pdfExtensionNotDuplicated() {
        assertEquals("nama", useCase.sanitize("nama.pdf", time))
        assertEquals("nama", useCase.sanitize("nama.PDF", time))
        assertEquals("nama", useCase.sanitize("nama .pdf ", time))
        val files = useCase.fileNames(useCase.sanitize("nama.pdf", time), ExportMode.SINGLE_PDF, 1)
        assertEquals(listOf("nama.pdf"), files)
    }

    @Test
    fun sanitize_onlyPdfExtensionFallsBackToAutoName() {
        assertEquals(auto, useCase.sanitize(".pdf", time))
    }

    @Test
    fun sanitize_pdfInMiddleIsKept() {
        assertEquals("a.pdf.b", useCase.sanitize("a.pdf.b", time))
    }

    @Test
    fun sanitize_longNameTruncatedTo100() {
        val result = useCase.sanitize("x".repeat(150), time)
        assertEquals(100, result.length)
    }

    @Test
    fun sanitize_exactly100Kept() {
        val name = "y".repeat(100)
        assertEquals(name, useCase.sanitize(name, time))
    }

    @Test
    fun sanitize_truncationDoesNotLeaveTrailingSpace() {
        val input = "a".repeat(99) + " " + "b".repeat(10)
        val result = useCase.sanitize(input, time)
        assertEquals("a".repeat(99), result)
    }

    @Test
    fun sanitize_unicodeKept() {
        assertEquals("Foto liburan Bali", useCase.sanitize("Foto liburan Bali", time))
        assertEquals("日本語", useCase.sanitize("日本語", time))
    }

    // --- sanitize: dot-only names (T9.3, path traversal) ---

    @Test
    fun sanitize_dotOnlyNamesFallBackToAutoName() {
        assertEquals(auto, useCase.sanitize(".", time))
        assertEquals(auto, useCase.sanitize("..", time))
        assertEquals(auto, useCase.sanitize("...", time))
        assertEquals(auto, useCase.sanitize(" .. ", time))
        assertEquals(auto, useCase.sanitize(". . .", time))
    }

    @Test
    fun sanitize_dotsThenPdfFallBackToAutoName() {
        assertEquals(auto, useCase.sanitize("..pdf", time))
        assertEquals(auto, useCase.sanitize("...pdf", time))
        assertEquals(auto, useCase.sanitize(". .pdf", time))
    }

    @Test
    fun sanitize_dotsAroundNameAreRemoved() {
        assertEquals("Laporan", useCase.sanitize("Laporan.", time))
        assertEquals("Laporan", useCase.sanitize("Laporan...", time))
        assertEquals("nama", useCase.sanitize("nama.pdf.", time))
        assertEquals("nama", useCase.sanitize(".nama", time))
        assertEquals("nama", useCase.sanitize("..nama..", time))
    }

    @Test
    fun sanitize_dotsInsideNameKept() {
        assertEquals("a..b", useCase.sanitize("a..b", time))
        assertEquals("Laporan 1.2", useCase.sanitize("Laporan 1.2", time))
        assertEquals("Laporan 1.2", useCase.sanitize("Laporan 1.2.pdf", time))
    }

    @Test
    fun sanitize_dotOnlyResultIsNeverAFolderName() {
        // Whatever the input, a folder name built from the result cannot be "." or "..".
        for (input in listOf(".", "..", "...", " .. ", "..pdf", ". .", "\t..\n")) {
            val result = useCase.sanitize(input, time)
            assertFalse("input=\"$input\" gave \"$result\"", result.isEmpty())
            assertFalse("input=\"$input\" gave \"$result\"", result.all { it == '.' })
        }
    }

    // --- fileNames ---

    @Test
    fun fileNames_singlePdf() {
        assertEquals(listOf("$auto.pdf"), useCase.fileNames(auto, ExportMode.SINGLE_PDF, 5))
    }

    @Test
    fun fileNames_singlePdfIgnoresCount() {
        assertEquals(1, useCase.fileNames(auto, ExportMode.SINGLE_PDF, 1).size)
        assertEquals(1, useCase.fileNames(auto, ExportMode.SINGLE_PDF, 2000).size)
    }

    @Test
    fun fileNames_separateToFolder_numbersFromOneWithThreeDigits() {
        assertEquals(
            listOf("${auto}_001.pdf", "${auto}_002.pdf", "${auto}_003.pdf"),
            useCase.fileNames(auto, ExportMode.SEPARATE_TO_FOLDER, 3)
        )
    }

    @Test
    fun fileNames_separateToZip_entriesAreNumberedPdfs() {
        assertEquals(
            listOf("${auto}_001.pdf", "${auto}_002.pdf"),
            useCase.fileNames(auto, ExportMode.SEPARATE_TO_ZIP, 2)
        )
    }

    @Test
    fun fileNames_oneImageSeparateStillNumbered() {
        assertEquals(listOf("${auto}_001.pdf"), useCase.fileNames(auto, ExportMode.SEPARATE_TO_FOLDER, 1))
    }

    @Test
    fun fileNames_999KeepsThreeDigits() {
        val names = useCase.fileNames("n", ExportMode.SEPARATE_TO_FOLDER, 999)
        assertEquals(999, names.size)
        assertEquals("n_001.pdf", names.first())
        assertEquals("n_999.pdf", names.last())
    }

    @Test
    fun fileNames_1000WidensToFourDigits() {
        val names = useCase.fileNames("n", ExportMode.SEPARATE_TO_FOLDER, 1000)
        assertEquals(1000, names.size)
        assertEquals("n_0001.pdf", names.first())
        assertEquals("n_0999.pdf", names[998])
        assertEquals("n_1000.pdf", names.last())
    }

    @Test
    fun fileNames_zeroCountSeparateIsEmpty() {
        assertEquals(emptyList<String>(), useCase.fileNames("n", ExportMode.SEPARATE_TO_FOLDER, 0))
    }

    @Test
    fun fileNames_areUnique() {
        val names = useCase.fileNames("n", ExportMode.SEPARATE_TO_ZIP, 1200)
        assertEquals(names.size, names.toSet().size)
    }

    // --- zipFileName ---

    @Test
    fun zipFileName_appendsZip() {
        assertEquals("$auto.zip", useCase.zipFileName(auto))
        assertFalse(useCase.zipFileName(auto).endsWith(".pdf.zip"))
    }
}
