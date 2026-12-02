package com.darkxtech.tiktokdl.ui

import android.net.Uri
import android.os.Bundle
import android.widget.MediaController
import androidx.appcompat.app.AppCompatActivity
import com.darkxtech.tiktokdl.databinding.ActivityPlayerBinding

class PlayerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityPlayerBinding.inflate(layoutInflater); setContentView(b.root)
        b.video.setMediaController(MediaController(this).also { it.setAnchorView(b.video) })
        b.video.setVideoURI(Uri.parse(intent.getStringExtra("uri")))
        b.video.setOnErrorListener { _, _, _ -> finish(); true }
        b.video.start()
    }
}
