package com.kn.jpgtopdf.data.storage

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Canonical-path containment used by [DocumentSaver] on API 26–28 (T9.3). The inputs are canonical
 * paths as Android reports them (`/` separator, no `..`), so "outside" means a different folder.
 */
class DocumentSaverPathTest {

    private val root = "/storage/emulated/0/Documents/JPG to PDF"

    @Test
    fun root_isWithinItself() {
        assertTrue(isWithinDirectory(root, root))
    }

    @Test
    fun childAndNestedFolder_areWithin() {
        assertTrue(isWithinDirectory(root, "$root/Laporan"))
        assertTrue(isWithinDirectory(root, "$root/Laporan/sub"))
        assertTrue(isWithinDirectory(root, "$root/JPG to PDF-20261213-120000"))
    }

    @Test
    fun parentAndOtherFolders_areNotWithin() {
        assertFalse(isWithinDirectory(root, "/storage/emulated/0/Documents"))
        assertFalse(isWithinDirectory(root, "/storage/emulated/0/Documents/Lainnya"))
        assertFalse(isWithinDirectory(root, "/storage/emulated/0/Pictures"))
        assertFalse(isWithinDirectory(root, "/storage/emulated/0"))
        assertFalse(isWithinDirectory(root, "/"))
    }

    @Test
    fun folderWithSamePrefix_isNotWithin() {
        // "JPG to PDF2" starts with the root text but is a different folder.
        assertFalse(isWithinDirectory(root, "${root}2"))
        assertFalse(isWithinDirectory(root, "$root Lama/x"))
    }

    @Test
    fun rootOnlyAsTextPrefixOfAnotherPath_isNotWithin() {
        assertFalse(isWithinDirectory("/storage/emulated/0/Documents/JPG", "$root/a"))
    }
}
