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
    fun `suggestions complete prefixes before corrections`() {
        val suggestions = engine.suggestions("hel", 5)
        assertEquals("hello", suggestions.first())
        assertTrue(engine.suggestions("wor", 5).contains("world"))
    }

    @Test
    fun `suggestions correct one edit and adjacent transposition`() {
        assertTrue(engine.suggestions("teh", 5).contains("the"))
        assertTrue(engine.suggestions("helo", 5).contains("hello"))
        assertTrue(engine.suggestions("wrold", 5).contains("world"))
    }

    @Test
    fun `suggestions match input capitalization and reject junk`() {
        assertTrue(engine.suggestions("HEL", 5).contains("HELLO"))
        assertTrue(engine.suggestions("Hel", 5).contains("Hello"))
        assertTrue(engine.suggestions("", 5).isEmpty())
        assertTrue(engine.suggestions("he1", 5).isEmpty())
        assertTrue(engine.suggestions("hel", 0).isEmpty())
    }

    @Test
    fun `t9 ignores non digits and empty input`() {
        assertTrue(engine.t9Candidates("", 5).isEmpty())
        assertTrue(engine.t9Candidates("abc-1", 5).isEmpty())
        assertTrue(engine.t9Candidates("43556", 0).isEmpty())
    }
}
