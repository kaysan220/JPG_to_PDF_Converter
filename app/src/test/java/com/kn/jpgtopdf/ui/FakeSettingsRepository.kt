package com.kn.jpgtopdf.ui

import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.domain.repository.SettingsRepository
import com.kn.jpgtopdf.domain.repository.StoredSettings

/** In-memory [SettingsRepository]; [stored] is what the next session loads. */
class FakeSettingsRepository(var stored: StoredSettings = StoredSettings()) : SettingsRepository {
    val savedPdfSettings = mutableListOf<PdfSettings>()
    val savedExportChoices = mutableListOf<Pair<ExportMode, Quality>>()

    override suspend fun load(): StoredSettings = stored

    override suspend fun savePdfSettings(settings: PdfSettings) {
        savedPdfSettings += settings
        stored = stored.copy(pdfSettings = settings)
    }

    override suspend fun saveExportChoice(mode: ExportMode, quality: Quality) {
        savedExportChoices += mode to quality
        stored = stored.copy(exportMode = mode, quality = quality)
    }
}
