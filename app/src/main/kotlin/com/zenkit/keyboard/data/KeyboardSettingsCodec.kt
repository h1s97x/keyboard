package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.EnterBehavior
import com.zenkit.keyboard.domain.KeySoundVolume
import com.zenkit.keyboard.domain.KeyboardSettings
import com.zenkit.keyboard.domain.LayoutMode
import com.zenkit.keyboard.domain.SpaceBehavior
import com.zenkit.keyboard.domain.ThemeMode
import com.zenkit.keyboard.domain.VibrationStrength

/**
 * 设置序列化：`v1|theme=SYSTEM|vib=1|snd=1|cand=5|layout=QWERTY|space=COMMIT_CANDIDATE|enter=COMMIT_CANDIDATE|vstrength=MEDIUM|svol=MEDIUM`。
 * 任何字段缺失、非法或版本未知时都回退到安全默认值，绝不抛出异常。
 */
object KeyboardSettingsCodec {
    const val KEY = "keyboard_settings"
    private const val VERSION = "v1"
    private const val SEPARATOR = '|'

    fun encode(settings: KeyboardSettings): String {
        val safe = settings.normalized()
        return listOf(
            VERSION,
            "theme=${safe.themeMode.name}",
            "vib=${safe.vibrateOnKey.flag()}",
            "snd=${safe.soundOnKey.flag()}",
            "cand=${safe.candidateCount}",
            "layout=${safe.layoutMode.name}",
            "space=${safe.spaceBehavior.name}",
            "enter=${safe.enterBehavior.name}",
            "vstrength=${safe.vibrationStrength.name}",
            "svol=${safe.soundVolume.name}",
        ).joinToString(SEPARATOR.toString())
    }

    fun decode(raw: String?): KeyboardSettings {
        if (raw.isNullOrBlank()) return KeyboardSettings()
        val parts = raw.split(SEPARATOR)
        if (parts.firstOrNull() != VERSION) return KeyboardSettings()
        val fields = HashMap<String, String>()
        for (index in 1 until parts.size) {
            val part = parts[index]
            val cut = part.indexOf('=')
            if (cut <= 0) continue
            fields[part.substring(0, cut)] = part.substring(cut + 1)
        }
        val defaults = KeyboardSettings()
        return KeyboardSettings(
            themeMode = parseEnum(fields["theme"], ThemeMode.entries, defaults.themeMode),
            vibrateOnKey = parseFlag(fields["vib"], defaults.vibrateOnKey),
            soundOnKey = parseFlag(fields["snd"], defaults.soundOnKey),
            candidateCount = fields["cand"]?.toIntOrNull()
                ?.coerceIn(KeyboardSettings.MIN_CANDIDATES, KeyboardSettings.MAX_CANDIDATES)
                ?: defaults.candidateCount,
            layoutMode = parseEnum(fields["layout"], LayoutMode.entries, defaults.layoutMode),
            spaceBehavior = parseEnum(fields["space"], SpaceBehavior.entries, defaults.spaceBehavior),
            enterBehavior = parseEnum(fields["enter"], EnterBehavior.entries, defaults.enterBehavior),
            vibrationStrength = parseEnum(
                fields["vstrength"],
                VibrationStrength.entries,
                defaults.vibrationStrength,
            ),
            soundVolume = parseEnum(fields["svol"], KeySoundVolume.entries, defaults.soundVolume),
        ).normalized()
    }

    private fun Boolean.flag(): String = if (this) "1" else "0"

    private fun parseFlag(value: String?, default: Boolean): Boolean = when (value) {
        "1", "true", "TRUE" -> true
        "0", "false", "FALSE" -> false
        else -> default
    }

    private fun <T : Enum<T>> parseEnum(value: String?, values: List<T>, default: T): T =
        values.firstOrNull { it.name == value } ?: default
}
