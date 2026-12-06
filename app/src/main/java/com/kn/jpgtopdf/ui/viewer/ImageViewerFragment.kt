package com.kn.jpgtopdf.ui.viewer

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentImageViewerBinding
import com.kn.jpgtopdf.di.ViewModelFactory
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.ImageListOps
import com.kn.jpgtopdf.ui.SessionEvent
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Full-screen preview of the session images (T8.4): swipe left/right between photos, delete the
 * current one from the toolbar. Opened from Kelola at the tapped image ([ARG_IMAGE_ID]).
 *
 * The current image id and index are saved, so the same photo is shown after rotation and
 * process death. After a deletion the next photo is shown (the previous one if the last was
 * deleted); when none is left the screen closes and Kelola shows the empty state.
 */
class ImageViewerFragment : Fragment(R.layout.fragment_image_viewer) {

    private var _binding: FragmentImageViewerBinding? = null
    private val binding get() = _binding!!

    private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    private val adapter = ViewerPageAdapter()
    private val snapHelper = PagerSnapHelper()

    // Images as last shown, to find the next photo after a removal.
    private var shownImages: List<ImageItem> = emptyList()
    private var currentId: String? = null
    private var currentIndex = -1

    // Image to show once it is back in the list (after Urungkan).
    private var pendingFocusId: String? = null

    private var eventsJob: Job? = null
    private var isLeaving = false

    private val deleteMenu = object : MenuProvider {
        override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
            menuInflater.inflate(R.menu.menu_viewer, menu)
        }

        override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
            if (menuItem.itemId != R.id.action_delete) return false
            deleteCurrent()
            return true
        }
    }

    // setupActionBarWithNavController resets the title on every destination change, which can
    // run after this view is already STARTED. Registered later, so it runs later and wins.
    private val titleListener = NavController.OnDestinationChangedListener { _, destination, _ ->
        if (destination.id == R.id.imageViewerFragment) showTitle()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentId = savedInstanceState?.getString(KEY_CURRENT_ID) ?: arguments?.getString(ARG_IMAGE_ID)
        currentIndex = savedInstanceState?.getInt(KEY_CURRENT_INDEX, -1) ?: -1
        pendingFocusId = savedInstanceState?.getString(KEY_PENDING_FOCUS_ID)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        currentId?.let { outState.putString(KEY_CURRENT_ID, it) }
        outState.putInt(KEY_CURRENT_INDEX, currentIndex)
        pendingFocusId?.let { outState.putString(KEY_PENDING_FOCUS_ID, it) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentImageViewerBinding.bind(view)
        isLeaving = false

        binding.recyclerPages.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = this@ImageViewerFragment.adapter
            snapHelper.attachToRecyclerView(this)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) updateCurrentFromSnap()
                }
            })
        }

        findNavController().addOnDestinationChangedListener(titleListener)
        requireActivity().addMenuProvider(deleteMenu, viewLifecycleOwner, Lifecycle.State.RESUMED)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    session.state.map { it.images }.distinctUntilChanged().collect(::render)
                }
                eventsJob = launch {
                    session.events.collect { event ->
                        if (event is SessionEvent.ImageRemoved) showUndoRemove(event.id)
                    }
                }
            }
        }
    }

    /** Shows [images]; keeps the current photo, or moves on to its neighbour if it was removed. */
    private fun render(images: List<ImageItem>) {
        if (images.isEmpty()) {
            leave()
            return
        }
        val previous = shownImages
        shownImages = images

        val focus = pendingFocusId?.let { id -> images.indexOfFirst { it.id == id } }?.takeIf { it >= 0 }
        val kept = currentId?.let { id -> images.indexOfFirst { it.id == id } }?.takeIf { it >= 0 }
        val target = when {
            focus != null -> focus.also { pendingFocusId = null }
            kept != null -> kept
            else -> {
                val removedAt = previous.indexOfFirst { it.id == currentId }
                if (removedAt >= 0) {
                    ImageListOps.indexAfterRemove(previous.size, removedAt)
                } else {
                    // Restored after process death and the image is gone: stay near the old index.
                    currentIndex.coerceIn(0, images.lastIndex)
                }
            }
        }
        adapter.submitImages(images) {
            _binding?.let {
                (it.recyclerPages.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(target, 0)
                setCurrent(target)
            }
        }
    }

    private fun updateCurrentFromSnap() {
        val layoutManager = binding.recyclerPages.layoutManager ?: return
        val snapView = snapHelper.findSnapView(layoutManager) ?: return
        val position = layoutManager.getPosition(snapView)
        if (position != RecyclerView.NO_POSITION) setCurrent(position)
    }

    private fun setCurrent(index: Int) {
        val image = shownImages.getOrNull(index) ?: return
        currentId = image.id
        currentIndex = index
        showTitle()
    }

    private fun showTitle() {
        val index = currentIndex
        if (index < 0 || shownImages.isEmpty()) return
        if (findNavController().currentDestination?.id != R.id.imageViewerFragment) return
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.viewer_title, index + 1, shownImages.size)
    }

    private fun deleteCurrent() {
        val id = currentId ?: return
        if (shownImages.none { it.id == id }) return
        if (shownImages.size == 1) {
            // The last photo: Kelola shows the Urungkan Snackbar. Stop taking events here, so the
            // ImageRemoved event stays in the buffer for Kelola.
            eventsJob?.cancel()
            leave()
        }
        session.removeImage(id)
    }

    /** Closes the screen once, back to Kelola. */
    private fun leave() {
        if (isLeaving) return
        isLeaving = true
        findNavController().popBackStack()
    }

    /**
     * Urungkan puts the photo back and shows it again; any other dismissal (timeout, swipe, a
     * newer removal, leaving the screen) makes the removal final.
     */
    private fun showUndoRemove(id: String) {
        Snackbar.make(binding.coordinator, R.string.manage_image_removed, Snackbar.LENGTH_LONG)
            .setAction(R.string.action_undo) {
                pendingFocusId = id
                session.undoRemove(id)
            }
            .addCallback(object : BaseTransientBottomBar.BaseCallback<Snackbar>() {
                override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                    if (event != DISMISS_EVENT_ACTION) session.confirmRemove(id)
                }
            })
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        findNavController().removeOnDestinationChangedListener(titleListener)
        eventsJob = null
        // The adapter outlives the view; detach it so the old RecyclerView can be collected.
        binding.recyclerPages.adapter = null
        _binding = null
    }

    companion object {
        const val ARG_IMAGE_ID = "image_id"
        private const val KEY_CURRENT_ID = "viewer_current_id"
        private const val KEY_CURRENT_INDEX = "viewer_current_index"
        private const val KEY_PENDING_FOCUS_ID = "viewer_pending_focus_id"

        /** Arguments for `action_manage_to_viewer`: open at image [imageId]. */
        fun args(imageId: String): Bundle = Bundle().apply { putString(ARG_IMAGE_ID, imageId) }
    }
}
