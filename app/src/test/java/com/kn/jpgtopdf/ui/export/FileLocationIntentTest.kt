package com.kn.jpgtopdf.ui.export

import org.junit.Assert.assertEquals
import org.junit.Test

class FileLocationIntentTest {

    private val rootUri =
        "content://com.android.externalstorage.documents/document/primary%3ADocuments%2FJPG%20to%20PDF"

    @Test
    fun `single PDF and ZIP open the root export folder`() {
        assertEquals("primary:Documents/JPG to PDF", FileLocationIntent.documentId(null))
        assertEquals(rootUri, FileLocationIntent.uriString(null))
    }

    @Test
    fun `folder mode opens the subfolder`() {
        assertEquals("primary:Documents/JPG to PDF/Laporan", FileLocationIntent.documentId("Laporan"))
        assertEquals("$rootUri%2FLaporan", FileLocationIntent.uriString("Laporan"))
    }

    @Test
    fun `spaces and plus signs in the subfolder stay distinct`() {
        assertEquals("$rootUri%2FA%2BB%20%282%29", FileLocationIntent.uriString("A+B (2)"))
    }
}
