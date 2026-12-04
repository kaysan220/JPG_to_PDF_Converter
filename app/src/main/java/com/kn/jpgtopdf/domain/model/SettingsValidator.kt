package com.kn.jpgtopdf.domain.model

/** Validation problems, one per input field so the UI can show the error on that field. */
enum class SettingsError {
    CUSTOM_WIDTH_OUT_OF_RANGE,
    CUSTOM_HEIGHT_OUT_OF_RANGE,
    MARGIN_TOP_OUT_OF_RANGE,
    MARGIN_BOTTOM_OUT_OF_RANGE,
    MARGIN_LEFT_OUT_OF_RANGE,
    MARGIN_RIGHT_OUT_OF_RANGE,
    CONTENT_WIDTH_TOO_SMALL,
    CONTENT_HEIGHT_TOO_SMALL
}

/**
 * Checks [PdfSettings] against the limits in the PDF spec. Never throws;
 * an empty list means the settings are valid.
 *
 * - Custom page size: each side 50–1000 mm.
 * - Custom margins (only when [MarginPreset.CUSTOM]): each side 0–50 mm.
 * - Content area (page − margins): width and height ≥ 20 mm. Orientation only swaps
 *   the sides, so it does not affect the result. Skipped for [PageSize.FitToImage],
 *   where the page is built around the image area, and when a size or margin field is
 *   already out of range (only that field's error is reported until it is fixed).
 */
object SettingsValidator {
    const val CUSTOM_SIZE_MIN_MM = 50f
    const val CUSTOM_SIZE_MAX_MM = 1000f
    const val MARGIN_MIN_MM = 0f
    const val MARGIN_MAX_MM = 50f
    const val CONTENT_MIN_MM = 20f

    fun validate(settings: PdfSettings): List<SettingsError> {
        val errors = mutableListOf<SettingsError>()

        val pageSize = settings.pageSize
        if (pageSize is PageSize.Custom) {
            if (!inCustomSizeRange(pageSize.widthMm)) errors += SettingsError.CUSTOM_WIDTH_OUT_OF_RANGE
            if (!inCustomSizeRange(pageSize.heightMm)) errors += SettingsError.CUSTOM_HEIGHT_OUT_OF_RANGE
        }

        val margins = settings.effectiveMargins
        if (settings.marginPreset == MarginPreset.CUSTOM) {
            if (!inMarginRange(margins.topMm)) errors += SettingsError.MARGIN_TOP_OUT_OF_RANGE
            if (!inMarginRange(margins.bottomMm)) errors += SettingsError.MARGIN_BOTTOM_OUT_OF_RANGE
            if (!inMarginRange(margins.leftMm)) errors += SettingsError.MARGIN_LEFT_OUT_OF_RANGE
            if (!inMarginRange(margins.rightMm)) errors += SettingsError.MARGIN_RIGHT_OUT_OF_RANGE
        }

        if (errors.isNotEmpty()) return errors

        val portraitSize = when (pageSize) {
            is PageSize.Preset -> pageSize.type.widthMm to pageSize.type.heightMm
            is PageSize.Custom -> pageSize.widthMm to pageSize.heightMm
            PageSize.FitToImage -> null
        }
        if (portraitSize != null) {
            val (widthMm, heightMm) = portraitSize
            val contentWidth = widthMm - margins.leftMm - margins.rightMm
            val contentHeight = heightMm - margins.topMm - margins.bottomMm
            if (contentWidth < CONTENT_MIN_MM) errors += SettingsError.CONTENT_WIDTH_TOO_SMALL
            if (contentHeight < CONTENT_MIN_MM) errors += SettingsError.CONTENT_HEIGHT_TOO_SMALL
        }

        return errors
    }

    // Written as `x >= min && x <= max` so NaN is rejected.
    private fun inCustomSizeRange(mm: Float) = mm >= CUSTOM_SIZE_MIN_MM && mm <= CUSTOM_SIZE_MAX_MM

    private fun inMarginRange(mm: Float) = mm >= MARGIN_MIN_MM && mm <= MARGIN_MAX_MM
}
