package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PublicPathFormatterTest {

    @Test
    fun display_fileInExportFolder() {
        assertEquals("Documents/JPG to PDF/Laporan.pdf", PublicPathFormatter.display(null, "Laporan.pdf"))
    }

    @Test
    fun display_folderEndsWithSlash() {
        assertEquals("Documents/JPG to PDF/Laporan/", PublicPathFormatter.display("Laporan", null))
    }

    @Test
    fun uniqueName_freeNameIsKept() {
        assertEquals("a.pdf", PublicPathFormatter.uniqueName("a.pdf") { false })
    }

    @Test
    fun uniqueName_takenNameGetsTheFirstFreeNumber() {
        val taken = setOf("a.pdf", "a (2).pdf")
        assertEquals("a (3).pdf", PublicPathFormatter.uniqueName("a.pdf") { it in taken })
    }

    @Test
    fun uniqueName_nameWithoutExtension() {
        assertEquals("Laporan (2)", PublicPathFormatter.uniqueName("Laporan") { it == "Laporan" })
    }

    @Test
    fun uniqueName_keepsOnlyTheLastDotAsExtension() {
        assertEquals("a.b (2).pdf", PublicPathFormatter.uniqueName("a.b.pdf") { it == "a.b.pdf" })
    }

    @Test
    fun uniqueName_noFreeNameIsNull() {
        assertNull(PublicPathFormatter.uniqueName("a.pdf") { true })
    }
}
