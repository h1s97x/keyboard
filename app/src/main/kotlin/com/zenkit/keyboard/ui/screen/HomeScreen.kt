package com.zenkit.keyboard.ui.screen

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.common.designsystem.ZenKitShapes
import com.zenkit.keyboard.R
import com.zenkit.keyboard.ui.components.SettingsGlyph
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
            HeaderRow(onOpenSettings = onOpenSettings)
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
            StepsCard()
            TryCard(
                text = text,
                onTextChange = { text = it },
                onClear = { text = "" },
            )
            PrivacyCard()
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
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                color = palette.muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(palette.surface)
                .clickable(onClick = onOpenSettings),
            contentAlignment = Alignment.Center,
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
    HomeCard {
        Text(
            text = stringResource(R.string.home_status_title),
            color = palette.muted,
            fontSize = 12.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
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
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(palette.keyboardBackground)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (active) palette.accent else palette.muted),
        )
        Text(
            text = label,
            color = palette.text,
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
        !enabled -> palette.divider
        primary -> palette.accent
        else -> palette.keyboardBackground
    }
    val foreground = when {
        !enabled -> palette.muted
        primary -> palette.onAccent
        else -> palette.text
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = foreground,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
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
    HomeCard {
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
                        .background(palette.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = (index + 1).toString(),
                        color = palette.onAccent,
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
    HomeCard {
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
            Text(
                text = stringResource(R.string.home_try_clear),
                color = if (text.isEmpty()) palette.muted else palette.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = text.isNotEmpty(), onClick = onClear)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.keyboardBackground)
                .padding(12.dp),
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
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
    HomeCard {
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

@Composable
private fun HomeCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ZenKitShapes.Card)
            .background(palette.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}
