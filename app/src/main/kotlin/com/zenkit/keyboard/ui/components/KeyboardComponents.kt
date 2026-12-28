package com.zenkit.keyboard.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.keyboard.ui.theme.KeyboardPalette
import com.zenkit.keyboard.ui.theme.LocalKeyboardPalette

enum class KeyButtonStyle { NORMAL, SPECIAL, ACCENT }

fun keyBackgroundColor(palette: KeyboardPalette, style: KeyButtonStyle, pressed: Boolean): Color =
    when (style) {
        KeyButtonStyle.NORMAL -> if (pressed) palette.keyPressed else palette.key
        KeyButtonStyle.SPECIAL -> if (pressed) palette.specialKeyPressed else palette.specialKey
        KeyButtonStyle.ACCENT -> if (pressed) palette.accent.copy(alpha = 0.78f) else palette.accent
    }

fun keyContentColor(palette: KeyboardPalette, style: KeyButtonStyle): Color =
    if (style == KeyButtonStyle.ACCENT) palette.onAccent else palette.text

/** 带按压缩放与颜色过渡动画的键帽容器。 */
@Composable
fun KeySurface(
    modifier: Modifier = Modifier,
    style: KeyButtonStyle = KeyButtonStyle.NORMAL,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "keyScale",
    )
    val background by animateColorAsState(
        targetValue = keyBackgroundColor(palette, style, pressed),
        label = "keyBackground",
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun KeyButton(
    label: String,
    modifier: Modifier = Modifier,
    subLabel: String? = null,
    style: KeyButtonStyle = KeyButtonStyle.NORMAL,
    fontSize: Int = 22,
    onClick: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    KeySurface(modifier = modifier, style = style, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                color = keyContentColor(palette, style),
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
            if (subLabel != null) {
                Text(
                    text = subLabel,
                    color = palette.muted,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
            }
        }
    }
}
