package com.zenkit.keyboard.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenkit.keyboard.ui.theme.KeyboardMotion
import com.zenkit.keyboard.ui.theme.KeyboardShapes
import com.zenkit.keyboard.ui.theme.LocalKeyboardPalette
import kotlinx.coroutines.delay

/** 轻量触感反馈：通过 View 系统常量实现，覆盖轻点、确认与长按。 */
class KeyboardHaptics internal constructor(private val view: View) {
    fun tick() {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    }

    fun confirm() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
        }
    }

    fun longPress() {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }
    }
}

@Composable
fun rememberKeyboardHaptics(): KeyboardHaptics {
    val view = LocalView.current
    return remember(view) { KeyboardHaptics(view) }
}

/** 按压时轻微缩小、松手回弹，给可点击组件统一的触感反馈。 */
@Composable
fun Modifier.pressBounce(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.92f,
    enabled: Boolean = true,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = KeyboardMotion.PressSpring,
        label = "pressBounce",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** 列表 / 卡片依次上浮淡入。 */
@Composable
fun StaggerReveal(
    index: Int,
    modifier: Modifier = Modifier,
    stepMillis: Long = KeyboardMotion.STAGGER_STEP_MS,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (index > 0) delay(index * stepMillis)
        visible = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = KeyboardMotion.mediumTween(),
        label = "staggerReveal",
    )
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 24.dp.toPx()
        },
    ) {
        content()
    }
}

/**
 * 通用可按压容器：按压缩放（弹簧回弹）+ 背景色渐变 + 微水波 + 触感反馈。
 * ColorOS 风格的胶囊按钮、分段项、返回按钮都复用它。
 */
@Composable
fun PressableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = KeyboardShapes.Pill,
    color: Color,
    pressedColor: Color = color,
    pressedScale: Float = 0.96f,
    border: BorderStroke? = null,
    enabled: Boolean = true,
    haptics: KeyboardHaptics = rememberKeyboardHaptics(),
    role: Role = Role.Button,
    selected: Boolean? = null,
    contentDescription: String? = null,
    rippleColor: Color? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val active = pressed && enabled
    val background by animateColorAsState(
        targetValue = if (active) pressedColor else color,
        animationSpec = KeyboardMotion.fastTween(),
        label = "pressableBackground",
    )
    val scale by animateFloatAsState(
        targetValue = if (active) pressedScale else 1f,
        animationSpec = KeyboardMotion.PressSpring,
        label = "pressableScale",
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.42f)
            .clip(shape)
            .background(background)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = rippleColor ?: palette.accent.copy(alpha = 0.2f)),
                enabled = enabled,
                role = role,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .semantics {
                if (selected != null) this.selected = selected
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        contentAlignment = contentAlignment,
        content = content,
    )
}

/** 统一的 ColorOS 风格卡片：surface 底 + 1dp 发丝描边 + 22dp 大圆角，去阴影。 */
@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    color: Color = LocalKeyboardPalette.current.surface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    spacing: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val shape = KeyboardShapes.Card
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color)
            .border(1.dp, palette.hairline, shape)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

/** 顶栏圆形 / 圆角图标按钮：surface 底 + 发丝描边 + 按压缩放回弹。 */
@Composable
fun RoundIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val haptics = rememberKeyboardHaptics()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = if (pressed) palette.surfaceHigh else palette.surface,
        animationSpec = KeyboardMotion.fastTween(),
        label = "roundButtonBackground",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = KeyboardMotion.PressSpring,
        label = "roundButtonScale",
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(background)
            .border(1.dp, palette.hairline, shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = palette.text.copy(alpha = 0.16f)),
                role = Role.Button,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
