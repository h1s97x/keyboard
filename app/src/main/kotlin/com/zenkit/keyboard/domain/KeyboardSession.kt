package com.zenkit.keyboard.domain

data class KeyboardState(
    val page: KeyboardPage = KeyboardPage.LETTERS,
    val language: InputLanguage = InputLanguage.CHINESE,
    val layout: LayoutMode = LayoutMode.QWERTY,
    val shift: ShiftState = ShiftState.OFF,
    val composing: String = "",
    val displayPinyin: String = "",
    val candidates: List<Candidate> = emptyList(),
    val candidateExpanded: Boolean = false,
    val hasMoreCandidates: Boolean = false,
    val lastShiftTapMillis: Long? = null,
    val userWords: List<UserWord> = emptyList(),
)

sealed interface KeyboardAction {
    data class Letter(val char: Char) : KeyboardAction
    data class T9(val digit: Char) : KeyboardAction
    data class Symbol(val text: String) : KeyboardAction
    data class Emoji(val text: String) : KeyboardAction
    data object Backspace : KeyboardAction
    data class Shift(val atMillis: Long) : KeyboardAction
    data object Space : KeyboardAction
    data object Enter : KeyboardAction
    data object ToggleLanguage : KeyboardAction
    data object ToggleLayout : KeyboardAction
    data object OpenSymbols : KeyboardAction
    data object OpenEmoji : KeyboardAction
    data object OpenClipboard : KeyboardAction
    data class PasteClipboard(val text: String) : KeyboardAction
    data object BackToLetters : KeyboardAction
    data object ToggleCandidateExpand : KeyboardAction
    data class SelectCandidate(val index: Int) : KeyboardAction
}

sealed interface InputEffect {
    data class Commit(val text: String) : InputEffect
    data class SetComposing(val text: String) : InputEffect
    data object FinishComposing : InputEffect
    data object DeleteBackward : InputEffect
    data object EditorEnter : InputEffect
    data class PersistLayout(val layout: LayoutMode) : InputEffect
    data class RememberWord(val pinyin: String, val word: String) : InputEffect
    data class RememberEmoji(val emoji: String) : InputEffect
}

data class Transition(
    val state: KeyboardState,
    val effects: List<InputEffect> = emptyList(),
)

/**
 * 纯 Kotlin 键盘状态机：输入动作 -> 新状态 + 需要交给输入法服务执行的副作用。
 * 不依赖任何 Android 类型，便于单元测试。
 */
object KeyboardSession {
    private const val DOUBLE_SHIFT_INTERVAL_MS = 350L
    private const val EXPANDED_CANDIDATE_LIMIT = 30

    fun initial(
        settings: KeyboardSettings,
        userWords: List<UserWord> = emptyList(),
    ): KeyboardState {
        val layout = settings.layoutMode
        return KeyboardState(
            layout = layout,
            language = InputLanguage.CHINESE,
            page = KeyboardPage.LETTERS,
            userWords = userWords,
        )
    }

    /** 用户词库变化（新学词条）同步到键盘状态并在组合输入时重算候选。 */
    fun applyUserLexicon(
        state: KeyboardState,
        userWords: List<UserWord>,
        settings: KeyboardSettings,
    ): Transition {
        if (state.userWords == userWords) return Transition(state)
        val updated = state.copy(userWords = userWords)
        return if (updated.composing.isEmpty()) Transition(updated) else recompute(updated, settings)
    }

    /** 设置变化（候选数、布局、主题等）同步到键盘状态。 */
    fun applySettings(
        state: KeyboardState,
        settings: KeyboardSettings,
    ): Transition {
        if (settings.layoutMode == state.layout) {
            return if (state.composing.isEmpty()) Transition(state) else recompute(state, settings)
        }
        var current = state
        val effects = ArrayList<InputEffect>()
        val pending = pendingCandidate(current)
        if (pending != null) {
            appendRemember(effects, pending)
            current = clearedComposing(current)
        }
        current = forceLayout(current, settings.layoutMode)
        return Transition(current, effects)
    }

