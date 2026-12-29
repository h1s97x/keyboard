package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.UserLexicon
import com.zenkit.keyboard.domain.UserWord
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UserLexiconRepositoryTest {
    @Test
    fun `record persists and survives recreation`() {
        val store = InMemoryKeyValueStore()
        val repository = UserLexiconRepository(store)
        assertTrue(repository.words.value.isEmpty())

        repository.record("nihao", "泥壕", 100L)
        assertEquals(listOf(UserWord("nihao", "泥壕", 1, 100L)), repository.words.value)
        assertTrue(store.getString(UserLexicon.KEY)?.contains("泥壕") == true)

        val restored = UserLexiconRepository(store)
        assertEquals(repository.words.value, restored.words.value)
    }

    @Test
    fun `repeated record increments frequency`() {
        val store = InMemoryKeyValueStore()
        val repository = UserLexiconRepository(store)
        repository.record("ni", "你", 1L)
        repository.record("ni", "你", 2L)
        assertEquals(2, repository.words.value.single().frequency)
        assertEquals(2L, repository.words.value.single().lastUsedAt)
    }
}
