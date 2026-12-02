package com.darkxtech.tiktokdl.data

import android.content.Context
import org.json.JSONArray

/** App-private storage (no external access, backups disabled in manifest). */
class HistoryStore(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("dx_history", Context.MODE_PRIVATE)

    fun all(): List<DownloadItem> = runCatching {
        val a = JSONArray(prefs.getString("items", "[]"))
        (0 until a.length()).map { DownloadItem.from(a.getJSONObject(it)) }
    }.getOrDefault(emptyList()).sortedByDescending { it.createdAt }

    fun upsert(item: DownloadItem) = save(all().filter { it.id != item.id } + item)
    fun remove(id: String) = save(all().filter { it.id != id })
    fun clear() = save(emptyList())

    private fun save(list: List<DownloadItem>) {
        val a = JSONArray(); list.forEach { a.put(it.toJson()) }
        prefs.edit().putString("items", a.toString()).apply()
    }
}
