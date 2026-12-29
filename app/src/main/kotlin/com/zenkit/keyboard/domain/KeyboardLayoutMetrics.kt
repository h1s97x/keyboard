package com.zenkit.keyboard.domain

/** 当前键盘尺寸档位：窄屏、竖屏、横屏与平板 / 折叠屏展开态。 */
enum class KeyboardLayoutKind { COMPACT, PORTRAIT, LANDSCAPE, WIDE }

/**
 * 纯函数键盘尺寸指标：根据可用宽高计算键行高度、候选栏高度与居中内容宽度，
 * 供横屏、平板与折叠屏自适应布局使用（不依赖 Android 类型，可单测）。
 */
data class KeyboardMetrics(
    val kind: KeyboardLayoutKind,
    val keyRowHeight: Int,
    val controlRowHeight: Int,
    val candidateBarHeight: Int,
    val emojiRowHeight: Int,
    val clipboardListHeight: Int,
    val contentMaxWidth: Int,
    val baseHorizontalPadding: Int,
) {
    /** 宽屏时内容居中并保留两侧留白，窄屏只保留基础边距。 */
    fun horizontalPadding(screenWidthDp: Int): Int {
        val centered = ((screenWidthDp - contentMaxWidth).coerceAtLeast(0)) / 2
        return centered.coerceAtLeast(baseHorizontalPadding)
    }
}

object KeyboardLayoutMetrics {
    private const val COMPACT_WIDTH_MAX = 359
    private const val LANDSCAPE_HEIGHT_MAX = 400
    private const val WIDE_WIDTH_MIN = 600

    private val COMPACT = KeyboardMetrics(
        kind = KeyboardLayoutKind.COMPACT,
        keyRowHeight = 44,
        controlRowHeight = 42,
        candidateBarHeight = 46,
        emojiRowHeight = 34,
        clipboardListHeight = 132,
        contentMaxWidth = 520,
        baseHorizontalPadding = 2,
    )

    private val PORTRAIT = KeyboardMetrics(
        kind = KeyboardLayoutKind.PORTRAIT,
        keyRowHeight = 52,
        controlRowHeight = 48,
        candidateBarHeight = 50,
        emojiRowHeight = 40,
        clipboardListHeight = 160,
        contentMaxWidth = 560,
        baseHorizontalPadding = 4,
    )

    private val LANDSCAPE = KeyboardMetrics(
        kind = KeyboardLayoutKind.LANDSCAPE,
        keyRowHeight = 38,
        controlRowHeight = 40,
        candidateBarHeight = 40,
        emojiRowHeight = 30,
        clipboardListHeight = 108,
        contentMaxWidth = 680,
        baseHorizontalPadding = 8,
    )

    private val WIDE = KeyboardMetrics(
        kind = KeyboardLayoutKind.WIDE,
        keyRowHeight = 56,
        controlRowHeight = 52,
        candidateBarHeight = 54,
        emojiRowHeight = 44,
        clipboardListHeight = 200,
        contentMaxWidth = 720,
        baseHorizontalPadding = 8,
    )

    fun forSize(widthDp: Int, heightDp: Int): KeyboardMetrics {
        val width = widthDp.coerceAtLeast(0)
        val height = heightDp.coerceAtLeast(0)
        return when {
            width in 1..COMPACT_WIDTH_MAX -> COMPACT
            width >= WIDE_WIDTH_MIN && height in 1..LANDSCAPE_HEIGHT_MAX -> LANDSCAPE
            width >= WIDE_WIDTH_MIN -> WIDE
            height in 1..LANDSCAPE_HEIGHT_MAX -> LANDSCAPE
            else -> PORTRAIT
        }
    }
}
