package com.darkxtech.tiktokdl.ui

import android.animation.ObjectAnimator
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.text.format.Formatter
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import coil.load
import com.darkxtech.tiktokdl.R
import com.darkxtech.tiktokdl.data.Status
import com.darkxtech.tiktokdl.databinding.FragmentHomeBinding
import com.darkxtech.tiktokdl.util.UrlUtils

class HomeFragment : Fragment(R.layout.fragment_home) {
    private val vm: MainViewModel by activityViewModels()
    private var b: FragmentHomeBinding? = null

    override fun onViewCreated(v: View, s: Bundle?) {
        val b = FragmentHomeBinding.bind(v).also { this.b = it }
        ObjectAnimator.ofFloat(b.logo, "alpha", 1f, .55f).apply { duration = 1400; repeatCount = -1; repeatMode = ObjectAnimator.REVERSE; start() }
        b.btnPaste.setOnClickListener { clip()?.let { c -> b.etUrl.setText(c) } }
        b.chipClip.setOnClickListener { b.etUrl.setText(b.chipClip.tag as? String); b.chipClip.isVisible = false }
        b.btnAnalyze.setOnClickListener { vm.analyze(b.etUrl.text.toString()) }
        b.btnDownload.setOnClickListener { vm.download() }
        vm.ui.observe(viewLifecycleOwner) { render(b, it) }
        vm.items.observe(viewLifecycleOwner) { list ->
            val run = list.firstOrNull { it.status == Status.RUNNING }
            b.progressCard.isVisible = run != null
            if (run != null) {
                b.progress.progress = run.progress
                b.progressText.text = "${run.fileName} • ${run.progress}%"
            }
        }
    }

    override fun onResume() {
        super.onResume()
        view?.postDelayed({
            val b = b ?: return@postDelayed
            val c = clip()
            b.chipClip.isVisible = c != null && UrlUtils.isHttps(c) && c != b.etUrl.text.toString()
            b.chipClip.tag = c
        }, 300)
    }

    private fun clip(): String? {
        val cm = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        return cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()?.trim()
    }

    private fun render(b: FragmentHomeBinding, ui: MainViewModel.Ui) {
        b.loading.isVisible = ui is MainViewModel.Ui.Loading
        b.previewCard.isVisible = ui is MainViewModel.Ui.Ready
        b.error.isVisible = ui is MainViewModel.Ui.Error
        when (ui) {
            is MainViewModel.Ui.Error -> b.error.text = "⚠ ${ui.msg}"
            is MainViewModel.Ui.Ready -> {
                val p = ui.p
                b.imgThumb.isVisible = !p.thumb.isNullOrBlank()
                if (!p.thumb.isNullOrBlank()) b.imgThumb.load(p.thumb)
                b.pTitle.text = p.title?.takeIf { it.isNotBlank() } ?: p.source
                if (p.directUrl != null) {
                    val size = if (p.size > 0) Formatter.formatShortFileSize(requireContext(), p.size) else "unknown size"
                    b.pMeta.text = "${p.mime} • $size • ${p.source}"
                    b.btnDownload.isEnabled = true
                } else {
                    b.pMeta.text = "by ${p.author}\n\nTikTok offers no public file-download API, so DARKX TECH shows the preview only. " +
                        "Use TikTok's own Save video option (when the creator allows it), or paste a direct https video link you're authorized to download."
                    b.btnDownload.isEnabled = false
                }
            }
            else -> {}
        }
    }

    override fun onDestroyView() { b = null; super.onDestroyView() }
}
