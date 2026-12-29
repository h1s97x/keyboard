package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.EmojiCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 表情偏好仓库：最近使用与肤色档位，仅存本机 KeyValueStore。 */
class EmojiRepository(
    private val store: KeyValueStore,
) {
    private val _recent = MutableStateFlow(EmojiCatalog.decodeRecent(store.getString(EmojiCatalog.KEY_RECENT)))
    val recent: StateFlow<List<String>> = _recent.asStateFlow()

    private val _skinTone = MutableStateFlow(EmojiCatalog.decodeSkinTone(store.getString(EmojiCatalog.KEY_SKIN_TONE)))
    val skinTone: StateFlow<Int> = _skinTone.asStateFlow()

    @Synchronized
    fun record(emoji: String) {
        val current = _recent.value
        val updated = EmojiCatalog.recordRecent(current, emoji)
        if (updated == current) return
        _recent.value = updated
        store.putString(EmojiCatalog.KEY_RECENT, EmojiCatalog.encodeRecent(updated))
    }

    @Synchronized
    fun cycleSkinTone() {
        val next = EmojiCatalog.nextSkinTone(_skinTone.value)
        _skinTone.value = next
        store.putString(EmojiCatalog.KEY_SKIN_TONE, next.toString())
    }
}
