package com.kn.jpgtopdf.domain.model

/**
 * Pure list operations on the session image list. Every function returns a new list
 * and never mutates its input. Invalid ids or indices leave the list unchanged, so
 * stale UI events (e.g. a late drag callback) can never crash the session.
 */
object ImageListOps {

    /**
     * Inserts [items] at [index] (default: end of the list), keeping their order.
     * [index] is clamped to `0..list.size`, so re-inserting at an old position
     * (undo after delete) works even if the list got shorter in the meantime.
     */
    fun add(list: List<ImageItem>, items: List<ImageItem>, index: Int = list.size): List<ImageItem> {
        if (items.isEmpty()) return list
        val at = index.coerceIn(0, list.size)
        return list.subList(0, at) + items + list.subList(at, list.size)
    }

    /** Removes the item with [id]. Unknown id → list unchanged. */
    fun remove(list: List<ImageItem>, id: String): List<ImageItem> {
        val index = list.indexOfFirst { it.id == id }
        if (index < 0) return list
        return list.toMutableList().apply { removeAt(index) }
    }

    /**
     * Index to show after the item at [removedIndex] was removed from a list of [sizeBefore]
     * items: the item that moved into its place (the next one), or the previous one if the last
     * item was removed. -1 when nothing is left. An out-of-range [removedIndex] is clamped.
     */
    fun indexAfterRemove(sizeBefore: Int, removedIndex: Int): Int {
        if (sizeBefore <= 1) return -1
        return removedIndex.coerceIn(0, sizeBefore - 2)
    }

    /**
     * The first image on PDF page [pageIndex] (0-based) when each page holds [perPage] images.
     * Unreadable images are not in the PDF, so they are skipped. Null if the page has no image
     * (or [perPage] < 1).
     */
    fun firstImageOnPage(list: List<ImageItem>, pageIndex: Int, perPage: Int): ImageItem? {
        if (pageIndex < 0 || perPage < 1) return null
        return list.filter { it.isValid }.getOrNull(pageIndex * perPage)
    }

    /**
     * Moves the item at [from] so it ends up at index [to] in the result.
     * Out-of-range indices or `from == to` → list unchanged.
     */
    fun move(list: List<ImageItem>, from: Int, to: Int): List<ImageItem> {
        if (from == to || from !in list.indices || to !in list.indices) return list
        return list.toMutableList().apply { add(to, removeAt(from)) }
    }

    /**
     * Rotates the item with [id] by [degrees] clockwise (default 90°: `userRotation`
     * 0 → 90 → 180 → 270 → 0; 270 = 90° counter-clockwise). The crop stays on the raw image, so
     * it turns with it. Unknown id → list unchanged.
     */
    fun rotate(list: List<ImageItem>, id: String, degrees: Int = 90): List<ImageItem> {
        if (list.none { it.id == id }) return list
        val step = CropMath.normalizeRotation(degrees)
        return list.map { if (it.id == id) it.copy(userRotation = (it.userRotation + step) % 360) else it }
    }

    /**
     * Sets the crop of the item with [id] (raw image coordinates, see [CropRect]); the value is
     * sanitized, so the whole image or `null` removes the crop. Unknown id → list unchanged.
     */
    fun setCrop(list: List<ImageItem>, id: String, crop: CropRect?): List<ImageItem> {
        if (list.none { it.id == id }) return list
        val value = CropMath.sanitize(crop)
        return list.map { if (it.id == id) it.copy(crop = value) else it }
    }
}
