package com.darkxtech.tiktokdl.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.darkxtech.tiktokdl.R
import com.darkxtech.tiktokdl.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment(R.layout.fragment_settings) {
    private val vm: MainViewModel by activityViewModels()
    override fun onViewCreated(v: View, s: Bundle?) {
        val b = FragmentSettingsBinding.bind(v)
        b.swWifi.isChecked = vm.wifiOnly
        b.swWifi.setOnCheckedChangeListener { _, c -> vm.wifiOnly = c }
        b.btnClear.setOnClickListener { vm.clearHistory(); Toast.makeText(requireContext(), "History and files cleared", Toast.LENGTH_SHORT).show() }
    }
}
