package com.zenkit.keyboard.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/** 全局动效令牌：对齐首批 ColorOS 风格升级的时长、缓动与弹簧参数。 */
object KeyboardMotion {
    const val FAST_MS = 160
    const val MEDIUM_MS = 260
    const val SLOW_MS = 380
    const val STAGGER_STEP_MS = 36L

    /** 标准减速曲线：起步快、收尾柔。 */
    val StandardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** 强调曲线：用于入场与转场，尾部更慢。 */
    val EmphasizedEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

    /** 通用按压缩放弹簧。 */
    val PressSpring = spring<Float>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)

    /** 选中标记 / 弹入弹簧。 */
    val BounceSpring = spring<Float>(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium)

    /** 空态 / 面板出现后的收敛回弹。 */
    val SettleSpring = spring<Float>(dampingRatio = 0.82f, stiffness = 360f)

    /** 键帽按压缩放弹簧：比普通按钮更紧更脆。 */
    val KeyPressSpring = spring<Float>(dampingRatio = 0.55f, stiffness = 900f)

    /** 键帽气泡预览弹出弹簧。 */
    val KeyPreviewSpring = spring<Float>(dampingRatio = 0.62f, stiffness = 620f)

    fun <T> fastTween(delayMs: Int = 0): TweenSpec<T> = tween(FAST_MS, delayMs, easing = StandardEasing)

    fun <T> mediumTween(delayMs: Int = 0): TweenSpec<T> = tween(MEDIUM_MS, delayMs, easing = StandardEasing)

    fun <T> enterTween(delayMs: Int = 0): TweenSpec<T> = tween(SLOW_MS, delayMs, easing = EmphasizedEasing)
}
