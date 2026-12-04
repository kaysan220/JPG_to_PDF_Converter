package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ImageItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SortImagesUseCaseTest {

    private val sort = SortImagesUseCase()

    private fun item(id: String, name: String? = null, date: Long? = null) = ImageItem(
        id = id,
        uri = "content://x/$id",
        displayName = name,
        dateTaken = date,
        widthPx = 100,
        heightPx = 100,
        sizeBytes = null,
        mimeType = "image/jpeg",
        exifRotation = 0,
        userRotation = 0,
        isValid = true,
        isTempFile = false
    )

    private fun List<ImageItem>.ids() = map { it.id }

    // --- Name ---

    @Test
    fun nameAsc_sortsAlphabetically() {
        val images = listOf(item("c", "cherry.jpg"), item("a", "apple.jpg"), item("b", "banana.jpg"))
        assertEquals(listOf("a", "b", "c"), sort(images, SortOrder.NAME_ASC).ids())
    }

    @Test
    fun nameDesc_sortsReverseAlphabetically() {
        val images = listOf(item("a", "apple.jpg"), item("c", "cherry.jpg"), item("b", "banana.jpg"))
        assertEquals(listOf("c", "b", "a"), sort(images, SortOrder.NAME_DESC).ids())
    }

    @Test
    fun name_ignoresCase() {
        val images = listOf(item("b", "Banana.jpg"), item("a", "apple.jpg"), item("c", "CHERRY.jpg"))
        assertEquals(listOf("a", "b", "c"), sort(images, SortOrder.NAME_ASC).ids())
    }

    @Test
    fun name_isNatural() {
        val images = listOf(
            item("10", "img10.jpg"), item("2", "img2.jpg"), item("1", "img1.jpg"), item("100", "IMG100.jpg")
        )
        assertEquals(listOf("1", "2", "10", "100"), sort(images, SortOrder.NAME_ASC).ids())
        assertEquals(listOf("100", "10", "2", "1"), sort(images, SortOrder.NAME_DESC).ids())
    }

    @Test
    fun name_naturalWithMultipleNumbersAndLeadingZeros() {
        val images = listOf(
            item("d", "scan_2024_12.jpg"),
            item("b", "scan_2024_2.jpg"),
            item("a", "scan_2023_100.jpg"),
            item("c", "scan_2024_007.jpg")
        )
        assertEquals(listOf("a", "b", "c", "d"), sort(images, SortOrder.NAME_ASC).ids())
    }

    @Test
    fun name_veryLongNumbers_doNotOverflow() {
        val images = listOf(item("big", "a99999999999999999999999.jpg"), item("small", "a1.jpg"))
        assertEquals(listOf("small", "big"), sort(images, SortOrder.NAME_ASC).ids())
    }

    @Test
    fun name_prefixComesFirst() {
        val images = listOf(item("long", "photo1.jpg"), item("short", "photo"))
        assertEquals(listOf("short", "long"), sort(images, SortOrder.NAME_ASC).ids())
    }

    @Test
    fun name_nullsLast_inBothDirections() {
        val images = listOf(item("n1"), item("b", "b.jpg"), item("n2"), item("a", "a.jpg"))
        assertEquals(listOf("a", "b", "n1", "n2"), sort(images, SortOrder.NAME_ASC).ids())
        assertEquals(listOf("b", "a", "n1", "n2"), sort(images, SortOrder.NAME_DESC).ids())
    }

    @Test
    fun name_isStable_forEqualNames() {
        // Equal ignoring case and leading zeros: original order is kept in both directions.
        val images = listOf(
            item("x1", "same.jpg"), item("z", "z.jpg"), item("x2", "SAME.jpg"), item("x3", "same.jpg")
        )
        assertEquals(listOf("x1", "x2", "x3", "z"), sort(images, SortOrder.NAME_ASC).ids())
        assertEquals(listOf("z", "x1", "x2", "x3"), sort(images, SortOrder.NAME_DESC).ids())

        val padded = listOf(item("p1", "img01.jpg"), item("p2", "img1.jpg"), item("p3", "img001.jpg"))
        assertEquals(listOf("p1", "p2", "p3"), sort(padded, SortOrder.NAME_ASC).ids())
        assertEquals(listOf("p1", "p2", "p3"), sort(padded, SortOrder.NAME_DESC).ids())
    }

    // --- Date ---

    @Test
    fun dateAsc_oldestFirst() {
        val images = listOf(item("b", date = 2_000L), item("c", date = 3_000L), item("a", date = 1_000L))
        assertEquals(listOf("a", "b", "c"), sort(images, SortOrder.DATE_ASC).ids())
    }

    @Test
    fun dateDesc_newestFirst() {
        val images = listOf(item("b", date = 2_000L), item("a", date = 1_000L), item("c", date = 3_000L))
        assertEquals(listOf("c", "b", "a"), sort(images, SortOrder.DATE_DESC).ids())
    }

    @Test
    fun date_nullsLast_inBothDirections() {
        val images = listOf(item("n1"), item("b", date = 2L), item("n2"), item("a", date = 1L))
        assertEquals(listOf("a", "b", "n1", "n2"), sort(images, SortOrder.DATE_ASC).ids())
        assertEquals(listOf("b", "a", "n1", "n2"), sort(images, SortOrder.DATE_DESC).ids())
    }

    @Test
    fun date_isStable_forEqualDates() {
        val images = listOf(item("x1", date = 5L), item("y", date = 1L), item("x2", date = 5L), item("x3", date = 5L))
        assertEquals(listOf("y", "x1", "x2", "x3"), sort(images, SortOrder.DATE_ASC).ids())
        assertEquals(listOf("x1", "x2", "x3", "y"), sort(images, SortOrder.DATE_DESC).ids())
    }

    // --- General ---

    @Test
    fun emptyAndSingle_areReturnedAsIs() {
        assertTrue(sort(emptyList(), SortOrder.NAME_ASC).isEmpty())
        val single = listOf(item("a", "a.jpg"))
        assertEquals(single, sort(single, SortOrder.DATE_DESC))
    }

    @Test
    fun inputList_isNotModified() {
        val images = listOf(item("b", "b.jpg"), item("a", "a.jpg"))
        val copy = images.toList()
        sort(images, SortOrder.NAME_ASC)
        assertEquals(copy, images)
    }

    @Test
    fun naturalOrder_comparesConsistently() {
        assertTrue(NaturalOrder.compare("img2", "img10") < 0)
        assertTrue(NaturalOrder.compare("img10", "img2") > 0)
        assertEquals(0, NaturalOrder.compare("IMG7", "img007"))
        assertTrue(NaturalOrder.compare("a", "B") < 0)
        assertTrue(NaturalOrder.compare("", "a") < 0)
        assertEquals(0, NaturalOrder.compare("", ""))
    }
}
