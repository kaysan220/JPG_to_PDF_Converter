package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportMode
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Builds export file names (spec 02 §8). The time is injected; nothing reads the clock here. */
class GenerateFileNameUseCase {

    /** `JPG to PDF-yyyyMMdd-HHmmss` (24-hour). */
    fun defaultBaseName(time: LocalDateTime): String =
        "$PREFIX-${time.format(TIME_FORMAT)}"

    /**
     * Cleans a user-typed base name: removes forbidden and control characters, trims, drops a
     * trailing `.pdf`, removes dots and spaces at both ends (so `..` cannot become a folder name
     * that points outside `Documents/JPG to PDF`), limits to [MAX_BASE_LENGTH]. If nothing is left
     * (empty, or only dots such as `.` or `..`), returns [defaultBaseName].
     */
    fun sanitize(input: String, time: LocalDateTime): String {
        // Trailing edge first, so that `..pdf` still ends in `.pdf` and `nama.pdf.` loses its dot.
        var name = input.filterNot { it in FORBIDDEN || it.isISOControl() }.trimEnd(::isEdge)
        if (name.endsWith(".pdf", ignoreCase = true)) {
            name = name.dropLast(".pdf".length).trimEnd(::isEdge)
        }
        name = name.take(MAX_BASE_LENGTH).trim(::isEdge)
        return name.ifEmpty { defaultBaseName(time) }
    }

    /** Whitespace and dots. Dots at the start would make a hidden file or folder. */
    private fun isEdge(c: Char): Boolean = c.isWhitespace() || c == '.'

    /**
     * PDF file names for [count] images. SINGLE_PDF → one name; separate modes → one numbered
     * name per image (min 3 digits, wider if [count] ≥ 1000). For SEPARATE_TO_ZIP these are the
     * entries inside the archive; the archive itself is [zipFileName].
     */
    fun fileNames(base: String, mode: ExportMode, count: Int): List<String> = when (mode) {
        ExportMode.SINGLE_PDF -> listOf("$base.pdf")
        ExportMode.SEPARATE_TO_FOLDER, ExportMode.SEPARATE_TO_ZIP -> {
            val digits = maxOf(3, count.toString().length)
            (1..count).map { "${base}_${it.toString().padStart(digits, '0')}.pdf" }
        }
    }

    fun zipFileName(base: String): String = "$base.zip"

    private companion object {
        const val PREFIX = "JPG to PDF"
        const val MAX_BASE_LENGTH = 100
        val FORBIDDEN = setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')
        val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
    }
}
