package com.kn.jpgtopdf.ui

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.ext.SdkExtensions
import android.provider.MediaStore
import android.view.Menu
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.PopupMenu
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.domain.model.SupportedImageFormats

/**
 * Image sources shared by Home and Manage: gallery (photo picker), files (SAF) and camera.
 * Every result goes straight to [SessionViewModel]; this class holds no state of its own.
 *
 * Create it as a Fragment field, because activity results must be registered before the
 * Fragment is created. The owning Fragment collects `SessionViewModel.events` and calls
 * [launchCamera] for `SessionEvent.LaunchCamera`.
 */
class ImageSourceLauncher(
    private val fragment: Fragment,
    private val session: () -> SessionViewModel,
    private val showMessage: (messageRes: Int) -> Unit
) {

    private val pickFromGallery = fragment.registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(galleryMaxItems())
    ) { uris -> onImagesPicked(uris) }

    private val pickFromFiles = fragment.registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> onImagesPicked(uris) }

    // Full-resolution photo written to the URI from SessionEvent.LaunchCamera. The callback
    // also runs after rotation or process death; the pending URI lives in the ViewModel.
    private val takePicture = fragment.registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { saved -> session().onCameraResult(saved) }

    /** Popup with Galeri / File, plus Kamera when [includeCamera]. */
    fun showSourceMenu(anchor: View, includeCamera: Boolean) {
        PopupMenu(fragment.requireContext(), anchor).apply {
            menu.add(Menu.NONE, MENU_GALLERY, Menu.NONE, R.string.import_source_gallery)
            menu.add(Menu.NONE, MENU_FILE, Menu.NONE, R.string.import_source_file)
            if (includeCamera) menu.add(Menu.NONE, MENU_CAMERA, Menu.NONE, R.string.import_source_camera)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_GALLERY -> pickFromGallery.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                    MENU_FILE -> pickFromFiles.launch(SupportedImageFormats.MIME_TYPES.toTypedArray())
                    MENU_CAMERA -> takePhoto()
                }
                true
            }
            show()
        }
    }

    /** Prepares the camera file; the camera opens on `SessionEvent.LaunchCamera`. */
    fun takePhoto() = session().prepareCamera()

    /** Handles `SessionEvent.LaunchCamera`. */
    fun launchCamera(uri: String) {
        try {
            takePicture.launch(uri.toUri())
        } catch (_: ActivityNotFoundException) {
            session().onCameraResult(false) // Deletes the unused file.
            showMessage(R.string.camera_not_available)
        }
    }

    /** Empty list means the user cancelled. */
    private fun onImagesPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        uris.forEach(::tryPersistReadPermission)
        session().addImages(uris.map(Uri::toString), isTemp = false)
    }

    /** Not every provider grants persistable access; without it, access lasts for this session. */
    private fun tryPersistReadPermission(uri: Uri) {
        try {
            fragment.requireContext().contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Session-only access.
        }
    }

    private companion object {
        const val MENU_GALLERY = 1
        const val MENU_FILE = 2
        const val MENU_CAMERA = 3
        const val DEFAULT_GALLERY_MAX_ITEMS = 100

        /**
         * `MediaStore.getPickImagesMaxLimit()` exists on API 33+ and on API 30–32 with
         * SDK extension R ≥ 2 (the same check the photo picker contract uses); otherwise 100.
         * `PickMultipleVisualMedia` requires a limit greater than 1.
         */
        @SuppressLint("NewApi", "ClassVerificationFailure")
        fun galleryMaxItems(): Int {
            val hasLimitApi = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    SdkExtensions.getExtensionVersion(Build.VERSION_CODES.R) >= 2)
            val limit = if (hasLimitApi) MediaStore.getPickImagesMaxLimit() else DEFAULT_GALLERY_MAX_ITEMS
            return limit.coerceAtLeast(2)
        }
    }
}
