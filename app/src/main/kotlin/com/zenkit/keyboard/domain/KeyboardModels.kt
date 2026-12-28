package com.zenkit.keyboard.domain

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class LayoutMode { QWERTY, NINE_KEY }

enum class InputLanguage { CHINESE, ENGLISH }

enum class KeyboardPage { LETTERS, SYMBOLS, EMOJI }

enum class ShiftState { OFF, ONCE, LOCKED }

data class KeyboardSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val vibrateOnKey: Boolean = true,
    val soundOnKey: Boolean = true,
    val candidateCount: Int = DEFAULT_CANDIDATE_COUNT,
    val layoutMode: LayoutMode = LayoutMode.QWERTY,
) {
    fun normalized(): KeyboardSettings =
        copy(candidateCount = candidateCount.coerceIn(MIN_CANDIDATES, MAX_CANDIDATES))

    companion object {
        const val MIN_CANDIDATES = 3
        const val MAX_CANDIDATES = 9
        const val DEFAULT_CANDIDATE_COUNT = 5
    }
}

data class Candidate(
    val text: String,
    val pinyin: String,
)
