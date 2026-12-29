package com.zenkit.keyboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeyboardSessionTest {
    private val settings = KeyboardSettings(
        vibrateOnKey = false,
        soundOnKey = false,
        candidateCount = 5,
        layoutMode = LayoutMode.QWERTY,
    )

    private fun start(settings: KeyboardSettings = this.settings): KeyboardState =
        KeyboardSession.initial(settings)

    private fun type(
        state: KeyboardState,
        text: String,
        settings: KeyboardSettings = this.settings,
    ): Transition {
        var current = Transition(state)
        for (char in text) {
            current = KeyboardSession.dispatch(current.state, KeyboardAction.Letter(char), settings, 1000L)
        }
        return current
    }

    @Test
    fun `chinese qwerty builds composing and candidates`() {
        val transition = type(start(), "ni")
        val state = transition.state
        assertEquals("ni", state.composing)
        assertEquals("ni", state.displayPinyin)
        assertEquals("你", state.candidates.first().text)
        assertEquals(listOf<InputEffect>(InputEffect.SetComposing("ni")), transition.effects)
    }

    @Test
    fun `selecting candidate commits and clears composing`() {
        val typed = type(start(), "nihao")
        val result = KeyboardSession.dispatch(typed.state, KeyboardAction.SelectCandidate(0), settings, 1000L)
        assertEquals("你好", (result.effects.first() as InputEffect.Commit).text)
        assertTrue(InputEffect.RememberWord("nihao", "你好") in result.effects)
        assertEquals("", result.state.composing)
        assertTrue(result.state.candidates.isEmpty())
    }

    @Test
    fun `space commits first candidate when composing`() {
        val typed = type(start(), "nihao")
        val result = KeyboardSession.dispatch(typed.state, KeyboardAction.Space, settings, 1000L)
        assertEquals(
            listOf<InputEffect>(
                InputEffect.Commit("你好"),
                InputEffect.RememberWord("nihao", "你好"),
            ),
            result.effects,
        )
        assertEquals("", result.state.composing)
    }

    @Test
    fun `space without composing commits a plain space`() {
        val result = KeyboardSession.dispatch(start(), KeyboardAction.Space, settings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit(" ")), result.effects)
    }

    @Test
    fun `enter without composing performs editor action`() {
        val result = KeyboardSession.dispatch(start(), KeyboardAction.Enter, settings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.EditorEnter), result.effects)
    }

    @Test
    fun `enter with composing commits first candidate without newline`() {
        val typed = type(start(), "wo")
        val result = KeyboardSession.dispatch(typed.state, KeyboardAction.Enter, settings, 1000L)
        assertEquals("我", (result.effects.first() as InputEffect.Commit).text)
        assertTrue(InputEffect.RememberWord("wo", "我") in result.effects)
    }

    @Test
    fun `backspace edits composing then deletes raw text`() {
        val typed = type(start(), "nih")
        val afterFirst = KeyboardSession.dispatch(typed.state, KeyboardAction.Backspace, settings, 1000L)
        assertEquals("ni", afterFirst.state.composing)
        assertEquals(listOf<InputEffect>(InputEffect.SetComposing("ni")), afterFirst.effects)

        val afterSecond = KeyboardSession.dispatch(afterFirst.state, KeyboardAction.Backspace, settings, 1000L)
        assertEquals("n", afterSecond.state.composing)

        val afterThird = KeyboardSession.dispatch(afterSecond.state, KeyboardAction.Backspace, settings, 1000L)
        assertEquals("", afterThird.state.composing)
        assertTrue(afterThird.state.candidates.isEmpty())
        assertEquals(listOf<InputEffect>(InputEffect.FinishComposing), afterThird.effects)

        val afterFourth = KeyboardSession.dispatch(afterThird.state, KeyboardAction.Backspace, settings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.DeleteBackward), afterFourth.effects)
    }

    @Test
    fun `english letters build composing with shift handling`() {
        val switched = KeyboardSession.dispatch(start(), KeyboardAction.ToggleLanguage, settings, 1000L)
        assertEquals(InputLanguage.ENGLISH, switched.state.language)
        assertEquals(LayoutMode.QWERTY, switched.state.layout)

        val lower = KeyboardSession.dispatch(switched.state, KeyboardAction.Letter('a'), settings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.SetComposing("a")), lower.effects)
        assertEquals("a", lower.state.composing)
        assertEquals("a", lower.state.candidates.first().text)

        val once = KeyboardSession.dispatch(lower.state, KeyboardAction.Shift(2000L), settings, 2000L)
        assertEquals(ShiftState.ONCE, once.state.shift)
        val upper = KeyboardSession.dispatch(once.state, KeyboardAction.Letter('b'), settings, 2100L)
        assertEquals(listOf<InputEffect>(InputEffect.SetComposing("aB")), upper.effects)
        assertEquals("aB", upper.state.composing)
        assertEquals(ShiftState.OFF, upper.state.shift)

        val spaced = KeyboardSession.dispatch(upper.state, KeyboardAction.Space, settings, 2200L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit("aB ")), spaced.effects)
        assertEquals("", spaced.state.composing)

        // 快速双击 Shift -> 大写锁定
        val firstTap = KeyboardSession.dispatch(spaced.state, KeyboardAction.Shift(3000L), settings, 3000L)
        val secondTap = KeyboardSession.dispatch(firstTap.state, KeyboardAction.Shift(3200L), settings, 3200L)
        assertEquals(ShiftState.LOCKED, secondTap.state.shift)
        val lockedLetter = KeyboardSession.dispatch(secondTap.state, KeyboardAction.Letter('c'), settings, 3300L)
        assertEquals(listOf<InputEffect>(InputEffect.SetComposing("C")), lockedLetter.effects)
        assertEquals(ShiftState.LOCKED, lockedLetter.state.shift)
        val unlock = KeyboardSession.dispatch(lockedLetter.state, KeyboardAction.Shift(4000L), settings, 4000L)
        assertEquals(ShiftState.OFF, unlock.state.shift)
    }

    @Test
    fun `english qwerty offers prefix suggestions and correction candidates`() {
        val english = KeyboardSession.dispatch(start(), KeyboardAction.ToggleLanguage, settings, 1000L).state
        val typedHel = type(english, "hel")
        assertEquals("hel", typedHel.state.composing)
        assertEquals("hel", typedHel.state.candidates.first().text)
        assertTrue(typedHel.state.candidates.any { it.text == "hello" })
        assertEquals("", typedHel.state.displayPinyin)

        val typedTeh = type(english, "teh")
        val theIndex = typedTeh.state.candidates.indexOfFirst { it.text == "the" }
        assertTrue(theIndex > 0, "expected typo correction candidate, got ${typedTeh.state.candidates}")
        val corrected = KeyboardSession.dispatch(
            typedTeh.state,
            KeyboardAction.SelectCandidate(theIndex),
            settings,
            1000L,
        )
        assertEquals(listOf<InputEffect>(InputEffect.Commit("the")), corrected.effects)
        assertEquals("", corrected.state.composing)
    }

    @Test
    fun `english composing commits on space with trailing space and on enter with editor action`() {
        val english = KeyboardSession.dispatch(start(), KeyboardAction.ToggleLanguage, settings, 1000L).state
        val typed = type(english, "hel")
        val spaced = KeyboardSession.dispatch(typed.state, KeyboardAction.Space, settings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit("hel ")), spaced.effects)
        assertEquals("", spaced.state.composing)

        val entered = KeyboardSession.dispatch(typed.state, KeyboardAction.Enter, settings, 1000L)
        assertEquals(
            listOf<InputEffect>(InputEffect.Commit("hel"), InputEffect.EditorEnter),
            entered.effects,
        )
        assertEquals("", entered.state.composing)

        val back = KeyboardSession.dispatch(typed.state, KeyboardAction.Backspace, settings, 1000L)
        assertEquals("he", back.state.composing)
        assertEquals(listOf<InputEffect>(InputEffect.SetComposing("he")), back.effects)
    }

    @Test
    fun `english uppercase suggestions keep capitalization`() {
        val english = KeyboardSession.dispatch(start(), KeyboardAction.ToggleLanguage, settings, 1000L).state
        val shifted = KeyboardSession.dispatch(english, KeyboardAction.Shift(1000L), settings, 1000L).state
        var typed = type(shifted, "hel")
        assertTrue(typed.state.candidates.any { it.text == "Hello" })
        assertTrue(typed.state.candidates.none { it.text == "hello" })
    }

    @Test
    fun `slow double shift turns shift off`() {
        val switched = KeyboardSession.dispatch(start(), KeyboardAction.ToggleLanguage, settings, 1000L)
        val firstTap = KeyboardSession.dispatch(switched.state, KeyboardAction.Shift(1000L), settings, 1000L)
        val secondTap = KeyboardSession.dispatch(firstTap.state, KeyboardAction.Shift(1500L), settings, 1500L)
        assertEquals(ShiftState.OFF, secondTap.state.shift)
    }

    @Test
    fun `shift is ignored in chinese`() {
        val transition = KeyboardSession.dispatch(start(), KeyboardAction.Shift(1000L), settings, 1000L)
        assertEquals(ShiftState.OFF, transition.state.shift)
        assertTrue(transition.effects.isEmpty())
    }

    @Test
    fun `toggle layout switches to nine key and persists`() {
        val typed = type(start(), "ni")
        val result = KeyboardSession.dispatch(typed.state, KeyboardAction.ToggleLayout, settings, 1000L)
        assertEquals(LayoutMode.NINE_KEY, result.state.layout)
        assertEquals(InputLanguage.CHINESE, result.state.language)
        assertEquals("", result.state.composing)
        assertTrue(InputEffect.Commit("你") in result.effects)
        assertTrue(InputEffect.PersistLayout(LayoutMode.NINE_KEY) in result.effects)
    }

    @Test
    fun `nine key typing produces candidates and digit one commits comma`() {
        val nine = start(settings.copy(layoutMode = LayoutMode.NINE_KEY))
        assertEquals(LayoutMode.NINE_KEY, nine.layout)

        val first = KeyboardSession.dispatch(nine, KeyboardAction.T9('6'), settings.copy(layoutMode = LayoutMode.NINE_KEY), 1000L)
        assertEquals("6", first.state.composing)
        val second = KeyboardSession.dispatch(first.state, KeyboardAction.T9('4'), settings.copy(layoutMode = LayoutMode.NINE_KEY), 1000L)
        assertEquals("64", second.state.composing)
        assertTrue(second.state.candidates.isNotEmpty())
        assertTrue(second.state.displayPinyin.isNotEmpty())

        val comma = KeyboardSession.dispatch(second.state, KeyboardAction.T9('1'), settings.copy(layoutMode = LayoutMode.NINE_KEY), 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit("，")), comma.effects)
    }

    @Test
    fun `switching to english on nine key keeps layout`() {
        val nineSettings = settings.copy(layoutMode = LayoutMode.NINE_KEY)
        val nine = start(nineSettings)
        val typed = KeyboardSession.dispatch(nine, KeyboardAction.T9('6'), nineSettings, 1000L).state
        val switched = KeyboardSession.dispatch(typed, KeyboardAction.ToggleLanguage, nineSettings, 1000L)
        assertEquals(InputLanguage.ENGLISH, switched.state.language)
        assertEquals(LayoutMode.NINE_KEY, switched.state.layout)
        assertEquals("", switched.state.composing)
        assertFalse(InputEffect.PersistLayout(LayoutMode.QWERTY) in switched.effects)
    }

    @Test
    fun `switching to nine key from english keeps english`() {
        val switched = KeyboardSession.dispatch(start(), KeyboardAction.ToggleLanguage, settings, 1000L).state
        assertEquals(InputLanguage.ENGLISH, switched.language)
        val toNine = KeyboardSession.dispatch(switched, KeyboardAction.ToggleLayout, settings, 1000L)
        assertEquals(LayoutMode.NINE_KEY, toNine.state.layout)
        assertEquals(InputLanguage.ENGLISH, toNine.state.language)
        assertTrue(InputEffect.PersistLayout(LayoutMode.NINE_KEY) in toNine.effects)
    }

    @Test
    fun `english nine key t9 produces word candidates and space commits the top word`() {
        val nineSettings = settings.copy(layoutMode = LayoutMode.NINE_KEY)
        val englishNine = KeyboardSession.dispatch(
            start(nineSettings),
            KeyboardAction.ToggleLanguage,
            nineSettings,
            1000L,
        ).state
        var state = englishNine
        var last = Transition(state)
        for (digit in "43556") {
            last = KeyboardSession.dispatch(state, KeyboardAction.T9(digit), nineSettings, 1000L)
            state = last.state
        }
        assertEquals("43556", state.composing)
        assertEquals("43556", state.displayPinyin)
        assertEquals("hello", state.candidates.first().text)
        assertEquals(listOf<InputEffect>(InputEffect.SetComposing("43556")), last.effects)

        val back = KeyboardSession.dispatch(state, KeyboardAction.Backspace, nineSettings, 1000L)
        assertEquals("4355", back.state.composing)
        assertTrue(back.state.candidates.isNotEmpty())

        val committed = KeyboardSession.dispatch(state, KeyboardAction.Space, nineSettings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit("hello ")), committed.effects)
        assertEquals("", committed.state.composing)
        assertTrue(committed.state.candidates.isEmpty())
    }

    @Test
    fun `english nine key digit one commits comma`() {
        val nineSettings = settings.copy(layoutMode = LayoutMode.NINE_KEY)
        val englishNine = KeyboardSession.dispatch(
            start(nineSettings),
            KeyboardAction.ToggleLanguage,
            nineSettings,
            1000L,
        ).state
        val comma = KeyboardSession.dispatch(englishNine, KeyboardAction.T9('1'), nineSettings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit(",")), comma.effects)
    }

    @Test
    fun `opening symbols commits pending composing`() {
        val typed = type(start(), "ni")
        val opened = KeyboardSession.dispatch(typed.state, KeyboardAction.OpenSymbols, settings, 1000L)
        assertEquals(KeyboardPage.SYMBOLS, opened.state.page)
        assertEquals("", opened.state.composing)
        assertEquals(
            listOf<InputEffect>(
                InputEffect.Commit("你"),
                InputEffect.RememberWord("ni", "你"),
            ),
            opened.effects,
        )

        val symbol = KeyboardSession.dispatch(opened.state, KeyboardAction.Symbol("！"), settings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit("！")), symbol.effects)

        val back = KeyboardSession.dispatch(symbol.state, KeyboardAction.BackToLetters, settings, 1000L)
        assertEquals(KeyboardPage.LETTERS, back.state.page)
    }

    @Test
    fun `emoji commits directly and backspace on symbol page deletes text`() {
        val emoji = KeyboardSession.dispatch(start(), KeyboardAction.OpenEmoji, settings, 1000L)
        assertEquals(KeyboardPage.EMOJI, emoji.state.page)
        val commit = KeyboardSession.dispatch(emoji.state, KeyboardAction.Emoji("😀"), settings, 1000L)
        assertEquals(
            listOf<InputEffect>(InputEffect.Commit("😀"), InputEffect.RememberEmoji("😀")),
            commit.effects,
        )
        val del = KeyboardSession.dispatch(commit.state, KeyboardAction.Backspace, settings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.DeleteBackward), del.effects)
    }

    @Test
    fun `apply settings recomputes candidates with new limit`() {
        val typed = type(start(), "shi")
        assertTrue(typed.state.candidates.size > 3)
        val applied = KeyboardSession.applySettings(typed.state, settings.copy(candidateCount = 3))
        assertEquals(3, applied.state.candidates.size)
    }

    @Test
    fun `apply settings commits pending before layout change`() {
        val typed = type(start(), "ni")
        val applied = KeyboardSession.applySettings(typed.state, settings.copy(layoutMode = LayoutMode.NINE_KEY))
        assertEquals(LayoutMode.NINE_KEY, applied.state.layout)
        assertEquals("", applied.state.composing)
        assertEquals(
            listOf<InputEffect>(
                InputEffect.Commit("你"),
                InputEffect.RememberWord("ni", "你"),
            ),
            applied.effects,
        )
    }

    @Test
    fun `apply settings with same layout keeps state stable`() {
        val state = type(start(), "ni").state
        val applied = KeyboardSession.applySettings(state, settings)
        assertFalse(applied.effects.isNotEmpty())
        assertEquals("ni", applied.state.composing)
    }

    @Test
    fun `invalid candidate index is ignored`() {
        val typed = type(start(), "ni")
        val result = KeyboardSession.dispatch(typed.state, KeyboardAction.SelectCandidate(9), settings, 1000L)
        assertEquals(typed.state, result.state)
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun `space can commit raw pinyin when configured`() {
        val rawSettings = settings.copy(spaceBehavior = SpaceBehavior.COMMIT_RAW)
        val typed = type(start(rawSettings), "nihao", rawSettings)
        val result = KeyboardSession.dispatch(typed.state, KeyboardAction.Space, rawSettings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit("nihao")), result.effects)
        assertEquals("", result.state.composing)
    }

    @Test
    fun `space behavior does not affect plain space when idle`() {
        val rawSettings = settings.copy(spaceBehavior = SpaceBehavior.COMMIT_RAW)
        val result = KeyboardSession.dispatch(start(rawSettings), KeyboardAction.Space, rawSettings, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.Commit(" ")), result.effects)
    }

    @Test
    fun `space raw on t9 commits displayed pinyin`() {
        val nine = settings.copy(layoutMode = LayoutMode.NINE_KEY, spaceBehavior = SpaceBehavior.COMMIT_RAW)
        val first = KeyboardSession.dispatch(start(nine), KeyboardAction.T9('6'), nine, 1000L).state
        val second = KeyboardSession.dispatch(first, KeyboardAction.T9('4'), nine, 1000L).state
        val result = KeyboardSession.dispatch(second, KeyboardAction.Space, nine, 1000L)
        val text = (result.effects.single() as InputEffect.Commit).text
        assertTrue(text.isNotEmpty() && text.all { it in 'a'..'z' }, "expected pinyin, got $text")
        assertEquals("", result.state.composing)
    }

    @Test
    fun `enter can commit candidate and break line when configured`() {
        val lineBreak = settings.copy(enterBehavior = EnterBehavior.LINE_BREAK)
        val typed = type(start(lineBreak), "ni", lineBreak)
        val result = KeyboardSession.dispatch(typed.state, KeyboardAction.Enter, lineBreak, 1000L)
        assertEquals(
            listOf<InputEffect>(
                InputEffect.Commit("你"),
                InputEffect.RememberWord("ni", "你"),
                InputEffect.EditorEnter,
            ),
            result.effects,
        )
        assertEquals("", result.state.composing)
    }

    @Test
    fun `enter line break without composing only breaks line`() {
        val lineBreak = settings.copy(enterBehavior = EnterBehavior.LINE_BREAK)
        val result = KeyboardSession.dispatch(start(lineBreak), KeyboardAction.Enter, lineBreak, 1000L)
        assertEquals(listOf<InputEffect>(InputEffect.EditorEnter), result.effects)
    }

    @Test
    fun `candidate bar expands and collapses extra candidates`() {
        val typed = type(start(), "shi")
        assertEquals(5, typed.state.candidates.size)
        assertTrue(typed.state.hasMoreCandidates)
        assertFalse(typed.state.candidateExpanded)

        val expanded = KeyboardSession.dispatch(
            typed.state,
            KeyboardAction.ToggleCandidateExpand,
            settings,
            1000L,
        )
        assertTrue(expanded.state.candidateExpanded)
        assertTrue(expanded.state.candidates.size > typed.state.candidates.size)
        assertEquals(typed.state.candidates, expanded.state.candidates.take(5))

        val collapsed = KeyboardSession.dispatch(
            expanded.state,
            KeyboardAction.ToggleCandidateExpand,
            settings,
            1000L,
        )
        assertFalse(collapsed.state.candidateExpanded)
        assertEquals(typed.state.candidates, collapsed.state.candidates)
    }

    @Test
    fun `typing collapses expanded candidates and toggle is ignored when idle`() {
        val typed = type(start(), "shi")
        val expanded = KeyboardSession.dispatch(
            typed.state,
            KeyboardAction.ToggleCandidateExpand,
            settings,
            1000L,
        ).state
        assertTrue(expanded.candidateExpanded)
        val next = KeyboardSession.dispatch(expanded, KeyboardAction.Letter('i'), settings, 1000L)
        assertFalse(next.state.candidateExpanded)
        assertEquals(
            type(start(), "shii").state.candidates,
            next.state.candidates,
        )

        val idle = KeyboardSession.dispatch(start(), KeyboardAction.ToggleCandidateExpand, settings, 1000L)
        assertFalse(idle.state.candidateExpanded)
        assertTrue(idle.effects.isEmpty())
    }

    @Test
    fun `user lexicon update re-ranks composing candidates`() {
        val typed = type(start(), "ni")
        val applied = KeyboardSession.applyUserLexicon(
            typed.state,
            listOf(UserWord("ni", "泥", frequency = 50, lastUsedAt = 1L)),
            settings,
        )
        assertEquals("泥", applied.state.candidates.first().text)
        assertEquals(typed.state.composing, applied.state.composing)
        assertTrue(applied.state.userWords.isNotEmpty())
    }

    @Test
    fun `initial state carries user lexicon`() {
        val words = listOf(UserWord("nihao", "泥壕", frequency = 3, lastUsedAt = 2L))
        val state = KeyboardSession.initial(settings, words)
        assertEquals(words, state.userWords)
    }

    @Test
    fun `opening clipboard commits pending candidate and shows clipboard page`() {
        val typed = type(start(), "ni")
        val opened = KeyboardSession.dispatch(typed.state, KeyboardAction.OpenClipboard, settings, 1000L)
        assertEquals(KeyboardPage.CLIPBOARD, opened.state.page)
        assertEquals("", opened.state.composing)
        assertTrue(InputEffect.Commit("你") in opened.effects)
    }

    @Test
    fun `pasting clipboard entry commits text and returns to letters`() {
        val opened = KeyboardSession.dispatch(start(), KeyboardAction.OpenClipboard, settings, 1000L)
        val pasted = KeyboardSession.dispatch(opened.state, KeyboardAction.PasteClipboard("复制的文本"), settings, 1000L)
        assertEquals(KeyboardPage.LETTERS, pasted.state.page)
        assertEquals(listOf<InputEffect>(InputEffect.Commit("复制的文本")), pasted.effects)
        val ignored = KeyboardSession.dispatch(opened.state, KeyboardAction.PasteClipboard(""), settings, 1000L)
        assertEquals(KeyboardPage.CLIPBOARD, ignored.state.page)
        assertTrue(ignored.effects.isEmpty())
    }
}
