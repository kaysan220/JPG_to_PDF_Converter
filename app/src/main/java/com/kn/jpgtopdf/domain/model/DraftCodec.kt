package com.kn.jpgtopdf.domain.model

/**
 * JSON serialization of a [Draft] (pure Kotlin: the domain layer has no `org.json`, and no
 * serialization dependency is allowed).
 *
 * The document has a `version` number. Fields that are not known are ignored, so a later
 * version can add fields (e.g. crop) and still be read by this one; a higher `version`, a
 * missing required field or malformed text decodes to `null` instead of crashing.
 * Non-finite floats (an unparseable custom size is kept as `NaN`) are written as strings.
 *
 * The optional image field `crop` (`{left, top, right, bottom}`, T8.8) is written only when an
 * image is cropped. It needs no new version: older readers ignore it, and a missing, `null` or
 * malformed crop is read as "no crop".
 */
object DraftCodec {

    private const val VERSION = 1

    fun encode(draft: Draft): String = JsonWriter().apply {
        obj {
            field("version") { number(VERSION) }
            field("settings") { settings(draft.settings) }
            field("images") { array(draft.images) { image(it) } }
        }
    }.toString()

    fun decode(text: String): Draft? = try {
        val root = JsonReader(text).readDocument() as Map<*, *>
        if (root.long("version") != VERSION.toLong()) {
            null
        } else {
            Draft(
                images = root.list("images").map { readImage(it as Map<*, *>) },
                settings = readSettings(root.map("settings"))
            )
        }
    } catch (_: RuntimeException) {
        // ClassCastException, NullPointerException, IllegalArgumentException, JSON errors.
        null
    }

    // ---- writing ----

    private fun JsonWriter.settings(s: PdfSettings) = obj {
        field("pageSize") {
            obj {
                when (val size = s.pageSize) {
                    is PageSize.Preset -> {
                        field("kind") { string(KIND_PRESET) }
                        field("paper") { string(size.type.name) }
                    }
                    PageSize.FitToImage -> field("kind") { string(KIND_FIT) }
                    is PageSize.Custom -> {
                        field("kind") { string(KIND_CUSTOM) }
                        field("widthMm") { float(size.widthMm) }
                        field("heightMm") { float(size.heightMm) }
                    }
                }
            }
        }
        field("orientation") { string(s.orientation.name) }
        field("layout") { string(s.layout.name) }
        field("marginPreset") { string(s.marginPreset.name) }
        field("margins") {
            obj {
                field("topMm") { float(s.margins.topMm) }
                field("bottomMm") { float(s.margins.bottomMm) }
                field("leftMm") { float(s.margins.leftMm) }
                field("rightMm") { float(s.margins.rightMm) }
            }
        }
        field("fitMode") { string(s.fitMode.name) }
    }

    private fun JsonWriter.image(i: ImageItem) = obj {
        field("id") { string(i.id) }
        field("uri") { string(i.uri) }
        field("displayName") { nullableString(i.displayName) }
        field("dateTaken") { nullableNumber(i.dateTaken) }
        field("widthPx") { number(i.widthPx) }
        field("heightPx") { number(i.heightPx) }
        field("sizeBytes") { nullableNumber(i.sizeBytes) }
        field("mimeType") { nullableString(i.mimeType) }
        field("exifRotation") { number(i.exifRotation) }
        field("userRotation") { number(i.userRotation) }
        field("isValid") { bool(i.isValid) }
        field("isTempFile") { bool(i.isTempFile) }
        i.crop?.let { c ->
            field("crop") {
                obj {
                    field("left") { float(c.left) }
                    field("top") { float(c.top) }
                    field("right") { float(c.right) }
                    field("bottom") { float(c.bottom) }
                }
            }
        }
    }

    // ---- reading ----

