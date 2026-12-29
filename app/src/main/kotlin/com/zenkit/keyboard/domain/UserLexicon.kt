package com.zenkit.keyboard.domain

/**
 * 用户词条：记录本机用户上屏过的中文候选及其拼音、使用频次与最近使用时间。
 * 仅保存在本机，用于词频加权与自造词候选，不联网。
 */
data class UserWord(
    val pinyin: String,
    val word: String,
    val frequency: Int = 1,
    val lastUsedAt: Long = 0L,
)

/** 用户词库的纯函数操作：记录、排序、裁剪与本地文本序列化。 */
object UserLexicon {
    const val KEY = "user_lexicon"
    const val MAX_WORDS = 300

    fun record(
        existing: List<UserWord>,
        pinyin: String,
        word: String,
        nowMillis: Long,
    ): List<UserWord> {
        val cleanPinyin = pinyin.trim().lowercase().filter { it in 'a'..'z' }
        val cleanWord = word.trim().filter { it != '\t' && it != '\n' && it != '\r' }
        if (cleanPinyin.isEmpty() || cleanWord.isEmpty()) return existing
        if (cleanWord.none { it in '\u4e00'..'\u9fff' }) return existing
        val previous = existing.firstOrNull { it.pinyin == cleanPinyin && it.word == cleanWord }
        val updated = UserWord(
            pinyin = cleanPinyin,
            word = cleanWord,
            frequency = ((previous?.frequency ?: 0) + 1).coerceAtMost(MAX_FREQUENCY),
            lastUsedAt = nowMillis,
        )
        val others = existing.filterNot { it.pinyin == cleanPinyin && it.word == cleanWord }
        return (listOf(updated) + others).sortedWith(RANKING).take(MAX_WORDS)
    }

    fun encode(entries: List<UserWord>): String = entries.joinToString("\n") { entry ->
        "${entry.pinyin}\t${entry.word}\t${entry.frequency}\t${entry.lastUsedAt}"
    }

    fun decode(raw: String?): List<UserWord> {
        if (raw.isNullOrBlank()) return emptyList()
        val result = LinkedHashMap<String, UserWord>()
        for (line in raw.lineSequence()) {
            val parts = line.split('\t')
            if (parts.size < 3) continue
            val pinyin = parts[0].trim().lowercase().filter { it in 'a'..'z' }
            val word = parts[1].trim()
            val frequency = parts[2].trim().toIntOrNull() ?: continue
            val lastUsedAt = parts.getOrNull(3)?.trim()?.toLongOrNull() ?: 0L
            if (pinyin.isEmpty() || word.isEmpty() || frequency <= 0) continue
            if (word.none { it in '\u4e00'..'\u9fff' }) continue
            result["$pinyin\t$word"] = UserWord(
                pinyin = pinyin,
                word = word,
                frequency = frequency.coerceAtMost(MAX_FREQUENCY),
                lastUsedAt = lastUsedAt,
            )
        }
        return result.values.sortedWith(RANKING).take(MAX_WORDS)
    }

    private const val MAX_FREQUENCY = 10_000

    private val RANKING: Comparator<UserWord> =
        compareByDescending<UserWord> { it.frequency }.thenByDescending { it.lastUsedAt }
}
