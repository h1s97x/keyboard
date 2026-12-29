package com.zenkit.keyboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KeyboardLayoutMetricsTest {
    @Test
    fun `compact narrow screen uses tighter rows and base padding`() {
        val metrics = KeyboardLayoutMetrics.forSize(320, 640)
        assertEquals(KeyboardLayoutKind.COMPACT, metrics.kind)
        assertEquals(44, metrics.keyRowHeight)
        assertEquals(46, metrics.candidateBarHeight)
        assertEquals(2, metrics.horizontalPadding(320))
        assertEquals(2, metrics.horizontalPadding(280))
    }

    @Test
    fun `regular portrait screen uses standard sizes`() {
        val metrics = KeyboardLayoutMetrics.forSize(400, 800)
        assertEquals(KeyboardLayoutKind.PORTRAIT, metrics.kind)
        assertEquals(52, metrics.keyRowHeight)
        assertEquals(50, metrics.candidateBarHeight)
        assertEquals(160, metrics.clipboardListHeight)
        assertEquals(4, metrics.horizontalPadding(400))
        assertEquals(KeyboardLayoutKind.PORTRAIT, KeyboardLayoutMetrics.forSize(360, 800).kind)
    }

    @Test
    fun `wide tablet uses larger keys and centers content`() {
        val metrics = KeyboardLayoutMetrics.forSize(800, 1280)
        assertEquals(KeyboardLayoutKind.WIDE, metrics.kind)
        assertEquals(56, metrics.keyRowHeight)
        assertEquals(54, metrics.candidateBarHeight)
        assertEquals(720, metrics.contentMaxWidth)
        assertEquals(40, metrics.horizontalPadding(800))
        assertEquals(8, metrics.horizontalPadding(720))
        assertEquals(KeyboardLayoutKind.WIDE, KeyboardLayoutMetrics.forSize(600, 401).kind)
    }

    @Test
    fun `landscape uses compact rows and wider content cap`() {
        val phone = KeyboardLayoutMetrics.forSize(400, 360)
        assertEquals(KeyboardLayoutKind.LANDSCAPE, phone.kind)
        assertEquals(38, phone.keyRowHeight)
        assertEquals(40, phone.candidateBarHeight)
        assertEquals(8, phone.horizontalPadding(400))

        val tablet = KeyboardLayoutMetrics.forSize(800, 360)
        assertEquals(KeyboardLayoutKind.LANDSCAPE, tablet.kind)
        assertEquals(680, tablet.contentMaxWidth)
        assertEquals(60, tablet.horizontalPadding(800))
        assertEquals(KeyboardLayoutKind.LANDSCAPE, KeyboardLayoutMetrics.forSize(600, 400).kind)
    }

    @Test
    fun `non positive size falls back to portrait`() {
        val metrics = KeyboardLayoutMetrics.forSize(0, 0)
        assertEquals(KeyboardLayoutKind.PORTRAIT, metrics.kind)
        assertTrue(metrics.keyRowHeight > 0)
        assertTrue(metrics.horizontalPadding(0) >= 0)
    }
}
