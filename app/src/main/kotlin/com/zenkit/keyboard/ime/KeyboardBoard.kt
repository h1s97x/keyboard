package com.zenkit.keyboard.ime

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.keyboard.R
import com.zenkit.keyboard.domain.InputLanguage
import com.zenkit.keyboard.domain.KeyboardAction
import com.zenkit.keyboard.domain.KeyboardPage
import com.zenkit.keyboard.domain.KeyboardState
import com.zenkit.keyboard.domain.LayoutMode
import com.zenkit.keyboard.domain.ShiftState
import com.zenkit.keyboard.ui.components.BackGlyph
import com.zenkit.keyboard.ui.components.BackspaceGlyph
import com.zenkit.keyboard.ui.components.EmojiGlyph
import com.zenkit.keyboard.ui.components.EnterGlyph
import com.zenkit.keyboard.ui.components.KeyButton
import com.zenkit.keyboard.ui.components.KeyButtonStyle
import com.zenkit.keyboard.ui.components.KeySurface
import com.zenkit.keyboard.ui.components.SettingsGlyph
import com.zenkit.keyboard.ui.components.ShiftGlyph
import com.zenkit.keyboard.ui.components.keyContentColor
import com.zenkit.keyboard.ui.theme.LocalKeyboardPalette

private val QWERTY_ROWS = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")

private val T9_DIGITS = listOf(
    Triple('1', "，", ""),
    Triple('2', "abc", ""),
    Triple('3', "def", ""),
    Triple('4', "ghi", ""),
    Triple('5', "jkl", ""),
    Triple('6', "mno", ""),
    Triple('7', "pqrs", ""),
    Triple('8', "tuv", ""),
    Triple('9', "wxyz", ""),
)

private val SYMBOL_ROWS = listOf(
    listOf("1", "2", "3", "4", "5", "6"),
    listOf("7", "8", "9", "0", "@", "#"),
    listOf("，", "。", "、", "？", "！", "："),
    listOf("；", "“", "”", "‘", "’", "（", "）"),
    listOf("《", "》", "￥", "…", "—", "·", "/"),
)

private val EMOJI_ROWS = listOf(
    listOf("😀", "😄", "😁", "😆", "😂", "😊", "😍", "🥰"),
    listOf("😘", "😎", "🤔", "😅", "😭", "😡", "😴", "🤗"),
    listOf("👍", "👎", "👌", "👏", "🙏", "💪", "❤️", "🎉"),
    listOf("🔥", "✨", "🌹", "🍎", "☕", "🍺", "⚽", "🚗"),
)

@Composable
fun KeyboardBoard(
    state: KeyboardState,
    onAction: (KeyboardAction) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKeyboardPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.keyboardBackground),
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            if (state.page == KeyboardPage.LETTERS) {
                CandidateBar(state = state, onAction = onAction, onOpenSettings = onOpenSettings)
            } else {
                HintBar(state = state, onOpenSettings = onOpenSettings)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.divider),
            )
            when (state.page) {
                KeyboardPage.LETTERS -> if (state.layout == LayoutMode.NINE_KEY) {
                    NineKeyBoard(state = state, onAction = onAction)
                } else {
                    QwertyBoard(state = state, onAction = onAction)
                }
                KeyboardPage.SYMBOLS -> SymbolBoard(onAction = onAction)
                KeyboardPage.EMOJI -> EmojiBoard(onAction = onAction)
            }
        }
    }
}

@Composable
private fun CandidateBar(
    state: KeyboardState,
    onAction: (KeyboardAction) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(palette.candidateBar)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTap(onClick = onOpenSettings) {
            SettingsGlyph(color = palette.muted, size = 19.dp)
        }
        if (state.displayPinyin.isNotEmpty()) {
            Text(
                text = state.displayPinyin,
                color = palette.accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .widthIn(max = 64.dp),
            )
        }
        if (state.candidates.isEmpty()) {
            Text(
                text = hintText(state),
                color = palette.muted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 6.dp),
            )
        } else {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.candidates.forEachIndexed { index, candidate ->
                    Text(
                        text = candidate.text,
                        color = palette.text,
                        fontSize = if (index == 0) 21.sp else 19.sp,
                        fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onAction(KeyboardAction.SelectCandidate(index)) }
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                    )
                }
            }
        }
        val layoutLabel = stringResource(
            if (state.layout == LayoutMode.QWERTY) R.string.key_layout_switch_nine else R.string.key_layout_switch_qwerty,
        )
        Text(
            text = layoutLabel,
            color = palette.text,
            fontSize = 13.sp,
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onAction(KeyboardAction.ToggleLayout) }
                .padding(horizontal = 8.dp, vertical = 6.dp),
        )
        IconTap(onClick = { onAction(KeyboardAction.OpenEmoji) }) {
            EmojiGlyph(color = palette.text, size = 20.dp)
        }
    }
}

