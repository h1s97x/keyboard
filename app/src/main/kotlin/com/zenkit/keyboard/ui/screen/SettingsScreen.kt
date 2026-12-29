package com.zenkit.keyboard.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.keyboard.BuildConfig
import com.zenkit.keyboard.R
import com.zenkit.keyboard.domain.EnterBehavior
import com.zenkit.keyboard.domain.KeySoundVolume
import com.zenkit.keyboard.domain.KeyboardSettings
import com.zenkit.keyboard.domain.LayoutMode
import com.zenkit.keyboard.domain.SpaceBehavior
import com.zenkit.keyboard.domain.ThemeMode
import com.zenkit.keyboard.domain.VibrationStrength
import com.zenkit.keyboard.ui.components.BackGlyph
import com.zenkit.keyboard.ui.components.RoundIconButton
import com.zenkit.keyboard.ui.components.StaggerReveal
import com.zenkit.keyboard.ui.components.SurfaceCard
import com.zenkit.keyboard.ui.components.rememberKeyboardHaptics
import com.zenkit.keyboard.ui.theme.KeyboardMotion
import com.zenkit.keyboard.ui.theme.KeyboardShapes
import com.zenkit.keyboard.ui.theme.LocalKeyboardPalette

private val CANDIDATE_COUNTS = listOf(3, 5, 7, 9)

