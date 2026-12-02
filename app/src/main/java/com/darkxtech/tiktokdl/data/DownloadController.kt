package com.darkxtech.tiktokdl.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import com.darkxtech.tiktokdl.util.FileNamer
import java.util.UUID

/** Wraps Android DownloadManager. Note: DownloadManager has no public pause API; it auto-resumes on network loss. */
class DownloadController(private val ctx: Context) {
    private val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    fun enqueue(url: String, mime: String, source: String, wifiOnly: Boolean, size: Long): DownloadItem {
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "mp4"
        val name = FileNamer.random(ext)
        val req = DownloadManager.Request(Uri.parse(url))
            .setMimeType(mime).setTitle(name).setDescription("DARKX TECH")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "DARKX/$name")
        if (wifiOnly) req.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI)
        val id = dm.enqueue(req)
        return DownloadItem(UUID.randomUUID().toString(), name, source, mime, url, id, Status.RUNNING, 0, size, System.currentTimeMillis())
    }

    fun refresh(item: DownloadItem): DownloadItem {
        val c = dm.query(DownloadManager.Query().setFilterById(item.downloadId))
        var result = item.copy(status = Status.FAILED)
        try {
            if (c.moveToFirst()) {
                val st = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                val got = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                val total = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                val pct = if (total > 0) (got * 100 / total).toInt() else 0
                val size = if (total > 0) total else item.totalBytes
                result = when (st) {
                    DownloadManager.STATUS_SUCCESSFUL -> item.copy(status = Status.DONE, progress = 100, totalBytes = size)
                    DownloadManager.STATUS_FAILED -> item.copy(status = Status.FAILED)
                    else -> item.copy(progress = pct, totalBytes = size)
                }
            }
        } finally { c.close() }
        return result
    }

    fun uriFor(item: DownloadItem): Uri? = dm.getUriForDownloadedFile(item.downloadId)
    fun remove(item: DownloadItem) { dm.remove(item.downloadId) } // also deletes the file
}
