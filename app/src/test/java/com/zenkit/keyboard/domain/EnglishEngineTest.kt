package com.zenkit.keyboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EnglishEngineTest {
    private val engine = EnglishEngine()

    @Test
    fun `t9 exact code returns matching words`() {
        val candidates = engine.t9Candidates("43556", 5)
        assertEquals("hello", candidates.first())
    }

    @Test
    fun `t9 prefix code falls back to longer words`() {
        val candidates = engine.t9Candidates("435", 5)
        assertTrue(candidates.isNotEmpty())
        assertTrue(candidates.all { PinyinEngine.t9Code(it).startsWith("435") })
    }

    @Test
    fun `t9 ignores non digits and empty input`() {
        assertTrue(engine.t9Candidates("", 5).isEmpty())
        assertTrue(engine.t9Candidates("abc-1", 5).isEmpty())
        assertTrue(engine.t9Candidates("43556", 0).isEmpty())
    }
}