    fun dispatch(
        state: KeyboardState,
        action: KeyboardAction,
        settings: KeyboardSettings,
        nowMillis: Long,
    ): Transition = when (action) {
        is KeyboardAction.Letter -> onLetter(state, action.char, settings)
        is KeyboardAction.T9 -> onT9(state, action.digit, settings)
        is KeyboardAction.Symbol -> onDirectText(state, action.text)
        is KeyboardAction.Emoji -> onEmoji(state, action.text)
        KeyboardAction.Backspace -> onBackspace(state, settings)
        is KeyboardAction.Shift -> onShift(state, action.atMillis.takeIf { it > 0 } ?: nowMillis)
        KeyboardAction.Space -> onSpace(state, settings)
        KeyboardAction.Enter -> onEnter(state, settings)
        KeyboardAction.ToggleLanguage -> onToggleLanguage(state, settings)
        KeyboardAction.ToggleLayout -> onToggleLayout(state, settings)
        KeyboardAction.OpenSymbols -> onOpenPage(state, KeyboardPage.SYMBOLS)
        KeyboardAction.OpenEmoji -> onOpenPage(state, KeyboardPage.EMOJI)
        KeyboardAction.OpenClipboard -> onOpenPage(state, KeyboardPage.CLIPBOARD)
        is KeyboardAction.PasteClipboard -> onPasteClipboard(state, action.text)
        KeyboardAction.BackToLetters -> Transition(state.copy(page = KeyboardPage.LETTERS))
        KeyboardAction.ToggleCandidateExpand -> onToggleCandidateExpand(state, settings)
        is KeyboardAction.SelectCandidate -> onSelectCandidate(state, action.index)
    }

    private fun onLetter(
        state: KeyboardState,
        char: Char,
        settings: KeyboardSettings,
    ): Transition {
        if (state.page != KeyboardPage.LETTERS) return Transition(state)
        val letter = char.lowercaseChar()
        if (letter !in 'a'..'z') return Transition(state)
        if (state.language == InputLanguage.CHINESE) {
            if (state.layout == LayoutMode.NINE_KEY) {
                return onT9(state, PinyinEngine.t9Digit(letter), settings)
            }
            val composing = state.composing + letter
            val next = recompute(
                state.copy(
                    composing = composing,
                    candidateExpanded = false,
                    shift = ShiftState.OFF,
                    lastShiftTapMillis = null,
                ),
                settings,
            )
            return next.copy(effects = listOf(InputEffect.SetComposing(composingText(next.state))))
        }
        val text = when (state.shift) {
            ShiftState.OFF -> letter.toString()
            ShiftState.ONCE -> letter.uppercaseChar().toString()
            ShiftState.LOCKED -> letter.uppercaseChar().toString()
        }
        val nextShift = if (state.shift == ShiftState.ONCE) ShiftState.OFF else state.shift
        if (state.layout == LayoutMode.NINE_KEY) {
            // 9 键板面只发 T9 事件；保底直接上屏，避免丢字
            return Transition(
                state = state.copy(shift = nextShift, lastShiftTapMillis = null),
                effects = listOf(InputEffect.Commit(text)),
            )
        }
        val composing = state.composing + text
        val next = recompute(
            state.copy(
                composing = composing,
                candidateExpanded = false,
                shift = nextShift,
                lastShiftTapMillis = null,
            ),
            settings,
        )
        return next.copy(effects = listOf(InputEffect.SetComposing(composing)))
    }

    private fun onT9(
        state: KeyboardState,
        digit: Char,
        settings: KeyboardSettings,
    ): Transition {
        if (state.page != KeyboardPage.LETTERS) return Transition(state)
        if (state.layout != LayoutMode.NINE_KEY) {
            return Transition(state)
        }
        if (digit == '1') {
            val comma = if (state.language == InputLanguage.ENGLISH) "," else "，"
            return Transition(state, listOf(InputEffect.Commit(comma)))
        }
        if (digit !in '2'..'9') return Transition(state)
        val composing = state.composing + digit
        val next = recompute(state.copy(composing = composing, candidateExpanded = false), settings)
        return next.copy(effects = listOf(InputEffect.SetComposing(composingText(next.state))))
    }

    private fun onDirectText(state: KeyboardState, text: String): Transition {
        if (text.isEmpty()) return Transition(state)
        return Transition(state, listOf(InputEffect.Commit(text)))
    }

    private fun onEmoji(state: KeyboardState, emoji: String): Transition {
        if (emoji.isEmpty()) return Transition(state)
        return Transition(
            state,
            listOf(InputEffect.Commit(emoji), InputEffect.RememberEmoji(emoji)),
        )
    }

    private fun onBackspace(state: KeyboardState, settings: KeyboardSettings): Transition {
        if (state.page != KeyboardPage.LETTERS) {
            return Transition(state, listOf(InputEffect.DeleteBackward))
        }
        if (state.composing.isEmpty()) {
            return Transition(state, listOf(InputEffect.DeleteBackward))
        }
        val composing = state.composing.dropLast(1)
        if (composing.isEmpty()) {
            return Transition(
                state = clearedComposing(state),
                effects = listOf(InputEffect.FinishComposing),
            )
        }
        val next = recompute(state.copy(composing = composing, candidateExpanded = false), settings)
        return next.copy(effects = listOf(InputEffect.SetComposing(composingText(next.state))))
    }

