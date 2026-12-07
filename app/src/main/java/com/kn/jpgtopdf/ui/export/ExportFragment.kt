package com.kn.jpgtopdf.ui.export

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.format.Formatter
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.core.widget.TextViewCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentExportBinding
import com.kn.jpgtopdf.di.ViewModelFactory
import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportMode
import com.kn.jpgtopdf.domain.model.Quality
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.launch
import java.io.File

/**
 * Export screen. It is drawn from [ExportViewModel.state] only; user input goes to the ViewModel.
 * Listeners ignore callbacks raised while [render] sets values programmatically.
 */
class ExportFragment : Fragment(R.layout.fragment_export) {

    private var _binding: FragmentExportBinding? = null
    private val binding get() = _binding!!

    private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    private val viewModel: ExportViewModel by viewModels(
        extrasProducer = {
            MutableCreationExtras(defaultViewModelCreationExtras).apply {
                set(ViewModelFactory.SESSION_KEY, session)
            }
        }
    ) { ViewModelFactory }

    private var isRendering = false

    // The dialog lives with the view; the flag is saved so it reopens after rotation or
    // process death.
    private var startNewDialog: AlertDialog? = null
    private var isStartNewDialogOpen = false

    // Shown while the state asks for it, so it comes back after rotation or process death.
    private var deletePreviousDialog: AlertDialog? = null

