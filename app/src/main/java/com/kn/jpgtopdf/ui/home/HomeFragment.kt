package com.kn.jpgtopdf.ui.home

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentHomeBinding

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        // Temporary (T0.3): replaced by the import flow in T1.4.
        binding.buttonNext.setOnClickListener {
            val navController = findNavController()
            // Ignore a second tap that arrives after navigation has already happened.
            if (navController.currentDestination?.id == R.id.homeFragment) {
                navController.navigate(R.id.action_home_to_manage)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
