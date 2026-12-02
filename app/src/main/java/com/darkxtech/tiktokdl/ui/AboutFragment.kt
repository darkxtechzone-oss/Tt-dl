package com.darkxtech.tiktokdl.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.darkxtech.tiktokdl.BuildConfig
import com.darkxtech.tiktokdl.R
import com.darkxtech.tiktokdl.databinding.FragmentAboutBinding

class AboutFragment : Fragment(R.layout.fragment_about) {
    override fun onViewCreated(v: View, s: Bundle?) {
        FragmentAboutBinding.bind(v).version.text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    }
}
