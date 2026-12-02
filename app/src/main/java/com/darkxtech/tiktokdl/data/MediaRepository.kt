package com.darkxtech.tiktokdl.data

import com.darkxtech.tiktokdl.util.UrlUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * TikTok page links  -> documented oEmbed endpoint (metadata only, no media file).
 * Other https links  -> HEAD probe; accepted only if the server reports a video/* file.
 */
class MediaRepository {
    data class Preview(
        val author: String?, val title: String?, val thumb: String?,
        val directUrl: String?, val mime: String?, val size: Long, val source: String
    )

    suspend fun preview(raw: String): Preview = withContext(Dispatchers.IO) {
        val url = raw.trim()
        require(UrlUtils.isHttps(url)) { "Enter a valid https:// link." }
        if (UrlUtils.isTikTok(url)) oembed(url) else probe(url)
    }

    private fun oembed(link: String): Preview {
        val c = open("https://www.tiktok.com/oembed?url=" + URLEncoder.encode(link, "UTF-8"), "GET")
        try {
            if (c.responseCode != 200) error("TikTok returned no preview for this link.")
            val j = JSONObject(c.inputStream.bufferedReader().readText())
            return Preview(j.optString("author_name"), j.optString("title"), j.optString("thumbnail_url"),
                null, null, -1, "tiktok.com")
        } finally { c.disconnect() }
    }

    private fun probe(link: String): Preview {
        val c = open(link, "HEAD")
        try {
            if (c.responseCode !in 200..299) error("Server responded with ${c.responseCode}.")
            val mime = c.contentType?.substringBefore(';')?.trim()?.lowercase()
            if (mime == null || !mime.startsWith("video/")) error("This link is not a direct video file.")
            val final = c.url.toString()
            if (!final.startsWith("https://")) error("Redirected to an insecure address.")
            return Preview(null, null, null, final, mime, c.contentLengthLong, c.url.host ?: "")
        } finally { c.disconnect() }
    }

    private fun open(u: String, m: String) = (URL(u).openConnection() as HttpURLConnection).apply {
        requestMethod = m; connectTimeout = 10_000; readTimeout = 10_000; instanceFollowRedirects = true
        setRequestProperty("User-Agent", "DARKXTECH/1.0")
    }
}
