package com.darkxtech.tiktokdl.ui

import android.content.Intent
import android.os.Bundle
import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.darkxtech.tiktokdl.R
import com.darkxtech.tiktokdl.data.DownloadItem
import com.darkxtech.tiktokdl.data.Status
import com.darkxtech.tiktokdl.databinding.FragmentHistoryBinding
import com.darkxtech.tiktokdl.databinding.ItemDownloadBinding

class HistoryFragment : Fragment(R.layout.fragment_history) {
    private val vm: MainViewModel by activityViewModels()

    override fun onViewCreated(v: View, s: Bundle?) {
        val b = FragmentHistoryBinding.bind(v)
        val adapter = Adapter(
            onPlay = { item -> vm.uriFor(item)?.let { startActivity(Intent(requireContext(), PlayerActivity::class.java).putExtra("uri", it.toString())) } },
            onShare = { item -> share(item) },
            onDelete = { vm.delete(it) },
            onRetry = { vm.retry(it) })
        b.list.adapter = adapter
        vm.items.observe(viewLifecycleOwner) { adapter.submitList(it); b.empty.isVisible = it.isEmpty() }
    }

    private fun share(item: DownloadItem) {
        val uri = vm.uriFor(item) ?: return Toast.makeText(requireContext(), "File unavailable", Toast.LENGTH_SHORT).show()
        val i = Intent(Intent.ACTION_SEND).setType(item.mime).putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(Intent.createChooser(i, "Share"))
    }

    private class Adapter(
        val onPlay: (DownloadItem) -> Unit, val onShare: (DownloadItem) -> Unit,
        val onDelete: (DownloadItem) -> Unit, val onRetry: (DownloadItem) -> Unit
    ) : ListAdapter<DownloadItem, Adapter.VH>(object : DiffUtil.ItemCallback<DownloadItem>() {
        override fun areItemsTheSame(a: DownloadItem, b: DownloadItem) = a.id == b.id
        override fun areContentsTheSame(a: DownloadItem, b: DownloadItem) = a == b
    }) {
        class VH(val b: ItemDownloadBinding) : RecyclerView.ViewHolder(b.root)
        override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemDownloadBinding.inflate(LayoutInflater.from(p.context), p, false))
        override fun onBindViewHolder(h: VH, pos: Int) {
            val it = getItem(pos); val b = h.b
            val size = if (it.totalBytes > 0) Formatter.formatShortFileSize(b.root.context, it.totalBytes) else "—"
            b.name.text = it.fileName
            b.meta.text = "${it.mime} • $size • ${it.source}"
            b.status.text = when (it.status) { Status.RUNNING -> "Downloading ${it.progress}%"; Status.DONE -> "Saved to Downloads/DARKX"; Status.FAILED -> "Failed" }
            b.bar.isVisible = it.status == Status.RUNNING; b.bar.progress = it.progress
            b.btnPlay.isVisible = it.status == Status.DONE; b.btnShare.isVisible = it.status == Status.DONE
            b.btnRetry.isVisible = it.status == Status.FAILED
            b.btnDelete.text = if (it.status == Status.RUNNING) "Cancel" else "Delete"
            b.btnPlay.setOnClickListener { _ -> onPlay(it) }; b.btnShare.setOnClickListener { _ -> onShare(it) }
            b.btnDelete.setOnClickListener { _ -> onDelete(it) }; b.btnRetry.setOnClickListener { _ -> onRetry(it) }
        }
    }
}
