package com.kn.jpgtopdf.ui.settings

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSettingsBinding.bind(view)

        // Temporary (T0.3): replaced by the "Lanjut ke Ekspor" button in M4.
        binding.buttonNext.setOnClickListener {
            val navController = findNavController()
            // Ignore a second tap that arrives after navigation has already happened.
            if (navController.currentDestination?.id == R.id.settingsFragment) {
                navController.navigate(R.id.action_settings_to_export)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
