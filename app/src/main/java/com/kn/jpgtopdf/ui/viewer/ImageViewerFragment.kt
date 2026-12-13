package com.kn.jpgtopdf.ui.viewer

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import androidx.annotation.IdRes
import androidx.annotation.LayoutRes
import androidx.annotation.MenuRes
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
import com.kn.jpgtopdf.di.ViewModelFactory
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.ImageLimits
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
 *
 * Open so the photo editor (T8.8b, `ImageEditorFragment`) reuses the pager, deletion and undo.
 * A subclass supplies its own layout (it must contain the views `coordinator` and
 * `recycler_pages`), toolbar menu and destination id, and may hook [onCurrentChanged],
 * [updateTitle] and [leave].
 */
open class ImageViewerFragment(@LayoutRes layoutId: Int = R.layout.fragment_image_viewer) : Fragment(layoutId) {

    private var coordinator: View? = null
    private var recyclerPages: RecyclerView? = null

    protected val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    /** Shared with subclasses that show an extra last page (the editor's "Tambah foto"). */
    protected val adapter = ViewerPageAdapter()
    private val snapHelper = PagerSnapHelper()

    /** Images as last shown, to find the next photo after a removal. */
    protected var shownImages: List<ImageItem> = emptyList()
        private set
    private var currentId: String? = null
    protected var currentIndex = -1
        private set

    // Image to show once it is back in the list (after Urungkan).
    private var pendingFocusId: String? = null

    private var eventsJob: Job? = null
    private var isLeaving = false

    /** Navigation destination id of this screen (the title is only set while it is current). */
    @get:IdRes
    protected open val destinationId: Int get() = R.id.imageViewerFragment

    @get:MenuRes
    protected open val menuRes: Int get() = R.menu.menu_viewer

    /** The view the undo Snackbar sits above; `null` = bottom of the screen. */
    protected open val snackbarAnchor: View? get() = null

    /** The photo on screen, or null before the first render. */
    protected val currentImage: ImageItem? get() = shownImages.firstOrNull { it.id == currentId }

    private val toolbarMenu = object : MenuProvider {
        override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
            menuInflater.inflate(menuRes, menu)
        }

        override fun onPrepareMenu(menu: Menu) = onPrepareToolbarMenu(menu)

