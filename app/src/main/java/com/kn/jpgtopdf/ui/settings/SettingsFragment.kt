package com.kn.jpgtopdf.ui.settings

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.core.view.children
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentSettingsBinding
import com.kn.jpgtopdf.di.ViewModelFactory
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.FitMode
import com.kn.jpgtopdf.domain.model.LayoutPreset
import com.kn.jpgtopdf.domain.model.MarginPreset
import com.kn.jpgtopdf.domain.model.Orientation
import com.kn.jpgtopdf.domain.model.SettingsError
import com.kn.jpgtopdf.domain.model.SettingsValidator
import com.kn.jpgtopdf.domain.repository.PreviewPage
import com.kn.jpgtopdf.ui.SessionViewModel
import com.kn.jpgtopdf.ui.viewer.ImageViewerFragment
import kotlinx.coroutines.launch

/**
 * Page settings. The screen is rendered from [SettingsViewModel.state] only; user input goes to
 * the ViewModel. Listeners ignore callbacks raised while [render] sets values programmatically.
 */
class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    /** The option controls (`content_settings_options.xml`), shared by the portrait and landscape layouts. */
    private val options get() = binding.options

    private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    private val viewModel: SettingsViewModel by viewModels(
        extrasProducer = {
            MutableCreationExtras(defaultViewModelCreationExtras).apply {
                set(ViewModelFactory.SESSION_KEY, session)
            }
        }
    ) { ViewModelFactory }

    /** True while [render] runs, so listeners can tell programmatic changes from user input. */
    private var isRendering = false

    /** The page whose bitmap the ImageView shows, so a bitmap is built only for a new page. */
    private var shownPage: PreviewPage? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSettingsBinding.bind(view)

        setUpPageSize()
        setUpToggles()
        setUpMargins()
        options.textContentError.text =
            getString(R.string.settings_error_content_too_small, SettingsValidator.CONTENT_MIN_MM.toInt())
        binding.buttonNext.setOnClickListener { navigateToExport() }
        setUpPreview()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect(::render) }
                launch { viewModel.preview.collect(::renderPreview) }
                launch {
                    session.unreadableAfterRestore.collect { count ->
                        if (count > 0) {
                            Snackbar.make(binding.root, getString(R.string.restore_unreadable, count), Snackbar.LENGTH_LONG)
                                .setAnchorView(binding.buttonNext)
                                .show()
                            session.onRestoreNoticeShown()
                        }
                    }
                }
            }
        }
    }

    private fun setUpPreview() {
        // The page is rendered to fit the space inside the frame's padding; the ImageView wraps
        // the page, so it cannot be measured itself.
        binding.framePreviewPage.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            viewModel.onPreviewSizeChanged(
                v.width - v.paddingLeft - v.paddingRight,
                v.height - v.paddingTop - v.paddingBottom
            )
        }
        binding.buttonPreviousPage.setOnClickListener { viewModel.onPreviousPage() }
        binding.buttonNextPage.setOnClickListener { viewModel.onNextPage() }
        binding.imagePreview.setOnClickListener { openEditor() }
    }

    /** Tapping the preview page opens the photo editor at the photo on that page (T8.8b). */
    private fun openEditor() {
        val imageId = viewModel.imageIdOnCurrentPage() ?: return
        val navController = findNavController()
        // Ignore a second tap that arrives after navigation has already happened.
        if (navController.currentDestination?.id == R.id.settingsFragment) {
            navController.navigate(R.id.action_settings_to_editor, ImageViewerFragment.args(imageId))
        }
    }

    private fun renderPreview(state: PreviewUiState) {
        val page = state.page
        if (page !== shownPage) {
            shownPage = page
            binding.imagePreview.setImageBitmap(
                page?.let { Bitmap.createBitmap(it.pixels, it.widthPx, it.heightPx, Bitmap.Config.ARGB_8888) }
            )
        }
        binding.imagePreview.contentDescription = if (page != null) {
            getString(R.string.preview_page_description, state.pageIndex + 1, state.pageCount)
        } else {
            getString(R.string.settings_preview_description)
        }

        binding.progressPreview.isVisible = state.isLoading

        val message = when {
            state.error != null -> previewErrorText(state.error, state.errorDetail)
            page == null && !state.isLoading -> getString(R.string.settings_preview_placeholder)
            else -> null
        }
        binding.textPreviewPlaceholder.isVisible = message != null
        if (message != null) binding.textPreviewPlaceholder.text = message

        binding.layoutPreviewNav.isInvisible = state.pageCount == 0
        // Only when there is a page to click: not for the empty or error state.
        binding.textPreviewHint.isVisible = state.pageCount > 0 && state.error == null
        binding.textPageIndicator.text =
            getString(R.string.preview_page_indicator, state.pageIndex + 1, state.pageCount)
        binding.buttonPreviousPage.isEnabled = state.canGoPrevious
        binding.buttonNextPage.isEnabled = state.canGoNext
    }

    private fun previewErrorText(error: ExportError, detail: String?): String = when (error) {
        ExportError.NO_VALID_IMAGES -> getString(R.string.preview_error_no_images)
        ExportError.IMAGE_UNREADABLE ->
            if (detail != null) getString(R.string.preview_error_image, detail)
            else getString(R.string.preview_error_generic)
        ExportError.OUT_OF_MEMORY -> getString(R.string.preview_error_memory)
        ExportError.WRITE_FAILED -> getString(R.string.preview_error_write)
        // Invalid settings never reach the preview engine (SettingsViewModel filters them).
        ExportError.INVALID_SETTINGS, ExportError.UNKNOWN -> getString(R.string.preview_error_generic)
    }

    private fun setUpPageSize() {
        options.dropdownPageSize.setSimpleItems(
            PageSizeOption.entries.map { getString(PAGE_SIZE_LABELS.getValue(it)) }.toTypedArray()
        )
        // The list is never filtered (text is set with filter = false), so position = entry index.
        options.dropdownPageSize.setOnItemClickListener { _, _, position, _ ->
            if (!isRendering) viewModel.onPageSizeSelected(PageSizeOption.entries[position])
        }
        options.editCustomWidth.onUserText(viewModel::onCustomWidthChanged)
        options.editCustomHeight.onUserText(viewModel::onCustomHeightChanged)
    }

    private fun setUpToggles() {
        options.toggleOrientation.onUserCheck(ORIENTATION_BUTTONS, viewModel::onOrientationSelected)
        options.toggleLayout.onUserCheck(LAYOUT_BUTTONS, viewModel::onLayoutSelected)
        options.toggleFit.onUserCheck(FIT_BUTTONS, viewModel::onFitModeSelected)
    }

    private fun setUpMargins() {
        options.chipGroupMargin.setOnCheckedStateChangeListener { _, checkedIds ->
            if (isRendering) return@setOnCheckedStateChangeListener
            val preset = MARGIN_CHIPS.entries.firstOrNull { it.value == checkedIds.firstOrNull() }?.key
            if (preset != null) viewModel.onMarginPresetSelected(preset)
        }
        options.editMarginTop.onUserText { viewModel.onMarginChanged(MarginSide.TOP, it) }
        options.editMarginBottom.onUserText { viewModel.onMarginChanged(MarginSide.BOTTOM, it) }
        options.editMarginLeft.onUserText { viewModel.onMarginChanged(MarginSide.LEFT, it) }
        options.editMarginRight.onUserText { viewModel.onMarginChanged(MarginSide.RIGHT, it) }
    }

    private fun render(state: SettingsUiState) {
        isRendering = true
        try {
            val settings = state.settings
            val errors = state.errors

            val pageSizeLabel = getString(PAGE_SIZE_LABELS.getValue(state.pageSizeOption))
            if (options.dropdownPageSize.text.toString() != pageSizeLabel) {
                options.dropdownPageSize.setText(pageSizeLabel, false)
            }

            val custom = state.customSize
            options.layoutCustomSize.isVisible = custom != null
            if (custom != null) {
                options.editCustomWidth.showMm(custom.widthMm)
                options.editCustomHeight.showMm(custom.heightMm)
            }
            options.inputLayoutCustomWidth.showRangeError(
                SettingsError.CUSTOM_WIDTH_OUT_OF_RANGE in errors, SIZE_MIN, SIZE_MAX
            )
            options.inputLayoutCustomHeight.showRangeError(
                SettingsError.CUSTOM_HEIGHT_OUT_OF_RANGE in errors, SIZE_MIN, SIZE_MAX
            )

            val pageSizeHelp = if (state.isFitToImage) getString(R.string.settings_fit_to_image_help) else null
            if (options.inputLayoutPageSize.helperText?.toString() != pageSizeHelp) {
                options.inputLayoutPageSize.helperText = pageSizeHelp
            }

            options.toggleOrientation.checkIfNeeded(ORIENTATION_BUTTONS.getValue(settings.orientation))
            options.toggleOrientation.setButtonsEnabled(state.isOrientationEnabled)
            options.toggleLayout.checkIfNeeded(LAYOUT_BUTTONS.getValue(settings.layout))
            options.toggleLayout.setButtonsEnabled(state.isLayoutEnabled)
            options.toggleFit.checkIfNeeded(FIT_BUTTONS.getValue(settings.fitMode))

            val marginChip = MARGIN_CHIPS.getValue(settings.marginPreset)
            if (options.chipGroupMargin.checkedChipId != marginChip) options.chipGroupMargin.check(marginChip)

            options.layoutCustomMargins.isVisible = state.showCustomMargins
            if (state.showCustomMargins) {
                val m = settings.margins
                options.editMarginTop.showMm(m.topMm)
                options.editMarginBottom.showMm(m.bottomMm)
                options.editMarginLeft.showMm(m.leftMm)
                options.editMarginRight.showMm(m.rightMm)
            }
            options.inputLayoutMarginTop.showRangeError(
                SettingsError.MARGIN_TOP_OUT_OF_RANGE in errors, MARGIN_MIN, MARGIN_MAX
            )
            options.inputLayoutMarginBottom.showRangeError(
                SettingsError.MARGIN_BOTTOM_OUT_OF_RANGE in errors, MARGIN_MIN, MARGIN_MAX
            )
            options.inputLayoutMarginLeft.showRangeError(
                SettingsError.MARGIN_LEFT_OUT_OF_RANGE in errors, MARGIN_MIN, MARGIN_MAX
            )
            options.inputLayoutMarginRight.showRangeError(
                SettingsError.MARGIN_RIGHT_OUT_OF_RANGE in errors, MARGIN_MIN, MARGIN_MAX
            )

            options.textContentError.isVisible = state.isContentTooSmall

            binding.buttonNext.isEnabled = state.canContinue
        } finally {
            isRendering = false
        }
    }

    /** Forwards text typed by the user; programmatic text set by [render] is ignored. */
    private fun EditText.onUserText(onChanged: (CharSequence?) -> Unit) {
        doAfterTextChanged { if (!isRendering) onChanged(it) }
    }

    /** Overwrites the text only if it does not already show [mm], so typing keeps the cursor. */
    private fun EditText.showMm(mm: Float) {
        if (!MmText.shows(text, mm)) setText(MmText.format(mm))
    }

    private fun TextInputLayout.showRangeError(hasError: Boolean, min: Int, max: Int) {
        val message = if (hasError) getString(R.string.settings_error_range, min, max) else null
        if (error?.toString() != message) error = message
    }

    private fun <T> MaterialButtonToggleGroup.onUserCheck(buttons: Map<T, Int>, onSelected: (T) -> Unit) {
        addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isRendering || !isChecked) return@addOnButtonCheckedListener
            buttons.entries.firstOrNull { it.value == checkedId }?.key?.let(onSelected)
        }
    }

    private fun MaterialButtonToggleGroup.checkIfNeeded(id: Int) {
        if (checkedButtonId != id) check(id)
    }

    /** Disabling the group itself does not disable its buttons. */
    private fun MaterialButtonToggleGroup.setButtonsEnabled(enabled: Boolean) {
        isEnabled = enabled
        children.forEach { it.isEnabled = enabled }
    }

    private fun navigateToExport() {
        // The button is disabled while invalid; this also covers a tap racing a state change.
        if (!viewModel.state.value.canContinue) return
        val navController = findNavController()
        // Ignore a second tap that arrives after navigation has already happened.
        if (navController.currentDestination?.id == R.id.settingsFragment) {
            navController.navigate(R.id.action_settings_to_export)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        shownPage = null
        _binding = null
    }

    private companion object {
        val SIZE_MIN = SettingsValidator.CUSTOM_SIZE_MIN_MM.toInt()
        val SIZE_MAX = SettingsValidator.CUSTOM_SIZE_MAX_MM.toInt()
        val MARGIN_MIN = SettingsValidator.MARGIN_MIN_MM.toInt()
        val MARGIN_MAX = SettingsValidator.MARGIN_MAX_MM.toInt()

        val PAGE_SIZE_LABELS = mapOf(
            PageSizeOption.A4 to R.string.page_size_a4,
            PageSizeOption.F4 to R.string.page_size_f4,
            PageSizeOption.A3 to R.string.page_size_a3,
            PageSizeOption.A5 to R.string.page_size_a5,
            PageSizeOption.LETTER to R.string.page_size_letter,
            PageSizeOption.LEGAL to R.string.page_size_legal,
            PageSizeOption.FIT_TO_IMAGE to R.string.page_size_fit_to_image,
            PageSizeOption.CUSTOM to R.string.page_size_custom
        )

        val ORIENTATION_BUTTONS = mapOf(
            Orientation.PORTRAIT to R.id.button_orientation_portrait,
            Orientation.LANDSCAPE to R.id.button_orientation_landscape,
            Orientation.AUTO to R.id.button_orientation_auto
        )

        val LAYOUT_BUTTONS = mapOf(
            LayoutPreset.ONE to R.id.button_layout_one,
            LayoutPreset.TWO to R.id.button_layout_two,
            LayoutPreset.FOUR to R.id.button_layout_four
        )

        val FIT_BUTTONS = mapOf(
            FitMode.CONTAIN to R.id.button_fit_contain,
            FitMode.COVER to R.id.button_fit_cover
        )

        val MARGIN_CHIPS = mapOf(
            MarginPreset.NONE to R.id.chip_margin_none,
            MarginPreset.NARROW to R.id.chip_margin_narrow,
            MarginPreset.NORMAL to R.id.chip_margin_normal,
            MarginPreset.WIDE to R.id.chip_margin_wide,
            MarginPreset.CUSTOM to R.id.chip_margin_custom
        )
    }
}
