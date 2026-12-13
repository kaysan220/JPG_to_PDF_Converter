package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UriPermissionPolicyTest {

    private fun item(id: String, uri: String, temp: Boolean = false) = ImageItem(
        id = id, uri = uri, displayName = null, dateTaken = null, widthPx = 10, heightPx = 10,
        sizeBytes = null, mimeType = "image/jpeg", exifRotation = 0, userRotation = 0,
        isValid = true, isTempFile = temp
    )

    @Test
    fun inUse_isUnionOfSessionAndDraftPickerUris_withoutTempFiles() {
        val session = listOf(item("1", "content://a"), item("2", "content://cam", temp = true))
        val draft = listOf(item("3", "content://b"), item("4", "content://draft", temp = true))

        assertEquals(setOf("content://a", "content://b"), UriPermissionPolicy.inUse(session, draft))
    }

    @Test
    fun releasable_skipsUrisStillInUse() {
        val removed = listOf(item("1", "content://a"), item("2", "content://b"))

        assertEquals(listOf("content://b"), UriPermissionPolicy.releasable(removed, setOf("content://a")))
    }

    @Test
    fun releasable_neverReturnsTempFiles() {
        val removed = listOf(item("1", "content://cam", temp = true), item("2", "content://a"))

        assertEquals(listOf("content://a"), UriPermissionPolicy.releasable(removed, emptySet()))
    }

    @Test
    fun releasable_listsADuplicateUriOnce() {
        val removed = listOf(item("1", "content://a"), item("2", "content://a"))

        assertEquals(listOf("content://a"), UriPermissionPolicy.releasable(removed, emptySet()))
    }

    @Test
    fun releasable_nothingToRelease_isEmpty() {
        assertTrue(UriPermissionPolicy.releasable(emptyList(), emptySet()).isEmpty())
    }
}
