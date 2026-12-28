package com.zenkit.keyboard.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.zenkit.common.designsystem.ZenKitTheme

data class KeyboardPalette(
    val screenTop: Color,
    val screenBottom: Color,
    val surface: Color,
    val text: Color,
    val muted: Color,
    val keyboardBackground: Color,
    val key: Color,
    val keyPressed: Color,
    val specialKey: Color,
    val specialKeyPressed: Color,
    val accent: Color,
    val onAccent: Color,
    val candidateBar: Color,
    val divider: Color,
) {
    companion object {
        val Light = KeyboardPalette(
            screenTop = Color(0xFFF7F5F2),
            screenBottom = Color(0xFFEFECE8),
            surface = Color(0xFFFFFFFF),
            text = Color(0xFF1D1D1D),
            muted = Color(0xFF8A8A8E),
            keyboardBackground = Color(0xFFE7E5E1),
            key = Color(0xFFFFFFFF),
            keyPressed = Color(0xFFFFE3C8),
            specialKey = Color(0xFFD5D2CD),
            specialKeyPressed = Color(0xFFF2CBAA),
            accent = Color(0xFFFE8B28),
            onAccent = Color(0xFF1D1D1D),
            candidateBar = Color(0xFFF3F1EE),
            divider = Color(0xFFE1DED9),
        )

        val Dark = KeyboardPalette(
            screenTop = Color(0xFF141416),
            screenBottom = Color(0xFF0D0D0F),
            surface = Color(0xFF1E1E21),
            text = Color(0xFFF5F5F5),
            muted = Color(0xFF8E8E93),
            keyboardBackground = Color(0xFF121214),
            key = Color(0xFF2E2E33),
            keyPressed = Color(0xFF5A3B20),
            specialKey = Color(0xFF1E1E22),
            specialKeyPressed = Color(0xFF3A3A40),
            accent = Color(0xFFFF9A45),
            onAccent = Color(0xFF1D1D1D),
            candidateBar = Color(0xFF1B1B1E),
            divider = Color(0xFF2A2A2E),
        )
    }
}

val LocalKeyboardPalette = staticCompositionLocalOf { KeyboardPalette.Light }

@Composable
fun KeyboardTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) KeyboardPalette.Dark else KeyboardPalette.Light
    ZenKitTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalKeyboardPalette provides palette, content = content)
    }
}
