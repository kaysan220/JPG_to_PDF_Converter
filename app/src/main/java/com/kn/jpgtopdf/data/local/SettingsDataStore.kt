package com.kn.jpgtopdf.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Margins
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PaperType
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.domain.repository.StoredSettings
import kotlinx.coroutines.flow.first

// One DataStore per process for this file name (required by DataStore).
// A corrupt file is replaced with empty preferences instead of failing every read.
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/**
 * Preferences DataStore holding [StoredSettings], one key per field
 * (enums by name, sizes in mm as floats).
 *
 * Reading is field by field: a missing, wrongly typed, non-finite or unknown value only
 * resets that field (or the page size / margin group it belongs to) to its default.
 * Range checks are left to the repository. Read and write errors (IOException) are
 * thrown to the caller.
 */
class SettingsDataStore(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    suspend fun read(): StoredSettings {
        val prefs = dataStore.data.first()
        val version = prefs.asMap()[VERSION]
        // Nothing saved yet, or written by an unknown format version.
        if (version != FORMAT_VERSION) return StoredSettings()
        return StoredSettings(
            pdfSettings = prefs.readPdfSettings(),
            exportMode = prefs.enum<ExportMode>(EXPORT_MODE) ?: ExportMode.SINGLE_PDF,
            quality = prefs.enum<Quality>(QUALITY) ?: Quality.BALANCED
        )
    }

    suspend fun writePdfSettings(settings: PdfSettings) {
        dataStore.edit { prefs ->
            prefs[VERSION] = FORMAT_VERSION
            prefs.writePdfSettings(settings)
        }
    }

    suspend fun writeExportChoice(mode: ExportMode, quality: Quality) {
        dataStore.edit { prefs ->
            prefs[VERSION] = FORMAT_VERSION
            prefs[EXPORT_MODE] = mode.name
            prefs[QUALITY] = quality.name
        }
    }

    private fun Preferences.readPdfSettings(): PdfSettings {
        val default = PdfSettings()
        val pageSize = when (string(PAGE_SIZE_KIND)) {
            KIND_PRESET -> enum<PaperType>(PAPER_TYPE)?.let { PageSize.Preset(it) }
            KIND_FIT -> PageSize.FitToImage
            KIND_CUSTOM -> {
                val width = float(CUSTOM_WIDTH)
                val height = float(CUSTOM_HEIGHT)
                if (width != null && height != null) PageSize.Custom(width, height) else null
            }
            else -> null
        }
        val top = float(MARGIN_TOP)
        val bottom = float(MARGIN_BOTTOM)
        val left = float(MARGIN_LEFT)
        val right = float(MARGIN_RIGHT)
        val margins = if (top != null && bottom != null && left != null && right != null) {
            Margins(top, bottom, left, right)
        } else {
            null
        }
        return PdfSettings(
            pageSize = pageSize ?: default.pageSize,
            orientation = enum<Orientation>(ORIENTATION) ?: default.orientation,
            layout = enum<LayoutPreset>(LAYOUT) ?: default.layout,
            marginPreset = enum<MarginPreset>(MARGIN_PRESET) ?: default.marginPreset,
            margins = margins ?: default.margins,
            fitMode = enum<FitMode>(FIT_MODE) ?: default.fitMode
        )
    }

    private fun MutablePreferences.writePdfSettings(settings: PdfSettings) {
        when (val size = settings.pageSize) {
            is PageSize.Preset -> {
                this[PAGE_SIZE_KIND] = KIND_PRESET
                this[PAPER_TYPE] = size.type.name
            }
            PageSize.FitToImage -> this[PAGE_SIZE_KIND] = KIND_FIT
            is PageSize.Custom -> {
                this[PAGE_SIZE_KIND] = KIND_CUSTOM
                this[CUSTOM_WIDTH] = size.widthMm
                this[CUSTOM_HEIGHT] = size.heightMm
            }
        }
        this[ORIENTATION] = settings.orientation.name
        this[LAYOUT] = settings.layout.name
        this[MARGIN_PRESET] = settings.marginPreset.name
        this[MARGIN_TOP] = settings.margins.topMm
        this[MARGIN_BOTTOM] = settings.margins.bottomMm
        this[MARGIN_LEFT] = settings.margins.leftMm
        this[MARGIN_RIGHT] = settings.margins.rightMm
        this[FIT_MODE] = settings.fitMode.name
    }

    // Read through asMap() with safe casts: a value stored under the same name with another
    // type yields null instead of a ClassCastException.
    private fun Preferences.string(key: Preferences.Key<String>): String? = asMap()[key] as? String

    private fun Preferences.float(key: Preferences.Key<Float>): Float? =
        (asMap()[key] as? Float)?.takeIf { it.isFinite() }

    private inline fun <reified T : Enum<T>> Preferences.enum(key: Preferences.Key<String>): T? =
        string(key)?.let { name -> enumValues<T>().firstOrNull { it.name == name } }

    private companion object {
        const val FORMAT_VERSION = 1
        const val KIND_PRESET = "PRESET"
        const val KIND_FIT = "FIT"
        const val KIND_CUSTOM = "CUSTOM"

        val VERSION = intPreferencesKey("format_version")
        val PAGE_SIZE_KIND = stringPreferencesKey("page_size_kind")
        val PAPER_TYPE = stringPreferencesKey("paper_type")
        val CUSTOM_WIDTH = floatPreferencesKey("custom_width_mm")
        val CUSTOM_HEIGHT = floatPreferencesKey("custom_height_mm")
        val ORIENTATION = stringPreferencesKey("orientation")
        val LAYOUT = stringPreferencesKey("layout")
        val MARGIN_PRESET = stringPreferencesKey("margin_preset")
        val MARGIN_TOP = floatPreferencesKey("margin_top_mm")
        val MARGIN_BOTTOM = floatPreferencesKey("margin_bottom_mm")
        val MARGIN_LEFT = floatPreferencesKey("margin_left_mm")
        val MARGIN_RIGHT = floatPreferencesKey("margin_right_mm")
        val FIT_MODE = stringPreferencesKey("fit_mode")
        val EXPORT_MODE = stringPreferencesKey("export_mode")
        val QUALITY = stringPreferencesKey("quality")
    }
}
