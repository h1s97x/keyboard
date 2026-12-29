package com.zenkit.keyboard.domain

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class LayoutMode { QWERTY, NINE_KEY }

enum class InputLanguage { CHINESE, ENGLISH }

enum class KeyboardPage { LETTERS, SYMBOLS, EMOJI, CLIPBOARD }

enum class ShiftState { OFF, ONCE, LOCKED }

/** 中文组合输入时按空格的行为：上屏首选候选词，或直接上屏当前输入的拼音原文。 */
enum class SpaceBehavior { COMMIT_CANDIDATE, COMMIT_RAW }

/** 中文组合输入时按回车的行行为：上屏首选候选词后换行，或直接换行（先提交待上屏文本再换行）。 */
enum class EnterBehavior { COMMIT_CANDIDATE, LINE_BREAK }

/** 按键震动的强度档位，对应 VibrationEffect 的 amplitude（1..255）。 */
enum class VibrationStrength(val amplitude: Int) {
    LIGHT(64),
    MEDIUM(128),
    STRONG(255),
}

/** 按键音的响度档位，对应 ToneGenerator 的 toneVolume（0..100）。 */
enum class KeySoundVolume(val toneVolume: Int) {
    LOW(35),
    MEDIUM(70),
    HIGH(100),
}

data class KeyboardSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val vibrateOnKey: Boolean = true,
    val soundOnKey: Boolean = true,
    val candidateCount: Int = DEFAULT_CANDIDATE_COUNT,
    val layoutMode: LayoutMode = LayoutMode.QWERTY,
    val spaceBehavior: SpaceBehavior = SpaceBehavior.COMMIT_CANDIDATE,
    val enterBehavior: EnterBehavior = EnterBehavior.COMMIT_CANDIDATE,
    val vibrationStrength: VibrationStrength = VibrationStrength.MEDIUM,
    val soundVolume: KeySoundVolume = KeySoundVolume.MEDIUM,
) {
    fun normalized(): KeyboardSettings =
        copy(candidateCount = candidateCount.coerceIn(MIN_CANDIDATES, MAX_CANDIDATES))

    companion object {
        const val MIN_CANDIDATES = 3
        const val MAX_CANDIDATES = 9
        const val DEFAULT_CANDIDATE_COUNT = 5
    }
}

/** 候选栏每页显示的候选数量（滑动翻页指示按此分页）。 */
const val CANDIDATE_PAGE_SIZE = 5

data class Candidate(
    val text: String,
    val pinyin: String,
)

/** 26 键字母键长按映射：顶行输出数字 1-0，其余行输出常用符号。 */
object KeyLongPress {
    private val LETTER_SYMBOLS: Map<Char, String> = mapOf(
        'q' to "1", 'w' to "2", 'e' to "3", 'r' to "4", 't' to "5",
        'y' to "6", 'u' to "7", 'i' to "8", 'o' to "9", 'p' to "0",
        'a' to "@", 's' to "#", 'd' to "$", 'f' to "%", 'g' to "&",
        'h' to "*", 'j' to "(", 'k' to ")", 'l' to "'",
        'z' to "\"", 'x' to "-", 'c' to "_", 'v' to ":", 'b' to ";", 'n' to "/", 'm' to "?",
    )

    fun symbolFor(letter: Char): String? = LETTER_SYMBOLS[letter.lowercaseChar()]
}
