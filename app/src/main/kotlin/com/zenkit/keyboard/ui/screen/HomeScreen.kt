package com.zenkit.keyboard.ui.screen

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.keyboard.R
import com.zenkit.keyboard.ui.components.PressableSurface
import com.zenkit.keyboard.ui.components.RoundIconButton
import com.zenkit.keyboard.ui.components.SettingsGlyph
import com.zenkit.keyboard.ui.components.StaggerReveal
import com.zenkit.keyboard.ui.components.SurfaceCard
import com.zenkit.keyboard.ui.theme.KeyboardMotion
import com.zenkit.keyboard.ui.theme.KeyboardShapes
import com.zenkit.keyboard.ui.theme.LocalKeyboardPalette

const val ZENKIT_IME_ID = "com.zenkit.keyboard/.ime.KeyboardImeService"

data class InputMethodStatus(
    val enabled: Boolean,
    val isDefault: Boolean,
)

fun readInputMethodStatus(context: Context): InputMethodStatus {
    // targetSdk 34+ 禁止读取 Settings.Secure.ENABLED_INPUT_METHODS / DEFAULT_INPUT_METHOD，
    // 优先使用 InputMethodManager 公开接口，旧系统再退回 Settings 读取。
    val imm = context.getSystemService(InputMethodManager::class.java)
    val enabled = imm?.enabledInputMethodList?.any { isZenKitIme(it.id) } ?: false
    val currentId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        runCatching { imm?.currentInputMethodInfo?.id }.getOrNull()
    } else {
        null
    }
    val defaultRaw = currentId ?: runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
    }.getOrNull().orEmpty()
    return InputMethodStatus(enabled = enabled, isDefault = isZenKitIme(defaultRaw))
}

internal fun isZenKitIme(raw: String): Boolean {
    val packageName = "com.zenkit.keyboard"
    val id = raw.trim()
    if (!id.startsWith("$packageName/", ignoreCase = true)) return false
    val service = id.substringAfter('/').trim()
    return service == ".ime.KeyboardImeService" ||
        service == "ime.KeyboardImeService" ||
        service == "$packageName.ime.KeyboardImeService"
}

@Composable
fun HomeScreen(
    refreshKey: Int,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val context = LocalContext.current
    val status = remember(refreshKey) { readInputMethodStatus(context) }
    var text by remember { mutableStateOf("") }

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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StaggerReveal(index = 0) {
                HeaderRow(onOpenSettings = onOpenSettings)
            }
            StaggerReveal(index = 1) {
                StatusCard(
                    status = status,
                    onEnable = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                        }
                    },
                    onSetDefault = {
                        val imm = context.getSystemService(InputMethodManager::class.java)
                        imm?.showInputMethodPicker()
                    },
                )
            }
            StaggerReveal(index = 2) {
                StepsCard()
            }
            StaggerReveal(index = 3) {
                TryCard(
                    text = text,
                    onTextChange = { text = it },
                    onClear = { text = "" },
                )
            }
            StaggerReveal(index = 4) {
                PrivacyCard()
            }
            StaggerReveal(index = 5) {
                Text(
                    text = stringResource(R.string.home_footer),
                    color = palette.muted,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun HeaderRow(onOpenSettings: () -> Unit) {
    val palette = LocalKeyboardPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_title),
                color = palette.text,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                color = palette.muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        RoundIconButton(
            contentDescription = stringResource(R.string.action_settings),
            onClick = onOpenSettings,
        ) {
            SettingsGlyph(color = palette.text, size = 20.dp)
        }
    }
}

