package com.zenkit.keyboard.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.zenkit.keyboard.AppContainer
import com.zenkit.keyboard.domain.ThemeMode
import com.zenkit.keyboard.ui.screen.HomeScreen
import com.zenkit.keyboard.ui.screen.SettingsScreen
import com.zenkit.keyboard.ui.theme.KeyboardTheme

@Composable
fun KeyboardApp(
    container: AppContainer,
    showSettings: Boolean,
    onShowSettingsChange: (Boolean) -> Unit,
    refreshKey: Int,
) {
    val repository = container.settingsRepository
    val settings by repository.settings.collectAsState()
    val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    KeyboardTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            if (showSettings) {
                SettingsScreen(
                    settings = settings,
                    onThemeChange = { mode -> repository.update { it.copy(themeMode = mode) } },
                    onLayoutChange = { layout -> repository.update { it.copy(layoutMode = layout) } },
                    onVibrateChange = { enabled -> repository.update { it.copy(vibrateOnKey = enabled) } },
                    onSoundChange = { enabled -> repository.update { it.copy(soundOnKey = enabled) } },
                    onCandidateCountChange = { count -> repository.update { it.copy(candidateCount = count) } },
                    onBack = { onShowSettingsChange(false) },
                )
            } else {
                HomeScreen(
                    refreshKey = refreshKey,
                    onOpenSettings = { onShowSettingsChange(true) },
                )
            }
        }
    }
}
