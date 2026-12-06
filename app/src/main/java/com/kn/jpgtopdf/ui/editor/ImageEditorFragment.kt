package com.kn.jpgtopdf.ui.editor

import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.TextView
import androidx.activity.addCallback
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.domain.model.CropMath
import com.kn.jpgtopdf.domain.model.CropRect
import com.kn.jpgtopdf.ui.viewer.ImageViewerFragment

/**
 * Photo editor (T8.8b), opened by tapping the preview page in Pengaturan. It is the swipe viewer
 * of T8.4 ([ImageViewerFragment]: swipe, delete + Urungkan, state kept over rotation and process
 * death) with rotate left/right in the toolbar and a ‹ n dari N › bar.
 *
 * Crop mode (T8.8c): the Crop action shows the whole photo with a [CropView] frame over it, and
 * Batal / Reset / Terapkan below. Terapkan stores the frame as the photo's crop in the session
 * (`SessionViewModel.setCrop`, raw image coordinates); Batal and Back discard it; Reset makes the
 * frame cover the whole photo again (stored on Terapkan). While cropping, swiping and the other
 * toolbar actions are off. Which photo is being cropped and the frame are saved, so crop mode
 * survives rotation and process death.
 *
 * Every change goes to the session, so the preview in Pengaturan and the PDF follow when the
 * user comes back. "Tambah foto" (T8.8d) is not part of this screen yet.
 */
class ImageEditorFragment : ImageViewerFragment(R.layout.fragment_image_editor) {

    private var buttonPrevious: MaterialButton? = null
    private var buttonNext: MaterialButton? = null
    private var textIndicator: TextView? = null
    private var navBar: View? = null
    private var cropView: CropView? = null
    private var cropActions: View? = null
    private var cropBackCallback: OnBackPressedCallback? = null

    // Photo being cropped (null = not in crop mode) and its frame on the displayed photo.
    private var cropImageId: String? = null

    // From saved state, until the photo is on screen and crop mode can be entered again.
    private var restoredCropId: String? = null
    private var restoredCrop: CropRect? = null

    override val destinationId: Int get() = R.id.imageEditorFragment

    override val menuRes: Int get() = R.menu.menu_editor

    override val snackbarAnchor: View? get() = navBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoredCropId = savedInstanceState?.getString(KEY_CROP_ID)
        restoredCrop = savedInstanceState?.getFloatArray(KEY_CROP_RECT)
            ?.takeIf { it.size == 4 }
            ?.let { CropRect(it[0], it[1], it[2], it[3]) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val id = cropImageId ?: return
        val frame = cropView?.crop ?: return
        outState.putString(KEY_CROP_ID, id)
        outState.putFloatArray(KEY_CROP_RECT, floatArrayOf(frame.left, frame.top, frame.right, frame.bottom))
    }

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

        cropView = view.findViewById(R.id.crop_view)
        cropActions = view.findViewById(R.id.layout_crop_actions)
        view.findViewById<View>(R.id.button_crop_cancel).setOnClickListener { exitCropMode() }
        view.findViewById<View>(R.id.button_crop_reset).setOnClickListener { cropView?.reset() }
        view.findViewById<View>(R.id.button_crop_apply).setOnClickListener { applyCrop() }
        // Back while cropping = Batal (not leaving the editor).
        cropBackCallback = requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, false) {
            exitCropMode()
        }
    }

    // The toolbar keeps the screen name ("Edit foto"); "n dari N" is in the bar below the photo.
    override fun updateTitle() = Unit

    override fun onCurrentChanged(index: Int, size: Int) {
        textIndicator?.text = getString(R.string.editor_indicator, index + 1, size)
        buttonPrevious?.isEnabled = index > 0
        buttonNext?.isEnabled = index < size - 1
        restoreCropMode()
    }

    /** Re-enters crop mode after rotation/process death, once the photo that was cropped is shown. */
    private fun restoreCropMode() {
        val id = restoredCropId ?: return
        val frame = restoredCrop
        restoredCropId = null
        restoredCrop = null
        if (currentImage?.id == id && cropImageId == null) enterCropMode(frame)
    }

    override fun onPrepareToolbarMenu(menu: Menu) {
        val visible = cropImageId == null
        for (i in 0 until menu.size()) menu.getItem(i).isVisible = visible
    }

    override fun onToolbarAction(itemId: Int): Boolean {
        when (itemId) {
            R.id.action_crop -> enterCropMode(null)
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
     * Starts crop mode on the current photo, with [frame] (on the displayed photo) or its
     * stored crop, or the whole photo. An unreadable photo cannot be cropped: message only.
     */
    private fun enterCropMode(frame: CropRect?) {
        val image = currentImage ?: return
        if (!image.isValid || image.widthPx <= 0 || image.heightPx <= 0) {
            view?.let {
                Snackbar.make(it, R.string.editor_crop_invalid, Snackbar.LENGTH_SHORT)
                    .setAnchorView(navBar)
                    .show()
            }
            return
        }
        val rotation = image.totalRotation
        val crop = cropView ?: return
        val swapped = rotation % 180 != 0
        crop.setImageSize(
            if (swapped) image.heightPx else image.widthPx,
            if (swapped) image.widthPx else image.heightPx
        )
        crop.crop = frame ?: image.crop?.let { CropMath.toRotated(it, rotation) } ?: CropRect.FULL
        cropImageId = image.id
        setCropModeUi(true)
    }

    /** Terapkan: stores the frame (raw image coordinates). Reset + Terapkan removes the crop. */
    private fun applyCrop() {
        val id = cropImageId ?: return
        val frame = cropView?.crop
        val image = shownImages.firstOrNull { it.id == id }
        if (image != null && frame != null) {
            session.setCrop(id, CropMath.fromRotated(frame, image.totalRotation))
        }
        exitCropMode()
    }

    private fun exitCropMode() {
        if (cropImageId == null) return
        cropImageId = null
        setCropModeUi(false)
    }

    private fun setCropModeUi(cropping: Boolean) {
        setUncropped(cropImageId)
        setPagingEnabled(!cropping)
        cropView?.isVisible = cropping
        cropActions?.isVisible = cropping
        navBar?.isVisible = !cropping
        cropBackCallback?.isEnabled = cropping
        requireActivity().invalidateMenu()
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
        // The frame was saved by onSaveInstanceState already. The adapter and paging flag outlive
        // the view, so a new view must not start with the photo shown whole and swiping off.
        cropImageId = null
        setUncropped(null)
        setPagingEnabled(true)
        super.onDestroyView()
        buttonPrevious = null
        buttonNext = null
        textIndicator = null
        navBar = null
        cropView = null
        cropActions = null
        cropBackCallback = null
    }

    private companion object {
        const val KEY_CROP_ID = "editor_crop_id"
        const val KEY_CROP_RECT = "editor_crop_rect"
    }
}
