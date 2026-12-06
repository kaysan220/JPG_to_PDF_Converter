package com.kn.jpgtopdf.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DraftCodecTest {

    private fun image(id: String, uri: String = "content://media/$id") = ImageItem(
        id = id,
        uri = uri,
        displayName = "photo $id.jpg",
        dateTaken = 1_700_000_000_123L,
        widthPx = 4000,
        heightPx = 3000,
        sizeBytes = 2_500_000L,
        mimeType = "image/jpeg",
        exifRotation = 90,
        userRotation = 180,
        isValid = true,
        isTempFile = false
    )

    private fun roundTrip(draft: Draft): Draft? = DraftCodec.decode(DraftCodec.encode(draft))

    @Test
    fun roundTrip_keepsEveryImageField_inOrder() {
        val draft = Draft(
            images = listOf(
                image("a"),
                image("b").copy(
                    displayName = null, dateTaken = null, sizeBytes = null, mimeType = null,
                    exifRotation = 0, userRotation = 270, isValid = false, isTempFile = true
                ),
                image("c")
            ),
            settings = PdfSettings()
        )
        assertEquals(draft, roundTrip(draft))
    }

    @Test
    fun roundTrip_keepsCrop() {
        val draft = Draft(
            images = listOf(image("a").copy(crop = CropRect(0.125f, 0.25f, 0.875f, 0.5f)), image("b")),
            settings = PdfSettings()
        )
        assertEquals(draft, roundTrip(draft))
    }

    @Test
    fun noCrop_fieldNotWritten_andMissingCropReadsAsNull() {
        val text = DraftCodec.encode(Draft(listOf(image("a")), PdfSettings()))
        assertTrue(!text.contains("\"crop\""))
        assertNull(DraftCodec.decode(text)!!.images.single().crop)
    }

    @Test
    fun malformedCrop_readsAsNoCrop_draftKept() {
        val text = DraftCodec.encode(Draft(listOf(image("a").copy(crop = CropRect(0.1f, 0.1f, 0.5f, 0.5f))), PdfSettings()))
        val broken = text.replace("\"left\":0.1", "\"left\":true")
        val decoded = DraftCodec.decode(broken)
        assertNotNull(decoded)
        assertNull(decoded!!.images.single().crop)
        assertNull(DraftCodec.decode(text.replace("\"crop\":{", "\"crop\":null,\"x\":{"))!!.images.single().crop)
    }

    @Test
    fun roundTrip_emptyImageList() {
        val draft = Draft(emptyList(), PdfSettings())
        assertEquals(draft, roundTrip(draft))
    }

    @Test
    fun roundTrip_keepsEveryPageSizeKind() {
        val sizes = listOf(
            PageSize.Preset(PaperType.LETTER),
            PageSize.FitToImage,
            PageSize.Custom(123.5f, 200.25f)
        )
        for (size in sizes) {
            val draft = Draft(listOf(image("a")), PdfSettings(pageSize = size))
            assertEquals(draft, roundTrip(draft))
        }
    }

    @Test
    fun roundTrip_keepsAllSettings() {
        val settings = PdfSettings(
            pageSize = PageSize.Preset(PaperType.A5),
            marginPreset = MarginPreset.CUSTOM,
            margins = Margins(1.5f, 2.5f, 3.5f, 4.5f),
            fitMode = FitMode.COVER
        )
        assertEquals(settings, roundTrip(Draft(listOf(image("a")), settings))!!.settings)
    }

    @Test
    fun decode_oldOrientationAndLayout_forcedToAutoAndOne() {
        val encoded = DraftCodec.encode(Draft(listOf(image("a")), PdfSettings()))
            .replaceFirst("\"orientation\":\"AUTO\"", "\"orientation\":\"LANDSCAPE\"")
            .replaceFirst("\"layout\":\"ONE\"", "\"layout\":\"FOUR\"")
        val settings = DraftCodec.decode(encoded)!!.settings
        assertEquals(Orientation.AUTO, settings.orientation)
        assertEquals(LayoutPreset.ONE, settings.layout)
    }

    @Test
    fun roundTrip_keepsUnparseableCustomSizeAsNaN() {
        // The session keeps NaN while the user is typing; saving a draft must not fail on it.
        val settings = PdfSettings(pageSize = PageSize.Custom(Float.NaN, 100f))
        val size = roundTrip(Draft(listOf(image("a")), settings))!!.settings.pageSize as PageSize.Custom
        assertTrue(size.widthMm.isNaN())
        assertEquals(100f, size.heightMm, 0f)
    }

    @Test
    fun roundTrip_textWithQuotesBackslashesNewlinesAndUnicode() {
        val tricky = "a\"b\\c\nd\te\u0001f é 日本 😀 ,:{}[]"
        val draft = Draft(
            listOf(image("a", uri = "content://x/$tricky").copy(displayName = tricky)),
            PdfSettings()
        )
        assertEquals(draft, roundTrip(draft))
    }

    @Test
    fun decode_ignoresUnknownFields() {
        // A later version may add fields (e.g. crop); they must not break reading.
        val encoded = DraftCodec.encode(Draft(listOf(image("a")), PdfSettings()))
        val withExtras = encoded
            .replaceFirst("{\"version\":1,", "{\"version\":1,\"future\":{\"x\":[1,2,{\"y\":null}]},")
            .replaceFirst("\"id\":\"a\"", "\"id\":\"a\",\"crop\":{\"left\":0.1}")
        assertNotNull(DraftCodec.decode(withExtras))
        assertEquals(Draft(listOf(image("a")), PdfSettings()), DraftCodec.decode(withExtras))
    }

    @Test
    fun decode_unknownVersion_returnsNull() {
        val encoded = DraftCodec.encode(Draft(listOf(image("a")), PdfSettings()))
        assertNull(DraftCodec.decode(encoded.replaceFirst("\"version\":1", "\"version\":2")))
        assertNull(DraftCodec.decode(encoded.replaceFirst("\"version\":1,", "")))
    }

    @Test
    fun decode_corruptData_returnsNull() {
        val encoded = DraftCodec.encode(Draft(listOf(image("a")), PdfSettings()))
        val corrupt = listOf(
            "",
            "   ",
            "not json",
            "[]",
            "null",
            "{}",
            encoded.dropLast(5), // Truncated, as after a crash.
            encoded + "trailing",
            encoded.replaceFirst("\"widthPx\":4000", "\"widthPx\":\"wide\""),
            encoded.replaceFirst("\"id\":\"a\",", ""), // Required field missing.
            encoded.replaceFirst("\"marginPreset\":\"NORMAL\"", "\"marginPreset\":\"DIAGONAL\""),
            encoded.replaceFirst("\"kind\":\"PRESET\"", "\"kind\":\"UNKNOWN\"")
        )
        for (data in corrupt) {
            assertNull("Expected null for: $data", DraftCodec.decode(data))
        }
    }
}
