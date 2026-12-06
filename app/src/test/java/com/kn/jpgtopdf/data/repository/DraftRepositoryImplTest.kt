package com.kn.jpgtopdf.data.repository

import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.domain.model.Draft
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DraftRepositoryImplTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()

    private val dispatchers = object : DispatcherProvider {
        override val main: CoroutineDispatcher = testDispatcher
        override val io: CoroutineDispatcher = testDispatcher
        override val default: CoroutineDispatcher = testDispatcher
    }

    // A folder that does not exist yet: the first save creates it.
    private val draftDir get() = File(folder.root, "draft")
    private fun repository() = DraftRepositoryImpl(draftDir, dispatchers)

    private fun draft(vararg ids: String) = Draft(
        images = ids.map {
            ImageItem(it, "content://x/$it", "$it.jpg", null, 100, 50, 10L, "image/jpeg", 0, 90, true, false)
        },
        settings = PdfSettings()
    )

    @Test
    fun load_withoutDraft_returnsNull() = runTest(testDispatcher) {
        assertNull(repository().load())
    }

    @Test
    fun save_thenLoad_returnsTheSameDraft_alsoFromANewInstance() = runTest(testDispatcher) {
        assertTrue(repository().save(draft("a", "b")))
        // A new instance stands for the app being opened again after it was closed.
        assertEquals(draft("a", "b"), repository().load())
    }

    @Test
    fun save_replacesTheOldDraft_andLeavesNoTempFile() = runTest(testDispatcher) {
        val repo = repository()
        repo.save(draft("a", "b"))
        assertTrue(repo.save(draft("c")))
        assertEquals(draft("c"), repo.load())
        assertEquals(listOf("draft.json"), draftDir.list()!!.toList())
    }

    @Test
    fun save_failure_keepsTheOldDraft() = runTest(testDispatcher) {
        val repo = repository()
        repo.save(draft("a"))
        // A directory where the temp file should be makes writing it fail.
        File(draftDir, "draft.json.tmp").mkdirs()

        assertFalse(repo.save(draft("b")))
        assertEquals(draft("a"), repo.load())
    }

    @Test
    fun save_whenFolderCannotBeCreated_returnsFalse() = runTest(testDispatcher) {
        val blocker = folder.newFile("draft") // A file where the folder should be.
        assertTrue(blocker.isFile)
        assertFalse(repository().save(draft("a")))
        assertNull(repository().load())
    }

    @Test
    fun load_corruptFile_isNoDraft_andDoesNotCrash() = runTest(testDispatcher) {
        val repo = repository()
        repo.save(draft("a"))
        File(draftDir, "draft.json").writeText("{\"version\":1,\"images\":[{\"id\":")
        assertNull(repo.load())

        File(draftDir, "draft.json").writeBytes(byteArrayOf(0, -1, 7, 42))
        assertNull(repo.load())
    }

    @Test
    fun clear_removesTheDraft_andIsHarmlessWithoutOne() = runTest(testDispatcher) {
        val repo = repository()
        repo.clear()
        repo.save(draft("a"))
        repo.clear()
        assertNull(repo.load())
        assertFalse(File(draftDir, "draft.json").exists())
    }
}
