package com.zenkit.keyboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClipboardHistoryTest {
    @Test
    fun `record normalizes dedupes and caps entries`() {
        val first = ClipboardHistory.record(emptyList(), "  hello\r\nworld  ", 10L)
        assertEquals("hello\nworld", first.single().text)
        assertEquals(10L, first.single().timestamp)

        val deduped = ClipboardHistory.record(first, "hello\nworld", 20L)
        assertEquals(1, deduped.size)
        assertEquals(20L, deduped.single().timestamp)

        assertEquals(first, ClipboardHistory.record(first, "   \n ", 30L))

        var entries = emptyList<ClipboardEntry>()
        repeat(ClipboardHistory.MAX_ENTRIES + 5) { index ->
            entries = ClipboardHistory.record(entries, "entry-$index", index.toLong())
        }
        assertEquals(ClipboardHistory.MAX_ENTRIES, entries.size)
        assertEquals("entry-34", entries.first().text)
        assertEquals("entry-5", entries.last().text)

        val long = "a".repeat(ClipboardHistory.MAX_TEXT_LENGTH + 20)
        assertEquals(ClipboardHistory.MAX_TEXT_LENGTH, ClipboardHistory.record(emptyList(), long, 1L).single().text.length)
    }

    @Test
    fun `removeAt ignores invalid indexes`() {
        val entries = listOf(
            ClipboardEntry("a", 1L),
            ClipboardEntry("b", 2L),
            ClipboardEntry("c", 3L),
        )
        assertEquals(listOf(entries[0], entries[2]), ClipboardHistory.removeAt(entries, 1))
        assertEquals(entries, ClipboardHistory.removeAt(entries, 9))
        assertEquals(entries, ClipboardHistory.removeAt(entries, -1))
    }

    @Test
    fun `encode decode roundtrip handles tabs newlines and backslashes`() {
        val tricky = listOf(
            ClipboardEntry("line1\nline2\twith\ttabs", 100L),
            ClipboardEntry("back\\slash and \\n literal", 200L),
            ClipboardEntry("plain", 300L),
        )
        assertEquals(tricky, ClipboardHistory.decode(ClipboardHistory.encode(tricky)))
        assertEquals(listOf(ClipboardEntry("dup", 1L)), ClipboardHistory.decode("dup\t1\ndup\t2"))
    }

    @Test
    fun `decode skips malformed lines and empty input`() {
        assertTrue(ClipboardHistory.decode(null).isEmpty())
        assertTrue(ClipboardHistory.decode("   ").isEmpty())
        assertTrue(ClipboardHistory.decode("notab\ntext\tnotnum\n\t123").isEmpty())
    }
}
