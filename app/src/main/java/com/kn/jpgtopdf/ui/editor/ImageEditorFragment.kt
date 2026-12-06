package com.kn.jpgtopdf.ui.editor

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.ui.viewer.ImageViewerFragment

/**
 * Photo editor (T8.8b), opened by tapping the preview page in Pengaturan. It is the swipe viewer
 * of T8.4 ([ImageViewerFragment]: swipe, delete + Urungkan, state kept over rotation and process
 * death) with rotate left/right in the toolbar and a ‹ n dari N › bar.
 *
 * Every change goes to the session, so the preview in Pengaturan and the PDF follow when the
 * user comes back. Crop (T8.8c) and "Tambah foto" (T8.8d) are not part of this screen yet.
 */
class ImageEditorFragment : ImageViewerFragment(R.layout.fragment_image_editor) {

    private var buttonPrevious: MaterialButton? = null
    private var buttonNext: MaterialButton? = null
    private var textIndicator: TextView? = null
    private var navBar: View? = null

    override val destinationId: Int get() = R.id.imageEditorFragment

    override val menuRes: Int get() = R.menu.menu_editor

    override val snackbarAnchor: View? get() = navBar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        navBar = view.findViewById(R.id.layout_editor_nav)
        textIndicator = view.findViewById(R.id.text_editor_indicator)
        buttonPrevious = view.findViewById<MaterialButton>(R.id.button_editor_previous).also {
            it.setOnClickListener { goToPage(currentIndex - 1) }
        }
        buttonNext = view.findViewById<MaterialButton>(R.id.button_editor_next).also {
            it.setOnClickListener { goToPage(currentIndex + 1) }
        }
    }

    // The toolbar keeps the screen name ("Edit foto"); "n dari N" is in the bar below the photo.
    override fun updateTitle() = Unit

    override fun onCurrentChanged(index: Int, size: Int) {
        textIndicator?.text = getString(R.string.editor_indicator, index + 1, size)
        buttonPrevious?.isEnabled = index > 0
        buttonNext?.isEnabled = index < size - 1
    }

    override fun onToolbarAction(itemId: Int): Boolean {
        when (itemId) {
            R.id.action_rotate_left -> rotateCurrent { session.rotateLeft(it) }
            R.id.action_rotate_right -> rotateCurrent { session.rotateImage(it) }
            else -> return super.onToolbarAction(itemId)
        }
        return true
    }

    /** An unreadable photo has nothing to rotate; the page already says so. */
    private fun rotateCurrent(rotate: (String) -> Unit) {
        val image = currentImage ?: return
        if (image.isValid) rotate(image.id)
    }

    /**
     * No photo left: back to Kelola, which shows the empty state and the Urungkan Snackbar.
     * Pengaturan has nothing to show without photos, so it is closed as well.
     */
    override fun navigateBack() {
        val navController = findNavController()
        if (!navController.popBackStack(R.id.manageFragment, false)) navController.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        buttonPrevious = null
        buttonNext = null
        textIndicator = null
        navBar = null
    }
}
