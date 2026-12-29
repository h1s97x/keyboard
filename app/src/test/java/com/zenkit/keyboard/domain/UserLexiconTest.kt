package com.zenkit.keyboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UserLexiconTest {
    @Test
    fun `record adds word and increments frequency on reuse`() {
        val first = UserLexicon.record(emptyList(), "ni", "你", 100L)
        assertEquals(1, first.size)
        assertEquals(UserWord("ni", "你", 1, 100L), first.first())

        val second = UserLexicon.record(first, "ni", "你", 200L)
        assertEquals(1, second.size)
        assertEquals(2, second.first().frequency)
        assertEquals(200L, second.first().lastUsedAt)
    }

    @Test
    fun `record ranks higher frequency first and moves recent to front on tie`() {
        var words = UserLexicon.record(emptyList(), "ni", "你", 100L)
        words = UserLexicon.record(words, "hao", "好", 100L)
        words = UserLexicon.record(words, "hao", "好", 200L)
        assertEquals(listOf("好", "你"), words.map { it.word })

        words = UserLexicon.record(words, "ni", "你", 300L)
        assertEquals(listOf("你", "好"), words.map { it.word })
    }

    @Test
    fun `record ignores non chinese and blank input`() {
        val words = UserLexicon.record(emptyList(), "", "你", 1L)
        assertTrue(words.isEmpty())
        assertTrue(UserLexicon.record(emptyList(), "abc", "abc", 1L).isEmpty())
        assertTrue(UserLexicon.record(emptyList(), "123", " ", 1L).isEmpty())
    }

    @Test
    fun `record keeps at most max words`() {
        var words = emptyList<UserWord>()
        for (index in 0 until UserLexicon.MAX_WORDS + 20) {
            words = UserLexicon.record(words, "ni", "你$index", 1L)
        }
        assertEquals(UserLexicon.MAX_WORDS, words.size)
    }

    @Test
    fun `encode and decode round trip tolerates malformed lines`() {
        val entries = listOf(
            UserWord("nihao", "泥壕", 5, 1000L),
            UserWord("nizaiganma", "你在干嘛", 2, 900L),
        )
        val encoded = UserLexicon.encode(entries)
        assertEquals(entries, UserLexicon.decode(encoded))

        val damaged = "bad-line\nni\t你\tnot-number\t1\n\tabc\t1\t0\nnihao\t你好\t3\t500\nextra"
        val decoded = UserLexicon.decode(damaged)
        assertEquals(listOf(UserWord("nihao", "你好", 3, 500L)), decoded)
        assertTrue(UserLexicon.decode(null).isEmpty())
        assertFalse(UserLexicon.decode("  ").isNotEmpty())
    }
}
