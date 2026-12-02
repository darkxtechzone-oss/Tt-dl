package com.darkxtech.tiktokdl.util

import java.net.URI
import java.security.SecureRandom
import java.util.Random

/** Short random names: never derived from content, titles or URLs. */
object FileNamer {
    private const val ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789"
    private val rnd = SecureRandom()

    fun random(ext: String, r: Random = rnd): String {
        val s = (1..8).map { ALPHABET[r.nextInt(ALPHABET.length)] }.joinToString("")
        return "dx_$s.${ext.lowercase()}"
    }
}

object UrlUtils {
    fun isHttps(raw: String) = runCatching { URI(raw.trim()).scheme.equals("https", true) && !URI(raw.trim()).host.isNullOrBlank() }.getOrDefault(false)
    fun isTikTok(raw: String): Boolean {
        val h = runCatching { URI(raw.trim()).host?.lowercase() }.getOrNull() ?: return false
        return h == "tiktok.com" || h.endsWith(".tiktok.com")
    }
}
