package com.zenkit.keyboard.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.keyboard.ui.theme.KeyboardMotion
import com.zenkit.keyboard.ui.theme.KeyboardPalette
import com.zenkit.keyboard.ui.theme.KeyboardShapes
import com.zenkit.keyboard.ui.theme.LocalKeyboardPalette

enum class KeyButtonStyle { NORMAL, SPECIAL, ACCENT }

private val KEY_PREVIEW_SHAPE = RoundedCornerShape(12.dp)

fun keyBackgroundColor(palette: KeyboardPalette, style: KeyButtonStyle, pressed: Boolean): Color =
    when (style) {
        KeyButtonStyle.NORMAL -> if (pressed) palette.keyPressed else palette.key
        KeyButtonStyle.SPECIAL -> if (pressed) palette.specialKeyPressed else palette.specialKey
        KeyButtonStyle.ACCENT -> if (pressed) palette.accentPressed else palette.accent
    }

fun keyContentColor(palette: KeyboardPalette, style: KeyButtonStyle): Color =
    if (style == KeyButtonStyle.ACCENT) palette.onAccent else palette.text

/**
 * 带按压回弹、颜色过渡与气泡放大预览的键帽容器。
 * 按下时在键帽上方弹出彩色放大气泡（key preview popup），松手即收起。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeySurface(
    modifier: Modifier = Modifier,
    style: KeyButtonStyle = KeyButtonStyle.NORMAL,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    preview: String? = null,
    previewFontSize: Int = 26,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = KeyboardMotion.KeyPressSpring,
        label = "keyScale",
    )
    val background by animateColorAsState(
        targetValue = keyBackgroundColor(palette, style, pressed),
        animationSpec = KeyboardMotion.fastTween(),
        label = "keyBackground",
    )
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    ) {
        if (preview != null) {
            val previewAppear by animateFloatAsState(
                targetValue = if (pressed) 1f else 0f,
                animationSpec = KeyboardMotion.KeyPreviewSpring,
                label = "keyPreviewAppear",
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        alpha = previewAppear
                        val bubbleScale = 0.72f + 0.28f * previewAppear
                        scaleX = bubbleScale
                        scaleY = bubbleScale
                        // 气泡底边停在键帽上沿上方 4dp，向上弹出时不遮挡手指
                        translationY = -(46.dp.toPx() + 4.dp.toPx()) - (1f - previewAppear) * 10.dp.toPx()
                    }
                    .size(width = 40.dp, height = 46.dp)
                    .shadow(elevation = 6.dp, shape = KEY_PREVIEW_SHAPE, clip = false)
                    .clip(KEY_PREVIEW_SHAPE)
                    .background(palette.surface)
                    .border(1.dp, palette.hairline, KEY_PREVIEW_SHAPE),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = preview,
                    color = palette.text,
                    fontSize = previewFontSize.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(KeyboardShapes.Key)
                .background(background)
                .then(
                    if (onLongClick != null) {
                        Modifier.combinedClickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button,
                            onClick = onClick,
                            onLongClick = onLongClick,
                        )
                    } else {
                        Modifier.clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button,
                            onClick = onClick,
                        )
                    },
                )
                .then(
                    if (contentDescription != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

private fun defaultPreviewLabel(label: String, style: KeyButtonStyle): String? {
    if (style != KeyButtonStyle.NORMAL) return null
    if (label.codePointCount(0, label.length) != 1) return null
    return if (label.length == 1 && label[0].isLetter()) label.uppercase() else label
}

@Composable
fun KeyButton(
    label: String,
    modifier: Modifier = Modifier,
    subLabel: String? = null,
    style: KeyButtonStyle = KeyButtonStyle.NORMAL,
    fontSize: Int = 22,
    contentDescription: String? = null,
    previewLabel: String? = defaultPreviewLabel(label, style),
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val palette = LocalKeyboardPalette.current
    KeySurface(
        modifier = modifier,
        style = style,
        onClick = onClick,
        onLongClick = onLongClick,
        contentDescription = contentDescription,
        preview = previewLabel,
        previewFontSize = if (fontSize >= 20) 26 else 24,
    ) {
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
