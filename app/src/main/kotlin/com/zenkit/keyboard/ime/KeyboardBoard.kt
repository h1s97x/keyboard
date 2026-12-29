package com.zenkit.keyboard.ime

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.keyboard.R
import com.zenkit.keyboard.domain.CANDIDATE_PAGE_SIZE
import com.zenkit.keyboard.domain.ClipboardEntry
import com.zenkit.keyboard.domain.EmojiCatalog
import com.zenkit.keyboard.domain.EmojiCategory
import com.zenkit.keyboard.domain.InputLanguage
import com.zenkit.keyboard.domain.KeyLongPress
import com.zenkit.keyboard.domain.KeyboardAction
import com.zenkit.keyboard.domain.KeyboardLayoutMetrics
import com.zenkit.keyboard.domain.KeyboardPage
import com.zenkit.keyboard.domain.KeyboardState
import com.zenkit.keyboard.domain.LayoutMode
import com.zenkit.keyboard.domain.ShiftState
import com.zenkit.keyboard.ui.components.BackGlyph
import com.zenkit.keyboard.ui.components.BackspaceGlyph
import com.zenkit.keyboard.ui.components.ClipboardGlyph
import com.zenkit.keyboard.ui.components.EmojiGlyph
import com.zenkit.keyboard.ui.components.EnterGlyph
import com.zenkit.keyboard.ui.components.KeyButton
import com.zenkit.keyboard.ui.components.KeyButtonStyle
import com.zenkit.keyboard.ui.components.KeySurface
import com.zenkit.keyboard.ui.components.SettingsGlyph
import com.zenkit.keyboard.ui.components.ShiftGlyph
import com.zenkit.keyboard.ui.components.keyContentColor
import com.zenkit.keyboard.ui.components.pressBounce
import com.zenkit.keyboard.ui.components.rememberKeyboardHaptics
import com.zenkit.keyboard.ui.theme.KeyboardMotion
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

private data class BoardKey(
    val page: KeyboardPage,
    val layout: LayoutMode,
)

private val LocalKeyboardMetrics = compositionLocalOf { KeyboardLayoutMetrics.forSize(400, 800) }

