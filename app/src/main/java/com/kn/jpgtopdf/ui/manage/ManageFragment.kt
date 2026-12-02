package com.kn.jpgtopdf.ui.manage

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentManageBinding

class ManageFragment : Fragment(R.layout.fragment_manage) {

    private var _binding: FragmentManageBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentManageBinding.bind(view)

        // Temporary (T0.3): replaced by the real "Lanjut" button in M2.
        binding.buttonNext.setOnClickListener {
            val navController = findNavController()
            // Ignore a second tap that arrives after navigation has already happened.
            if (navController.currentDestination?.id == R.id.manageFragment) {
                navController.navigate(R.id.action_manage_to_settings)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
