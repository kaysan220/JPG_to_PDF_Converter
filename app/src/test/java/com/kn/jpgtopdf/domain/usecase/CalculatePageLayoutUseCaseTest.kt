package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.CropRect
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Margins
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageLayout
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PaperType
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.RectPt
import com.kn.jpgtopdf.domain.model.mmToPt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatePageLayoutUseCaseTest {

    private val useCase = CalculatePageLayoutUseCase()

    private var nextId = 0

    private fun img(w: Int, h: Int, exif: Int = 0, user: Int = 0, valid: Boolean = true) = ImageItem(
        id = "img${nextId++}", uri = "content://x/$nextId", displayName = null, dateTaken = null,
        widthPx = w, heightPx = h, sizeBytes = null, mimeType = "image/jpeg",
        exifRotation = exif, userRotation = user, isValid = valid, isTempFile = false
    )

    private fun portrait() = img(3000, 4000)
    private fun landscape() = img(4000, 3000)
    private fun square() = img(3000, 3000)

    private fun layout(
        images: List<ImageItem>,
        settings: PdfSettings = PdfSettings(),
        forceOnePerPage: Boolean = false
    ) = useCase(images, settings, forceOnePerPage)

    private fun assertPageSize(widthMm: Float, heightMm: Float, page: PageLayout) {
        assertEquals("width", mmToPt(widthMm), page.widthPt, EPS)
        assertEquals("height", mmToPt(heightMm), page.heightPt, EPS)
    }

    private fun assertRect(expected: RectPt, actual: RectPt) {
        assertEquals("left", expected.left, actual.left, EPS)
        assertEquals("top", expected.top, actual.top, EPS)
        assertEquals("width", expected.width, actual.width, EPS)
        assertEquals("height", expected.height, actual.height, EPS)
    }

    private fun isLandscape(page: PageLayout) = page.widthPt > page.heightPt

    // ---- Units & page sizes ----

    @Test
    fun a4Portrait_inPoints() {
        val page = layout(listOf(portrait()), PdfSettings(orientation = Orientation.PORTRAIT)).single()
        assertEquals(595.28f, page.widthPt, EPS)
        assertEquals(841.89f, page.heightPt, EPS)
    }

    @Test
    fun allPaperTypes_portrait() {
        for (type in PaperType.entries) {
            val settings = PdfSettings(pageSize = PageSize.Preset(type), orientation = Orientation.PORTRAIT)
            assertPageSize(type.widthMm, type.heightMm, layout(listOf(landscape()), settings).single())
        }
    }

    @Test
    fun allPaperTypes_landscape_swapSides() {
        for (type in PaperType.entries) {
            val settings = PdfSettings(pageSize = PageSize.Preset(type), orientation = Orientation.LANDSCAPE)
            assertPageSize(type.heightMm, type.widthMm, layout(listOf(portrait()), settings).single())
        }
    }

    @Test
    fun custom_portraitAndLandscape() {
        val custom = PageSize.Custom(100f, 150f)
        assertPageSize(100f, 150f, layout(listOf(img(1, 1)), PdfSettings(pageSize = custom, orientation = Orientation.PORTRAIT)).single())
        assertPageSize(150f, 100f, layout(listOf(img(1, 1)), PdfSettings(pageSize = custom, orientation = Orientation.LANDSCAPE)).single())
    }

    @Test
    fun custom_enteredWide_isNormalized() {
        val custom = PageSize.Custom(300f, 200f)
        assertPageSize(200f, 300f, layout(listOf(square()), PdfSettings(pageSize = custom, orientation = Orientation.PORTRAIT)).single())
        assertPageSize(300f, 200f, layout(listOf(square()), PdfSettings(pageSize = custom, orientation = Orientation.LANDSCAPE)).single())
        assertPageSize(300f, 200f, layout(listOf(landscape()), PdfSettings(pageSize = custom, orientation = Orientation.AUTO)).single())
    }

    @Test
    fun fixedOrientation_appliesToAllPages_regardlessOfImages() {
        val images = listOf(landscape(), portrait(), square())
        assertTrue(layout(images, PdfSettings(orientation = Orientation.PORTRAIT)).none(::isLandscape))
        assertTrue(layout(images, PdfSettings(orientation = Orientation.LANDSCAPE)).all(::isLandscape))
    }

    // ---- AUTO orientation ----

    @Test
    fun auto_onePerPage_perImage() {
        val pages = layout(listOf(landscape(), portrait(), square()), PdfSettings(orientation = Orientation.AUTO))
        assertEquals(listOf(true, false, false), pages.map(::isLandscape))
        assertPageSize(297f, 210f, pages[0])
        assertPageSize(210f, 297f, pages[1])
    }

    @Test
    fun auto_twoPerPage() {
        val s = PdfSettings(orientation = Orientation.AUTO, layout = LayoutPreset.TWO)
        // mostly landscape -> portrait page, stacked
        assertEquals(false, isLandscape(layout(listOf(landscape(), landscape()), s).single()))
        // mostly portrait -> landscape page, side by side
        assertEquals(true, isLandscape(layout(listOf(portrait(), portrait()), s).single()))
        // balanced / square -> portrait
        assertEquals(false, isLandscape(layout(listOf(landscape(), portrait()), s).single()))
        assertEquals(false, isLandscape(layout(listOf(square(), square()), s).single()))
        // squares are neutral
        assertEquals(true, isLandscape(layout(listOf(portrait(), square()), s).single()))
        assertEquals(false, isLandscape(layout(listOf(landscape(), square()), s).single()))
    }

    @Test
    fun auto_twoPerPage_cellArrangement() {
        val s = PdfSettings(orientation = Orientation.AUTO, layout = LayoutPreset.TWO)
        val stacked = layout(listOf(landscape(), landscape()), s).single().images
        assertEquals(stacked[0].cell.left, stacked[1].cell.left, EPS)
        assertTrue(stacked[1].cell.top > stacked[0].cell.top)
        val sideBySide = layout(listOf(portrait(), portrait()), s).single().images
        assertEquals(sideBySide[0].cell.top, sideBySide[1].cell.top, EPS)
        assertTrue(sideBySide[1].cell.left > sideBySide[0].cell.left)
    }

    @Test
    fun auto_fourPerPage() {
        val s = PdfSettings(orientation = Orientation.AUTO, layout = LayoutPreset.FOUR)
        assertEquals(true, isLandscape(layout(listOf(landscape(), landscape(), landscape(), portrait()), s).single()))
        assertEquals(false, isLandscape(layout(listOf(landscape(), landscape(), portrait(), portrait()), s).single()))
        assertEquals(false, isLandscape(layout(List(4) { portrait() }, s).single()))
        assertEquals(false, isLandscape(layout(List(4) { square() }, s).single()))
        // squares are neutral: 2 landscape vs 1 portrait
        assertEquals(true, isLandscape(layout(listOf(landscape(), square(), landscape(), portrait()), s).single()))
    }

    @Test
    fun auto_decidedPerPage_mixedImages() {
        val s = PdfSettings(orientation = Orientation.AUTO, layout = LayoutPreset.TWO)
        val pages = layout(listOf(portrait(), portrait(), landscape(), landscape(), portrait()), s)
        // last page: single portrait image -> landscape page
        assertEquals(listOf(true, false, true), pages.map(::isLandscape))
    }

    @Test
    fun rotated90_usesSwappedDimensions() {
        val auto = PdfSettings(orientation = Orientation.AUTO)
        // raw portrait, EXIF 90 -> landscape
        assertEquals(true, isLandscape(layout(listOf(img(3000, 4000, exif = 90)), auto).single()))
        // raw landscape, user 270 -> portrait
        assertEquals(false, isLandscape(layout(listOf(img(4000, 3000, user = 270)), auto).single()))
        // 90 + 90 = 180 -> unchanged
        assertEquals(true, isLandscape(layout(listOf(img(4000, 3000, exif = 90, user = 90)), auto).single()))
    }

    // ---- Margins, cells & gutter ----

    @Test
    fun onePerPage_cellIsContentArea_forEachMarginPreset() {
        for (preset in listOf(MarginPreset.NONE, MarginPreset.NARROW, MarginPreset.NORMAL, MarginPreset.WIDE)) {
            val m = preset.mm!!
            val s = PdfSettings(orientation = Orientation.PORTRAIT, marginPreset = preset)
            val cell = layout(listOf(portrait()), s).single().images.single().cell
            assertRect(RectPt(mmToPt(m), mmToPt(m), mmToPt(210f - 2 * m), mmToPt(297f - 2 * m)), cell)
        }
    }

    @Test
    fun customMargins_perSide() {
        val s = PdfSettings(
            orientation = Orientation.PORTRAIT,
            marginPreset = MarginPreset.CUSTOM,
            margins = Margins(topMm = 5f, bottomMm = 15f, leftMm = 20f, rightMm = 30f)
        )
        val cell = layout(listOf(portrait()), s).single().images.single().cell
        assertRect(RectPt(mmToPt(20f), mmToPt(5f), mmToPt(160f), mmToPt(277f)), cell)
    }

    @Test
    fun presetMargins_ignoreStoredCustomValues() {
        val s = PdfSettings(
            orientation = Orientation.PORTRAIT,
            marginPreset = MarginPreset.NARROW,
            margins = Margins(40f, 40f, 40f, 40f)
        )
        val cell = layout(listOf(portrait()), s).single().images.single().cell
        assertRect(RectPt(mmToPt(5f), mmToPt(5f), mmToPt(200f), mmToPt(287f)), cell)
    }

    @Test
    fun twoPerPage_portrait_gutterBetweenRows() {
        val s = PdfSettings(orientation = Orientation.PORTRAIT, layout = LayoutPreset.TWO)
        val cells = layout(listOf(portrait(), portrait()), s).single().images.map { it.cell }
        val cellH = mmToPt((277f - 5f) / 2f)
        assertRect(RectPt(mmToPt(10f), mmToPt(10f), mmToPt(190f), cellH), cells[0])
        assertRect(RectPt(mmToPt(10f), mmToPt(10f) + cellH + mmToPt(5f), mmToPt(190f), cellH), cells[1])
    }

    @Test
    fun twoPerPage_landscape_gutterBetweenColumns() {
        val s = PdfSettings(orientation = Orientation.LANDSCAPE, layout = LayoutPreset.TWO)
        val cells = layout(listOf(portrait(), portrait()), s).single().images.map { it.cell }
        val cellW = mmToPt((277f - 5f) / 2f)
        assertRect(RectPt(mmToPt(10f), mmToPt(10f), cellW, mmToPt(190f)), cells[0])
        assertRect(RectPt(mmToPt(10f) + cellW + mmToPt(5f), mmToPt(10f), cellW, mmToPt(190f)), cells[1])
    }

    @Test
    fun fourPerPage_rowMajorGrid() {
        val s = PdfSettings(orientation = Orientation.PORTRAIT, layout = LayoutPreset.FOUR, marginPreset = MarginPreset.WIDE)
        val cells = layout(List(4) { portrait() }, s).single().images.map { it.cell }
        val w = mmToPt((170f - 5f) / 2f)
        val h = mmToPt((257f - 5f) / 2f)
        val x0 = mmToPt(20f)
        val y0 = mmToPt(20f)
        val x1 = x0 + w + mmToPt(5f)
        val y1 = y0 + h + mmToPt(5f)
        assertRect(RectPt(x0, y0, w, h), cells[0])
        assertRect(RectPt(x1, y0, w, h), cells[1])
        assertRect(RectPt(x0, y1, w, h), cells[2])
        assertRect(RectPt(x1, y1, w, h), cells[3])
    }

    @Test
    fun marginNone_hasNoGutter() {
        val s = PdfSettings(orientation = Orientation.PORTRAIT, layout = LayoutPreset.FOUR, marginPreset = MarginPreset.NONE)
        val cells = layout(List(4) { portrait() }, s).single().images.map { it.cell }
        assertRect(RectPt(0f, 0f, mmToPt(105f), mmToPt(148.5f)), cells[0])
        assertRect(RectPt(mmToPt(105f), mmToPt(148.5f), mmToPt(105f), mmToPt(148.5f)), cells[3])
    }

    @Test
    fun customZeroMargins_stillHaveGutter() {
        val s = PdfSettings(
            orientation = Orientation.PORTRAIT,
            layout = LayoutPreset.TWO,
            marginPreset = MarginPreset.CUSTOM,
            margins = Margins.all(0f)
        )
        val cells = layout(listOf(portrait(), portrait()), s).single().images.map { it.cell }
        assertEquals(mmToPt(5f), cells[1].top - (cells[0].top + cells[0].height), EPS)
    }

    // ---- Paging ----

    @Test
    fun lastPage_partiallyFilled_keepsGridCells() {
        val s = PdfSettings(orientation = Orientation.PORTRAIT, layout = LayoutPreset.FOUR)
        val images = List(5) { portrait() }
        val pages = layout(images, s)
        assertEquals(listOf(4, 1), pages.map { it.images.size })
        assertEquals(pages[0].images[0].cell, pages[1].images[0].cell)
        assertEquals(images.map { it.id }, pages.flatMap { p -> p.images.map { it.imageId } })
    }

    @Test
    fun twoPerPage_oddCount() {
        val s = PdfSettings(layout = LayoutPreset.TWO)
        assertEquals(listOf(2, 1), layout(List(3) { landscape() }, s).map { it.images.size })
    }

    @Test
    fun forceOnePerPage_overridesLayout() {
        val s = PdfSettings(orientation = Orientation.AUTO, layout = LayoutPreset.FOUR)
        val pages = layout(listOf(landscape(), portrait(), portrait()), s, forceOnePerPage = true)
        assertEquals(3, pages.size)
        assertTrue(pages.all { it.images.size == 1 })
        // AUTO follows the 1/page rule
        assertEquals(listOf(true, false, false), pages.map(::isLandscape))
        assertRect(RectPt(mmToPt(10f), mmToPt(10f), mmToPt(277f), mmToPt(190f)), pages[0].images.single().cell)
    }

    @Test
    fun invalidImages_skipped_emptyGivesNoPages() {
        assertTrue(layout(emptyList()).isEmpty())
        assertTrue(layout(listOf(img(100, 100, valid = false), img(0, 0))).isEmpty())
        val ok = portrait()
        val pages = layout(listOf(img(100, 100, valid = false), ok), PdfSettings(layout = LayoutPreset.TWO))
        assertEquals(listOf(ok.id), pages.single().images.map { it.imageId })
    }

    // ---- Fit to image ----

    @Test
    fun fitToImage_landscape_longSide297PlusMargins() {
        val pages = layout(listOf(landscape()), PdfSettings(pageSize = PageSize.FitToImage))
        val page = pages.single()
        // area 297 x 222.75 mm, margins 10 mm
        assertPageSize(317f, 242.75f, page)
        assertRect(RectPt(mmToPt(10f), mmToPt(10f), mmToPt(297f), mmToPt(222.75f)), page.images.single().cell)
    }

    @Test
    fun fitToImage_portraitAndSquare() {
        val s = PdfSettings(pageSize = PageSize.FitToImage, marginPreset = MarginPreset.NONE)
        val pages = layout(listOf(portrait(), square()), s)
        assertPageSize(222.75f, 297f, pages[0])
        assertPageSize(297f, 297f, pages[1])
    }

    @Test
    fun fitToImage_ratioMatchesOrientedImage() {
        val s = PdfSettings(pageSize = PageSize.FitToImage, marginPreset = MarginPreset.NONE)
        val image = img(1920, 1080, exif = 90) // oriented 1080 x 1920
        val cell = layout(listOf(image), s).single().images.single().cell
        assertEquals(1080f / 1920f, cell.width / cell.height, 0.0001f)
        assertEquals(mmToPt(297f), cell.height, EPS)
    }

    @Test
    fun fitToImage_customMargins_addedPerSide() {
        val s = PdfSettings(
            pageSize = PageSize.FitToImage,
            marginPreset = MarginPreset.CUSTOM,
            margins = Margins(topMm = 1f, bottomMm = 2f, leftMm = 3f, rightMm = 4f)
        )
        val page = layout(listOf(square()), s).single()
        assertPageSize(304f, 300f, page)
        assertRect(RectPt(mmToPt(3f), mmToPt(1f), mmToPt(297f), mmToPt(297f)), page.images.single().cell)
    }

    @Test
    fun fitToImage_forcesOnePerPage_ignoresOrientation() {
        val s = PdfSettings(pageSize = PageSize.FitToImage, layout = LayoutPreset.FOUR, orientation = Orientation.LANDSCAPE)
        val pages = layout(listOf(portrait(), portrait(), landscape()), s)
        assertEquals(3, pages.size)
        assertTrue(pages.all { it.images.size == 1 })
        assertEquals(listOf(false, false, true), pages.map(::isLandscape))
    }

    // ---- Crop (T8.8) ----

    @Test
    fun fitToImage_pageFollowsCropShape() {
        val s = PdfSettings(pageSize = PageSize.FitToImage, marginPreset = MarginPreset.NONE)
        // Landscape 4000 x 3000 cropped to its left half: 2000 x 3000 portrait.
        val cropped = landscape().copy(crop = CropRect(0f, 0f, 0.5f, 1f))
        assertPageSize(198f, 297f, layout(listOf(cropped), s).single())
    }

    @Test
    fun fitToImage_cropThenRotation90_usesRotatedCropShape() {
        val s = PdfSettings(pageSize = PageSize.FitToImage, marginPreset = MarginPreset.NONE)
        // Crop 2000 x 3000 on the raw image, rotated 90° -> 3000 x 2000 landscape.
        val cropped = landscape().copy(crop = CropRect(0f, 0f, 0.5f, 1f), userRotation = 90)
        assertPageSize(297f, 198f, layout(listOf(cropped), s).single())
    }

    @Test
    fun auto_onePerPage_orientationFollowsCrop() {
        val s = PdfSettings(orientation = Orientation.AUTO, layout = LayoutPreset.ONE)
        val portraitCrop = landscape().copy(crop = CropRect(0f, 0f, 0.25f, 1f)) // 1000 x 3000
        val landscapeCrop = portrait().copy(crop = CropRect(0f, 0f, 1f, 0.25f)) // 3000 x 1000
        val pages = layout(listOf(portraitCrop, landscapeCrop), s)
        assertEquals(listOf(false, true), pages.map(::isLandscape))
    }

    private companion object {
        const val EPS = 0.01f
    }
}