    private fun readSettings(m: Map<*, *>): PdfSettings {
        val size = m.map("pageSize")
        val margins = m.map("margins")
        return PdfSettings(
            pageSize = when (size.string("kind")) {
                KIND_PRESET -> PageSize.Preset(PaperType.valueOf(size.string("paper")))
                KIND_FIT -> PageSize.FitToImage
                KIND_CUSTOM -> PageSize.Custom(size.float("widthMm"), size.float("heightMm"))
                else -> throw IllegalArgumentException("Unknown page size kind")
            },
            // Old drafts may hold other values; they are forced to the fixed AUTO / ONE (T8.9).
            orientation = Orientation.AUTO,
            layout = LayoutPreset.ONE,
            marginPreset = MarginPreset.valueOf(m.string("marginPreset")),
            margins = Margins(
                margins.float("topMm"), margins.float("bottomMm"),
                margins.float("leftMm"), margins.float("rightMm")
            ),
            fitMode = FitMode.valueOf(m.string("fitMode"))
        )
    }

    private fun readImage(m: Map<*, *>) = ImageItem(
        id = m.string("id"),
        uri = m.string("uri"),
        displayName = m.stringOrNull("displayName"),
        dateTaken = m.longOrNull("dateTaken"),
        widthPx = m.long("widthPx").toInt(),
        heightPx = m.long("heightPx").toInt(),
        sizeBytes = m.longOrNull("sizeBytes"),
        mimeType = m.stringOrNull("mimeType"),
        exifRotation = m.long("exifRotation").toInt(),
        userRotation = m.long("userRotation").toInt(),
        isValid = m.bool("isValid"),
        isTempFile = m.bool("isTempFile"),
        crop = readCrop(m["crop"])
    )

