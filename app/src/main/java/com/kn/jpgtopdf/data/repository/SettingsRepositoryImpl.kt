package com.kn.jpgtopdf.data.repository

import android.util.Log
import com.kn.jpgtopdf.data.local.SettingsDataStore
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.domain.model.SettingsValidator
import com.kn.jpgtopdf.domain.repository.SettingsRepository
import com.kn.jpgtopdf.domain.repository.StoredSettings
import java.io.IOException

class SettingsRepositoryImpl(
    private val dataStore: SettingsDataStore
) : SettingsRepository {

    override suspend fun load(): StoredSettings = try {
        val stored = dataStore.read()
        stored.copy(pdfSettings = sanitize(stored.pdfSettings))
    } catch (e: IOException) {
        Log.w(TAG, "Reading saved settings failed, using defaults", e)
        StoredSettings()
    }

    override suspend fun savePdfSettings(settings: PdfSettings) {
        try {
            dataStore.writePdfSettings(settings)
        } catch (e: IOException) {
            // Not fatal: the session keeps working, only the next session starts from older values.
            Log.w(TAG, "Saving PDF settings failed", e)
        }
    }

    override suspend fun saveExportChoice(mode: ExportMode, quality: Quality) {
        try {
            dataStore.writeExportChoice(mode, quality)
        } catch (e: IOException) {
            Log.w(TAG, "Saving export choice failed", e)
        }
    }

    // internal (not private) only so unit tests can call sanitize.
    internal companion object {
        private const val TAG = "SettingsRepository"

        /**
         * Out-of-range stored values (an edited or old file) must not reach the UI:
         * - custom margins outside 0–50 mm are replaced by the default margins, even when
         *   another preset is selected (they would show up once Custom is picked);
         * - orientation and images per page are no longer choosable (T8.9): old stored values
         *   are forced to AUTO / ONE;
         * - settings that still fail [SettingsValidator] are replaced as a whole by the default.
         */
        fun sanitize(settings: PdfSettings): PdfSettings {
            val m = settings.margins
            val marginsInRange = listOf(m.topMm, m.bottomMm, m.leftMm, m.rightMm).all {
                it in SettingsValidator.MARGIN_MIN_MM..SettingsValidator.MARGIN_MAX_MM
            }
            val fixed = (if (marginsInRange) settings else settings.copy(margins = PdfSettings().margins))
                .copy(orientation = Orientation.AUTO, layout = LayoutPreset.ONE)
            return if (SettingsValidator.validate(fixed).isEmpty()) fixed else PdfSettings()
        }
    }
}
