package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ImageItem

enum class SortOrder { NAME_ASC, NAME_DESC, DATE_ASC, DATE_DESC }

/**
 * Sorts session images by file name or date.
 *
 * - Stable: images with equal keys keep their current relative order.
 * - Images without the key (`displayName`/`dateTaken` is null) always go last,
 *   in ascending and descending order alike.
 * - Names compare case-insensitively and "naturally": digit runs compare by numeric
 *   value, so `img2` comes before `img10`.
 *
 * Pure function; the input list is not modified.
 */
class SortImagesUseCase {

    operator fun invoke(images: List<ImageItem>, order: SortOrder): List<ImageItem> {
        val comparator: Comparator<ImageItem> = when (order) {
            SortOrder.NAME_ASC -> compareBy(nullsLast(NaturalOrder)) { it.displayName }
            SortOrder.NAME_DESC -> compareBy(nullsLast(NaturalOrder.reversed())) { it.displayName }
            SortOrder.DATE_ASC -> compareBy(nullsLast(naturalOrder<Long>())) { it.dateTaken }
            SortOrder.DATE_DESC -> compareBy(nullsLast(reverseOrder<Long>())) { it.dateTaken }
        }
        // sortedWith is stable; descending order reverses the key comparator, not the list,
        // so equal keys keep their order in both directions.
        return images.sortedWith(comparator)
    }
}

/**
 * Case-insensitive natural string order. Runs of ASCII digits compare by numeric value
 * (leading zeros ignored, any length); everything else compares character by character
 * ignoring case. Strings that differ only in case or leading zeros compare as equal.
 */
internal object NaturalOrder : Comparator<String> {

    override fun compare(a: String, b: String): Int {
        var i = 0
        var j = 0
        while (i < a.length && j < b.length) {
            if (a[i].isAsciiDigit() && b[j].isAsciiDigit()) {
                val endA = digitRunEnd(a, i)
                val endB = digitRunEnd(b, j)
                val byNumber = compareDigitRuns(a, i, endA, b, j, endB)
                if (byNumber != 0) return byNumber
                i = endA
                j = endB
            } else {
                val byChar = a[i].foldCase().compareTo(b[j].foldCase())
                if (byChar != 0) return byChar
                i++
                j++
            }
        }
        // One string is a prefix of the other: the shorter one comes first.
        return (a.length - i).compareTo(b.length - j)
    }

    /** Compares two digit runs by value without parsing, so very long numbers cannot overflow. */
    private fun compareDigitRuns(a: String, startA: Int, endA: Int, b: String, startB: Int, endB: Int): Int {
        val sa = skipLeadingZeros(a, startA, endA)
        val sb = skipLeadingZeros(b, startB, endB)
        val lengthA = endA - sa
        val lengthB = endB - sb
        if (lengthA != lengthB) return lengthA.compareTo(lengthB)
        for (k in 0 until lengthA) {
            val byDigit = a[sa + k].compareTo(b[sb + k])
            if (byDigit != 0) return byDigit
        }
        return 0
    }

    /** Keeps the last digit, so "000" becomes "0". */
    private fun skipLeadingZeros(s: String, start: Int, end: Int): Int {
        var i = start
        while (i < end - 1 && s[i] == '0') i++
        return i
    }

    private fun digitRunEnd(s: String, start: Int): Int {
        var i = start
        while (i < s.length && s[i].isAsciiDigit()) i++
        return i
    }

    private fun Char.isAsciiDigit(): Boolean = this in '0'..'9'

    // Same folding as String.compareTo(ignoreCase = true).
    private fun Char.foldCase(): Char = uppercaseChar().lowercaseChar()
}
