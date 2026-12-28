package com.zenkit.keyboard.domain

class PinyinEngine(
    private val dictionary: PinyinDictionary = PinyinDictionary.default(),
) {
    private val syllableOrder: List<String> = dictionary.syllables.keys.toList()
    private val t9Syllables: Map<String, List<String>> = buildMap {
        for (pinyin in syllableOrder) {
            val code = t9Code(pinyin)
            getOrPut(code) { ArrayList() }.let { (it as ArrayList<String>).add(pinyin) }
        }
    }
    private val wordEntries: List<Pair<String, String>> = buildList {
        for ((pinyin, words) in dictionary.words) {
            for (word in words) add(pinyin to word)
        }
    }
    private val t9WordExact: Map<String, List<Pair<String, String>>> = buildMap {
        for ((pinyin, words) in dictionary.words) {
            val code = t9Code(pinyin)
            getOrPut(code) { ArrayList<Pair<String, String>>() }.let { list ->
                (list as ArrayList<Pair<String, String>>).addAll(words.map { pinyin to it })
            }
        }
    }

    fun candidates(input: String, useT9: Boolean, limit: Int): List<Candidate> {
        if (limit <= 0) return emptyList()
        return if (useT9) t9Candidates(input, limit) else qwertyCandidates(input, limit)
    }

    private fun qwertyCandidates(raw: String, limit: Int): List<Candidate> {
        val input = raw.lowercase().filter { it in 'a'..'z' }
        if (input.isEmpty()) return emptyList()
        val out = LinkedHashMap<String, Candidate>()
        fun add(text: String, pinyin: String) {
            if (out.size >= limit || text.isEmpty() || out.containsKey(text)) return
            out[text] = Candidate(text, pinyin)
        }

        for (entry in wordEntries) {
            if (entry.first == input) add(entry.second, entry.first)
        }
        dictionary.syllables[input]?.forEach { char -> add(char.toString(), input) }
        for (segmentation in segment(input)) {
            for (combo in combine(segmentation, maxResults = limit)) add(combo.second, combo.first)
        }
        for (entry in wordEntries) {
            if (entry.first.startsWith(input)) add(entry.second, entry.first)
        }
        for (pinyin in syllableOrder) {
            if (!pinyin.startsWith(input) || pinyin == input) continue
            val chars = dictionary.syllables.getValue(pinyin)
            for (index in 0 until minOf(2, chars.length)) add(chars[index].toString(), pinyin)
        }
        return out.values.take(limit)
    }

    private fun t9Candidates(raw: String, limit: Int): List<Candidate> {
        val digits = raw.filter { it in '2'..'9' }
        if (digits.isEmpty()) return emptyList()
        val out = LinkedHashMap<String, Candidate>()
        fun add(text: String, pinyin: String) {
            if (out.size >= limit || text.isEmpty() || out.containsKey(text)) return
            out[text] = Candidate(text, pinyin)
        }

        t9WordExact[digits]?.forEach { (pinyin, word) -> add(word, pinyin) }
        for (segmentation in segmentT9(digits)) {
            for (combo in combine(segmentation, maxResults = limit, displayPinyin = null)) {
                add(combo.second, combo.first)
            }
        }
        for ((code, entries) in t9WordExact) {
            if (code.startsWith(digits) && code != digits) {
                for ((pinyin, word) in entries) add(word, pinyin)
            }
        }
        for (code in t9Syllables.keys) {
            if (!code.startsWith(digits) || code == digits) continue
            val pinyins = t9Syllables.getValue(code)
            for (pinyin in pinyins.take(2)) {
                val chars = dictionary.syllables.getValue(pinyin)
                if (chars.isNotEmpty()) add(chars[0].toString(), pinyin)
                if (chars.length > 1) add(chars[1].toString(), pinyin)
            }
        }
        return out.values.take(limit)
    }

    // 返回所有合法的音节切分（最多 12 组），优先长音节
    private fun segment(input: String): List<List<String>> {
        val results = ArrayList<List<String>>()
        fun dfs(index: Int, current: ArrayList<String>) {
            if (results.size >= MAX_SEGMENTATIONS) return
            if (index == input.length) {
                results.add(current.toList())
                return
            }
            val maxEnd = minOf(input.length, index + MAX_SYLLABLE_LENGTH)
            for (end in maxEnd downTo index + 1) {
                val piece = input.substring(index, end)
                if (dictionary.syllables.containsKey(piece)) {
                    current.add(piece)
                    dfs(end, current)
                    current.removeAt(current.size - 1)
                }
            }
        }
        dfs(0, ArrayList())
        return results
    }

    // 9 键切分：每段映射到若干同码音节，仅取排名靠前的音节避免组合爆炸
    private fun segmentT9(digits: String): List<List<String>> {
        val results = ArrayList<List<String>>()
        fun dfs(index: Int, current: ArrayList<String>) {
            if (results.size >= MAX_SEGMENTATIONS) return
            if (index == digits.length) {
                results.add(current.toList())
                return
            }
            val maxEnd = minOf(digits.length, index + MAX_SYLLABLE_LENGTH)
            for (end in maxEnd downTo index + 1) {
                val piece = digits.substring(index, end)
                val pinyins = t9Syllables[piece] ?: continue
                for (pinyin in pinyins.take(2)) {
                    current.add(pinyin)
                    dfs(end, current)
                    current.removeAt(current.size - 1)
                    if (results.size >= MAX_SEGMENTATIONS) return
                }
            }
        }
        dfs(0, ArrayList())
        return results
    }

    private fun combine(
        segmentation: List<String>,
        maxResults: Int,
        displayPinyin: String? = null,
    ): List<Pair<String, String>> {
        if (segmentation.isEmpty() || segmentation.size > 6) return emptyList()
        val results = ArrayList<Pair<String, String>>()
        val charsPerSyllable = 2
        fun dfs(index: Int, builder: StringBuilder, pinyinBuilder: StringBuilder) {
            if (results.size >= maxResults) return
            if (index == segmentation.size) {
                val pinyin = displayPinyin ?: pinyinBuilder.toString()
                results.add(pinyin to builder.toString())
                return
            }
            val syllable = segmentation[index]
            val chars = dictionary.syllables[syllable] ?: return
            val count = minOf(charsPerSyllable, chars.length)
            for (i in 0 until count) {
                builder.append(chars[i])
                val mark = pinyinBuilder.length
                pinyinBuilder.append(syllable)
                dfs(index + 1, builder, pinyinBuilder)
                pinyinBuilder.setLength(mark)
                builder.setLength(builder.length - 1)
                if (results.size >= maxResults) return
            }
        }
        dfs(0, StringBuilder(), StringBuilder())
        return results
    }

    fun displayPinyin(candidate: Candidate, useT9: Boolean): String {
        // 26 键的候选记录了原始拼音串；9 键的候选记录了切分得到的读音，两者都直接展示
        return candidate.pinyin
    }

    companion object {
        private const val MAX_SEGMENTATIONS = 12
        private const val MAX_SYLLABLE_LENGTH = 6

        fun t9Digit(letter: Char): Char = when (letter.lowercaseChar()) {
            in 'a'..'c' -> '2'
            in 'd'..'f' -> '3'
            in 'g'..'i' -> '4'
            in 'j'..'l' -> '5'
            in 'm'..'o' -> '6'
            in 'p'..'s' -> '7'
            in 't'..'v' -> '8'
            in 'w'..'z' -> '9'
            else -> letter
        }

        fun t9Code(pinyin: String): String = buildString {
            for (ch in pinyin) append(t9Digit(ch))
        }
    }
}
