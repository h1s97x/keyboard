package com.zenkit.keyboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PinyinEngineTest {
    private val engine = PinyinEngine()

    @Test
    fun `qwerty exact word has top priority`() {
        val candidates = engine.candidates("nihao", useT9 = false, limit = 5)
        assertTrue(candidates.isNotEmpty())
        assertEquals("你好", candidates.first().text)
        assertEquals("nihao", candidates.first().pinyin)
    }

    @Test
    fun `qwerty single syllable starts with common character`() {
        val candidates = engine.candidates("ni", useT9 = false, limit = 5)
        assertEquals("你", candidates.first().text)
        assertTrue(candidates.size in 2..5)
    }

    @Test
    fun `qwerty segmentation combines multiple syllables`() {
        val candidates = engine.candidates("woaini", useT9 = false, limit = 9)
        assertTrue(candidates.any { it.text == "我爱你" }, "expected 我爱你 in ${candidates.map { it.text }}")
    }

    @Test
    fun `qwerty prefix produces suggestions`() {
        val candidates = engine.candidates("zh", useT9 = false, limit = 5)
        assertTrue(candidates.isNotEmpty())
    }

    @Test
    fun `unknown input yields no candidates`() {
        assertTrue(engine.candidates("vvvvvv", useT9 = false, limit = 5).isEmpty())
    }

    @Test
    fun `limit is respected`() {
        assertEquals(3, engine.candidates("shi", useT9 = false, limit = 3).size)
        assertEquals(1, engine.candidates("shi", useT9 = false, limit = 1).size)
        assertTrue(engine.candidates("shi", useT9 = false, limit = 0).isEmpty())
    }

    @Test
    fun `t9 code maps letters to digits`() {
        assertEquals("64426", PinyinEngine.t9Code("nihao"))
        assertEquals('2', PinyinEngine.t9Digit('a'))
        assertEquals('9', PinyinEngine.t9Digit('z'))
        assertEquals('7', PinyinEngine.t9Digit('s'))
    }

    @Test
    fun `t9 exact word is candidate`() {
        val candidates = engine.candidates("64426", useT9 = true, limit = 5)
        assertTrue(candidates.isNotEmpty())
        assertEquals("你好", candidates.first().text)
    }

    @Test
    fun `t9 syllable prefix works`() {
        val candidates = engine.candidates("64", useT9 = true, limit = 5)
        assertTrue(candidates.isNotEmpty())
        assertTrue(candidates.all { it.pinyin.isNotEmpty() })
    }
}
