package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.repository.ImageRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class LoadImagesUseCaseTest {

    /** Returns one item per URI with `id = ""`, like ImageRepositoryImpl. */
    private class FakeImageRepository(
        private val invalidUris: Set<String> = emptySet(),
        private val unreadableUris: Set<String> = emptySet()
    ) : ImageRepository {
        var calls = 0
        val checked = mutableListOf<List<String>>()

        override suspend fun findUnreadable(uris: List<String>): Set<String> {
            checked += uris
            return uris.filterTo(HashSet()) { it in unreadableUris }
        }

        override suspend fun loadMetadata(uris: List<String>, isTemp: Boolean): List<ImageItem> {
            calls++
            return uris.map { uri ->
                ImageItem(
                    id = "",
                    uri = uri,
                    displayName = uri.substringAfterLast('/'),
                    dateTaken = null,
                    widthPx = 10,
                    heightPx = 10,
                    sizeBytes = null,
                    mimeType = "image/jpeg",
                    exifRotation = 0,
                    userRotation = 0,
                    isValid = uri !in invalidUris,
                    isTempFile = isTemp
                )
            }
        }
    }

    @Test
    fun keepsInputOrder() = runTest {
        val uris = listOf("content://x/3", "content://x/1", "content://x/2")
        val result = LoadImagesUseCase(FakeImageRepository())(uris, isTemp = false)
        assertEquals(uris, result.map { it.uri })
    }

    @Test
    fun assignsUniqueUuidIds() = runTest {
        val uris = List(20) { "content://x/$it" }
        val result = LoadImagesUseCase(FakeImageRepository())(uris, isTemp = false)

        val ids = result.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        ids.forEach { id ->
            assertNotEquals("", id)
            assertEquals(id, UUID.fromString(id).toString()) // valid UUID string
        }
    }

    @Test
    fun sameUriTwice_getsTwoDifferentIds() = runTest {
        val result = LoadImagesUseCase(FakeImageRepository())(listOf("content://x/1", "content://x/1"), false)
        assertNotEquals(result[0].id, result[1].id)
    }

    @Test
    fun usesInjectedIdGenerator() = runTest {
        var n = 0
        val useCase = LoadImagesUseCase(FakeImageRepository()) { "id-${n++}" }
        val result = useCase(listOf("content://x/a", "content://x/b"), isTemp = false)
        assertEquals(listOf("id-0", "id-1"), result.map { it.id })
    }

    @Test
    fun passesIsTempAndKeepsInvalidItems() = runTest {
        val repo = FakeImageRepository(invalidUris = setOf("content://x/bad"))
        val result = LoadImagesUseCase(repo)(listOf("content://x/ok", "content://x/bad"), isTemp = true)

        assertEquals(2, result.size)
        assertTrue(result.all { it.isTempFile })
        assertEquals(listOf(true, false), result.map { it.isValid })
    }

    @Test
    fun emptyInput_doesNotCallRepository() = runTest {
        val repo = FakeImageRepository()
        val result = LoadImagesUseCase(repo)(emptyList(), isTemp = false)
        assertTrue(result.isEmpty())
        assertEquals(0, repo.calls)
    }

    // --- findUnreadable (restored session) ---

    private fun item(id: String, uri: String, isValid: Boolean = true) =
        ImageItem(id, uri, null, null, 10, 10, null, "image/jpeg", 0, 0, isValid, false)

    @Test
    fun findUnreadable_returnsIdsOfValidItemsThatCannotBeRead() = runTest {
        val repo = FakeImageRepository(unreadableUris = setOf("content://x/gone"))
        val items = listOf(item("a", "content://x/ok"), item("b", "content://x/gone"), item("c", "content://x/gone"))
        assertEquals(setOf("b", "c"), LoadImagesUseCase(repo).findUnreadable(items))
        // Same URI twice is checked once.
        assertEquals(listOf(listOf("content://x/ok", "content://x/gone")), repo.checked)
    }

    @Test
    fun findUnreadable_skipsItemsAlreadyInvalid() = runTest {
        val repo = FakeImageRepository(unreadableUris = setOf("content://x/bad"))
        val result = LoadImagesUseCase(repo).findUnreadable(listOf(item("a", "content://x/bad", isValid = false)))
        assertTrue(result.isEmpty())
        assertTrue(repo.checked.isEmpty())
    }
}