        override fun onMenuItemSelected(menuItem: MenuItem): Boolean = onToolbarAction(menuItem.itemId)
    }

    private var pagingEnabled = true

    /**
     * When true, the next time the list grows the screen moves to the first new photo (set by
     * the editor when photos are being added). Reset once used.
     */
    protected var focusNewPhotos = false

    // setupActionBarWithNavController resets the title on every destination change, which can
    // run after this view is already STARTED. Registered later, so it runs later and wins.
    private val titleListener = NavController.OnDestinationChangedListener { _, destination, _ ->
        if (destination.id == destinationId) updateTitle()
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
        coordinator = view.findViewById(R.id.coordinator)
        val pages = view.findViewById<RecyclerView>(R.id.recycler_pages)
        recyclerPages = pages
        isLeaving = false

        pages.apply {
            layoutManager = object : LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false) {
                override fun canScrollHorizontally(): Boolean = pagingEnabled && super.canScrollHorizontally()
            }
            adapter = this@ImageViewerFragment.adapter
            snapHelper.attachToRecyclerView(this)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) updateCurrentFromSnap()
                }
            })
        }

        findNavController().addOnDestinationChangedListener(titleListener)
        requireActivity().addMenuProvider(toolbarMenu, viewLifecycleOwner, Lifecycle.State.RESUMED)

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
                // Adding photos from here ("Tambah foto" in the editor) can hit the image limit.
                launch {
                    session.imageLimitNotice.collect { show ->
                        if (show) {
                            showImageLimit()
                            session.onImageLimitNoticeShown()
                        }
                    }
                }
            }
        }
    }

    private fun showImageLimit() {
        val host = coordinator ?: return
        Snackbar.make(host, getString(R.string.image_limit_reached, ImageLimits.MAX_IMAGES), Snackbar.LENGTH_LONG)
            .setAnchorView(snackbarAnchor)
            .show()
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
            focusNewPhotos && previous.isNotEmpty() && images.size > previous.size -> {
                focusNewPhotos = false
                previous.size
            }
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
            recyclerPages?.let {
                (it.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(target, 0)
                setCurrent(target)
            }
        }
    }

    private fun updateCurrentFromSnap() {
        val layoutManager = recyclerPages?.layoutManager ?: return
        val snapView = snapHelper.findSnapView(layoutManager) ?: return
        val position = layoutManager.getPosition(snapView)
        if (position == RecyclerView.NO_POSITION) return
        if (adapter.hasAddPage && position == shownImages.size) {
            onAddPageShown()
        } else {
            setCurrent(position)
        }
    }

    private fun setCurrent(index: Int) {
        val image = shownImages.getOrNull(index) ?: return
        currentId = image.id
        currentIndex = index
        updateTitle()
        onCurrentChanged(index, shownImages.size)
    }

    /** The extra last page (after the photos) came on screen; the current photo is still the last one. */
    protected open fun onAddPageShown() = Unit

    /**
     * Scrolls to page [index] (ignored if out of range; the extra last page counts when there is
     * one); the current photo follows when it settles.
     */
    protected fun goToPage(index: Int) {
        val pageCount = shownImages.size + if (adapter.hasAddPage) 1 else 0
        if (index !in 0 until pageCount) return
        recyclerPages?.smoothScrollToPosition(index)
    }

    /** The photo on screen changed, or the list did: [index] is 0-based, [size] the photo count. */
    protected open fun onCurrentChanged(index: Int, size: Int) = Unit

    /** Turns swiping between photos on or off (off while a crop frame is being dragged). */
    protected fun setPagingEnabled(enabled: Boolean) {
        pagingEnabled = enabled
    }

    /** Shows photo [id] whole, ignoring its crop, or every photo as cropped for `null`. */
    protected fun setUncropped(id: String?) {
        adapter.uncroppedId = id
    }

    /** The toolbar menu is about to be shown or refreshed (`invalidateMenu`): enable/hide items here. */
    protected open fun onPrepareToolbarMenu(menu: Menu) = Unit

    /** A toolbar item was tapped; returns true if handled. */
    protected open fun onToolbarAction(itemId: Int): Boolean {
        if (itemId != R.id.action_delete) return false
        deleteCurrent()
        return true
    }

    protected open fun updateTitle() {
        val index = currentIndex
        if (index < 0 || shownImages.isEmpty()) return
        if (findNavController().currentDestination?.id != destinationId) return
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.viewer_title, index + 1, shownImages.size)
    }

    protected fun deleteCurrent() {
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

    /** Closes the screen once, back to Kelola. Called when no photo is left. */
    protected fun leave() {
        if (isLeaving) return
        isLeaving = true
        navigateBack()
    }

    protected open fun navigateBack() {
        findNavController().popBackStack()
    }

    /**
     * Urungkan puts the photo back and shows it again; any other dismissal (timeout, swipe, a
     * newer removal, leaving the screen) makes the removal final.
     */
    private fun showUndoRemove(id: String) {
        val host = coordinator ?: return
        Snackbar.make(host, R.string.manage_image_removed, Snackbar.LENGTH_LONG)
            .setAnchorView(snackbarAnchor)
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
        recyclerPages?.adapter = null
        recyclerPages = null
        coordinator = null
    }

    companion object {
        const val ARG_IMAGE_ID = "image_id"
        private const val KEY_CURRENT_ID = "viewer_current_id"
        private const val KEY_CURRENT_INDEX = "viewer_current_index"
        private const val KEY_PENDING_FOCUS_ID = "viewer_pending_focus_id"

        /** Arguments for `action_manage_to_viewer` / `action_settings_to_editor`: open at image [imageId]. */
        fun args(imageId: String): Bundle = Bundle().apply { putString(ARG_IMAGE_ID, imageId) }
    }
}
