package com.kn.jpgtopdf.domain.model

// The ExportOptions data class (mode + quality + baseName) is added in T5.1.

enum class ExportMode { SINGLE_PDF, SEPARATE_TO_FOLDER, SEPARATE_TO_ZIP }

/** Export quality = maximum image DPI + JPEG quality (spec 02 §7, D26). */
enum class Quality(val maxDpi: Int, val jpegQuality: Int) {
    HIGH(300, 90), BALANCED(150, 85), SMALL(96, 75)
}
