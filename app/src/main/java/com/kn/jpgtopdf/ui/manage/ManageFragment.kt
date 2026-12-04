package com.kn.jpgtopdf.ui.manage

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentManageBinding
import com.kn.jpgtopdf.di.ViewModelFactory
import com.kn.jpgtopdf.ui.SessionState
import com.kn.jpgtopdf.ui.SessionViewModel
import kotlinx.coroutines.launch

class ManageFragment : Fragment(R.layout.fragment_manage) {

    private var _binding: FragmentManageBinding? = null
    private val binding get() = _binding!!

    private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }

    private val adapter = ImageAdapter()

    // setupActionBarWithNavController sets the destination label on every destination change,
    // which can run after this view is already STARTED (e.g. returning from Settings).
    // Registered after MainActivity's listener, so it runs later and restores "n gambar".
    private val titleListener = NavController.OnDestinationChangedListener { _, destination, _ ->
        if (destination.id == R.id.manageFragment) showImageCountTitle()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentManageBinding.bind(view)

        binding.recyclerImages.apply {
            layoutManager = GridLayoutManager(requireContext(), spanCount())
            adapter = this@ManageFragment.adapter
            setHasFixedSize(true)
        }

        binding.buttonNext.setOnClickListener { navigateToSettings() }

        // Invoked immediately with the current destination as well.
        findNavController().addOnDestinationChangedListener(titleListener)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                session.state.collect(::render)
            }
        }
    }

    private fun render(state: SessionState) {
        adapter.submitImages(state.images)
        showImageCountTitle()
        binding.buttonNext.isEnabled = state.images.any { it.isValid }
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
        // The adapter outlives the view; detach it so the old RecyclerView can be collected.
        binding.recyclerImages.adapter = null
        _binding = null
    }

    private companion object {
        const val SPAN_COUNT = 2
        const val WIDE_SPAN_COUNT = 3
        const val WIDE_SCREEN_DP = 600
    }
}
