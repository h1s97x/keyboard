package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.ClipboardEntry
import com.zenkit.keyboard.domain.ClipboardHistory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClipboardHistoryRepositoryTest {
    @Test
    fun `record persists and survives recreation`() {
        val store = InMemoryKeyValueStore()
        val repository = ClipboardHistoryRepository(store)
        assertTrue(repository.entries.value.isEmpty())

        repository.record("first", 10L)
        repository.record("second", 20L)
        repository.record("first", 30L)
        assertEquals(listOf("first", "second"), repository.entries.value.map { it.text })
        assertEquals(30L, repository.entries.value.first().timestamp)
        assertTrue(store.getString(ClipboardHistory.KEY)?.contains("second") == true)

        val restored = ClipboardHistoryRepository(store)
        assertEquals(repository.entries.value, restored.entries.value)
    }

    @Test
    fun `removeAt and clear update storage`() {
        val store = InMemoryKeyValueStore()
        val repository = ClipboardHistoryRepository(store)
        repository.record("a", 1L)
        repository.record("b", 2L)
        repository.removeAt(1)
        assertEquals(listOf(ClipboardEntry("b", 2L)), repository.entries.value)
        repository.removeAt(9)
        assertEquals(listOf(ClipboardEntry("b", 2L)), repository.entries.value)
        repository.clear()
        assertTrue(repository.entries.value.isEmpty())
        assertTrue(ClipboardHistoryRepository(store).entries.value.isEmpty())
    }
}
