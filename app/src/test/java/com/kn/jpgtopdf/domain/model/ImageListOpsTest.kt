package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ImageListOpsTest {

    private fun item(id: String, userRotation: Int = 0) = ImageItem(
        id = id,
        uri = "content://test/$id",
        displayName = "$id.jpg",
        dateTaken = null,
        widthPx = 100,
        heightPx = 50,
        sizeBytes = 1L,
        mimeType = "image/jpeg",
        exifRotation = 0,
        userRotation = userRotation,
        isValid = true,
        isTempFile = false
    )

    private fun ids(list: List<ImageItem>) = list.map { it.id }

    private val abc = listOf(item("a"), item("b"), item("c"))

    // --- add ---

    @Test
    fun add_defaultIndex_appendsInOrder() {
        val result = ImageListOps.add(abc, listOf(item("d"), item("e")))
        assertEquals(listOf("a", "b", "c", "d", "e"), ids(result))
    }

    @Test
    fun add_toEmptyList() {
        assertEquals(listOf("a"), ids(ImageListOps.add(emptyList(), listOf(item("a")))))
    }

    @Test
    fun add_atIndex_insertsAtPosition() {
        assertEquals(listOf("x", "a", "b", "c"), ids(ImageListOps.add(abc, listOf(item("x")), 0)))
        assertEquals(listOf("a", "x", "b", "c"), ids(ImageListOps.add(abc, listOf(item("x")), 1)))
    }

    @Test
    fun add_indexOutOfRange_isClamped() {
        assertEquals(listOf("a", "b", "c", "x"), ids(ImageListOps.add(abc, listOf(item("x")), 99)))
        assertEquals(listOf("x", "a", "b", "c"), ids(ImageListOps.add(abc, listOf(item("x")), -1)))
    }

    @Test
    fun add_emptyItems_returnsSameList() {
        assertSame(abc, ImageListOps.add(abc, emptyList()))
    }

    @Test
    fun add_doesNotMutateInput() {
        val input = abc.toList()
        ImageListOps.add(input, listOf(item("x")))
        assertEquals(listOf("a", "b", "c"), ids(input))
    }

    // --- remove ---

    @Test
    fun remove_existingId_removesOnlyThatItem() {
        assertEquals(listOf("a", "c"), ids(ImageListOps.remove(abc, "b")))
    }

    @Test
    fun remove_unknownId_returnsSameList() {
        assertSame(abc, ImageListOps.remove(abc, "zzz"))
    }

    @Test
    fun remove_thenAddAtOldIndex_restoresOrder() {
        val removed = ImageListOps.remove(abc, "b")
        assertEquals(listOf("a", "b", "c"), ids(ImageListOps.add(removed, listOf(abc[1]), 1)))
    }

    // --- indexAfterRemove ---

    @Test
    fun indexAfterRemove_first_showsNext() {
        assertEquals(0, ImageListOps.indexAfterRemove(sizeBefore = 3, removedIndex = 0))
    }

    @Test
    fun indexAfterRemove_middle_showsNext() {
        assertEquals(1, ImageListOps.indexAfterRemove(sizeBefore = 3, removedIndex = 1))
    }

    @Test
    fun indexAfterRemove_last_showsPrevious() {
        assertEquals(1, ImageListOps.indexAfterRemove(sizeBefore = 3, removedIndex = 2))
    }

    @Test
    fun indexAfterRemove_onlyItem_isMinusOne() {
        assertEquals(-1, ImageListOps.indexAfterRemove(sizeBefore = 1, removedIndex = 0))
    }

    @Test
    fun indexAfterRemove_outOfRange_isClamped() {
        assertEquals(1, ImageListOps.indexAfterRemove(sizeBefore = 3, removedIndex = 9))
        assertEquals(0, ImageListOps.indexAfterRemove(sizeBefore = 3, removedIndex = -4))
    }

    // --- firstImageOnPage ---

    @Test
    fun firstImageOnPage_onePerPage_isTheImageAtThatIndex() {
        assertEquals("a", ImageListOps.firstImageOnPage(abc, 0, 1)?.id)
        assertEquals("c", ImageListOps.firstImageOnPage(abc, 2, 1)?.id)
    }

    @Test
    fun firstImageOnPage_severalPerPage_isTheFirstOnThePage() {
        val five = listOf("a", "b", "c", "d", "e").map { item(it) }
        assertEquals("c", ImageListOps.firstImageOnPage(five, 1, 2)?.id)
        assertEquals("e", ImageListOps.firstImageOnPage(five, 1, 4)?.id)
    }

    @Test
    fun firstImageOnPage_skipsInvalidImages() {
        val list = listOf(item("a"), item("bad").copy(isValid = false), item("c"))
        assertEquals("c", ImageListOps.firstImageOnPage(list, 1, 1)?.id)
    }

    @Test
    fun firstImageOnPage_noSuchPage_isNull() {
        assertEquals(null, ImageListOps.firstImageOnPage(abc, 3, 1))
        assertEquals(null, ImageListOps.firstImageOnPage(abc, -1, 1))
        assertEquals(null, ImageListOps.firstImageOnPage(abc, 0, 0))
        assertEquals(null, ImageListOps.firstImageOnPage(emptyList(), 0, 1))
    }

    // --- move ---

    @Test
    fun move_forward() {
        assertEquals(listOf("b", "c", "a"), ids(ImageListOps.move(abc, 0, 2)))
    }

    @Test
    fun move_backward() {
        assertEquals(listOf("c", "a", "b"), ids(ImageListOps.move(abc, 2, 0)))
    }

    @Test
    fun move_adjacent() {
        assertEquals(listOf("b", "a", "c"), ids(ImageListOps.move(abc, 0, 1)))
    }

    @Test
    fun move_sameIndexOrOutOfRange_returnsSameList() {
        assertSame(abc, ImageListOps.move(abc, 1, 1))
        assertSame(abc, ImageListOps.move(abc, -1, 1))
        assertSame(abc, ImageListOps.move(abc, 0, 3))
        assertSame(abc, ImageListOps.move(abc, 3, 0))
    }

    // --- rotate ---

    @Test
    fun rotate_cycles0To90To180To270To0() {
        var list = abc
        val seen = mutableListOf<Int>()
        repeat(4) {
            list = ImageListOps.rotate(list, "b")
            seen += list[1].userRotation
        }
        assertEquals(listOf(90, 180, 270, 0), seen)
    }

    @Test
    fun rotate_onlyTargetItemChanges() {
        val result = ImageListOps.rotate(abc, "b")
        assertEquals(listOf(0, 90, 0), result.map { it.userRotation })
        assertEquals(listOf("a", "b", "c"), ids(result))
    }

    @Test
    fun rotate_doesNotTouchExifRotation() {
        val list = listOf(item("a").copy(exifRotation = 90))
        val result = ImageListOps.rotate(list, "a")
        assertEquals(90, result[0].exifRotation)
        assertEquals(90, result[0].userRotation)
        assertEquals(180, result[0].totalRotation)
    }

    @Test
    fun rotate_unknownId_returnsSameList() {
        assertSame(abc, ImageListOps.rotate(abc, "zzz"))
    }
}
