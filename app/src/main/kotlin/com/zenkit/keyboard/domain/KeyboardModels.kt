package com.zenkit.keyboard.domain

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class LayoutMode { QWERTY, NINE_KEY }

enum class InputLanguage { CHINESE, ENGLISH }

enum class KeyboardPage { LETTERS, SYMBOLS, EMOJI }

enum class ShiftState { OFF, ONCE, LOCKED }

/** 中文组合输入时按空格的行为：上屏首选候选词，或直接上屏当前输入的拼音原文。 */
enum class SpaceBehavior { COMMIT_CANDIDATE, COMMIT_RAW }

/** 中文组合输入时按回车的行行为：上屏首选候选词后换行，或直接换行（先提交待上屏文本再换行）。 */
enum class EnterBehavior { COMMIT_CANDIDATE, LINE_BREAK }

data class KeyboardSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val vibrateOnKey: Boolean = true,
    val soundOnKey: Boolean = true,
    val candidateCount: Int = DEFAULT_CANDIDATE_COUNT,
    val layoutMode: LayoutMode = LayoutMode.QWERTY,
    val spaceBehavior: SpaceBehavior = SpaceBehavior.COMMIT_CANDIDATE,
    val enterBehavior: EnterBehavior = EnterBehavior.COMMIT_CANDIDATE,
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
