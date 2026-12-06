package com.kn.jpgtopdf.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.ImageListOps
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.PageSize
import com.kn.jpgtopdf.domain.model.PaperType
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.model.SettingsError
import com.kn.jpgtopdf.domain.model.SettingsValidator
import com.kn.jpgtopdf.domain.repository.PreviewPage
import com.kn.jpgtopdf.domain.usecase.GeneratePreviewUseCase
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DecimalFormat

/** Entries of the page size dropdown, in display order. [paper] is null for non-preset sizes. */
enum class PageSizeOption(val paper: PaperType?) {
    A4(PaperType.A4), F4(PaperType.F4), A3(PaperType.A3), A5(PaperType.A5),
    LETTER(PaperType.LETTER), LEGAL(PaperType.LEGAL), FIT_TO_IMAGE(null), CUSTOM(null)
}

enum class MarginSide { TOP, BOTTOM, LEFT, RIGHT }

/** Everything the Settings screen renders; derived from the session's [PdfSettings]. */
data class SettingsUiState(
    val settings: PdfSettings,
    val errors: Set<SettingsError>
) {
    val pageSizeOption: PageSizeOption
        get() = when (val size = settings.pageSize) {
            is PageSize.Preset -> PageSizeOption.entries.first { it.paper == size.type }
            PageSize.FitToImage -> PageSizeOption.FIT_TO_IMAGE
            is PageSize.Custom -> PageSizeOption.CUSTOM
        }

    /** Custom width/height, only when the page size is [PageSize.Custom]. */
    val customSize: PageSize.Custom? get() = settings.pageSize as? PageSize.Custom

    val showCustomMargins: Boolean get() = settings.marginPreset == MarginPreset.CUSTOM

    val isContentTooSmall: Boolean
        get() = SettingsError.CONTENT_WIDTH_TOO_SMALL in errors ||
            SettingsError.CONTENT_HEIGHT_TOO_SMALL in errors

    /**
     * Sesuai Gambar forces 1 image per page and the page follows each image, so orientation and
     * layout do not apply. Their stored values are kept (not shown as changed) and come back
     * when another page size is chosen.
     */
    val isFitToImage: Boolean get() = settings.pageSize == PageSize.FitToImage

    val isOrientationEnabled: Boolean get() = !isFitToImage

    val isLayoutEnabled: Boolean get() = !isFitToImage

    /** Next to Export is only allowed with settings the PDF engine accepts. */
    val canContinue: Boolean get() = errors.isEmpty()
}

/**
 * The page preview. [page] is the page on screen; it stays visible while a newer one is being
 * generated or rendered ([isLoading]), so the preview does not flash empty on every change.
 *
 * @param error why the preview could not be made; [page] is null then.
 * @param errorDetail optional context for [error], e.g. the name of the unreadable image.
 */
data class PreviewUiState(
    val page: PreviewPage? = null,
    val isGenerating: Boolean = false,
    val isRendering: Boolean = false,
    val error: ExportError? = null,
    val errorDetail: String? = null
) {
    val isLoading: Boolean get() = isGenerating || isRendering

    /** 0-based index of the page on screen. */
    val pageIndex: Int get() = page?.pageIndex ?: 0

    val pageCount: Int get() = page?.pageCount ?: 0

    val canGoPrevious: Boolean get() = pageIndex > 0

    val canGoNext: Boolean get() = pageIndex < pageCount - 1
}

/** Space available for the rendered page, in pixels. */
data class PreviewSize(val widthPx: Int, val heightPx: Int)

/**
 * Maps Settings screen actions to changes of the session's [PdfSettings]. The settings live in
 * [SessionViewModel] (part of the session, saved in its `SavedStateHandle`); this ViewModel only
 * translates and validates. Setting a value that is already current is a no-op, so the UI may
 * call these from listeners that also fire for programmatic changes.
 */
