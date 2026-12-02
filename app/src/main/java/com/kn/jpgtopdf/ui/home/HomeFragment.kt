package com.kn.jpgtopdf.ui.home

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.ext.SdkExtensions
import android.provider.MediaStore
import android.view.Menu
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.PopupMenu
import androidx.annotation.StringRes
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.google.android.material.snackbar.Snackbar
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentHomeBinding
import com.kn.jpgtopdf.di.ViewModelFactory
import com.kn.jpgtopdf.domain.model.SupportedImageFormats
import com.kn.jpgtopdf.ui.SessionEvent
import com.kn.jpgtopdf.ui.SessionState
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    private val pickFromGallery = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(galleryMaxItems())
    ) { uris -> onImagesPicked(uris) }

    private val pickFromFiles = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> onImagesPicked(uris) }

    // Full-resolution photo written to the URI from SessionEvent.LaunchCamera. The callback
    // also runs after rotation or process death; the pending URI lives in the ViewModel.
    private val takePicture = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { saved -> session.onCameraResult(saved) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        binding.buttonImport.setOnClickListener { showImportSourceMenu(it) }
        binding.buttonCamera.setOnClickListener { session.prepareCamera() }
        binding.buttonContinue.setOnClickListener { navigateToManage() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { session.state.collect(::render) }
                launch {
                    session.events.collect { event ->
                        when (event) {
                            is SessionEvent.ImportFinished -> navigateToManage()
                            is SessionEvent.LaunchCamera -> launchCamera(event.uri)
                            SessionEvent.CameraFileFailed -> showMessage(R.string.camera_prepare_failed)
                        }
                    }
                }
            }
        }
    }

    private fun render(state: SessionState) {
        binding.buttonImport.isEnabled = !state.isLoading
        binding.buttonCamera.isEnabled = !state.isLoading
        if (state.isLoading) binding.progressLoading.show() else binding.progressLoading.hide()

        val count = state.images.size
        binding.buttonContinue.isVisible = count > 0 && !state.isLoading
        binding.buttonContinue.text = getString(R.string.action_continue_session, count)
    }

    private fun showImportSourceMenu(anchor: View) {
        PopupMenu(requireContext(), anchor).apply {
            menu.add(Menu.NONE, MENU_GALLERY, Menu.NONE, R.string.import_source_gallery)
            menu.add(Menu.NONE, MENU_FILE, Menu.NONE, R.string.import_source_file)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_GALLERY -> pickFromGallery.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                    MENU_FILE -> pickFromFiles.launch(
                        SupportedImageFormats.MIME_TYPES.toTypedArray()
                    )
                }
                true
            }
            show()
        }
    }

    /** Empty list means the user cancelled: stay on Home. */
    private fun onImagesPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        uris.forEach(::tryPersistReadPermission)
        session.addImages(uris.map(Uri::toString), isTemp = false)
    }

    /** Not every provider grants persistable access; without it, access lasts for this session. */
    private fun tryPersistReadPermission(uri: Uri) {
        try {
            requireContext().contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Session-only access.
        }
    }

    private fun launchCamera(uri: String) {
        try {
            takePicture.launch(uri.toUri())
        } catch (_: ActivityNotFoundException) {
            session.onCameraResult(false) // Deletes the unused file.
            showMessage(R.string.camera_not_available)
        }
    }

    private fun showMessage(@StringRes message: Int) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    private fun navigateToManage() {
        val navController = findNavController()
        // Ignore a second trigger that arrives after navigation has already happened.
        if (navController.currentDestination?.id == R.id.homeFragment) {
            navController.navigate(R.id.action_home_to_manage)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val MENU_GALLERY = 1
        const val MENU_FILE = 2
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
