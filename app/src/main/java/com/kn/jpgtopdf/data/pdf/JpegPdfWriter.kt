package com.kn.jpgtopdf.data.pdf

import com.kn.jpgtopdf.domain.model.RectPt
import java.io.BufferedOutputStream
import java.io.Closeable
import java.io.IOException
import java.io.OutputStream
import java.util.Locale

/**
 * Minimal PDF 1.4 writer that embeds images as JPEG (`/DCTDecode`), see D26 and spec 03 §4.
 *
 * Everything is streamed to [output]: every image is written as soon as it is drawn, so only the
 * JPEG bytes of the current image are in memory. Only the features this app needs are supported:
 * pages of a given size with JPEG images, each clipped to a rectangle.
 *
 * Coordinates passed in use the app's convention (points, origin top-left, y down) and are
 * flipped here to PDF user space (origin bottom-left, y up).
 *
 * Usage: [beginPage] → [drawJpeg]… → [endPage], repeated; then [finish]; always [close].
 * Not thread-safe; one instance per file.
 */
class JpegPdfWriter(output: OutputStream) : Closeable {

    private val out = BufferedOutputStream(output, BUFFER_SIZE)
    private var position = 0L

    /** Byte offset of every object; index = object number - 1. -1 = reserved, not yet written. */
    private val offsets = mutableListOf<Long>()
    private val pageObjects = mutableListOf<Int>()

    private val catalogObject = reserveObject()
    private val pagesObject = reserveObject()

    // State of the open page.
    private var pageOpen = false
    private var pageWidth = 0
    private var pageHeight = 0
    private val content = StringBuilder()
    private val pageImages = mutableListOf<Int>()

    private var finished = false

    init {
        writeAscii("%PDF-1.4\n")
        // Binary comment so tools treat the file as binary (PDF 32000 §7.5.2).
        writeBytes(byteArrayOf(0x25, 0xE2.toByte(), 0xE3.toByte(), 0xCF.toByte(), 0xD3.toByte(), 0x0A))
    }

    /** Starts a page of [widthPt] × [heightPt] points. The page background is white. */
    fun beginPage(widthPt: Int, heightPt: Int) {
        check(!finished) { "Writer already finished" }
        check(!pageOpen) { "Previous page not ended" }
        require(widthPt > 0 && heightPt > 0) { "Page size must be positive" }
        pageOpen = true
        pageWidth = widthPt
        pageHeight = heightPt
        content.setLength(0)
        pageImages.clear()
    }

    /**
     * Writes a JPEG image object and draws it on the open page into [dest], clipped to [clip].
     *
     * @param jpeg JPEG data; only the first [length] bytes are used. RGB (3 components), as
     *   produced by `Bitmap.compress(JPEG, …)`.
     * @param pixelWidth width of the JPEG in pixels.
     * @param pixelHeight height of the JPEG in pixels.
     * @param dest where the image is drawn, in points, origin top-left.
     * @param clip clip rectangle (the cell), in points, origin top-left.
     */
    fun drawJpeg(
        jpeg: ByteArray,
        length: Int,
        pixelWidth: Int,
        pixelHeight: Int,
        dest: RectPt,
        clip: RectPt
    ) {
        check(pageOpen) { "No open page" }
        require(length in 1..jpeg.size) { "Invalid JPEG length" }
        require(pixelWidth > 0 && pixelHeight > 0) { "Invalid JPEG size" }

        val imageObject = beginObject()
        writeAscii(
            "<< /Type /XObject /Subtype /Image /Width $pixelWidth /Height $pixelHeight " +
                "/ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length $length >>\n" +
                "stream\n"
        )
        writeBytes(jpeg, length)
        writeAscii("\nendstream\nendobj\n")

        pageImages += imageObject
        val name = "Im${pageImages.size}"
        content.append("q\n")
            .append(num(clip.left)).append(' ')
            .append(num(flipY(clip))).append(' ')
            .append(num(clip.width)).append(' ')
            .append(num(clip.height)).append(" re W n\n")
            .append(num(dest.width)).append(" 0 0 ")
            .append(num(dest.height)).append(' ')
            .append(num(dest.left)).append(' ')
            .append(num(flipY(dest))).append(" cm\n")
            .append('/').append(name).append(" Do\nQ\n")
    }

