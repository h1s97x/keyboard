package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.UserLexicon
import com.zenkit.keyboard.domain.UserWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 用户词库仓库：内存 StateFlow + 本地 KeyValueStore 持久化，仅存本机不联网。 */
class UserLexiconRepository(
    private val store: KeyValueStore,
) {
    private val _words = MutableStateFlow(UserLexicon.decode(store.getString(UserLexicon.KEY)))
    val words: StateFlow<List<UserWord>> = _words.asStateFlow()

    @Synchronized
    fun record(pinyin: String, word: String, nowMillis: Long) {
        val current = _words.value
        val updated = UserLexicon.record(current, pinyin, word, nowMillis)
        if (updated == current) return
        _words.value = updated
        store.putString(UserLexicon.KEY, UserLexicon.encode(updated))
    }
}
