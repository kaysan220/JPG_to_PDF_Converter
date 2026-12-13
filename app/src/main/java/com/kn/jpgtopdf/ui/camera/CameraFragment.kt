package com.kn.jpgtopdf.ui.camera

import android.os.Bundle
import android.view.OrientationEventListener
import android.view.Surface
import android.view.View
import androidx.annotation.StringRes
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.core.content.ContextCompat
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
import com.kn.jpgtopdf.databinding.FragmentCameraBinding
import com.kn.jpgtopdf.di.ViewModelFactory
import com.kn.jpgtopdf.domain.model.FlashMode
import com.kn.jpgtopdf.domain.model.ImageLimits
import com.kn.jpgtopdf.ui.ImageSourceLauncher
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream

/**
 * Burst camera (CameraX). Every shot is written to `cache/camera/IMG_<timestamp>.jpg` and joins
 * the session right away ([SessionViewModel.addCapturedPhoto]); the camera stays open and the
 * counter goes up. **Selesai** or Back returns to the screen that opened it.
 *
 * The photo count and flash mode live in the ViewModel (rotation, process death). The flash button
 * is shown only if the bound camera has a flash. Orientation: the capture's
 * target rotation follows the device, so CameraX writes the right EXIF orientation even when the
 * screen does not rotate.
 */
class CameraFragment : Fragment(R.layout.fragment_camera) {

    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!

    private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    private var imageCapture: ImageCapture? = null
    private var isCameraBound = false
    private var isCapturing = false
    private var hasFlash = false

    private var orientationListener: OrientationEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A new visit (not a recreation) counts from 0 again.
        if (savedInstanceState == null) session.startCameraVisit()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCameraBinding.bind(view)
        isCameraBound = false
        isCapturing = false
        hasFlash = false
        imageCapture = null

        binding.buttonFlash.setOnClickListener { session.cycleFlashMode() }
        binding.buttonShutter.setOnClickListener { takePhoto() }
        binding.buttonDone.setOnClickListener { findNavController().popBackStack() }
        binding.buttonMessageAction.setOnClickListener { ImageSourceLauncher.openAppSettings(this) }

        orientationListener = object : OrientationEventListener(requireContext()) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return
                imageCapture?.targetRotation = surfaceRotation(orientation)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Checked on every start: the permission may change in Settings meanwhile.
                if (!ImageSourceLauncher.hasCameraPermission(requireContext())) {
                    showUnavailable(R.string.camera_permission_missing, offerSettings = true)
                } else if (!isCameraBound) {
                    launch { startCamera() }
                }
                launch {
                    session.cameraShotCount.collect { count ->
                        binding.textCount.text = getString(R.string.camera_shot_count, count)
                    }
                }
                launch { session.flashMode.collect(::showFlashMode) }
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

    override fun onStart() {
        super.onStart()
        orientationListener?.takeIf { it.canDetectOrientation() }?.enable()
    }

    override fun onStop() {
        super.onStop()
        orientationListener?.disable()
    }

    private suspend fun startCamera() {
        val context = requireContext()
        try {
            val provider = ProcessCameraProvider.awaitInstance(context)
            val selector = when {
                provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                else -> {
                    showUnavailable(R.string.camera_not_available, offerSettings = false)
                    return
                }
            }
            val rotation = binding.previewView.display?.rotation ?: Surface.ROTATION_0
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = binding.previewView.surfaceProvider
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setTargetRotation(rotation)
                .setFlashMode(captureFlashMode(session.flashMode.value))
                .build()
            provider.unbindAll()
            // Unbound automatically when the view is destroyed.
            val camera = provider.bindToLifecycle(viewLifecycleOwner, selector, preview, capture)
            hasFlash = camera.cameraInfo.hasFlashUnit()
            imageCapture = capture
            isCameraBound = true
            showControls()
        } catch (e: Exception) {
            // CameraInfoUnavailableException, IllegalStateException/IllegalArgumentException from
            // binding, or the camera being unavailable: show a message instead of crashing.
            if (e is kotlinx.coroutines.CancellationException) throw e
            showUnavailable(R.string.camera_start_failed, offerSettings = false)
        }
    }

