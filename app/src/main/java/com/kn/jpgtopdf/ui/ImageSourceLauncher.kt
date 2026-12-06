package com.kn.jpgtopdf.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.ext.SdkExtensions
import android.provider.MediaStore
import android.provider.Settings
import android.view.Menu
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.domain.model.SupportedImageFormats

/**
 * Image sources shared by Home and Manage: gallery (photo picker), files (SAF) and camera
 * (the in-app CameraX screen, after the runtime `CAMERA` permission is granted).
 * Every picked image goes straight to [SessionViewModel]; this class holds no state of its own.
 *
 * Create it as a Fragment field, because activity results must be registered before the
 * Fragment is created. [messageHost] is the view that Snackbars attach to.
 */
class ImageSourceLauncher(
    private val fragment: Fragment,
    private val session: () -> SessionViewModel,
    private val messageHost: () -> View
) {

    private val pickFromGallery = fragment.registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(galleryMaxItems())
    ) { uris -> onImagesPicked(uris) }

    private val pickFromFiles = fragment.registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> onImagesPicked(uris) }

    // Also delivered after rotation or process death (to the new Fragment instance).
    private val requestCameraPermission = fragment.registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) openCamera() else onCameraPermissionDenied() }

    /** Popup with Galeri / File, plus Kamera when [includeCamera]. */
    fun showSourceMenu(anchor: View, includeCamera: Boolean) {
        PopupMenu(fragment.requireContext(), anchor).apply {
            menu.add(Menu.NONE, MENU_GALLERY, Menu.NONE, R.string.import_source_gallery)
            menu.add(Menu.NONE, MENU_FILE, Menu.NONE, R.string.import_source_file)
            if (includeCamera) menu.add(Menu.NONE, MENU_CAMERA, Menu.NONE, R.string.import_source_camera)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_GALLERY -> openGallery()
                    MENU_FILE -> openFiles()
                    MENU_CAMERA -> takePhoto()
                }
                true
            }
            show()
        }
    }

    /** Opens the system photo picker (Galeri). */
    fun openGallery() {
        pickFromGallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    /** Opens the system file picker (File). */
    fun openFiles() {
        pickFromFiles.launch(SupportedImageFormats.MIME_TYPES.toTypedArray())
    }

    /** Opens the camera screen, asking for the `CAMERA` permission first if needed. */
    fun takePhoto() {
        val context = fragment.requireContext()
        when {
            !context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) ->
                showMessage(R.string.camera_not_available)
            hasCameraPermission(context) -> openCamera()
            else -> requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        val navController = fragment.findNavController()
        // Ignore a second tap that arrives after navigation has already happened.
        if (navController.currentDestination?.id != R.id.cameraFragment) {
            navController.navigate(R.id.action_global_camera)
        }
    }

    /**
     * Denied once: explain and point to Settings. Denied for good ("don't ask again": the system
     * no longer shows the dialog, so no rationale either): offer a button to the app settings.
     */
    private fun onCameraPermissionDenied() {
        if (fragment.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            showMessage(R.string.camera_permission_denied)
        } else {
            Snackbar.make(messageHost(), R.string.camera_permission_blocked, Snackbar.LENGTH_LONG)
                .setAction(R.string.action_open_settings) { openAppSettings(fragment) }
                .show()
        }
    }

    private fun showMessage(messageRes: Int) {
        Snackbar.make(messageHost(), messageRes, Snackbar.LENGTH_LONG).show()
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

    companion object {
        fun hasCameraPermission(context: Context): Boolean =
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED

        /** Opens this app's page in system settings (to grant a blocked permission). */
        fun openAppSettings(fragment: Fragment) {
            val context = fragment.requireContext()
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", context.packageName, null))
            try {
                fragment.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                fragment.startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }

        private const val MENU_GALLERY = 1
        private const val MENU_FILE = 2
        private const val MENU_CAMERA = 3
        private const val DEFAULT_GALLERY_MAX_ITEMS = 100

        /**
         * `MediaStore.getPickImagesMaxLimit()` exists on API 33+ and on API 30–32 with
         * SDK extension R ≥ 2 (the same check the photo picker contract uses); otherwise 100.
         * `PickMultipleVisualMedia` requires a limit greater than 1.
         */
        @SuppressLint("NewApi", "ClassVerificationFailure")
        private fun galleryMaxItems(): Int {
            val hasLimitApi = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    SdkExtensions.getExtensionVersion(Build.VERSION_CODES.R) >= 2)
            val limit = if (hasLimitApi) MediaStore.getPickImagesMaxLimit() else DEFAULT_GALLERY_MAX_ITEMS
            return limit.coerceAtLeast(2)
        }
    }
}
