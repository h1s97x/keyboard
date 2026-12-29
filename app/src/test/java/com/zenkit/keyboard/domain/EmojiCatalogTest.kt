package com.zenkit.keyboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EmojiCatalogTest {
    @Test
    fun `every non recent category has emojis and no blank entries`() {
        val nonRecent = EmojiCategory.entries.filter { it != EmojiCategory.RECENT }
        for (category in nonRecent) {
            val list = EmojiCatalog.categories[category].orEmpty()
            assertTrue(list.isNotEmpty(), "empty category $category")
            assertTrue(list.all { it.isNotBlank() })
            assertEquals(list.distinct(), list, "duplicate emoji in $category")
        }
    }

    @Test
    fun `record recent dedupes moves to front and caps`() {
        assertEquals(listOf("😀", "😂"), EmojiCatalog.recordRecent(listOf("😂", "😀"), "😀"))
        var list = emptyList<String>()
        repeat(30) { index -> list = EmojiCatalog.recordRecent(list, "e$index") }
        assertEquals(EmojiCatalog.MAX_RECENT, list.size)
        assertEquals("e29", list.first())
        assertEquals(list, EmojiCatalog.recordRecent(list, "  "))
    }

    @Test
    fun `encode decode roundtrip and skin tone clamp`() {
        val entries = listOf("😀", "👍🏻", "❤️")
        assertEquals(entries, EmojiCatalog.decodeRecent(EmojiCatalog.encodeRecent(entries)))
        assertEquals(emptyList(), EmojiCatalog.decodeRecent(null))
        assertEquals(0, EmojiCatalog.decodeSkinTone(null))
        assertEquals(5, EmojiCatalog.decodeSkinTone("99"))
        assertEquals(0, EmojiCatalog.decodeSkinTone("-3"))
        assertEquals(2, EmojiCatalog.decodeSkinTone("2"))
    }

    @Test
    fun `skin tone variants apply only to supported emojis and reapply cleanly`() {
        assertEquals("👍🏻", EmojiCatalog.withSkinTone("👍", 1))
        assertEquals("👍🏿", EmojiCatalog.withSkinTone("👍", 5))
        assertEquals("👍🏽", EmojiCatalog.withSkinTone("👍🏻", 3))
        assertEquals("👍", EmojiCatalog.withSkinTone("👍", 0))
        assertEquals("😀", EmojiCatalog.withSkinTone("😀", 3))
    }

    @Test
    fun `category and recent listings apply skin tone and cycle wraps`() {
        assertEquals(listOf("👍🏼"), EmojiCatalog.emojis(EmojiCategory.RECENT, listOf("👍"), 2))
        assertTrue(EmojiCatalog.emojis(EmojiCategory.SMILEYS, emptyList(), 0).isNotEmpty())
        assertEquals(0, EmojiCatalog.nextSkinTone(5))
        assertEquals(1, EmojiCatalog.nextSkinTone(0))
    }
}