    /** One shot. The shutter is disabled until the photo is written, so shots stay in order. */
    private fun takePhoto() {
        val capture = imageCapture ?: return
        if (isCapturing) return
        setCapturing(true)
        val context = requireContext().applicationContext
        // The ViewModel outlives this view; the save callback may arrive after a rotation.
        val session = session
        viewLifecycleOwner.lifecycleScope.launch {
            val uri = session.prepareCapture()
            val stream = uri?.let { openStream(it) }
            if (uri == null || stream == null) {
                uri?.let { session.addCapturedPhoto(it, saved = false) }
                setCapturing(false)
                showMessage(R.string.camera_capture_failed)
                return@launch
            }
            capture.takePicture(
                ImageCapture.OutputFileOptions.Builder(stream).build(),
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        val closed = closeQuietly(stream)
                        session.addCapturedPhoto(uri, saved = closed)
                        setCapturing(false)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        closeQuietly(stream)
                        session.addCapturedPhoto(uri, saved = false)
                        setCapturing(false)
                        showMessage(R.string.camera_capture_failed)
                    }
                }
            )
        }
    }

    private suspend fun openStream(uri: String): OutputStream? = withContext(Dispatchers.IO) {
        try {
            requireContext().applicationContext.contentResolver.openOutputStream(uri.toUri(), "wt")
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalStateException) {
            null
        }
    }

    /** True if the stream was flushed and closed, i.e. the JPEG is complete on disk. */
    private fun closeQuietly(stream: OutputStream): Boolean = try {
        stream.close()
        true
    } catch (_: IOException) {
        false
    }

    private fun setCapturing(capturing: Boolean) {
        isCapturing = capturing
        _binding?.buttonShutter?.isEnabled = !capturing && imageCapture != null
    }

    private fun showFlashMode(mode: FlashMode) {
        imageCapture?.flashMode = captureFlashMode(mode)
        val (icon, description) = when (mode) {
            FlashMode.AUTO -> R.drawable.ic_flash_auto to R.string.camera_flash_auto
            FlashMode.ON -> R.drawable.ic_flash_on to R.string.camera_flash_on
            FlashMode.OFF -> R.drawable.ic_flash_off to R.string.camera_flash_off
        }
        binding.buttonFlash.setIconResource(icon)
        binding.buttonFlash.contentDescription = getString(description)
    }

    private fun showControls() {
        binding.layoutMessage.isVisible = false
        binding.buttonFlash.isVisible = hasFlash
        binding.layoutControls.isVisible = true
        binding.buttonShutter.isEnabled = !isCapturing
    }

    /** The camera cannot be used: message instead of the shutter; Selesai/Back still work. */
    private fun showUnavailable(@StringRes message: Int, offerSettings: Boolean) {
        val b = _binding ?: return
        b.textMessage.setText(message)
        b.buttonMessageAction.isVisible = offerSettings
        b.buttonFlash.isVisible = false
        b.layoutMessage.isVisible = true
        b.layoutControls.isVisible = true
        b.buttonShutter.isEnabled = false
    }

    private fun showMessage(@StringRes message: Int) {
        val b = _binding ?: return
        Snackbar.make(b.coordinator, message, Snackbar.LENGTH_SHORT).setAnchorView(b.layoutControls).show()
    }

    /** A capture was dropped because the project is full (D43). */
    private fun showImageLimit() {
        val b = _binding ?: return
        Snackbar.make(
            b.coordinator,
            getString(R.string.image_limit_reached, ImageLimits.MAX_IMAGES),
            Snackbar.LENGTH_LONG
        ).setAnchorView(b.layoutControls).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        orientationListener?.disable()
        orientationListener = null
        imageCapture = null
        _binding = null
    }

    private companion object {
        fun captureFlashMode(mode: FlashMode): Int = when (mode) {
            FlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
            FlashMode.ON -> ImageCapture.FLASH_MODE_ON
            FlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
        }

        /** Device orientation in degrees → the `Surface` rotation CameraX expects. */
        fun surfaceRotation(degrees: Int): Int = when (degrees) {
            in 45 until 135 -> Surface.ROTATION_270
            in 135 until 225 -> Surface.ROTATION_180
            in 225 until 315 -> Surface.ROTATION_90
            else -> Surface.ROTATION_0
        }
    }
}
