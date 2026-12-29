package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.EmojiCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EmojiRepositoryTest {
    @Test
    fun `record persists recent emojis and survives recreation`() {
        val store = InMemoryKeyValueStore()
        val repository = EmojiRepository(store)
        assertTrue(repository.recent.value.isEmpty())

        repository.record("😀")
        repository.record("😂")
        repository.record("😀")
        assertEquals(listOf("😀", "😂"), repository.recent.value)
        assertTrue(store.getString(EmojiCatalog.KEY_RECENT)?.contains("😂") == true)

        val restored = EmojiRepository(store)
        assertEquals(repository.recent.value, restored.recent.value)
    }

    @Test
    fun `skin tone cycles and persists`() {
        val store = InMemoryKeyValueStore()
        val repository = EmojiRepository(store)
        assertEquals(0, repository.skinTone.value)
        repository.cycleSkinTone()
        assertEquals(1, repository.skinTone.value)
        val restored = EmojiRepository(store)
        assertEquals(1, restored.skinTone.value)
        repeat(EmojiCatalog.SKIN_TONE_OPTIONS - 1) { repository.cycleSkinTone() }
        assertEquals(0, repository.skinTone.value)
    }
}