@Composable
private fun HintBar(
    state: KeyboardState,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(palette.candidateBar)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTap(onClick = onOpenSettings) {
            SettingsGlyph(color = palette.muted, size = 19.dp)
        }
        Text(
            text = hintText(state),
            color = palette.muted,
            fontSize = 13.sp,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .padding(start = 6.dp),
        )
    }
}

@Composable
private fun hintText(state: KeyboardState): String = when (state.page) {
    KeyboardPage.SYMBOLS -> stringResource(R.string.keyboard_hint_symbols)
    KeyboardPage.EMOJI -> stringResource(R.string.keyboard_hint_emoji)
    KeyboardPage.LETTERS -> when {
        state.language == InputLanguage.ENGLISH -> stringResource(R.string.keyboard_hint_english)
        state.layout == LayoutMode.NINE_KEY -> stringResource(R.string.keyboard_hint_nine)
        else -> stringResource(R.string.keyboard_hint_qwerty)
    }
}

@Composable
private fun IconTap(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun KeyRow(
    height: Dp = 50.dp,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(height),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun SpaceKey(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    KeySurface(modifier = modifier, style = KeyButtonStyle.NORMAL, onClick = onClick) {
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.muted),
        )
    }
}

@Composable
private fun QwertyBoard(
    state: KeyboardState,
    onAction: (KeyboardAction) -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val english = state.language == InputLanguage.ENGLISH
    val upper = english && state.shift != ShiftState.OFF
    fun label(char: Char): String = if (upper) char.uppercaseChar().toString() else char.lowercaseChar().toString()
    val flushThenType: (String) -> Unit = { text ->
        if (state.composing.isNotEmpty()) onAction(KeyboardAction.Space)
        onAction(KeyboardAction.Symbol(text))
    }
    val shiftActive = state.shift != ShiftState.OFF
    val shiftStyle = if (shiftActive) KeyButtonStyle.ACCENT else KeyButtonStyle.SPECIAL

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        KeyRow {
            for (char in QWERTY_ROWS[0]) {
                KeyButton(
                    label = label(char),
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                    fontSize = 23,
                    onClick = { onAction(KeyboardAction.Letter(char)) },
                )
            }
        }
        KeyRow {
            Spacer(Modifier.weight(0.5f))
            for (char in QWERTY_ROWS[1]) {
                KeyButton(
                    label = label(char),
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                    fontSize = 23,
                    onClick = { onAction(KeyboardAction.Letter(char)) },
                )
            }
            Spacer(Modifier.weight(0.5f))
        }
        KeyRow {
            KeySurface(
                modifier = Modifier.weight(1.5f).fillMaxHeight().padding(2.5.dp),
                style = shiftStyle,
                onClick = { onAction(KeyboardAction.Shift(System.currentTimeMillis())) },
            ) {
                ShiftGlyph(color = keyContentColor(palette, shiftStyle), filled = shiftActive, size = 22.dp)
            }
            for (char in QWERTY_ROWS[2]) {
                KeyButton(
                    label = label(char),
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                    fontSize = 23,
                    onClick = { onAction(KeyboardAction.Letter(char)) },
                )
            }
            KeySurface(
                modifier = Modifier.weight(1.5f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                onClick = { onAction(KeyboardAction.Backspace) },
            ) {
                BackspaceGlyph(color = palette.text, size = 22.dp)
            }
        }
        KeyRow {
            KeyButton(
                label = stringResource(R.string.key_symbols),
                modifier = Modifier.weight(1.5f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                fontSize = 16,
                onClick = { onAction(KeyboardAction.OpenSymbols) },
            )
            KeyButton(
                label = if (english) "," else "，",
                modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                fontSize = 22,
                onClick = { flushThenType(if (english) "," else "，") },
            )
            KeyButton(
                label = stringResource(R.string.key_language),
                modifier = Modifier.weight(1.4f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                fontSize = 14,
                onClick = { onAction(KeyboardAction.ToggleLanguage) },
            )
            SpaceKey(
                modifier = Modifier.weight(4.2f).fillMaxHeight().padding(2.5.dp),
                onClick = { onAction(KeyboardAction.Space) },
            )
            KeyButton(
                label = if (english) "." else "。",
                modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                fontSize = 22,
                onClick = { flushThenType(if (english) "." else "。") },
            )
            KeySurface(
                modifier = Modifier.weight(1.5f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.ACCENT,
                onClick = { onAction(KeyboardAction.Enter) },
            ) {
                EnterGlyph(color = palette.onAccent, size = 22.dp)
            }
        }
    }
}

@Composable
private fun NineKeyBoard(
    state: KeyboardState,
    onAction: (KeyboardAction) -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        for (rowIndex in 0 until 3) {
            KeyRow(height = 48.dp) {
                for (column in 0 until 3) {
                    val (digit, letters, _) = T9_DIGITS[rowIndex * 3 + column]
                    KeyButton(
                        label = digit.toString(),
                        subLabel = if (digit == '1') "，" else letters,
                        modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                        fontSize = 21,
                        onClick = { onAction(KeyboardAction.T9(digit)) },
                    )
                }
            }
        }
        KeyRow(height = 48.dp) {
            KeyButton(
                label = stringResource(R.string.key_symbols),
                modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                fontSize = 16,
                onClick = { onAction(KeyboardAction.OpenSymbols) },
            )
            KeyButton(
                label = "0",
                modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                fontSize = 21,
                onClick = { onAction(KeyboardAction.Space) },
            )
            KeySurface(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                onClick = { onAction(KeyboardAction.Backspace) },
            ) {
                BackspaceGlyph(color = palette.text, size = 22.dp)
            }
        }
        KeyRow(height = 48.dp) {
            KeyButton(
                label = stringResource(R.string.key_language),
                modifier = Modifier.weight(1.4f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                fontSize = 14,
                onClick = { onAction(KeyboardAction.ToggleLanguage) },
            )
            SpaceKey(
                modifier = Modifier.weight(3.2f).fillMaxHeight().padding(2.5.dp),
                onClick = { onAction(KeyboardAction.Space) },
            )
            KeySurface(
                modifier = Modifier.weight(1.4f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.ACCENT,
                onClick = { onAction(KeyboardAction.Enter) },
            ) {
                EnterGlyph(color = palette.onAccent, size = 22.dp)
            }
        }
    }
}

@Composable
private fun SymbolBoard(onAction: (KeyboardAction) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        for (row in SYMBOL_ROWS) {
            KeyRow(height = 46.dp) {
                for (symbol in row) {
                    KeyButton(
                        label = symbol,
                        modifier = Modifier.weight(1f).fillMaxHeight().padding(2.dp),
                        fontSize = 19,
                        onClick = { onAction(KeyboardAction.Symbol(symbol)) },
                    )
                }
            }
        }
        ControlRow(secondaryLabel = stringResource(R.string.key_emoji), secondaryAction = KeyboardAction.OpenEmoji, onAction = onAction)
    }
}

@Composable
private fun EmojiBoard(onAction: (KeyboardAction) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        for (row in EMOJI_ROWS) {
            KeyRow(height = 42.dp) {
                for (emoji in row) {
                    KeyButton(
                        label = emoji,
                        modifier = Modifier.weight(1f).fillMaxHeight().padding(1.5.dp),
                        fontSize = 22,
                        onClick = { onAction(KeyboardAction.Emoji(emoji)) },
                    )
                }
            }
        }
        ControlRow(secondaryLabel = stringResource(R.string.key_symbols), secondaryAction = KeyboardAction.OpenSymbols, onAction = onAction)
    }
}

@Composable
private fun ControlRow(
    secondaryLabel: String,
    secondaryAction: KeyboardAction,
    onAction: (KeyboardAction) -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    KeyRow(height = 48.dp) {
        KeySurface(
            modifier = Modifier.weight(1.3f).fillMaxHeight().padding(2.5.dp),
            style = KeyButtonStyle.SPECIAL,
            onClick = { onAction(KeyboardAction.BackToLetters) },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackGlyph(color = palette.text, size = 16.dp)
                Text(
                    text = stringResource(R.string.key_back_letters),
                    color = palette.text,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 2.dp),
                )
            }
        }
        KeyButton(
            label = secondaryLabel,
            modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
            style = KeyButtonStyle.SPECIAL,
            fontSize = if (secondaryLabel.length > 2) 13 else 15,
            onClick = { onAction(secondaryAction) },
        )
        SpaceKey(
            modifier = Modifier.weight(3f).fillMaxHeight().padding(2.5.dp),
            onClick = { onAction(KeyboardAction.Space) },
        )
        KeySurface(
            modifier = Modifier.weight(1.1f).fillMaxHeight().padding(2.5.dp),
            style = KeyButtonStyle.SPECIAL,
            onClick = { onAction(KeyboardAction.Backspace) },
        ) {
            BackspaceGlyph(color = palette.text, size = 22.dp)
        }
        KeySurface(
            modifier = Modifier.weight(1.3f).fillMaxHeight().padding(2.5.dp),
            style = KeyButtonStyle.ACCENT,
            onClick = { onAction(KeyboardAction.Enter) },
        ) {
            EnterGlyph(color = palette.onAccent, size = 22.dp)
        }
    }
}