    private fun onShift(state: KeyboardState, nowMillis: Long): Transition {
        if (state.page != KeyboardPage.LETTERS) return Transition(state)
        if (state.language != InputLanguage.ENGLISH) return Transition(state)
        val nextShift: ShiftState
        val nextTapMillis: Long?
        when (state.shift) {
            ShiftState.OFF -> {
                nextShift = ShiftState.ONCE
                nextTapMillis = nowMillis
            }
            ShiftState.ONCE -> {
                val last = state.lastShiftTapMillis
                if (last != null && nowMillis - last <= DOUBLE_SHIFT_INTERVAL_MS) {
                    nextShift = ShiftState.LOCKED
                } else {
                    nextShift = ShiftState.OFF
                }
                nextTapMillis = null
            }
            ShiftState.LOCKED -> {
                nextShift = ShiftState.OFF
                nextTapMillis = null
            }
        }
        return Transition(state.copy(shift = nextShift, lastShiftTapMillis = nextTapMillis))
    }

    private fun onSpace(state: KeyboardState, settings: KeyboardSettings): Transition {
        if (state.page != KeyboardPage.LETTERS) {
            return Transition(state, listOf(InputEffect.Commit(" ")))
        }
        if (state.language == InputLanguage.ENGLISH) {
            if (state.composing.isEmpty()) {
                return Transition(state, listOf(InputEffect.Commit(" ")))
            }
            val committed = if (settings.spaceBehavior == SpaceBehavior.COMMIT_RAW) {
                composingText(state)
            } else {
                pendingCandidate(state)?.text ?: state.composing
            }
            // 英文上屏候选/原文后补一个空格，连续输入无需二次点空格
            return Transition(clearedComposing(state), listOf(InputEffect.Commit("$committed ")))
        }
        if (state.composing.isNotEmpty()) {
            val effects = if (settings.spaceBehavior == SpaceBehavior.COMMIT_RAW) {
                listOf(InputEffect.Commit(composingText(state)))
            } else {
                val pending = pendingCandidate(state)
                if (pending != null) {
                    buildList<InputEffect> { appendRemember(this, pending) }
                } else {
                    listOf(InputEffect.Commit(state.composing))
                }
            }
            return Transition(clearedComposing(state), effects)
        }
        return Transition(state, listOf(InputEffect.Commit(" ")))
    }

    private fun onEnter(state: KeyboardState, settings: KeyboardSettings): Transition {
        if (state.page == KeyboardPage.LETTERS &&
            state.language == InputLanguage.ENGLISH &&
            state.composing.isNotEmpty()
        ) {
            val pending = pendingCandidate(state)?.text ?: state.composing
            return Transition(
                clearedComposing(state),
                listOf(InputEffect.Commit(pending), InputEffect.EditorEnter),
            )
        }
        if (state.page == KeyboardPage.LETTERS && state.composing.isNotEmpty()) {
            val pending = pendingCandidate(state)
            val effects = ArrayList<InputEffect>()
            if (pending != null) {
                appendRemember(effects, pending)
            } else {
                effects.add(InputEffect.Commit(state.composing))
            }
            if (settings.enterBehavior == EnterBehavior.LINE_BREAK) {
                effects.add(InputEffect.EditorEnter)
            }
            return Transition(clearedComposing(state), effects)
        }
        return Transition(state, listOf(InputEffect.EditorEnter))
    }

    private fun onToggleCandidateExpand(state: KeyboardState, settings: KeyboardSettings): Transition {
        if (state.composing.isEmpty()) return Transition(state)
        return recompute(
            state.copy(candidateExpanded = !state.candidateExpanded),
            settings,
        )
    }

    private fun onSelectCandidate(state: KeyboardState, index: Int): Transition {
        val candidate = state.candidates.getOrNull(index) ?: return Transition(state)
        return Transition(
            state = clearedComposing(state),
            effects = buildList<InputEffect> { appendRemember(this, candidate) },
        )
    }

    private fun onPasteClipboard(state: KeyboardState, text: String): Transition {
        if (text.isEmpty()) return Transition(state)
        return Transition(
            state = clearedComposing(state).copy(page = KeyboardPage.LETTERS),
            effects = listOf(InputEffect.Commit(text)),
        )
    }

    private fun onOpenPage(state: KeyboardState, page: KeyboardPage): Transition {
        val effects = ArrayList<InputEffect>()
        var current = state
        val pending = pendingCandidate(current)
        if (pending != null) {
            appendRemember(effects, pending)
            current = clearedComposing(current)
        }
        current = current.copy(page = page)
        return Transition(current, effects)
    }

    private fun onToggleLanguage(state: KeyboardState, settings: KeyboardSettings): Transition {
        val effects = ArrayList<InputEffect>()
        var current = state
        val pending = pendingCandidate(current)
        if (pending != null) {
            appendRemember(effects, pending)
            current = clearedComposing(current)
        }
        val nextLanguage = if (current.language == InputLanguage.CHINESE) {
            InputLanguage.ENGLISH
        } else {
            InputLanguage.CHINESE
        }
        current = current.copy(language = nextLanguage, shift = ShiftState.OFF, lastShiftTapMillis = null)
        return Transition(current, effects)
    }

