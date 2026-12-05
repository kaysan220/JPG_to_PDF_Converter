package com.kn.jpgtopdf.domain.repository

import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.Quality

/** Choices remembered between sessions. The export file name is never stored. */
data class StoredSettings(
    val pdfSettings: PdfSettings = PdfSettings(),
    val exportMode: ExportMode = ExportMode.SINGLE_PDF,
    val quality: Quality = Quality.BALANCED
)

/** Persistent store of the user's last settings. */
interface SettingsRepository {
    /**
     * The last saved choices. Never throws: anything missing, unreadable, unknown or
     * invalid falls back to the default value.
     */
    suspend fun load(): StoredSettings

    /** Saves [settings]; only call with settings that pass `SettingsValidator`. Never throws. */
    suspend fun savePdfSettings(settings: PdfSettings)

    /** Saves the export mode and quality. Never throws. */
    suspend fun saveExportChoice(mode: ExportMode, quality: Quality)
}
