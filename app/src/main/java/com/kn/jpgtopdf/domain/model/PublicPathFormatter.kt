package com.kn.jpgtopdf.domain.model

/**
 * Where exports are saved and how they are named there (spec 03 §6, D30). Pure Kotlin, so the
 * rules can be unit-tested.
 */
object PublicPathFormatter {

    const val FOLDER_NAME = "JPG to PDF"

    /** Export folder relative to the storage root, with the trailing slash MediaStore uses. */
    const val RELATIVE_ROOT = "Documents/$FOLDER_NAME/"

    private const val MAX_ATTEMPTS = 999

    /**
     * Path shown to the user: `Documents/JPG to PDF/<subfolder>/` for a folder export, otherwise
     * `Documents/JPG to PDF/<fileName>`.
     */
    fun display(subfolder: String?, fileName: String?): String = when {
        subfolder != null -> "$RELATIVE_ROOT$subfolder/"
        fileName != null -> "$RELATIVE_ROOT$fileName"
        else -> RELATIVE_ROOT
    }

    /**
     * [name] if [isTaken] is false for it; otherwise `stem (2).ext`, `stem (3).ext`, … with the first
     * free number. The extension is the part after the last dot. Null if no free name is found.
     */
    fun uniqueName(name: String, isTaken: (String) -> Boolean): String? {
        if (!isTaken(name)) return name
        val dot = name.lastIndexOf('.')
        val stem = if (dot > 0) name.substring(0, dot) else name
        val extension = if (dot > 0) name.substring(dot) else ""
        for (number in 2..MAX_ATTEMPTS) {
            val candidate = "$stem ($number)$extension"
            if (!isTaken(candidate)) return candidate
        }
        return null
    }
}
