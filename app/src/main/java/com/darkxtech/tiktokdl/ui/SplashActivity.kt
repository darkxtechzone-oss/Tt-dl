package com.darkxtech.tiktokdl.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.darkxtech.tiktokdl.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivitySplashBinding.inflate(layoutInflater); setContentView(b.root)
        b.logo.apply { alpha = 0f; scaleX = .6f; scaleY = .6f; animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(900).start() }
        b.title.apply { alpha = 0f; animate().alpha(1f).setStartDelay(500).setDuration(700).start() }
        b.credit.apply { alpha = 0f; animate().alpha(1f).setStartDelay(900).setDuration(700).start() }
        b.root.postDelayed({ startActivity(Intent(this, MainActivity::class.java)); finish() }, 2200)
    }
}