    // Only API 26–28 need this (D30); from API 29 MediaStore writes without a permission.
    private val requestStoragePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.onGenerateClicked() else viewModel.onStoragePermissionDenied()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isStartNewDialogOpen = savedInstanceState?.getBoolean(KEY_START_NEW_DIALOG) ?: false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_START_NEW_DIALOG, isStartNewDialogOpen)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentExportBinding.bind(view)

        binding.radioGroupMode.setOnCheckedChangeListener { _, checkedId ->
            if (isRendering) return@setOnCheckedChangeListener
            MODE_RADIOS.entries.firstOrNull { it.value == checkedId }?.key?.let(viewModel::onModeSelected)
        }
        binding.toggleQuality.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isRendering || !isChecked) return@addOnButtonCheckedListener
            QUALITY_BUTTONS.entries.firstOrNull { it.value == checkedId }?.key?.let(viewModel::onQualitySelected)
        }
        binding.editName.doAfterTextChanged { if (!isRendering) viewModel.onNameChanged(it?.toString().orEmpty()) }
        binding.buttonGenerate.setOnClickListener { onPrimaryClicked() }
        binding.buttonCancel.setOnClickListener { viewModel.onCancelClicked() }
        binding.buttonShare.setOnClickListener { viewModel.onShareClicked() }
        binding.buttonOpenLocation.setOnClickListener { viewModel.onOpenLocationClicked() }
        binding.buttonStartNew.setOnClickListener { confirmStartNew() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect(::render) }
                launch { viewModel.events.collect(::handleEvent) }
                launch {
                    session.unreadableAfterRestore.collect { count ->
                        if (count > 0) {
                            showMessage(getString(R.string.restore_unreadable, count))
                            session.onRestoreNoticeShown()
                        }
                    }
                }
            }
        }

        // Reopen the confirmation that was showing before a configuration change.
        if (isStartNewDialogOpen) confirmStartNew()
    }

    /**
     * The bottom button: **Buat baru** after a save, otherwise **Buat PDF**. On API 26–28 the
     * storage permission is asked for first, so nothing is created without it.
     */
    private fun onPrimaryClicked() {
        if (viewModel.state.value.isSaved) {
            viewModel.onNewProjectClicked()
        } else if (needsStoragePermission()) {
            requestStoragePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            viewModel.onGenerateClicked()
        }
    }

    private fun needsStoragePermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED

    private fun handleEvent(event: ExportEvent) {
        when (event) {
            is ExportEvent.SavedTo -> showMessage(
                getString(
                    if (event.previousNotDeleted) R.string.export_saved_old_kept else R.string.export_saved_at,
                    event.location
                )
            )
            is ExportEvent.Share -> share(event.filePaths, event.mimeType)
            is ExportEvent.OpenLocation -> openLocation(event.subfolder, event.location)
            ExportEvent.NewProject ->
                // Beranda is the start destination, so it is always on the back stack.
                findNavController().popBackStack(R.id.homeFragment, false)
        }
    }

    /**
     * Opens the share sheet for the cache files at [filePaths] through [FileProvider]
     * (`cache/export/`, see `res/xml/file_paths.xml`): ACTION_SEND for one file,
     * ACTION_SEND_MULTIPLE for several, with read access granted to the receiving app.
     */
    private fun share(filePaths: List<String>, mimeType: String) {
        val context = requireContext()
        val uris = try {
            filePaths.map { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(it)) }
        } catch (_: IllegalArgumentException) {
            // Path outside the shared folders.
            showMessage(R.string.export_share_failed)
            return
        }
        val first = uris.firstOrNull() ?: return
        val send = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, first)
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList<Uri>(uris))
        }
        send.type = mimeType
        // ClipData carries the read grant for every URI through the chooser to the chosen app.
        send.clipData = ClipData.newRawUri(null, first).apply {
            uris.drop(1).forEach { addItem(ClipData.Item(it)) }
        }
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            startActivity(Intent.createChooser(send, getString(R.string.export_share_chooser)))
        } catch (_: ActivityNotFoundException) {
            showMessage(R.string.export_share_no_app)
        }
    }

    /** Opens the result folder in a file manager; without one, shows the path instead. */
    private fun openLocation(subfolder: String?, location: String) {
        try {
            startActivity(FileLocationIntent.create(subfolder))
        } catch (_: ActivityNotFoundException) {
            showLocationPath(location)
        } catch (_: SecurityException) {
            // A handler exists but does not let other apps start it.
            showLocationPath(location)
        }
    }

    private fun showLocationPath(location: String) =
        showMessage(getString(R.string.export_open_location_no_app, location), LOCATION_MAX_LINES)

    /** **Mulai Baru** → confirmation → empty the session and go back to Beranda with a clean back stack. */
    private fun confirmStartNew() {
        if (startNewDialog?.isShowing == true) return
        isStartNewDialogOpen = true
        startNewDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.start_new_title)
            .setMessage(R.string.start_new_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_start_new) { _, _ ->
                // Options are locked while creating or saving; the button is disabled then too.
                if (!viewModel.state.value.optionsEnabled) return@setPositiveButton
                session.startNew()
                // Beranda is the start destination, so it is always on the back stack.
                findNavController().popBackStack(R.id.homeFragment, false)
            }
            // Any close by the user (buttons, back, outside tap); not the dismiss in onDestroyView.
            .setOnDismissListener {
                startNewDialog = null
                isStartNewDialogOpen = false
            }
            .show()
    }

    private fun showMessage(@StringRes message: Int) = showMessage(getString(message))

    private fun showMessage(message: String, maxLines: Int = DEFAULT_MAX_LINES) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAnchorView(binding.buttonGenerate.takeIf { it.isVisible })
            .setTextMaxLines(maxLines)
            .show()
    }

    private fun render(state: ExportUiState) {
        isRendering = true
        try {
            val modeRadio = MODE_RADIOS.getValue(state.mode)
            if (binding.radioGroupMode.checkedRadioButtonId != modeRadio) binding.radioGroupMode.check(modeRadio)
            val qualityButton = QUALITY_BUTTONS.getValue(state.quality)
            if (binding.toggleQuality.checkedButtonId != qualityButton) binding.toggleQuality.check(qualityButton)
            binding.textQualityHelp.setText(QUALITY_HELP.getValue(state.quality))

            // Only write the name if it differs, so typing keeps the cursor.
            if (binding.editName.text?.toString() != state.name) binding.editName.setText(state.name)
            binding.inputLayoutName.suffixText = getString(
                if (state.mode == ExportMode.SEPARATE_TO_ZIP) R.string.export_suffix_zip else R.string.export_suffix_pdf
            )
            binding.inputLayoutName.helperText =
                if (state.mode == ExportMode.SEPARATE_TO_FOLDER) getString(R.string.export_file_name_numbered) else null

            val enabled = state.optionsEnabled
            binding.radioGroupMode.children.forEach { it.isEnabled = enabled }
            binding.toggleQuality.children.forEach { it.isEnabled = enabled }
            binding.inputLayoutName.isEnabled = enabled
            binding.buttonStartNew.isEnabled = enabled

            renderPhase(state)
            renderDeletePreviousDialog(state.confirmDeletePrevious)
        } finally {
            isRendering = false
        }
    }

    /** **Hapus file sebelumnya?** Ya / Tidak; closing it any other way cancels the export. */
    private fun renderDeletePreviousDialog(show: Boolean) {
        if (!show) {
            deletePreviousDialog?.dismiss()
            deletePreviousDialog = null
        } else if (deletePreviousDialog == null) {
            deletePreviousDialog = MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_previous_title)
                .setPositiveButton(R.string.action_yes) { _, _ -> viewModel.onDeletePreviousAnswered(true) }
                .setNegativeButton(R.string.action_no) { _, _ -> viewModel.onDeletePreviousAnswered(false) }
                // Back or tap outside only; not the dismiss() calls of this Fragment.
                .setOnCancelListener { viewModel.onDeletePreviousDismissed() }
                .show()
        }
    }

    private fun renderPhase(state: ExportUiState) {
        val phase = state.phase

        // Bottom area: the progress block while busy, otherwise the primary button.
        binding.layoutProgress.isVisible = state.isBusy
        binding.buttonGenerate.isVisible = !state.isBusy
        binding.buttonGenerate.setText(
            if (state.isSaved) R.string.action_new_project else R.string.action_generate_pdf
        )

        if (phase is ExportPhase.Generating) {
            val known = phase.total > 0
            binding.textProgress.text = if (known) {
                getString(R.string.export_progress, phase.page, phase.total)
            } else {
                getString(R.string.export_progress_preparing)
            }
            if (known) {
                binding.progressExport.isIndeterminate = false
                binding.progressExport.max = phase.total
                binding.progressExport.setProgressCompat(phase.page, true)
            } else {
                binding.progressExport.isIndeterminate = true
            }
        } else if (phase is ExportPhase.Saving) {
            binding.textProgress.text = getString(R.string.export_saving)
            binding.progressExport.isIndeterminate = true
        }

        val saved = phase as? ExportPhase.Saved
        binding.cardResult.isVisible = saved != null
        if (saved != null) {
            binding.textResultPages.text = getString(R.string.export_result_pages, saved.pageCount)
            binding.textResultFiles.text = getString(R.string.export_result_files, saved.fileCount)
            binding.textResultSize.text = getString(
                R.string.export_result_size,
                Formatter.formatShortFileSize(requireContext(), saved.totalBytes)
            )
        }
        binding.buttonShare.isVisible = state.canShare

        val status = when (phase) {
            is ExportPhase.Failed -> failureText(phase.error, phase.detail)
            ExportPhase.Cancelled -> getString(R.string.export_cancelled)
            else -> null
        }
        binding.textStatus.isVisible = status != null
        if (status != null) {
            binding.textStatus.text = status
            val color = MaterialColors.getColor(
                binding.textStatus,
                if (phase is ExportPhase.Failed) androidx.appcompat.R.attr.colorError
                else com.google.android.material.R.attr.colorOnSurfaceVariant
            )
            binding.textStatus.setTextColor(color)
            TextViewCompat.setCompoundDrawableTintList(binding.textStatus, ColorStateList.valueOf(color))
        }
    }

    private fun failureText(error: ExportError, detail: String?): String = when (error) {
        ExportError.NO_VALID_IMAGES -> getString(R.string.export_error_no_images)
        ExportError.IMAGE_UNREADABLE ->
            if (detail != null) getString(R.string.export_error_image, detail)
            else getString(R.string.export_error_generic)
        ExportError.OUT_OF_MEMORY ->
            if (detail != null) getString(R.string.export_error_memory_image, detail)
            else getString(R.string.export_error_memory)
        ExportError.WRITE_FAILED -> getString(R.string.export_error_write)
        ExportError.INVALID_SETTINGS -> getString(R.string.export_error_settings)
        ExportError.STORAGE_PERMISSION_DENIED -> getString(R.string.export_error_storage_permission)
        ExportError.UNKNOWN -> getString(R.string.export_error_generic)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Closed with the view (no window leak); isStartNewDialogOpen is kept so it reopens.
        startNewDialog?.run {
            setOnDismissListener(null)
            dismiss()
        }
        startNewDialog = null
        deletePreviousDialog?.dismiss()
        deletePreviousDialog = null
        _binding = null
    }

    private companion object {
        const val KEY_START_NEW_DIALOG = "start_new_dialog_open"

        const val DEFAULT_MAX_LINES = 2
        // Enough for the whole path, so it is not cut off.
        const val LOCATION_MAX_LINES = 6

        val MODE_RADIOS = mapOf(
            ExportMode.SINGLE_PDF to R.id.radio_mode_single,
            ExportMode.SEPARATE_TO_FOLDER to R.id.radio_mode_folder,
            ExportMode.SEPARATE_TO_ZIP to R.id.radio_mode_zip
        )
        val QUALITY_BUTTONS = mapOf(
            Quality.HIGH to R.id.button_quality_high,
            Quality.BALANCED to R.id.button_quality_balanced,
            Quality.SMALL to R.id.button_quality_small
        )
        val QUALITY_HELP = mapOf(
            Quality.HIGH to R.string.quality_high_help,
            Quality.BALANCED to R.string.quality_balanced_help,
            Quality.SMALL to R.string.quality_small_help
        )
    }
}
