package com.zenkit.keyboard.domain

enum class EmojiCategory { RECENT, SMILEYS, GESTURES, ANIMALS, FOOD, ACTIVITIES, SYMBOLS }

/** 内置离线表情库：分类、最近使用与肤色变体（纯函数，可单测）。 */
object EmojiCatalog {
    const val KEY_RECENT = "emoji_recent"
    const val KEY_SKIN_TONE = "emoji_skin_tone"
    const val MAX_RECENT = 24
    const val SKIN_TONE_OPTIONS = 6 // 0 表示默认肤色，1..5 由浅到深

    private val SKIN_MODIFIERS = listOf("\uD83C\uDFFB", "\uD83C\uDFFC", "\uD83C\uDFFD", "\uD83C\uDFFE", "\uD83C\uDFFF")

    private val SKIN_SUPPORTED = setOf(
        "👍", "👎", "👌", "👏", "🙏", "💪", "👋", "✋", "🙌", "🤝",
        "🙋", "🙆", "💁", "🙇", "👶", "👧", "👦", "👩", "👨",
    )

    val categories: Map<EmojiCategory, List<String>> = linkedMapOf(
        EmojiCategory.SMILEYS to listOf(
            "😀", "😄", "😁", "😆", "😂", "😊", "😍", "🥰",
            "😘", "😎", "🤔", "😅", "😭", "😡", "😴", "🤗",
            "😇", "🙂", "🙃", "😉", "😌", "😔", "😢", "😤",
            "😱", "🤩", "🥳", "😋", "😜", "🤪", "🥺", "🤐",
        ),
        EmojiCategory.GESTURES to listOf(
            "👍", "👎", "👌", "👏", "🙏", "💪", "👋", "🙌",
            "🤝", "🙋", "🙆", "💁", "🙇", "👀", "👶", "👧",
            "👦", "👩", "👨", "🧑", "👵", "👴", "👮", "👷",
            "💂", "🕵️", "💃", "🕺", "👫", "👭", "👬", "✌️",
        ),
        EmojiCategory.ANIMALS to listOf(
            "🐶", "🐱", "🐭", "🐰", "🦊", "🐻", "🐼", "🐨",
            "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔", "🐧",
            "🐦", "🐤", "🦄", "🐝", "🦋", "🐢", "🐬", "🐳",
            "🐟", "🌸", "🌹", "🌻", "🌷", "🌲", "🌳", "🍀",
        ),
        EmojiCategory.FOOD to listOf(
            "🍎", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", "🍒",
            "🍑", "🍍", "🥝", "🍅", "🥕", "🌽", "🍞", "🍔",
            "🍟", "🍕", "🍜", "🍣", "🍚", "🍰", "🍭", "☕",
            "🍵", "🍺", "🍻", "🥤", "🥟", "🍤", "🍦", "🍫",
        ),
        EmojiCategory.ACTIVITIES to listOf(
            "⚽", "🏀", "🏈", "⚾", "🎾", "🏐", "🏓", "🏸",
            "🎮", "🎲", "🎯", "🎸", "🎹", "🎤", "🎧", "🎬",
            "📷", "✈️", "🚗", "🚕", "🚌", "🚄", "🚲", "⛵",
            "🚀", "🏠", "🏢", "🎉", "🎊", "🎁", "🏆", "🥇",
        ),
        EmojiCategory.SYMBOLS to listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
            "💔", "💕", "💯", "✅", "❌", "❗", "❓", "💤",
            "💥", "✨", "🔥", "⭐", "🌟", "☀️", "🌙", "🌈",
            "☁️", "❄️", "⚡", "💧", "🎵", "🎶", "💲", "🔔",
        ),
    )

    fun emojis(category: EmojiCategory, recent: List<String>, skinTone: Int): List<String> = when (category) {
        EmojiCategory.RECENT -> recent.map { withSkinTone(it, skinTone) }
        else -> categories[category].orEmpty().map { withSkinTone(it, skinTone) }
    }

    /** 为支持肤色的手势 / 人物表情追加肤色修饰符，重复调用会先剥离旧肤色。 */
    fun withSkinTone(emoji: String, tone: Int): String {
        if (tone <= 0) return emoji
        val base = stripSkinTone(emoji)
        if (base !in SKIN_SUPPORTED) return emoji
        return base + SKIN_MODIFIERS[(tone - 1).coerceIn(0, SKIN_MODIFIERS.lastIndex)]
    }

    private fun stripSkinTone(emoji: String): String {
        for (modifier in SKIN_MODIFIERS) {
            if (emoji.endsWith(modifier)) return emoji.dropLast(modifier.length)
        }
        return emoji
    }

    fun recordRecent(existing: List<String>, emoji: String, limit: Int = MAX_RECENT): List<String> {
        if (limit <= 0) return emptyList()
        val clean = emoji.filterNot { it.isWhitespace() }
        if (clean.isEmpty()) return existing.take(limit)
        return (listOf(clean) + existing.filterNot { it == clean }).take(limit)
    }

    fun encodeRecent(entries: List<String>): String = entries.joinToString("\n") { entry ->
        entry.filterNot { it.isWhitespace() }
    }

    fun decodeRecent(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        val out = LinkedHashSet<String>()
        for (line in raw.lineSequence()) {
            val clean = line.filterNot { it.isWhitespace() }
            if (clean.isEmpty()) continue
            out.add(clean)
            if (out.size >= MAX_RECENT) break
        }
        return out.toList()
    }

    fun decodeSkinTone(raw: String?): Int =
        raw?.trim()?.toIntOrNull()?.coerceIn(0, SKIN_TONE_OPTIONS - 1) ?: 0

    fun nextSkinTone(current: Int): Int =
        (current.coerceIn(0, SKIN_TONE_OPTIONS - 1) + 1) % SKIN_TONE_OPTIONS
}