    /** Optional crop; anything unusable means "no crop" rather than a broken draft. */
    private fun readCrop(value: Any?): CropRect? {
        val c = value as? Map<*, *> ?: return null
        return try {
            CropMath.sanitize(CropRect(c.float("left"), c.float("top"), c.float("right"), c.float("bottom")))
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun Map<*, *>.string(key: String): String = this[key] as String
    private fun Map<*, *>.stringOrNull(key: String): String? = this[key] as String?
    private fun Map<*, *>.long(key: String): Long = (this[key] as Double).toLong()
    private fun Map<*, *>.longOrNull(key: String): Long? = (this[key] as Double?)?.toLong()
    private fun Map<*, *>.bool(key: String): Boolean = this[key] as Boolean
    private fun Map<*, *>.map(key: String): Map<*, *> = this[key] as Map<*, *>
    private fun Map<*, *>.list(key: String): List<*> = this[key] as List<*>

    /** A number, or a string for non-finite values (`"NaN"`). */
    private fun Map<*, *>.float(key: String): Float = when (val v = this[key]) {
        is Double -> v.toFloat()
        is String -> v.toFloat()
        else -> throw IllegalArgumentException("Not a number: $key")
    }

    private const val KIND_PRESET = "PRESET"
    private const val KIND_FIT = "FIT"
    private const val KIND_CUSTOM = "CUSTOM"
}

/** Minimal JSON writer: objects, arrays, strings, numbers, booleans and null. */
private class JsonWriter {
    private val out = StringBuilder()
    private var needsComma = false

    override fun toString(): String = out.toString()

    fun obj(body: () -> Unit) {
        out.append('{')
        needsComma = false
        body()
        out.append('}')
        needsComma = true
    }

    fun field(name: String, value: () -> Unit) {
        if (needsComma) out.append(',')
        writeString(name)
        out.append(':')
        needsComma = false
        value()
        needsComma = true
    }

    fun <T> array(items: List<T>, item: (T) -> Unit) {
        out.append('[')
        needsComma = false
        for (it in items) {
            if (needsComma) out.append(',')
            item(it)
            needsComma = true
        }
        out.append(']')
        needsComma = true
    }

    fun string(value: String) = writeString(value)
    fun nullableString(value: String?) {
        if (value == null) out.append("null") else writeString(value)
    }
    fun number(value: Int) { out.append(value) }
    fun nullableNumber(value: Long?) { out.append(value?.toString() ?: "null") }
    fun bool(value: Boolean) { out.append(value) }

    /** Finite floats as numbers (`Float.toString` is valid JSON); `NaN`/infinity as strings. */
    fun float(value: Float) {
        if (value.isFinite()) out.append(value.toString()) else writeString(value.toString())
    }

    private fun writeString(value: String) {
        out.append('"')
        for (c in value) {
            when {
                c == '"' -> out.append("\\\"")
                c == '\\' -> out.append("\\\\")
                c == '\n' -> out.append("\\n")
                c == '\r' -> out.append("\\r")
                c == '\t' -> out.append("\\t")
                c < ' ' -> out.append("\\u").append(c.code.toString(16).padStart(4, '0'))
                else -> out.append(c)
            }
        }
        out.append('"')
    }
}

/**
 * Minimal JSON parser. Objects become `Map<String, Any?>`, arrays `List<Any?>`, numbers
 * `Double`, plus `String`, `Boolean` and `null`. Throws [IllegalArgumentException] on
 * malformed input or trailing text.
 */
private class JsonReader(private val text: String) {
    private var pos = 0

    fun readDocument(): Any? {
        val value = readValue()
        skipWhitespace()
        require(pos == text.length) { "Trailing text at $pos" }
        return value
    }

    private fun readValue(): Any? {
        skipWhitespace()
        require(pos < text.length) { "Unexpected end" }
        return when (val c = text[pos]) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> readString()
            't' -> literal("true", true)
            'f' -> literal("false", false)
            'n' -> literal("null", null)
            else -> {
                require(c == '-' || c.isDigit()) { "Unexpected '$c' at $pos" }
                readNumber()
            }
        }
    }

    private fun readObject(): Map<String, Any?> {
        pos++ // {
        val map = LinkedHashMap<String, Any?>()
        skipWhitespace()
        if (peek() == '}') { pos++; return map }
        while (true) {
            skipWhitespace()
            require(peek() == '"') { "Expected key at $pos" }
            val key = readString()
            skipWhitespace()
            require(next() == ':') { "Expected ':' at ${pos - 1}" }
            map[key] = readValue()
            skipWhitespace()
            when (next()) {
                ',' -> Unit
                '}' -> return map
                else -> throw IllegalArgumentException("Expected , or } at ${pos - 1}")
            }
        }
    }

    private fun readArray(): List<Any?> {
        pos++ // [
        val list = ArrayList<Any?>()
        skipWhitespace()
        if (peek() == ']') { pos++; return list }
        while (true) {
            list += readValue()
            skipWhitespace()
            when (next()) {
                ',' -> Unit
                ']' -> return list
                else -> throw IllegalArgumentException("Expected , or ] at ${pos - 1}")
            }
        }
    }

    private fun readString(): String {
        pos++ // opening quote
        val sb = StringBuilder()
        while (true) {
            require(pos < text.length) { "Unterminated string" }
            val c = text[pos++]
            when (c) {
                '"' -> return sb.toString()
                '\\' -> {
                    require(pos < text.length) { "Unterminated escape" }
                    when (val e = text[pos++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'b' -> sb.append('\b')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'f' -> sb.append('\u000C')
                        'u' -> {
                            require(pos + 4 <= text.length) { "Bad \\u escape" }
                            sb.append(text.substring(pos, pos + 4).toInt(16).toChar())
                            pos += 4
                        }
                        else -> throw IllegalArgumentException("Bad escape '$e'")
                    }
                }
                else -> sb.append(c)
            }
        }
    }

    private fun readNumber(): Double {
        val start = pos
        while (pos < text.length && (text[pos].isDigit() || text[pos] in "+-.eE")) pos++
        return text.substring(start, pos).toDouble()
    }

    private fun literal(word: String, value: Any?): Any? {
        require(text.startsWith(word, pos)) { "Bad literal at $pos" }
        pos += word.length
        return value
    }

    private fun skipWhitespace() {
        while (pos < text.length && text[pos].isWhitespace()) pos++
    }

    private fun peek(): Char? = text.getOrNull(pos)

    private fun next(): Char {
        require(pos < text.length) { "Unexpected end" }
        return text[pos++]
    }
}