@Composable
fun KeyboardBoard(
    state: KeyboardState,
    onAction: (KeyboardAction) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    recentEmojis: List<String> = emptyList(),
    skinToneIndex: Int = 0,
    onCycleSkinTone: () -> Unit = {},
    clipboardEntries: List<ClipboardEntry> = emptyList(),
    onDeleteClipboardEntry: (Int) -> Unit = {},
    onClearClipboard: () -> Unit = {},
) {
    val palette = LocalKeyboardPalette.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.keyboardBackground),
    ) {
        val widthDp = maxWidth.value.toInt().coerceIn(0, 2000)
        val heightDp = maxHeight.value.toInt().coerceIn(0, 2000)
        val metrics = remember(widthDp, heightDp) {
            KeyboardLayoutMetrics.forSize(widthDp, heightDp)
        }
        CompositionLocalProvider(LocalKeyboardMetrics provides metrics) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = metrics.contentMaxWidth.dp)
                .padding(horizontal = metrics.horizontalPadding(widthDp).dp)
                .navigationBarsPadding(),
        ) {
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
            // 字母 / 符号 / Emoji 页以及 26 键 / 9 键之间切换时淡入淡出
            AnimatedContent(
                targetState = BoardKey(state.page, state.layout),
                transitionSpec = {
                    fadeIn(animationSpec = KeyboardMotion.fastTween()) togetherWith
                        fadeOut(animationSpec = KeyboardMotion.fastTween())
                },
                label = "boardPage",
            ) { key ->
                when (key.page) {
                    KeyboardPage.LETTERS -> if (key.layout == LayoutMode.NINE_KEY) {
                        NineKeyBoard(state = state, onAction = onAction)
                    } else {
                        QwertyBoard(state = state, onAction = onAction)
                    }
                    KeyboardPage.SYMBOLS -> SymbolBoard(onAction = onAction)
                    KeyboardPage.EMOJI -> EmojiBoard(
                        onAction = onAction,
                        recentEmojis = recentEmojis,
                        skinToneIndex = skinToneIndex,
                        onCycleSkinTone = onCycleSkinTone,
                    )
                    KeyboardPage.CLIPBOARD -> ClipboardBoard(
                        onAction = onAction,
                        entries = clipboardEntries,
                        onDeleteEntry = onDeleteClipboardEntry,
                        onClear = onClearClipboard,
                    )
                }
            }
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
            .height(LocalKeyboardMetrics.current.candidateBarHeight.dp)
            .background(palette.candidateBar)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTap(
            contentDescription = stringResource(R.string.key_settings),
            onClick = onOpenSettings,
        ) {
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
            val pages = remember(state.candidates) {
                state.candidates.chunked(CANDIDATE_PAGE_SIZE)
            }
            val pagerState = rememberPagerState(pageCount = { pages.size })
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    pageSpacing = 4.dp,
                ) { page ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        pages[page].forEachIndexed { indexInPage, candidate ->
                            val index = page * CANDIDATE_PAGE_SIZE + indexInPage
                            CandidateItem(
                                text = candidate.text,
                                primary = index == 0,
                                modifier = Modifier.weight(1f),
                                onClick = { onAction(KeyboardAction.SelectCandidate(index)) },
                            )
                        }
                        repeat(CANDIDATE_PAGE_SIZE - pages[page].size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                if (pages.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 3.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(pages.size) { page ->
                            val active = page == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 2.dp)
                                    .size(if (active) 5.dp else 3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (active) palette.accent else palette.muted.copy(alpha = 0.5f),
                                    ),
                            )
                        }
                    }
                }
            }
        }
        if (state.composing.isNotEmpty() && (state.hasMoreCandidates || state.candidateExpanded)) {
            val expandLabel = stringResource(
                if (state.candidateExpanded) R.string.candidate_collapse else R.string.candidate_expand,
            )
            val expandInteraction = remember { MutableInteractionSource() }
            Text(
                text = expandLabel,
                color = palette.accent,
                fontSize = 12.sp,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = expandInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = { onAction(KeyboardAction.ToggleCandidateExpand) },
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            )
        }
        val layoutLabel = stringResource(
            if (state.layout == LayoutMode.QWERTY) R.string.key_layout_switch_nine else R.string.key_layout_switch_qwerty,
        )
        val layoutInteraction = remember { MutableInteractionSource() }
        val layoutPressed by layoutInteraction.collectIsPressedAsState()
        val layoutBackground by animateColorAsState(
            targetValue = if (layoutPressed) palette.surfaceHigh else Color.Transparent,
            animationSpec = KeyboardMotion.fastTween(),
            label = "layoutSwitchBackground",
        )
        Text(
            text = layoutLabel,
            color = palette.text,
            fontSize = 13.sp,
            maxLines = 1,
            modifier = Modifier
                .pressBounce(layoutInteraction, pressedScale = 0.9f)
                .clip(RoundedCornerShape(8.dp))
                .background(layoutBackground)
                .clickable(
                    interactionSource = layoutInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = { onAction(KeyboardAction.ToggleLayout) },
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
        )
        IconTap(
            contentDescription = stringResource(R.string.key_clipboard),
            onClick = { onAction(KeyboardAction.OpenClipboard) },
        ) {
            ClipboardGlyph(color = palette.text, size = 20.dp)
        }
        IconTap(
            contentDescription = stringResource(R.string.key_emoji),
            onClick = { onAction(KeyboardAction.OpenEmoji) },
        ) {
            EmojiGlyph(color = palette.text, size = 20.dp)
        }
    }
}

