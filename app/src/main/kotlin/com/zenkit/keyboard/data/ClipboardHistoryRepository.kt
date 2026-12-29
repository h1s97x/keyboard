package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.ClipboardEntry
import com.zenkit.keyboard.domain.ClipboardHistory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 剪贴板历史仓库：内存 StateFlow + 本地 KeyValueStore 持久化，不联网。 */
class ClipboardHistoryRepository(
    private val store: KeyValueStore,
) {
    private val _entries = MutableStateFlow(ClipboardHistory.decode(store.getString(ClipboardHistory.KEY)))
    val entries: StateFlow<List<ClipboardEntry>> = _entries.asStateFlow()

    @Synchronized
    fun record(text: String, nowMillis: Long) {
        val current = _entries.value
        val updated = ClipboardHistory.record(current, text, nowMillis)
        if (updated == current) return
        persist(updated)
    }

    @Synchronized
    fun removeAt(index: Int) {
        val current = _entries.value
        val updated = ClipboardHistory.removeAt(current, index)
        if (updated == current) return
        persist(updated)
    }

    @Synchronized
    fun clear() {
        if (_entries.value.isEmpty()) return
        persist(emptyList())
    }

    private fun persist(entries: List<ClipboardEntry>) {
        _entries.value = entries
        store.putString(ClipboardHistory.KEY, ClipboardHistory.encode(entries))
    }
}
