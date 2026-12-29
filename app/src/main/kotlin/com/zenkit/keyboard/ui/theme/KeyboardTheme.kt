package com.zenkit.keyboard.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zenkit.common.designsystem.ZenKitTheme

/**
 * 输入法扩展色板：在 ZenKit 暖灰底 + 橙色强调色之上，按 ColorOS 风格补齐
 * tonal 层次（surface / surfaceAlt / surfaceHigh / accentSoft）、发丝线、
 * 键盘键帽分区配色与按压态。深浅色各一套，所有界面只从这里取色。
 */
@Immutable
data class KeyboardPalette(
    val isDark: Boolean,
    val screenTop: Color,
    val screenBottom: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val surfaceHigh: Color,
    val hairline: Color,
    val divider: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentPressed: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val onAccentSoft: Color,
    val keyboardBackground: Color,
    val key: Color,
    val keyPressed: Color,
    val specialKey: Color,
    val specialKeyPressed: Color,
    val candidateBar: Color,
) {
    companion object {
        val Light = KeyboardPalette(
            isDark = false,
            screenTop = Color(0xFFECEDEF),
            screenBottom = Color(0xFFE3E4E6),
            surface = Color(0xFFFFFFFF),
            surfaceAlt = Color(0xFFF2F3F5),
            surfaceHigh = Color(0xFFE9EBEE),
            hairline = Color(0xFFDEE0E4),
            divider = Color(0xFFE4E6E9),
            text = Color(0xFF1D1D1D),
            muted = Color(0xFF62646A),
            accent = Color(0xFFFE8B28),
            accentPressed = Color(0xFFED7B14),
            onAccent = Color(0xFF231300),
            accentSoft = Color(0xFFFFEFE0),
            onAccentSoft = Color(0xFF964400),
            keyboardBackground = Color(0xFFD9DBDF),
            key = Color(0xFFFFFFFF),
            keyPressed = Color(0xFFFFE3C8),
            specialKey = Color(0xFFC5C8CE),
            specialKeyPressed = Color(0xFFB9BDC4),
            candidateBar = Color(0xFFF2F3F5),
        )

        val Dark = KeyboardPalette(
            isDark = true,
            screenTop = Color(0xFF1E1E20),
            screenBottom = Color(0xFF17171A),
            surface = Color(0xFF2A2A2D),
            surfaceAlt = Color(0xFF323236),
            surfaceHigh = Color(0xFF3A3A3F),
            hairline = Color(0xFF3B3B41),
            divider = Color(0xFF3B3B41),
            text = Color(0xFFF5F5F5),
            muted = Color(0xFFA0A0A4),
            accent = Color(0xFFFF9A45),
            accentPressed = Color(0xFFE9822D),
            onAccent = Color(0xFF231300),
            accentSoft = Color(0xFF4A3019),
            onAccentSoft = Color(0xFFFFC38F),
            keyboardBackground = Color(0xFF141416),
            key = Color(0xFF303035),
            keyPressed = Color(0xFF5A3B20),
            specialKey = Color(0xFF232327),
            specialKeyPressed = Color(0xFF3A3A40),
            candidateBar = Color(0xFF1D1D20),
        )
    }
}

/** 输入法圆角体系：大卡片 22dp、胶囊 999dp、分段/输入框 14dp、键帽 10dp。 */
object KeyboardShapes {
    val Card = RoundedCornerShape(22.dp)
    val Pill = RoundedCornerShape(999.dp)
    val Segment = RoundedCornerShape(14.dp)
    val Field = RoundedCornerShape(14.dp)
    val Key = RoundedCornerShape(10.dp)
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