    /** Writes the content stream and the page object of the open page. */
    fun endPage() {
        check(pageOpen) { "No open page" }

        val contentBytes = content.toString().toByteArray(Charsets.US_ASCII)
        val contentObject = beginObject()
        writeAscii("<< /Length ${contentBytes.size} >>\nstream\n")
        writeBytes(contentBytes)
        writeAscii("\nendstream\nendobj\n")

        val xObjects = pageImages.withIndex()
            .joinToString(" ") { (i, obj) -> "/Im${i + 1} $obj 0 R" }
        val pageObject = beginObject()
        writeAscii(
            "<< /Type /Page /Parent $pagesObject 0 R /MediaBox [0 0 $pageWidth $pageHeight] " +
                "/Resources << /XObject << $xObjects >> >> /Contents $contentObject 0 R >>\n" +
                "endobj\n"
        )
        pageObjects += pageObject

        pageOpen = false
        content.setLength(0)
        pageImages.clear()
    }

    /** Writes the page tree, catalog, cross-reference table and trailer, then flushes. */
    fun finish() {
        check(!finished) { "Writer already finished" }
        check(!pageOpen) { "Last page not ended" }
        check(pageObjects.isNotEmpty()) { "PDF needs at least one page" }

        beginObject(pagesObject)
        val kids = pageObjects.joinToString(" ") { "$it 0 R" }
        writeAscii("<< /Type /Pages /Kids [$kids] /Count ${pageObjects.size} >>\nendobj\n")

        beginObject(catalogObject)
        writeAscii("<< /Type /Catalog /Pages $pagesObject 0 R >>\nendobj\n")

        val xrefOffset = position
        val xref = StringBuilder()
        xref.append("xref\n0 ").append(offsets.size + 1).append('\n')
        // Every entry is exactly 20 bytes including the two-byte end of line " \n".
        xref.append("0000000000 65535 f \n")
        offsets.forEach { offset ->
            check(offset >= 0) { "Object reserved but never written" }
            xref.append(String.format(Locale.US, "%010d 00000 n \n", offset))
        }
        xref.append("trailer\n<< /Size ").append(offsets.size + 1)
            .append(" /Root ").append(catalogObject).append(" 0 R >>\n")
            .append("startxref\n").append(xrefOffset).append("\n%%EOF\n")
        writeAscii(xref.toString())

        out.flush()
        finished = true
    }

    /** Closes the underlying stream. Does not finish the PDF; an unfinished file is invalid. */
    @Throws(IOException::class)
    override fun close() {
        out.close()
    }

    private fun flipY(rect: RectPt): Float = pageHeight - rect.top - rect.height

    private fun reserveObject(): Int {
        offsets += -1L
        return offsets.size
    }

    /** Starts a new object (or a reserved one) at the current position; returns its number. */
    private fun beginObject(number: Int = reserveObject()): Int {
        offsets[number - 1] = position
        writeAscii("$number 0 obj\n")
        return number
    }

    private fun writeAscii(text: String) = writeBytes(text.toByteArray(Charsets.US_ASCII))

    private fun writeBytes(bytes: ByteArray, length: Int = bytes.size) {
        out.write(bytes, 0, length)
        position += length
    }

    private companion object {
        const val BUFFER_SIZE = 64 * 1024

        /** PDF real number: plain decimal (never exponent notation), at most 3 decimals. */
        fun num(value: Float): String {
            val text = String.format(Locale.US, "%.3f", value).trimEnd('0').trimEnd('.')
            return if (text == "-0" || text.isEmpty()) "0" else text
        }
    }
}
