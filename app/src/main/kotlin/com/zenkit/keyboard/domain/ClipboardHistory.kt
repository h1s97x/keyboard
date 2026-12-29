package com.zenkit.keyboard.domain

/** 一条本机剪贴板文本记录。 */
data class ClipboardEntry(
    val text: String,
    val timestamp: Long,
)

/** 剪贴板历史的纯函数操作：记录、去重、裁剪与本地文本序列化（仅存本机）。 */
object ClipboardHistory {
    const val KEY = "clipboard_history"
    const val MAX_ENTRIES = 30
    const val MAX_TEXT_LENGTH = 5000

    fun record(
        existing: List<ClipboardEntry>,
        text: String,
        nowMillis: Long,
    ): List<ClipboardEntry> {
        val normalized = text.replace("\r\n", "\n").replace('\r', '\n').trim()
        if (normalized.isEmpty()) return existing
        val clipped = normalized.take(MAX_TEXT_LENGTH)
        val others = existing.filterNot { it.text == clipped }
        return (listOf(ClipboardEntry(clipped, nowMillis)) + others).take(MAX_ENTRIES)
    }

    fun removeAt(existing: List<ClipboardEntry>, index: Int): List<ClipboardEntry> {
        if (index !in existing.indices) return existing
        return existing.filterIndexed { i, _ -> i != index }
    }

    fun encode(entries: List<ClipboardEntry>): String = entries.joinToString("\n") { entry ->
        "${escape(entry.text)}\t${entry.timestamp}"
    }

    fun decode(raw: String?): List<ClipboardEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        val out = ArrayList<ClipboardEntry>()
        val seen = HashSet<String>()
        for (line in raw.lineSequence()) {
            val sep = line.lastIndexOf('\t')
            if (sep <= 0) continue
            val text = unescape(line.substring(0, sep))
            val timestamp = line.substring(sep + 1).toLongOrNull() ?: continue
            if (text.isBlank() || text.length > MAX_TEXT_LENGTH) continue
            if (!seen.add(text)) continue
            out.add(ClipboardEntry(text, timestamp))
            if (out.size >= MAX_ENTRIES) break
        }
        return out
    }

    private fun escape(text: String): String = buildString {
        for (ch in text) {
            when (ch) {
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    private fun unescape(text: String): String = buildString {
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (ch == '\\' && i + 1 < text.length) {
                when (text[i + 1]) {
                    '\\' -> {
                        append('\\')
                        i += 2
                    }
                    'n' -> {
                        append('\n')
                        i += 2
                    }
                    't' -> {
                        append('\t')
                        i += 2
                    }
                    else -> {
                        append(ch)
                        i++
                    }
                }
            } else {
                append(ch)
                i++
            }
        }
    }
}
