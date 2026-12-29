package com.zenkit.keyboard.domain

/** 离线英文引擎：9 键（T9）英文候选，后续扩展 26 键联想与拼写纠错。 */
class EnglishEngine(
    private val dictionary: EnglishDictionary = EnglishDictionary,
) {
    private val t9Index: Map<String, List<String>> = dictionary.t9Index
    private val words: List<String> = dictionary.words
    private val wordSet: Set<String> = words.toSet()

    /**
     * 26 键英文联想与拼写纠错：优先前缀补全，其次单次编辑距离 / 相邻换位纠错；
     * 仅接受纯字母输入，结果按输入大小写风格（全大写 / 首字母大写 / 小写）还原。
     */
    fun suggestions(raw: String, limit: Int): List<String> {
        if (limit <= 0) return emptyList()
        val input = raw.trim()
        if (input.isEmpty() || input.any { it !in 'a'..'z' && it !in 'A'..'Z' }) return emptyList()
        val lower = input.lowercase()
        val out = LinkedHashSet<String>()
        for (word in words) {
            if (out.size >= limit) break
            if (word.length > lower.length && word.startsWith(lower)) {
                out.add(matchCase(input, word))
            }
        }
        if (lower.length >= MIN_CORRECTION_LENGTH && lower !in wordSet) {
            for (word in words) {
                if (out.size >= limit) break
                if (isClose(lower, word)) out.add(matchCase(input, word))
            }
        }
        return out.filter { it != input }.take(limit)
    }

    private fun matchCase(input: String, suggestion: String): String = when {
        input.length > 1 && input.all { it.isUpperCase() } -> suggestion.uppercase()
        input.firstOrNull()?.isUpperCase() == true -> suggestion.replaceFirstChar { it.uppercaseChar() }
        else -> suggestion
    }

    /** 编辑距离不超过 1，或仅有一处相邻字符互换。 */
    private fun isClose(a: String, b: String): Boolean {
        val la = a.length
        val lb = b.length
        if (kotlin.math.abs(la - lb) > 1) return false
        if (la == lb) {
            var first = -1
            var second = -1
            var diffs = 0
            for (i in 0 until la) {
                if (a[i] != b[i]) {
                    diffs++
                    if (first < 0) first = i else second = i
                    if (diffs > 2) return false
                }
            }
            if (diffs == 1) return true
            return diffs == 2 && second == first + 1 && a[first] == b[second] && a[second] == b[first]
        }
        val shorter = if (la < lb) a else b
        val longer = if (la < lb) b else a
        var i = 0
        var j = 0
        var skipped = 0
        while (i < shorter.length && j < longer.length) {
            if (shorter[i] == longer[j]) {
                i++
                j++
            } else {
                skipped++
                j++
                if (skipped > 1) return false
            }
        }
        return true
    }

    fun t9Candidates(raw: String, limit: Int): List<String> {
        if (limit <= 0) return emptyList()
        val digits = raw.filter { it in '2'..'9' }
        if (digits.isEmpty()) return emptyList()
        val out = LinkedHashSet<String>()
        t9Index[digits]?.forEach { word ->
            if (out.size < limit) out.add(word)
        }
        for ((code, words) in t9Index) {
            if (out.size >= limit) break
            if (code.startsWith(digits) && code != digits) {
                for (word in words) {
                    if (out.size >= limit) break
                    out.add(word)
                }
            }
        }
        return out.toList()
    }

    private companion object {
        const val MIN_CORRECTION_LENGTH = 2
    }
}