    private fun onToggleLayout(state: KeyboardState, settings: KeyboardSettings): Transition {
        val effects = ArrayList<InputEffect>()
        var current = state
        val pending = pendingCandidate(current)
        if (pending != null) {
            appendRemember(effects, pending)
            current = clearedComposing(current)
        }
        val nextLayout = if (current.layout == LayoutMode.QWERTY) LayoutMode.NINE_KEY else LayoutMode.QWERTY
        current = forceLayout(current, nextLayout)
        effects.add(InputEffect.PersistLayout(nextLayout))
        return Transition(current, effects)
    }

    /** 切换布局：保留当前语言（9 键同样支持中英文）；重置 Shift 与组合状态。 */
    private fun forceLayout(state: KeyboardState, layout: LayoutMode): KeyboardState =
        clearedComposing(
            state.copy(
                layout = layout,
                shift = ShiftState.OFF,
                lastShiftTapMillis = null,
            ),
        )

    private fun recompute(
        state: KeyboardState,
        settings: KeyboardSettings,
        effects: List<InputEffect> = emptyList(),
    ): Transition {
        if (state.composing.isEmpty()) {
            return Transition(state.copy(displayPinyin = "", candidates = emptyList()), effects)
        }
        val useT9 = state.layout == LayoutMode.NINE_KEY
        val displayLimit = if (state.candidateExpanded) EXPANDED_CANDIDATE_LIMIT else settings.candidateCount
        if (state.language == InputLanguage.ENGLISH) {
            if (!useT9) {
                val literal = state.composing
                val allSuggestions = EnglishEngineHolder.engine.suggestions(
                    raw = literal,
                    limit = EXPANDED_CANDIDATE_LIMIT - 1,
                ).filter { it != literal }
                val shown = allSuggestions.take((displayLimit - 1).coerceAtLeast(0))
                val candidates = buildList {
                    add(Candidate(text = literal, pinyin = ""))
                    for (word in shown) add(Candidate(text = word, pinyin = ""))
                }
                return Transition(
                    state = state.copy(
                        displayPinyin = "",
                        candidates = candidates,
                        hasMoreCandidates = allSuggestions.size > shown.size,
                    ),
                    effects = effects,
                )
            }
            val allWords = EnglishEngineHolder.engine.t9Candidates(state.composing, EXPANDED_CANDIDATE_LIMIT)
            val words = allWords.take(displayLimit)
            val candidates = words.map { word -> Candidate(text = word, pinyin = "") }
            return Transition(
                state = state.copy(
                    displayPinyin = state.composing,
                    candidates = candidates,
                    hasMoreCandidates = allWords.size > words.size,
                ),
                effects = effects,
            )
        }
        val allCandidates = PinyinEngineHolder.engine.candidates(
            input = state.composing,
            useT9 = useT9,
            limit = EXPANDED_CANDIDATE_LIMIT,
            userWords = state.userWords,
        )
        val candidates = allCandidates.take(displayLimit)
        val displayPinyin = if (useT9) {
            candidates.firstOrNull()?.pinyin ?: state.composing
        } else {
            state.composing
        }
        return Transition(
            state = state.copy(
                displayPinyin = displayPinyin,
                candidates = candidates,
                hasMoreCandidates = allCandidates.size > candidates.size,
            ),
            effects = effects,
        )
    }

    private fun composingText(state: KeyboardState): String =
        if (state.layout == LayoutMode.NINE_KEY) state.displayPinyin else state.composing

    private fun pendingCandidate(state: KeyboardState): Candidate? {
        if (state.composing.isEmpty()) return null
        return state.candidates.firstOrNull()
    }

    private fun clearedComposing(state: KeyboardState): KeyboardState =
        state.copy(
            composing = "",
            displayPinyin = "",
            candidates = emptyList(),
            candidateExpanded = false,
            hasMoreCandidates = false,
        )

    /** 中文候选上屏时一并记入用户词库；英文候选（无拼音）不记。 */
    private fun appendRemember(effects: MutableList<InputEffect>, candidate: Candidate) {
        effects.add(InputEffect.Commit(candidate.text))
        if (candidate.pinyin.isNotEmpty()) {
            effects.add(InputEffect.RememberWord(candidate.pinyin, candidate.text))
        }
    }
}

/** 共享一个只读词典引擎实例，避免每次重建词典索引。 */
internal object PinyinEngineHolder {
    val engine: PinyinEngine by lazy { PinyinEngine() }
}

/** 共享一个只读英文词表引擎实例。 */
internal object EnglishEngineHolder {
    val engine: EnglishEngine by lazy { EnglishEngine() }
}