@Composable
private fun CandidateItem(
    text: String,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKeyboardPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = when {
            primary -> palette.accentSoft
            pressed -> palette.surfaceHigh
            else -> Color.Transparent
        },
        animationSpec = KeyboardMotion.fastTween(),
        label = "candidateBackground",
    )
    val contentColor by animateColorAsState(
        targetValue = if (primary) palette.onAccentSoft else palette.text,
        animationSpec = KeyboardMotion.fastTween(),
        label = "candidateContent",
    )
    Text(
        text = text,
        color = contentColor,
        fontSize = if (primary) 21.sp else 19.sp,
        fontWeight = if (primary) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = modifier
            .padding(horizontal = 1.dp)
            .pressBounce(interaction, pressedScale = 0.9f)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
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
            .height(LocalKeyboardMetrics.current.candidateBarHeight.dp)
            .background(palette.candidateBar)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTap(
            contentDescription = stringResource(R.string.key_settings),
            onClick = onOpenSettings,
        ) {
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
    KeyboardPage.CLIPBOARD -> stringResource(R.string.keyboard_hint_clipboard)
    KeyboardPage.LETTERS -> when {
        state.language == InputLanguage.ENGLISH && state.layout == LayoutMode.NINE_KEY ->
            stringResource(R.string.keyboard_hint_english_nine)
        state.language == InputLanguage.ENGLISH -> stringResource(R.string.keyboard_hint_english)
        state.layout == LayoutMode.NINE_KEY -> stringResource(R.string.keyboard_hint_nine)
        else -> stringResource(R.string.keyboard_hint_qwerty)
    }
}

@Composable
private fun IconTap(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = if (pressed) palette.surfaceHigh else Color.Transparent,
        animationSpec = KeyboardMotion.fastTween(),
        label = "iconTapBackground",
    )
    Box(
        modifier = modifier
            .pressBounce(interaction, pressedScale = 0.88f)
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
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
    KeySurface(
        modifier = modifier,
        style = KeyButtonStyle.NORMAL,
        onClick = onClick,
        contentDescription = stringResource(R.string.key_space),
    ) {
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
        if (state.composing.isNotEmpty()) {
            // 英文标点先提交当前原文（不附加空格），再上屏标点
            if (english) onAction(KeyboardAction.SelectCandidate(0)) else onAction(KeyboardAction.Space)
        }
        onAction(KeyboardAction.Symbol(text))
    }
    val haptics = rememberKeyboardHaptics()
    val longPressToSymbol: (Char) -> (() -> Unit)? = { char ->
        KeyLongPress.symbolFor(char)?.let { symbol ->
            {
                haptics.longPress()
                flushThenType(symbol)
            }
        }
    }
    val longPressToSymbols: () -> Unit = {
        haptics.longPress()
        onAction(KeyboardAction.OpenSymbols)
    }
    val shiftActive = state.shift != ShiftState.OFF
    val shiftStyle = if (shiftActive) KeyButtonStyle.ACCENT else KeyButtonStyle.SPECIAL

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        KeyRow(height = LocalKeyboardMetrics.current.keyRowHeight.dp) {
            for (char in QWERTY_ROWS[0]) {
                KeyButton(
                    label = label(char),
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                    fontSize = 23,
                    onClick = { onAction(KeyboardAction.Letter(char)) },
                    onLongClick = longPressToSymbol(char),
                )
            }
        }
        KeyRow(height = LocalKeyboardMetrics.current.keyRowHeight.dp) {
            Spacer(Modifier.weight(0.5f))
            for (char in QWERTY_ROWS[1]) {
                KeyButton(
                    label = label(char),
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                    fontSize = 23,
                    onClick = { onAction(KeyboardAction.Letter(char)) },
                    onLongClick = longPressToSymbol(char),
                )
            }
            Spacer(Modifier.weight(0.5f))
        }
        KeyRow(height = LocalKeyboardMetrics.current.keyRowHeight.dp) {
            KeySurface(
                modifier = Modifier.weight(1.5f).fillMaxHeight().padding(2.5.dp),
                style = shiftStyle,
                onClick = { onAction(KeyboardAction.Shift(System.currentTimeMillis())) },
                contentDescription = stringResource(R.string.key_shift),
            ) {
                ShiftGlyph(color = keyContentColor(palette, shiftStyle), filled = shiftActive, size = 22.dp)
            }
            for (char in QWERTY_ROWS[2]) {
                KeyButton(
                    label = label(char),
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                    fontSize = 23,
                    onClick = { onAction(KeyboardAction.Letter(char)) },
                    onLongClick = longPressToSymbol(char),
                )
            }
            KeySurface(
                modifier = Modifier.weight(1.5f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                onClick = { onAction(KeyboardAction.Backspace) },
                contentDescription = stringResource(R.string.key_backspace),
            ) {
                BackspaceGlyph(color = palette.text, size = 22.dp)
            }
        }
        KeyRow(height = LocalKeyboardMetrics.current.keyRowHeight.dp) {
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
                onLongClick = longPressToSymbols,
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
                onLongClick = longPressToSymbols,
            )
            KeySurface(
                modifier = Modifier.weight(1.5f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.ACCENT,
                onClick = { onAction(KeyboardAction.Enter) },
                contentDescription = stringResource(R.string.key_enter),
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
    val haptics = rememberKeyboardHaptics()
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        for (rowIndex in 0 until 3) {
            KeyRow(height = LocalKeyboardMetrics.current.keyRowHeight.dp) {
                for (column in 0 until 3) {
                    val (digit, letters, _) = T9_DIGITS[rowIndex * 3 + column]
                    KeyButton(
                        label = digit.toString(),
                        subLabel = if (digit == '1') {
                            if (state.language == InputLanguage.ENGLISH) "," else "，"
                        } else {
                            letters
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight().padding(2.5.dp),
                        fontSize = 21,
                        onClick = { onAction(KeyboardAction.T9(digit)) },
                        onLongClick = if (digit == '1') {
                            {
                                haptics.longPress()
                                onAction(KeyboardAction.OpenSymbols)
                            }
                        } else {
                            null
                        },
                    )
                }
            }
        }
        KeyRow(height = LocalKeyboardMetrics.current.keyRowHeight.dp) {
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
                contentDescription = stringResource(R.string.key_backspace),
            ) {
                BackspaceGlyph(color = palette.text, size = 22.dp)
            }
        }
        KeyRow(height = LocalKeyboardMetrics.current.keyRowHeight.dp) {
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
                contentDescription = stringResource(R.string.key_enter),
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
            KeyRow(height = LocalKeyboardMetrics.current.controlRowHeight.dp) {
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
        ControlRow(
            secondaryLabel = stringResource(R.string.key_emoji),
            secondaryDescription = stringResource(R.string.key_emoji),
            secondaryAction = KeyboardAction.OpenEmoji,
            onAction = onAction,
        )
    }
}

private fun emojiCategoryLabel(category: EmojiCategory): Int = when (category) {
    EmojiCategory.RECENT -> R.string.emoji_category_recent
    EmojiCategory.SMILEYS -> R.string.emoji_category_smileys
    EmojiCategory.GESTURES -> R.string.emoji_category_gestures
    EmojiCategory.ANIMALS -> R.string.emoji_category_animals
    EmojiCategory.FOOD -> R.string.emoji_category_food
    EmojiCategory.ACTIVITIES -> R.string.emoji_category_activities
    EmojiCategory.SYMBOLS -> R.string.emoji_category_symbols
}

@Composable
private fun EmojiBoard(
    onAction: (KeyboardAction) -> Unit,
    recentEmojis: List<String>,
    skinToneIndex: Int,
    onCycleSkinTone: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    var categoryName by rememberSaveable { mutableStateOf(EmojiCategory.SMILEYS.name) }
    val category = EmojiCategory.entries.firstOrNull { it.name == categoryName } ?: EmojiCategory.SMILEYS
    val tabs = remember {
        listOf(
            EmojiCategory.RECENT,
            EmojiCategory.SMILEYS,
            EmojiCategory.GESTURES,
            EmojiCategory.ANIMALS,
            EmojiCategory.FOOD,
            EmojiCategory.ACTIVITIES,
            EmojiCategory.SYMBOLS,
        )
    }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val selected = tab == category
                val interaction = remember { MutableInteractionSource() }
                Text(
                    text = stringResource(emojiCategoryLabel(tab)),
                    color = if (selected) palette.onAccent else palette.text,
                    fontSize = 12.sp,
                    maxLines = 1,
                    modifier = Modifier
                        .pressBounce(interaction, pressedScale = 0.92f)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) palette.accent else palette.surfaceHigh)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button,
                            onClick = { categoryName = tab.name },
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            val toneInteraction = remember { MutableInteractionSource() }
            Text(
                text = stringResource(R.string.emoji_skin_tone) + " " + EmojiCatalog.withSkinTone("✋", skinToneIndex),
                color = palette.accent,
                fontSize = 12.sp,
                maxLines = 1,
                modifier = Modifier
                    .pressBounce(toneInteraction, pressedScale = 0.92f)
                    .clip(RoundedCornerShape(50))
                    .background(palette.accentSoft)
                    .clickable(
                        interactionSource = toneInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = onCycleSkinTone,
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
        val items = EmojiCatalog.emojis(category, recentEmojis, skinToneIndex)
        if (items.isEmpty()) {
            Text(
                text = stringResource(R.string.emoji_recent_empty),
                color = palette.muted,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(horizontal = 8.dp, vertical = 16.dp),
            )
        } else {
            for (row in items.chunked(8)) {
                KeyRow(height = LocalKeyboardMetrics.current.emojiRowHeight.dp) {
                    for (emoji in row) {
                        KeyButton(
                            label = emoji,
                            modifier = Modifier.weight(1f).fillMaxHeight().padding(1.5.dp),
                            fontSize = 21,
                            onClick = { onAction(KeyboardAction.Emoji(emoji)) },
                        )
                    }
                    repeat(8 - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        ControlRow(
            secondaryLabel = stringResource(R.string.key_symbols),
            secondaryDescription = stringResource(R.string.key_symbols_label),
            secondaryAction = KeyboardAction.OpenSymbols,
            onAction = onAction,
        )
    }
}

@Composable
private fun ClipboardBoard(
    onAction: (KeyboardAction) -> Unit,
    entries: List<ClipboardEntry>,
    onDeleteEntry: (Int) -> Unit,
    onClear: () -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.clipboard_title),
                color = palette.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (entries.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.clipboard_clear),
                    color = palette.accent,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onClear)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(LocalKeyboardMetrics.current.clipboardListHeight.dp).padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.clipboard_empty),
                    color = palette.muted,
                    fontSize = 13.sp,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LocalKeyboardMetrics.current.clipboardListHeight.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                entries.forEachIndexed { index, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceHigh)
                            .clickable(role = Role.Button) {
                                onAction(KeyboardAction.PasteClipboard(entry.text))
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = entry.text.replace('\n', ' '),
                            color = palette.text,
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = stringResource(R.string.clipboard_delete),
                            color = palette.muted,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(role = Role.Button) { onDeleteEntry(index) }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
        KeyRow(height = LocalKeyboardMetrics.current.controlRowHeight.dp) {
            KeySurface(
                modifier = Modifier.weight(1.3f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                onClick = { onAction(KeyboardAction.BackToLetters) },
                contentDescription = stringResource(R.string.key_back_letters),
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
            SpaceKey(
                modifier = Modifier.weight(3f).fillMaxHeight().padding(2.5.dp),
                onClick = { onAction(KeyboardAction.Space) },
            )
            KeySurface(
                modifier = Modifier.weight(1.1f).fillMaxHeight().padding(2.5.dp),
                style = KeyButtonStyle.SPECIAL,
                onClick = { onAction(KeyboardAction.Backspace) },
                contentDescription = stringResource(R.string.key_backspace),
            ) {
                BackspaceGlyph(color = palette.text, size = 22.dp)
            }
        }
    }
}

@Composable
private fun ControlRow(
    secondaryLabel: String,
    secondaryDescription: String,
    secondaryAction: KeyboardAction,
    onAction: (KeyboardAction) -> Unit,
) {
    val palette = LocalKeyboardPalette.current
    KeyRow(height = LocalKeyboardMetrics.current.keyRowHeight.dp) {
        KeySurface(
            modifier = Modifier.weight(1.3f).fillMaxHeight().padding(2.5.dp),
            style = KeyButtonStyle.SPECIAL,
            onClick = { onAction(KeyboardAction.BackToLetters) },
            contentDescription = stringResource(R.string.key_back_letters),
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
            contentDescription = secondaryDescription,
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
            contentDescription = stringResource(R.string.key_backspace),
        ) {
            BackspaceGlyph(color = palette.text, size = 22.dp)
        }
        KeySurface(
            modifier = Modifier.weight(1.3f).fillMaxHeight().padding(2.5.dp),
            style = KeyButtonStyle.ACCENT,
            onClick = { onAction(KeyboardAction.Enter) },
            contentDescription = stringResource(R.string.key_enter),
        ) {
            EnterGlyph(color = palette.onAccent, size = 22.dp)
        }
    }
}
