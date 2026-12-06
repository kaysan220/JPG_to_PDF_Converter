package com.kn.jpgtopdf.ui.manage

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import coil3.load
import coil3.request.transformations
import coil3.size.Scale
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.DialogImageViewerBinding
import com.kn.jpgtopdf.databinding.FragmentManageBinding
import com.kn.jpgtopdf.di.ViewModelFactory
import com.kn.jpgtopdf.ui.ImageSourceLauncher
import com.kn.jpgtopdf.ui.SessionEvent
import com.kn.jpgtopdf.ui.SessionState
import com.kn.jpgtopdf.ui.SessionViewModel
import com.kn.jpgtopdf.ui.ViewMode
import kotlinx.coroutines.launch

class ManageFragment : Fragment(R.layout.fragment_manage) {

    private var _binding: FragmentManageBinding? = null
    private val binding get() = _binding!!

    private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    private val imageSources = ImageSourceLauncher(this, { session }, ::showMessage)

    private val adapter = ImageAdapter(
        onRemoveClick = { id -> session.removeImage(id) },
        onRotateClick = { id -> session.rotateImage(id) },
        onImageClick = ::showImageViewer
    )

    // Holds the RecyclerView, so it lives with the view, not the Fragment.
    private var itemTouchHelper: ItemTouchHelper? = null

    // Image viewer: the dialog lives with the view; the id is saved so it reopens after rotation.
    private var viewerDialog: AlertDialog? = null
    private var viewerImageId: String? = null

    // "Tinggalkan dan buang proyek?" dialog: lives with the view; the flag is saved so it reopens
    // after rotation and process death (same pattern as the viewer).
    private var leaveDialog: AlertDialog? = null
    private var isLeaveDialogOpen = false

