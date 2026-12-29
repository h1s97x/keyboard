package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.EnterBehavior
import com.zenkit.keyboard.domain.KeySoundVolume
import com.zenkit.keyboard.domain.KeyboardSettings
import com.zenkit.keyboard.domain.LayoutMode
import com.zenkit.keyboard.domain.SpaceBehavior
import com.zenkit.keyboard.domain.ThemeMode
import com.zenkit.keyboard.domain.VibrationStrength
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeyboardSettingsCodecTest {
    @Test
    fun `round trip preserves all fields`() {
        val original = KeyboardSettings(
            themeMode = ThemeMode.DARK,
            vibrateOnKey = false,
            soundOnKey = true,
            candidateCount = 7,
            layoutMode = LayoutMode.NINE_KEY,
            spaceBehavior = SpaceBehavior.COMMIT_RAW,
            enterBehavior = EnterBehavior.LINE_BREAK,
            vibrationStrength = VibrationStrength.STRONG,
            soundVolume = KeySoundVolume.LOW,
        )
        val encoded = KeyboardSettingsCodec.encode(original)
        assertEquals(original, KeyboardSettingsCodec.decode(encoded))
    }

    @Test
    fun `null and blank decode to defaults`() {
        assertEquals(KeyboardSettings(), KeyboardSettingsCodec.decode(null))
        assertEquals(KeyboardSettings(), KeyboardSettingsCodec.decode(""))
        assertEquals(KeyboardSettings(), KeyboardSettingsCodec.decode("   "))
    }

    @Test
    fun `garbage or unknown version falls back to defaults`() {
        assertEquals(KeyboardSettings(), KeyboardSettingsCodec.decode("not-a-settings-string"))
        assertEquals(KeyboardSettings(), KeyboardSettingsCodec.decode("v2|theme=DARK|cand=7"))
    }

    @Test
    fun `invalid fields fall back safely and numbers are clamped`() {
        val decoded = KeyboardSettingsCodec.decode("v1|theme=NOPE|vib=maybe|snd=0|cand=100|layout=OTHER")
        assertEquals(ThemeMode.SYSTEM, decoded.themeMode)
        assertTrue(decoded.vibrateOnKey)
        assertFalse(decoded.soundOnKey)
        assertEquals(KeyboardSettings.MAX_CANDIDATES, decoded.candidateCount)
        assertEquals(LayoutMode.QWERTY, decoded.layoutMode)

        val tooSmall = KeyboardSettingsCodec.decode("v1|theme=LIGHT|vib=1|snd=1|cand=1|layout=QWERTY")
        assertEquals(KeyboardSettings.MIN_CANDIDATES, tooSmall.candidateCount)
        assertEquals(SpaceBehavior.COMMIT_CANDIDATE, tooSmall.spaceBehavior)
        assertEquals(EnterBehavior.COMMIT_CANDIDATE, tooSmall.enterBehavior)
        assertEquals(VibrationStrength.MEDIUM, tooSmall.vibrationStrength)
        assertEquals(KeySoundVolume.MEDIUM, tooSmall.soundVolume)
        val notNumber = KeyboardSettingsCodec.decode("v1|theme=LIGHT|vib=1|snd=1|cand=abc|layout=QWERTY|space=BAD|enter=BAD|vstrength=BAD|svol=BAD")
        assertEquals(KeyboardSettings.DEFAULT_CANDIDATE_COUNT, notNumber.candidateCount)
        assertEquals(SpaceBehavior.COMMIT_CANDIDATE, notNumber.spaceBehavior)
        assertEquals(EnterBehavior.COMMIT_CANDIDATE, notNumber.enterBehavior)
    }

    @Test
    fun `repository persists updates and reloads`() {
        val store = InMemoryKeyValueStore()
        val repository = KeyboardSettingsRepository(store)
        assertEquals(KeyboardSettings(), repository.settings.value)

        repository.update { it.copy(themeMode = ThemeMode.DARK, candidateCount = 9, vibrateOnKey = false) }
        assertEquals(ThemeMode.DARK, repository.settings.value.themeMode)
        assertEquals(9, repository.settings.value.candidateCount)
        assertFalse(repository.settings.value.vibrateOnKey)

        repository.updateLayout(LayoutMode.NINE_KEY)
        assertEquals(LayoutMode.NINE_KEY, repository.settings.value.layoutMode)

        val reloaded = KeyboardSettingsRepository(store)
        assertEquals(repository.settings.value, reloaded.settings.value)
    }
}
