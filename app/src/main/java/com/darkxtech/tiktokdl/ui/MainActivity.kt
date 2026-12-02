package com.darkxtech.tiktokdl.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.darkxtech.tiktokdl.R
import com.darkxtech.tiktokdl.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityMainBinding.inflate(layoutInflater); setContentView(b.root)
        b.nav.setOnItemSelectedListener {
            val f: Fragment = when (it.itemId) {
                R.id.nav_history -> HistoryFragment()
                R.id.nav_settings -> SettingsFragment()
                R.id.nav_about -> AboutFragment()
                else -> HomeFragment()
            }
            supportFragmentManager.beginTransaction().replace(R.id.container, f).commit(); true
        }
        if (savedInstanceState == null) b.nav.selectedItemId = R.id.nav_home
    }
}
