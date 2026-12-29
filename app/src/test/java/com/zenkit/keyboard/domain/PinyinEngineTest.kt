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

    @Test
    fun `qwerty initials match common phrases`() {
        val nh = engine.candidates("nh", useT9 = false, limit = 5)
        assertTrue(nh.any { it.text == "你好" }, "expected 你好 in ${nh.map { it.text }}")
        val wsm = engine.candidates("wsm", useT9 = false, limit = 5)
        assertEquals("为什么", wsm.first().text)
        val zg = engine.candidates("zg", useT9 = false, limit = 5)
        assertTrue(zg.any { it.text == "中国" }, "expected 中国 in ${zg.map { it.text }}")
    }

    @Test
    fun `user words rank first for exact pinyin and custom words work`() {
        val userWords = listOf(
            UserWord("nihao", "泥壕", frequency = 9, lastUsedAt = 10L),
            UserWord("nizaiganma", "你在干嘛", frequency = 2, lastUsedAt = 5L),
        )
        val qwerty = engine.candidates("nihao", useT9 = false, limit = 5, userWords = userWords)
        assertEquals("泥壕", qwerty.first().text)

        val custom = engine.candidates("nizaiganma", useT9 = false, limit = 3, userWords = userWords)
        assertTrue(custom.any { it.text == "你在干嘛" }, "expected custom word in ${custom.map { it.text }}")

        val t9Custom = engine.candidates(
            PinyinEngine.t9Code("nizaiganma"),
            useT9 = true,
            limit = 5,
            userWords = userWords,
        )
        assertEquals("你在干嘛", t9Custom.first().text)

        val t9Known = engine.candidates("64426", useT9 = true, limit = 5, userWords = userWords)
        assertEquals("泥壕", t9Known.first().text)
    }

    @Test
    fun `expanded dictionary covers polyphonic words names and places`() {
        assertEquals("重庆", engine.candidates("chongqing", useT9 = false, limit = 3).first().text)
        assertEquals("出差", engine.candidates("chuchai", useT9 = false, limit = 3).first().text)
        assertEquals("张伟", engine.candidates("zhangwei", useT9 = false, limit = 3).first().text)
        val yue = engine.candidates("yue", useT9 = false, limit = 5)
        assertTrue(yue.any { it.text == "乐" }, "expected 乐 in ${yue.map { it.text }}")
        val du = engine.candidates("du", useT9 = false, limit = 5)
        assertTrue(du.any { it.text == "都" }, "expected 都 in ${du.map { it.text }}")
    }
}