    // Back (system and Up) asks first while the session holds images; otherwise it leaves directly.
    private val leaveCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = showLeaveDialog()
    }

    // Mode currently applied to the list; null until the view is set up.
    private var appliedMode: ViewMode? = null

    private val viewModeMenu = object : MenuProvider {
        override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
            menuInflater.inflate(R.menu.menu_manage, menu)
        }

        // The icon shows the mode that a tap switches to.
        override fun onPrepareMenu(menu: Menu) {
            val item = menu.findItem(R.id.action_view_mode) ?: return
            if (appliedMode == ViewMode.LIST) {
                item.setIcon(R.drawable.ic_view_grid)
                item.setTitle(R.string.manage_action_view_grid)
            } else {
                item.setIcon(R.drawable.ic_view_list)
                item.setTitle(R.string.manage_action_view_list)
            }
        }

        override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
            if (menuItem.itemId != R.id.action_view_mode) return false
            session.toggleViewMode()
            return true
        }
    }

    // setupActionBarWithNavController sets the destination label on every destination change,
    // which can run after this view is already STARTED (e.g. returning from Settings).
    // Registered after MainActivity's listener, so it runs later and restores "n gambar".
    private val titleListener = NavController.OnDestinationChangedListener { _, destination, _ ->
        if (destination.id == R.id.manageFragment) showImageCountTitle()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedInstanceState?.getString(KEY_VIEWER_IMAGE_ID)?.let { viewerImageId = it }
        isLeaveDialogOpen = savedInstanceState?.getBoolean(KEY_LEAVE_DIALOG) ?: false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        viewerImageId?.let { outState.putString(KEY_VIEWER_IMAGE_ID, it) }
        outState.putBoolean(KEY_LEAVE_DIALOG, isLeaveDialogOpen)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentManageBinding.bind(view)

        appliedMode = null
        binding.recyclerImages.apply {
            setHasFixedSize(true)
        }
        applyViewMode(session.viewMode.value)
        itemTouchHelper = ItemTouchHelper(ImageDragCallback(adapter, ::onImageDropped))
            .also { it.attachToRecyclerView(binding.recyclerImages) }

        binding.fabAdd.setOnClickListener { imageSources.showSourceMenu(it, includeCamera = true) }
        binding.buttonEmptyAdd.setOnClickListener { imageSources.showSourceMenu(it, includeCamera = true) }
        binding.buttonNext.setOnClickListener { navigateToSettings() }

        // Invoked immediately with the current destination as well.
        findNavController().addOnDestinationChangedListener(titleListener)

        // Removed automatically when the view is destroyed.
        requireActivity().addMenuProvider(viewModeMenu, viewLifecycleOwner, Lifecycle.State.RESUMED)
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, leaveCallback)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { session.state.collect(::render) }
                launch { session.viewMode.collect(::applyViewMode) }
                // Collected here too, so events raised on this screen are never left in the
                // buffer for Home (the channel delivers each event to one collector only).
                launch {
                    session.events.collect { event ->
                        when (event) {
                            is SessionEvent.ImportFinished -> Unit // Already on this screen.
                            is SessionEvent.LaunchCamera -> imageSources.launchCamera(event.uri)
                            SessionEvent.CameraFileFailed -> showMessage(R.string.camera_prepare_failed)
                            is SessionEvent.ImageRemoved -> showUndoRemove(event.id)
                            SessionEvent.DraftSaved -> navigateHome()
                            SessionEvent.DraftSaveFailed -> showMessage(R.string.draft_save_failed)
                            SessionEvent.DraftOpened -> Unit // Only raised on Beranda.
                        }
                    }
                }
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

        // Reopen the viewer that was showing before a configuration change.
        viewerImageId?.let(::showImageViewer)
        if (isLeaveDialogOpen) showLeaveDialog()
    }

    private fun render(state: SessionState) {
        adapter.submitImages(state.images)
        showImageCountTitle()
        leaveCallback.isEnabled = state.images.isNotEmpty()

        val isEmpty = state.images.isEmpty()
        binding.layoutEmpty.isVisible = isEmpty && !state.isLoading
        binding.textLoading.isVisible = isEmpty && state.isLoading
        binding.fabAdd.isVisible = !isEmpty
        binding.fabAdd.isEnabled = !state.isLoading
        binding.buttonEmptyAdd.isEnabled = !state.isLoading
        if (state.isLoading) binding.progressLoading.show() else binding.progressLoading.hide()
        // Wait for a running import, so Settings and Export see the whole list.
        binding.buttonNext.isEnabled = !state.isLoading && state.images.any { it.isValid }

        val invalidCount = state.images.count { !it.isValid }
        binding.textInvalidInfo.isVisible = invalidCount > 0
        if (invalidCount > 0) {
            binding.textInvalidInfo.text = getString(R.string.manage_invalid_info, invalidCount)
        }
    }

    /**
     * Switches the list between grid and one-column rows. Keeps the first visible item in view
     * and resets the adapter so rows are inflated with the other layout.
     */
    private fun applyViewMode(mode: ViewMode) {
        if (mode == appliedMode) return
        val list = binding.recyclerImages
        val firstVisible = (list.layoutManager as? LinearLayoutManager)?.findFirstVisibleItemPosition() ?: 0
        appliedMode = mode
        adapter.viewMode = mode
        list.layoutManager = when (mode) {
            ViewMode.GRID -> GridLayoutManager(requireContext(), spanCount())
            ViewMode.LIST -> LinearLayoutManager(requireContext())
        }
        list.adapter = adapter
        if (firstVisible > 0) list.scrollToPosition(firstVisible)
        requireActivity().invalidateMenu()
    }

    /**
     * Commits a finished drag once. The indices refer to the list at drag start; if the session
     * list changed meanwhile so that [from] no longer holds [id], the drag is dropped.
     * Resubmitting the session list updates the badges, or restores the order if not moved.
     */
    private fun onImageDropped(id: String, from: Int, to: Int) {
        if (session.state.value.images.getOrNull(from)?.id == id) session.moveImage(from, to)
        adapter.submitImages(session.state.value.images)
    }

    /**
     * Undo puts the image back; any other dismissal (timeout, swipe, a newer removal,
     * leaving the screen or rotating) makes the removal final.
     */
    private fun showUndoRemove(id: String) {
        Snackbar.make(binding.coordinator, R.string.manage_image_removed, Snackbar.LENGTH_LONG)
            .setAction(R.string.action_undo) { session.undoRemove(id) }
            .addCallback(object : BaseTransientBottomBar.BaseCallback<Snackbar>() {
                override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                    if (event != DISMISS_EVENT_ACTION) session.confirmRemove(id)
                }
            })
            .show()
    }

    /**
     * Shows image [id] larger, with its `totalRotation` (Coil's own EXIF rotation is off app-wide).
     * Decoded at screen size, never full size. Ignored if the image is gone or invalid.
     */
    private fun showImageViewer(id: String) {
        val images = session.state.value.images
        val index = images.indexOfFirst { it.id == id }
        val image = images.getOrNull(index)?.takeIf { it.isValid }
        viewerDialog?.run {
            setOnDismissListener(null)
            dismiss()
        }
        viewerDialog = null
        viewerImageId = null
        if (image == null) return

        val number = index + 1
        val metrics = resources.displayMetrics
        val rotation = image.totalRotation
        // Coil sizes the decode before the rotation is applied, so for 90/270 the box is swapped;
        // the rotated bitmap then fits the screen in its displayed orientation.
        val (decodeWidth, decodeHeight) = if (rotation % 180 == 0) {
            metrics.widthPixels to metrics.heightPixels
        } else {
            metrics.heightPixels to metrics.widthPixels
        }

        val viewer = DialogImageViewerBinding.inflate(layoutInflater)
        viewer.imageViewer.maxHeight = (metrics.heightPixels * VIEWER_MAX_HEIGHT_FRACTION).toInt()
        viewer.imageViewer.contentDescription = getString(R.string.manage_item_description, number)
        viewer.imageViewer.load(image.uri.toUri()) {
            size(decodeWidth, decodeHeight)
            scale(Scale.FIT)
            if (rotation != 0) transformations(RotateTransformation(rotation))
        }

        viewerImageId = id
        viewerDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.viewer_title, number))
            .setView(viewer.root)
            .setPositiveButton(R.string.action_close, null)
            .setOnDismissListener {
                viewerDialog = null
                viewerImageId = null
            }
            .show()
    }

    /**
     * Back/Up with images in the session: **Ya (hapus)** throws the project away and goes to
     * Beranda, **Tidak** only closes the dialog, **Simpan draft** saves the project and goes to
     * Beranda once saved (see [SessionEvent.DraftSaved]).
     */
    private fun showLeaveDialog() {
        if (leaveDialog?.isShowing == true) return
        isLeaveDialogOpen = true
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.leave_title)
            .setMessage(R.string.leave_message)
            .setPositiveButton(R.string.leave_yes) { _, _ ->
                session.discardProject()
                navigateHome()
            }
            .setNegativeButton(R.string.leave_no, null)
            .setNeutralButton(R.string.leave_save_draft) { _, _ -> session.saveDraft() }
            // Any close by the user (buttons, back, outside tap); not the dismiss in onDestroyView.
            .setOnDismissListener {
                leaveDialog = null
                isLeaveDialogOpen = false
            }
            .create()
        // A draft needs at least one image that can be read.
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).isEnabled = session.state.value.images.any { it.isValid }
        }
        leaveDialog = dialog
        dialog.show()
    }

    /** Beranda is the start destination, so it is always on the back stack. */
    private fun navigateHome() {
        findNavController().popBackStack(R.id.homeFragment, false)
    }

    private fun showMessage(@StringRes message: Int) = showMessage(getString(message))

    private fun showMessage(message: String) {
        Snackbar.make(binding.coordinator, message, Snackbar.LENGTH_LONG).show()
    }

    /** Skipped while leaving, so a late state update cannot overwrite the next screen's title. */
    private fun showImageCountTitle() {
        if (findNavController().currentDestination?.id != R.id.manageFragment) return
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.manage_title_count, session.state.value.images.size)
    }

    /** 2 columns on phones, 3 when the window is at least 600dp wide. */
    private fun spanCount(): Int =
        if (resources.configuration.screenWidthDp >= WIDE_SCREEN_DP) WIDE_SPAN_COUNT else SPAN_COUNT

    private fun navigateToSettings() {
        val navController = findNavController()
        // Ignore a second tap that arrives after navigation has already happened.
        if (navController.currentDestination?.id == R.id.manageFragment) {
            navController.navigate(R.id.action_manage_to_settings)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        findNavController().removeOnDestinationChangedListener(titleListener)
        // Closed with the view (no window leak); viewerImageId is kept so it reopens.
        viewerDialog?.run {
            setOnDismissListener(null)
            dismiss()
        }
        viewerDialog = null
        // Closed with the view (no window leak); isLeaveDialogOpen is kept so it reopens.
        leaveDialog?.run {
            setOnDismissListener(null)
            dismiss()
        }
        leaveDialog = null
        // A drag interrupted by the view going away (e.g. rotation) is discarded, not committed.
        adapter.cancelDrag()
        itemTouchHelper?.attachToRecyclerView(null)
        itemTouchHelper = null
        // The adapter outlives the view; detach it so the old RecyclerView can be collected.
        binding.recyclerImages.adapter = null
        _binding = null
    }

    private companion object {
        const val SPAN_COUNT = 2
        const val WIDE_SPAN_COUNT = 3
        const val WIDE_SCREEN_DP = 600
        const val VIEWER_MAX_HEIGHT_FRACTION = 0.6f
        const val KEY_VIEWER_IMAGE_ID = "viewer_image_id"
        const val KEY_LEAVE_DIALOG = "leave_dialog_open"
    }
}
