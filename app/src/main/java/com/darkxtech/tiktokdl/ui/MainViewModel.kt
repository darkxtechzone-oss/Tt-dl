package com.darkxtech.tiktokdl.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.darkxtech.tiktokdl.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    sealed class Ui {
        object Idle : Ui()
        object Loading : Ui()
        data class Ready(val p: MediaRepository.Preview) : Ui()
        data class Error(val msg: String) : Ui()
    }

    private val store = HistoryStore(app)
    private val repo = MediaRepository()
    private val dl = DownloadController(app)
    private val prefs = app.getSharedPreferences("dx_settings", 0)

    val items = MutableLiveData(store.all())
    val ui = MutableLiveData<Ui>(Ui.Idle)

    var wifiOnly: Boolean
        get() = prefs.getBoolean("wifi_only", false)
        set(v) { prefs.edit().putBoolean("wifi_only", v).apply() }

    init { poll() }

    fun analyze(raw: String) {
        viewModelScope.launch {
            ui.value = Ui.Loading
            ui.value = runCatching { repo.preview(raw) }
                .fold({ Ui.Ready(it) }, { Ui.Error(it.message ?: "Something went wrong.") })
        }
    }

    fun download() {
        val p = (ui.value as? Ui.Ready)?.p ?: return
        val url = p.directUrl ?: return
        store.upsert(dl.enqueue(url, p.mime ?: "video/mp4", p.source, wifiOnly, p.size)); items.value = store.all()
    }

    fun retry(item: DownloadItem) {
        store.remove(item.id)
        store.upsert(dl.enqueue(item.url, item.mime, item.source, wifiOnly, item.totalBytes)); items.value = store.all()
    }

    fun delete(item: DownloadItem) { dl.remove(item); store.remove(item.id); items.value = store.all() }
    fun clearHistory() { store.all().forEach { dl.remove(it) }; store.clear(); items.value = emptyList() }
    fun uriFor(item: DownloadItem) = dl.uriFor(item)

    private fun poll() = viewModelScope.launch {
        while (true) {
            delay(700)
            val cur = store.all()
            if (cur.any { it.status == Status.RUNNING }) {
                val upd = cur.map { if (it.status == Status.RUNNING) dl.refresh(it) else it }
                upd.forEach(store::upsert); items.value = upd
            }
        }
    }
}
