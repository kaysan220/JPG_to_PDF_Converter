package com.kn.jpgtopdf.ui.export

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.FragmentExportBinding

class ExportFragment : Fragment(R.layout.fragment_export) {

    private var _binding: FragmentExportBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentExportBinding.bind(view)
        // Empty placeholder (T0.3). Export screen is built in M5.
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
