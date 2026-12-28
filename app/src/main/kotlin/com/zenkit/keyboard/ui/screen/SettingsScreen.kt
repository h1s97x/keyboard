package com.zenkit.keyboard.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.common.designsystem.ZenKitShapes
import com.zenkit.keyboard.BuildConfig
import com.zenkit.keyboard.R
import com.zenkit.keyboard.domain.KeyboardSettings
import com.zenkit.keyboard.domain.LayoutMode
import com.zenkit.keyboard.domain.ThemeMode
import com.zenkit.keyboard.ui.components.BackGlyph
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surface)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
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

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ZenKitShapes.Card)
            .background(palette.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.keyboardBackground)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEachIndexed { index, (label, selected) ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) palette.accent else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (selected) palette.onAccent else palette.text,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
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
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accent,
                checkedBorderColor = palette.accent,
                uncheckedThumbColor = palette.muted,
                uncheckedTrackColor = palette.keyboardBackground,
                uncheckedBorderColor = palette.divider,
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