@Composable
fun SettingsScreen(
    settings: KeyboardSettings,
    onThemeChange: (ThemeMode) -> Unit,
    onLayoutChange: (LayoutMode) -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onCandidateCountChange: (Int) -> Unit,
    onSpaceBehaviorChange: (SpaceBehavior) -> Unit,
    onEnterBehaviorChange: (EnterBehavior) -> Unit,
    onVibrationStrengthChange: (VibrationStrength) -> Unit,
    onSoundVolumeChange: (KeySoundVolume) -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.screenTop, palette.screenBottom))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            StaggerReveal(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoundIconButton(
                        contentDescription = stringResource(R.string.action_back),
                        onClick = onBack,
                        size = 40.dp,
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        BackGlyph(color = palette.text, size = 20.dp)
                    }
                    Text(
                        text = stringResource(R.string.settings_title),
                        color = palette.text,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }

            StaggerReveal(index = 1) {
                SectionCard(title = stringResource(R.string.settings_section_appearance)) {
                    SettingTitle(
                        title = stringResource(R.string.settings_theme_title),
                        description = stringResource(R.string.settings_theme_desc),
                    )
                    val themeModes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
                    SegmentedOptions(
                        options = themeModes.map { mode ->
                            stringResource(
                                when (mode) {
                                    ThemeMode.SYSTEM -> R.string.theme_system
                                    ThemeMode.LIGHT -> R.string.theme_light
                                    ThemeMode.DARK -> R.string.theme_dark
                                },
                            ) to (settings.themeMode == mode)
                        },
                        onSelect = { index -> onThemeChange(themeModes[index]) },
                    )
                }
            }

            StaggerReveal(index = 2) {
                SectionCard(title = stringResource(R.string.settings_section_keyboard)) {
                    SettingTitle(
                        title = stringResource(R.string.settings_layout_title),
                        description = stringResource(R.string.settings_layout_desc),
                    )
                    val layouts = listOf(LayoutMode.QWERTY, LayoutMode.NINE_KEY)
                    SegmentedOptions(
                        options = layouts.map { layout ->
                            stringResource(
                                if (layout == LayoutMode.QWERTY) R.string.layout_qwerty else R.string.layout_nine_key,
                            ) to (settings.layoutMode == layout)
                        },
                        onSelect = { index -> onLayoutChange(layouts[index]) },
                    )
                }
            }

            StaggerReveal(index = 3) {
                SectionCard(title = stringResource(R.string.settings_section_feedback)) {
                    SwitchRow(
                        title = stringResource(R.string.settings_vibrate_title),
                        description = stringResource(R.string.settings_vibrate_desc),
                        checked = settings.vibrateOnKey,
                        onCheckedChange = onVibrateChange,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .size(1.dp)
                            .background(palette.divider),
                    )
                    SwitchRow(
                        title = stringResource(R.string.settings_sound_title),
                        description = stringResource(R.string.settings_sound_desc),
                        checked = settings.soundOnKey,
                        onCheckedChange = onSoundChange,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .size(1.dp)
                            .background(palette.divider),
                    )
                    SettingTitle(
                        title = stringResource(R.string.settings_vibrate_strength_title),
                        description = stringResource(R.string.settings_vibrate_strength_desc),
                    )
                    val vibrationStrengths = listOf(
                        VibrationStrength.LIGHT,
                        VibrationStrength.MEDIUM,
                        VibrationStrength.STRONG,
                    )
                    SegmentedOptions(
                        options = vibrationStrengths.map { strength ->
                            stringResource(
                                when (strength) {
                                    VibrationStrength.LIGHT -> R.string.vibration_light
                                    VibrationStrength.MEDIUM -> R.string.vibration_medium
                                    VibrationStrength.STRONG -> R.string.vibration_strong
                                },
                            ) to (settings.vibrationStrength == strength)
                        },
                        onSelect = { index -> onVibrationStrengthChange(vibrationStrengths[index]) },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .size(1.dp)
                            .background(palette.divider),
                    )
                    SettingTitle(
                        title = stringResource(R.string.settings_sound_volume_title),
                        description = stringResource(R.string.settings_sound_volume_desc),
                    )
                    val soundVolumes = listOf(
                        KeySoundVolume.LOW,
                        KeySoundVolume.MEDIUM,
                        KeySoundVolume.HIGH,
                    )
                    SegmentedOptions(
                        options = soundVolumes.map { volume ->
                            stringResource(
                                when (volume) {
                                    KeySoundVolume.LOW -> R.string.sound_volume_low
                                    KeySoundVolume.MEDIUM -> R.string.sound_volume_medium
                                    KeySoundVolume.HIGH -> R.string.sound_volume_high
                                },
                            ) to (settings.soundVolume == volume)
                        },
                        onSelect = { index -> onSoundVolumeChange(soundVolumes[index]) },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .size(1.dp)
                            .background(palette.divider),
                    )
                    SettingTitle(
                        title = stringResource(R.string.settings_candidates_title),
                        description = stringResource(R.string.settings_candidates_desc),
                    )
                    SegmentedOptions(
                        options = CANDIDATE_COUNTS.map { count ->
                            stringResource(R.string.candidate_count_option, count) to (settings.candidateCount == count)
                        },
                        onSelect = { index -> onCandidateCountChange(CANDIDATE_COUNTS[index]) },
                    )
                }
            }

            StaggerReveal(index = 4) {
                SectionCard(title = stringResource(R.string.settings_section_input)) {
                    SettingTitle(
                        title = stringResource(R.string.settings_space_title),
                        description = stringResource(R.string.settings_space_desc),
                    )
                    val spaceBehaviors = listOf(SpaceBehavior.COMMIT_CANDIDATE, SpaceBehavior.COMMIT_RAW)
                    SegmentedOptions(
                        options = spaceBehaviors.map { behavior ->
                            stringResource(
                                if (behavior == SpaceBehavior.COMMIT_CANDIDATE) {
                                    R.string.space_commit_candidate
                                } else {
                                    R.string.space_commit_raw
                                },
                            ) to (settings.spaceBehavior == behavior)
                        },
                        onSelect = { index -> onSpaceBehaviorChange(spaceBehaviors[index]) },
                    )
                    SettingTitle(
                        title = stringResource(R.string.settings_enter_title),
                        description = stringResource(R.string.settings_enter_desc),
                    )
                    val enterBehaviors = listOf(EnterBehavior.COMMIT_CANDIDATE, EnterBehavior.LINE_BREAK)
                    SegmentedOptions(
                        options = enterBehaviors.map { behavior ->
                            stringResource(
                                if (behavior == EnterBehavior.COMMIT_CANDIDATE) {
                                    R.string.enter_commit_candidate
                                } else {
                                    R.string.enter_line_break
                                },
                            ) to (settings.enterBehavior == behavior)
                        },
                        onSelect = { index -> onEnterBehaviorChange(enterBehaviors[index]) },
                    )
                }
            }

            StaggerReveal(index = 5) {
                SectionCard(title = stringResource(R.string.settings_section_about)) {
                    InfoRow(
                        label = stringResource(R.string.settings_about_name),
                        value = stringResource(R.string.app_name),
                    )
                    InfoRow(
                        label = stringResource(R.string.settings_about_version),
                        value = BuildConfig.VERSION_NAME,
                    )
                    InfoRow(
                        label = stringResource(R.string.settings_about_storage),
                        value = stringResource(R.string.settings_about_storage_value),
                    )
                    Text(
                        text = stringResource(R.string.settings_privacy_title),
                        color = palette.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        text = stringResource(R.string.settings_privacy_body),
                        color = palette.muted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    SurfaceCard(spacing = 12.dp) {
        Text(
            text = title,
            color = palette.accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

@Composable
private fun SettingTitle(
    title: String,
    description: String,
) {
    val palette = LocalKeyboardPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            color = palette.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = description,
            color = palette.muted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
    }
}

@Composable
private fun SegmentedOptions(
    options: List<Pair<String, Boolean>>,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val haptics = rememberKeyboardHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KeyboardShapes.Segment)
            .background(palette.surfaceAlt)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEachIndexed { index, (label, selected) ->
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val background by animateColorAsState(
                targetValue = if (selected) palette.accent else Color.Transparent,
                animationSpec = KeyboardMotion.mediumTween(),
                label = "segmentBackground",
            )
            val content by animateColorAsState(
                targetValue = if (selected) palette.onAccent else palette.text,
                animationSpec = KeyboardMotion.mediumTween(),
                label = "segmentContent",
            )
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.94f else 1f,
                animationSpec = KeyboardMotion.PressSpring,
                label = "segmentScale",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(11.dp))
                    .background(background)
                    .clickable(
                        interactionSource = interaction,
                        indication = ripple(color = if (selected) palette.onAccent.copy(alpha = 0.18f) else palette.accent.copy(alpha = 0.2f)),
                        role = Role.Tab,
                        onClick = {
                            if (!selected) {
                                haptics.confirm()
                                onSelect(index)
                            }
                        },
                    )
                    .semantics { this.selected = selected }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = content,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val haptics = rememberKeyboardHaptics()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = palette.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = description,
                color = palette.muted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = {
                haptics.confirm()
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accent,
                checkedBorderColor = palette.accent,
                uncheckedThumbColor = palette.muted,
                uncheckedTrackColor = palette.surfaceHigh,
                uncheckedBorderColor = palette.hairline,
            ),
        )
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
) {
    val palette = LocalKeyboardPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = palette.muted,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = palette.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