@OptIn(FlowPreview::class)
class SettingsViewModel(
    private val session: SessionViewModel,
    private val generatePreview: GeneratePreviewUseCase,
    private val previewDebounceMillis: Long = PREVIEW_DEBOUNCE_MILLIS
) : ViewModel() {

    val state: StateFlow<SettingsUiState> = session.settings
        .map(::toUiState)
        .stateIn(viewModelScope, SharingStarted.Eagerly, toUiState(session.settings.value))

    private val _preview = MutableStateFlow(PreviewUiState())
    val preview: StateFlow<PreviewUiState> = _preview.asStateFlow()

    /** Page the user asked for; clamped once the page count of the new preview is known. */
    private val requestedPage = MutableStateFlow(0)

    private val previewSize = MutableStateFlow<PreviewSize?>(null)

    /**
     * The preview PDF currently on disk; null after a failed generation. A new instance per
     * generation, so even an identical result triggers a new render.
     */
    private val generatedPdf = MutableStateFlow<GeneratedPdf?>(null)

    private class GeneratedPdf(val pageCount: Int)

    private data class PreviewInput(val images: List<ImageItem>, val settings: PdfSettings)

    init {
        // Settings/images change → wait until they stop changing → build the preview PDF.
        // collectLatest cancels a generation that is overtaken by a newer change.
        // Invalid settings never reach the engine; the last valid preview stays (spec 04 §3).
        viewModelScope.launch {
            combine(session.state.map { it.images }.distinctUntilChanged(), session.settings, ::PreviewInput)
                .filter { SettingsValidator.validate(it.settings).isEmpty() }
                .distinctUntilChanged()
                .onEach { _preview.update { it.copy(isGenerating = true) } }
                .debounce(previewDebounceMillis)
                .collectLatest(::generate)
        }
        // New PDF, other page or other view size → render that one page.
        viewModelScope.launch {
            combine(generatedPdf, requestedPage, previewSize, ::Triple)
                .collectLatest { (pdf, page, size) -> render(pdf, page, size) }
        }
    }

    /** The preview area got a (new) size, e.g. after layout or rotation. */
    fun onPreviewSizeChanged(widthPx: Int, heightPx: Int) {
        if (widthPx > 0 && heightPx > 0) previewSize.value = PreviewSize(widthPx, heightPx)
    }

    fun onPreviousPage() = requestedPage.update { (it - 1).coerceAtLeast(0) }

    /**
     * Id of the (first) image on the preview page now on screen, to open the photo editor there;
     * null if no page is shown. Unreadable images are not in the PDF, so they are skipped.
     */
    fun imageIdOnCurrentPage(): String? {
        val page = _preview.value.page ?: return null
        val settings = session.settings.value
        val perPage = if (settings.pageSize == PageSize.FitToImage) 1 else settings.layout.perPage
        return ImageListOps.firstImageOnPage(session.state.value.images, page.pageIndex, perPage)?.id
    }

    fun onNextPage() {
        val pageCount = generatedPdf.value?.pageCount ?: return
        requestedPage.update { (it + 1).coerceAtMost(pageCount - 1) }
    }

    private suspend fun generate(input: PreviewInput) {
        when (val result = generatePreview(input.images, input.settings)) {
            is ExportResult.Success -> {
                // Rendering follows right away; keep the indicator on in between.
                _preview.update { it.copy(isGenerating = false, isRendering = true) }
                generatedPdf.value = GeneratedPdf(result.pageCount)
            }
            is ExportResult.Failure -> {
                generatedPdf.value = null // Also cancels a render of the old file.
                _preview.value = PreviewUiState(error = result.error, errorDetail = result.detail)
            }
            ExportResult.Cancelled -> Unit // Not returned by the repository; nothing to show.
        }
    }

    private suspend fun render(pdf: GeneratedPdf?, requested: Int, size: PreviewSize?) {
        if (pdf == null || size == null) return
        // Fewer pages than before: move to the last one (this re-triggers the render).
        val index = requested.coerceIn(0, (pdf.pageCount - 1).coerceAtLeast(0))
        if (index != requested) {
            requestedPage.value = index
            return
        }
        _preview.update { it.copy(isRendering = true) }
        val page = generatePreview.renderPage(index, size.widthPx, size.heightPx)
        _preview.update {
            if (page == null) {
                PreviewUiState(isGenerating = it.isGenerating, error = ExportError.UNKNOWN)
            } else {
                it.copy(page = page, isRendering = false, error = null, errorDetail = null)
            }
        }
    }

    /**
     * Switching to [PageSizeOption.CUSTOM] starts from the dimensions of the current preset
     * (A4 when coming from Sesuai Gambar); an existing custom size is kept.
     */
    fun onPageSizeSelected(option: PageSizeOption) = session.updateSettings { s ->
        val newSize = when (option) {
            PageSizeOption.FIT_TO_IMAGE -> PageSize.FitToImage
            PageSizeOption.CUSTOM -> s.pageSize as? PageSize.Custom ?: customFrom(s.pageSize)
            else -> PageSize.Preset(checkNotNull(option.paper))
        }
        s.copy(pageSize = newSize)
    }

    /** Ignored unless the page size is custom (e.g. text restored into a hidden field). */
    fun onCustomWidthChanged(text: CharSequence?) = session.updateSettings { s ->
        val size = s.pageSize as? PageSize.Custom ?: return@updateSettings s
        s.copy(pageSize = size.copy(widthMm = MmText.parse(text)))
    }

    fun onCustomHeightChanged(text: CharSequence?) = session.updateSettings { s ->
        val size = s.pageSize as? PageSize.Custom ?: return@updateSettings s
        s.copy(pageSize = size.copy(heightMm = MmText.parse(text)))
    }

    fun onOrientationSelected(orientation: Orientation) =
        session.updateSettings { it.copy(orientation = orientation) }

    fun onLayoutSelected(layout: LayoutPreset) = session.updateSettings { it.copy(layout = layout) }

    /** Choosing CUSTOM brings back the custom margins entered last time (default 10 mm). */
    fun onMarginPresetSelected(preset: MarginPreset) =
        session.updateSettings { it.copy(marginPreset = preset) }

    /** Ignored unless the margin preset is CUSTOM. */
    fun onMarginChanged(side: MarginSide, text: CharSequence?) = session.updateSettings { s ->
        if (s.marginPreset != MarginPreset.CUSTOM) return@updateSettings s
        val mm = MmText.parse(text)
        val m = s.margins
        s.copy(
            margins = when (side) {
                MarginSide.TOP -> m.copy(topMm = mm)
                MarginSide.BOTTOM -> m.copy(bottomMm = mm)
                MarginSide.LEFT -> m.copy(leftMm = mm)
                MarginSide.RIGHT -> m.copy(rightMm = mm)
            }
        )
    }

    fun onFitModeSelected(fitMode: FitMode) = session.updateSettings { it.copy(fitMode = fitMode) }

    private fun toUiState(settings: PdfSettings) =
        SettingsUiState(settings, SettingsValidator.validate(settings).toSet())

    private fun customFrom(size: PageSize): PageSize.Custom {
        val paper = (size as? PageSize.Preset)?.type ?: PaperType.A4
        return PageSize.Custom(paper.widthMm, paper.heightMm)
    }

    private companion object {
        /** Spec 03 §5. */
        const val PREVIEW_DEBOUNCE_MILLIS = 300L
    }
}

/**
 * Conversion between millimetre text fields and values. Both `.` and `,` are accepted as the
 * decimal separator; text that is not a number becomes `NaN`, which `SettingsValidator` rejects,
 * so an empty or half-typed field shows an error instead of silently keeping an old value.
 */
internal object MmText {

    fun parse(text: CharSequence?): Float =
        text?.toString()?.trim()?.replace(',', '.')?.toFloatOrNull() ?: Float.NaN

    /** Up to 2 decimals with the device's decimal separator; `NaN` → empty text. */
    fun format(mm: Float): String = if (mm.isNaN()) "" else DecimalFormat("0.##").format(mm.toDouble())

    /** True if [text] already shows [mm], so the field must not be overwritten (keeps the cursor). */
    fun shows(text: CharSequence?, mm: Float): Boolean {
        val current = parse(text)
        return current == mm || (current.isNaN() && mm.isNaN())
    }
}
