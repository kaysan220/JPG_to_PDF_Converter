package com.kn.jpgtopdf.ui.home

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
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
import com.kn.jpgtopdf.ui.ImageSourceLauncher
import com.kn.jpgtopdf.ui.SessionEvent
import com.kn.jpgtopdf.ui.SessionState
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    private val imageSources = ImageSourceLauncher(this, { session }, ::showMessage)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        // Camera has its own button on Home, so the import menu offers Galeri / File only.
        binding.buttonImport.setOnClickListener { imageSources.showSourceMenu(it, includeCamera = false) }
        binding.buttonCamera.setOnClickListener { imageSources.takePhoto() }
        binding.buttonContinue.setOnClickListener {
            // A running session wins over the saved draft: opening the draft would replace it.
            if (session.state.value.images.isNotEmpty()) navigateToManage() else session.openDraft()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { combine(session.state, session.draftCount, ::Pair).collect { (state, drafts) -> render(state, drafts) } }
                launch {
                    session.draftSavedNotice.collect { show ->
                        if (show) {
                            showMessage(R.string.draft_saved)
                            session.onDraftSavedNoticeShown()
                        }
                    }
                }
                launch {
                    session.events.collect { event ->
                        when (event) {
                            is SessionEvent.ImportFinished -> navigateToManage()
                            is SessionEvent.LaunchCamera -> imageSources.launchCamera(event.uri)
                            SessionEvent.CameraFileFailed -> showMessage(R.string.camera_prepare_failed)
                            is SessionEvent.ImageRemoved -> Unit // Only raised on Manage.
                            SessionEvent.DraftSaved, SessionEvent.DraftSaveFailed -> Unit // Only raised on Manage.
                            SessionEvent.DraftOpened -> navigateToManage()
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
    }

    private fun render(state: SessionState, draftCount: Int) {
        binding.buttonImport.isEnabled = !state.isLoading
        binding.buttonCamera.isEnabled = !state.isLoading
        if (state.isLoading) binding.progressLoading.show() else binding.progressLoading.hide()
        binding.textLoading.isVisible = state.isLoading

        // The running session if there is one, otherwise the saved draft.
        val count = state.images.size.takeIf { it > 0 } ?: draftCount
        binding.buttonContinue.isVisible = count > 0 && !state.isLoading
        binding.buttonContinue.text = getString(R.string.action_draft, count)
    }

    private fun showMessage(@StringRes message: Int) = showMessage(getString(message))

    private fun showMessage(message: String) {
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
}
