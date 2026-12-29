package com.zenkit.keyboard

import android.content.Context
import com.zenkit.keyboard.data.ClipboardHistoryRepository
import com.zenkit.keyboard.data.EmojiRepository
import com.zenkit.keyboard.data.KeyboardSettingsRepository
import com.zenkit.keyboard.data.SharedPreferencesStore
import com.zenkit.keyboard.data.UserLexiconRepository

class AppContainer(context: Context) {
    private val store = SharedPreferencesStore(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))
    val settingsRepository: KeyboardSettingsRepository = KeyboardSettingsRepository(store)
    val userLexiconRepository: UserLexiconRepository = UserLexiconRepository(store)
    val emojiRepository: EmojiRepository = EmojiRepository(store)
    val clipboardHistoryRepository: ClipboardHistoryRepository = ClipboardHistoryRepository(store)

    private companion object {
        const val PREFS_NAME = "keyboard_prefs"
    }
}
