package com.darkxtech.tiktokdl.data

import org.json.JSONObject

enum class Status { RUNNING, DONE, FAILED }

data class DownloadItem(
    val id: String, val fileName: String, val source: String, val mime: String, val url: String,
    val downloadId: Long, val status: Status, val progress: Int, val totalBytes: Long, val createdAt: Long
) {
    fun toJson() = JSONObject().put("id", id).put("fileName", fileName).put("source", source).put("mime", mime)
        .put("url", url).put("downloadId", downloadId).put("status", status.name).put("progress", progress)
        .put("totalBytes", totalBytes).put("createdAt", createdAt)

    companion object {
        fun from(j: JSONObject) = DownloadItem(
            j.getString("id"), j.getString("fileName"), j.getString("source"), j.getString("mime"), j.getString("url"),
            j.getLong("downloadId"), Status.valueOf(j.getString("status")), j.getInt("progress"),
            j.getLong("totalBytes"), j.getLong("createdAt")
        )
    }
}
