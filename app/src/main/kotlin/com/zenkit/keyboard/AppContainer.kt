package com.zenkit.keyboard

import android.content.Context
import com.zenkit.keyboard.data.KeyboardSettingsRepository
import com.zenkit.keyboard.data.SharedPreferencesStore

class AppContainer(context: Context) {
    val settingsRepository: KeyboardSettingsRepository = KeyboardSettingsRepository(
        SharedPreferencesStore(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)),
    )

    private companion object {
        const val PREFS_NAME = "keyboard_prefs"
    }
}
