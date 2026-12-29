package com.zenkit.keyboard.domain

/** 离线英文引擎：9 键（T9）英文候选，后续扩展 26 键联想与拼写纠错。 */
class EnglishEngine(
    private val dictionary: EnglishDictionary = EnglishDictionary,
) {
    private val t9Index: Map<String, List<String>> = dictionary.t9Index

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
}