@Composable
private fun StatusCard(
    status: InputMethodStatus,
    onEnable: () -> Unit,
    onSetDefault: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    SurfaceCard {
        Text(
            text = stringResource(R.string.home_status_title),
            color = palette.muted,
            fontSize = 12.sp,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusPill(
                label = stringResource(
                    if (status.enabled) R.string.home_status_enabled else R.string.home_status_disabled,
                ),
                active = status.enabled,
            )
            StatusPill(
                label = stringResource(
                    if (status.isDefault) R.string.home_status_default else R.string.home_status_not_default,
                ),
                active = status.isDefault,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ActionPill(
                text = stringResource(R.string.home_action_enable),
                primary = !status.enabled,
                enabled = true,
                onClick = onEnable,
                modifier = Modifier.weight(1f),
            )
            ActionPill(
                text = stringResource(R.string.home_action_set_default),
                primary = status.enabled && !status.isDefault,
                enabled = status.enabled,
                onClick = onSetDefault,
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            text = stringResource(R.string.home_enable_hint),
            color = palette.muted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun StatusPill(
    label: String,
    active: Boolean,
) {
    val palette = LocalKeyboardPalette.current
    val container by animateColorAsState(
        targetValue = if (active) palette.accentSoft else palette.surfaceAlt,
        animationSpec = KeyboardMotion.mediumTween(),
        label = "statusPillContainer",
    )
    val content by animateColorAsState(
        targetValue = if (active) palette.onAccentSoft else palette.muted,
        animationSpec = KeyboardMotion.mediumTween(),
        label = "statusPillContent",
    )
    val dot by animateColorAsState(
        targetValue = if (active) palette.accent else palette.muted,
        animationSpec = KeyboardMotion.mediumTween(),
        label = "statusPillDot",
    )
    Row(
        modifier = Modifier
            .clip(KeyboardShapes.Pill)
            .background(container)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dot),
        )
        Text(
            text = label,
            color = content,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun ActionPill(
    text: String,
    primary: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKeyboardPalette.current
    val background = when {
        !enabled -> palette.surfaceAlt
        primary -> palette.accent
        else -> palette.surfaceAlt
    }
    val pressed = when {
        primary -> palette.accentPressed
        else -> palette.surfaceHigh
    }
    val foreground = when {
        !enabled -> palette.muted
        primary -> palette.onAccent
        else -> palette.text
    }
    PressableSurface(
        onClick = onClick,
        modifier = modifier,
        shape = KeyboardShapes.Pill,
        color = background,
        pressedColor = pressed,
        pressedScale = 0.95f,
        enabled = enabled,
        role = Role.Button,
        rippleColor = if (primary) palette.onAccent.copy(alpha = 0.18f) else palette.accent.copy(alpha = 0.2f),
    ) {
        Text(
            text = text,
            color = foreground,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
        )
    }
}

@Composable
private fun StepsCard() {
    val palette = LocalKeyboardPalette.current
    val steps = listOf(
        stringResource(R.string.home_step_1),
        stringResource(R.string.home_step_2),
        stringResource(R.string.home_step_3),
    )
    SurfaceCard {
        Text(
            text = stringResource(R.string.home_steps_title),
            color = palette.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(palette.accentSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = (index + 1).toString(),
                        color = palette.onAccentSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = step,
                    color = palette.text,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(start = 10.dp, top = 1.dp),
                )
            }
        }
    }
}

@Composable
private fun TryCard(
    text: String,
    onTextChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val fieldInteraction = remember { MutableInteractionSource() }
    val focused by fieldInteraction.collectIsFocusedAsState()
    val fieldBackground by animateColorAsState(
        targetValue = if (focused) palette.surface else palette.surfaceAlt,
        animationSpec = KeyboardMotion.mediumTween(),
        label = "tryFieldBackground",
    )
    val fieldBorder by animateColorAsState(
        targetValue = if (focused) palette.accent else palette.hairline,
        animationSpec = KeyboardMotion.mediumTween(),
        label = "tryFieldBorder",
    )
    SurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_try_title),
                color = palette.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            PressableSurface(
                onClick = onClear,
                shape = KeyboardShapes.Pill,
                color = if (text.isEmpty()) palette.surfaceAlt else palette.accentSoft,
                pressedColor = palette.surfaceHigh,
                pressedScale = 0.92f,
                enabled = text.isNotEmpty(),
                role = Role.Button,
            ) {
                Text(
                    text = stringResource(R.string.home_try_clear),
                    color = if (text.isEmpty()) palette.muted else palette.onAccentSoft,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(KeyboardShapes.Field)
                .background(fieldBackground)
                .border(1.dp, fieldBorder, KeyboardShapes.Field)
                .padding(12.dp),
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                interactionSource = fieldInteraction,
                modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp),
                textStyle = TextStyle(
                    color = palette.text,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                ),
                cursorBrush = SolidColor(palette.accent),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp)) {
                        if (text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.home_try_placeholder),
                                color = palette.muted,
                                fontSize = 16.sp,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
        Text(
            text = stringResource(R.string.home_try_hint),
            color = palette.muted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun PrivacyCard() {
    val palette = LocalKeyboardPalette.current
    SurfaceCard {
        Text(
            text = stringResource(R.string.home_privacy_title),
            color = palette.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = stringResource(R.string.home_privacy_body),
            color = palette.muted,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}
