package com.zenkit.keyboard.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import com.zenkit.keyboard.ui.theme.KeyboardMotion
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
            // 主页 ↔ 设置页：进入时右侧轻推淡入，返回时反向退出，贴合 ColorOS 页面转场
            AnimatedContent(
                targetState = showSettings,
                transitionSpec = {
                    if (targetState) {
                        (
                            slideInHorizontally(animationSpec = KeyboardMotion.enterTween()) { it / 5 } +
                                fadeIn(animationSpec = KeyboardMotion.mediumTween())
                            ) togetherWith (
                            slideOutHorizontally(animationSpec = KeyboardMotion.fastTween()) { -it / 8 } +
                                fadeOut(animationSpec = KeyboardMotion.fastTween())
                            )
                    } else {
                        (
                            slideInHorizontally(animationSpec = KeyboardMotion.enterTween()) { -it / 5 } +
                                fadeIn(animationSpec = KeyboardMotion.mediumTween())
                            ) togetherWith (
                            slideOutHorizontally(animationSpec = KeyboardMotion.fastTween()) { it / 8 } +
                                fadeOut(animationSpec = KeyboardMotion.fastTween())
                            )
                    }
                },
                label = "pageTransition",
            ) { settingsVisible ->
                if (settingsVisible) {
                    SettingsScreen(
                        settings = settings,
                        onThemeChange = { mode -> repository.update { it.copy(themeMode = mode) } },
                        onLayoutChange = { layout -> repository.update { it.copy(layoutMode = layout) } },
                        onVibrateChange = { enabled -> repository.update { it.copy(vibrateOnKey = enabled) } },
                        onSoundChange = { enabled -> repository.update { it.copy(soundOnKey = enabled) } },
                        onCandidateCountChange = { count -> repository.update { it.copy(candidateCount = count) } },
                        onSpaceBehaviorChange = { behavior -> repository.update { it.copy(spaceBehavior = behavior) } },
                        onEnterBehaviorChange = { behavior -> repository.update { it.copy(enterBehavior = behavior) } },
                        onVibrationStrengthChange = { strength -> repository.update { it.copy(vibrationStrength = strength) } },
                        onSoundVolumeChange = { volume -> repository.update { it.copy(soundVolume = volume) } },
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
}
