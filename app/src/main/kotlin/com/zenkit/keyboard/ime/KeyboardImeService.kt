package com.zenkit.keyboard.ime

import android.content.ClipboardManager
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.zenkit.keyboard.KeyboardApplication
import com.zenkit.keyboard.MainActivity
import com.zenkit.keyboard.domain.InputEffect
import com.zenkit.keyboard.domain.KeySoundVolume
import com.zenkit.keyboard.domain.KeyboardAction
import com.zenkit.keyboard.domain.KeyboardSession
import com.zenkit.keyboard.domain.KeyboardState
import com.zenkit.keyboard.domain.ThemeMode
import com.zenkit.keyboard.domain.VibrationStrength
import com.zenkit.keyboard.domain.Transition
import com.zenkit.keyboard.ui.theme.KeyboardTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class KeyboardImeService : InputMethodService(),
    LifecycleOwner,
    SavedStateRegistryOwner,
    ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry

    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val vmStore = ViewModelStore()
    override val viewModelStore: ViewModelStore get() = vmStore

    private val container get() = (application as KeyboardApplication).container
    private val settingsRepository get() = container.settingsRepository
    private val userLexiconRepository get() = container.userLexiconRepository
    private val emojiRepository get() = container.emojiRepository
    private val clipboardHistoryRepository get() = container.clipboardHistoryRepository
    private val clipboardManager: ClipboardManager? by lazy {
        getSystemService(CLIPBOARD_SERVICE) as? ClipboardManager
    }
    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener { captureClipboard() }

    private var sessionState by mutableStateOf<KeyboardState?>(null)
    private var composeViewRef: ComposeView? = null
    private var serviceScope: CoroutineScope? = null
    private var toneGenerator: ToneGenerator? = null
    private var toneGeneratorVolume: Int = -1

    private val currentState: KeyboardState
        get() = sessionState ?: KeyboardSession.initial(
            settingsRepository.settings.value,
            userLexiconRepository.words.value,
        ).also {
            sessionState = it
        }

    override fun onCreate() {
        savedStateRegistryController.performRestore(null)
        super.onCreate()
        clipboardManager?.addPrimaryClipChangedListener(clipboardListener)
        captureClipboard()
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).also { scope ->
            scope.launch {
                settingsRepository.settings.collect { settings ->
                    applyTransition(KeyboardSession.applySettings(currentState, settings))
                }
            }
            scope.launch {
                userLexiconRepository.words.collect { words ->
                    applyTransition(
                        KeyboardSession.applyUserLexicon(
                            currentState,
                            words,
                            settingsRepository.settings.value,
                        ),
                    )
                }
            }
        }
    }

    override fun onCreateInputView(): View {
        // ComposeView 在 onAttachedToWindow 时会从父视图（InputMethod 窗口根布局）向上查找
        // ViewTreeLifecycleOwner 来创建 Recomposer；只挂在 ComposeView 自身不够，
        // 需要把三个 owner 同时挂到窗口 decorView 上，否则首次弹出会抛 IllegalStateException。
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }
        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@KeyboardImeService)
            setViewTreeViewModelStoreOwner(this@KeyboardImeService)
            setViewTreeSavedStateRegistryOwner(this@KeyboardImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool)
            setContent {
                val settings by settingsRepository.settings.collectAsState()
                val recentEmojis by emojiRepository.recent.collectAsState()
                val emojiSkinTone by emojiRepository.skinTone.collectAsState()
                val clipboardEntries by clipboardHistoryRepository.entries.collectAsState()
                val darkTheme = when (settings.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
                KeyboardTheme(darkTheme = darkTheme) {
                    val state = sessionState ?: KeyboardSession.initial(settings, userLexiconRepository.words.value)
                    KeyboardBoard(
                        state = state,
                        onAction = ::onAction,
                        onOpenSettings = ::openSettings,
                        recentEmojis = recentEmojis,
                        skinToneIndex = emojiSkinTone,
                        onCycleSkinTone = { emojiRepository.cycleSkinTone() },
                        clipboardEntries = clipboardEntries,
                        onDeleteClipboardEntry = { clipboardHistoryRepository.removeAt(it) },
                        onClearClipboard = { clipboardHistoryRepository.clear() },
                    )
                }
            }
        }
        composeViewRef = composeView
        return composeView
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        // 新输入会话从干净状态开始，避免遗留组合串
        sessionState = KeyboardSession.initial(
            settingsRepository.settings.value,
            userLexiconRepository.words.value,
        )
        captureClipboard()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        // 收起键盘前把未上屏的拼音/首选词提交，避免输入丢失
        if (currentState.composing.isNotEmpty()) {
            applyTransition(
                KeyboardSession.dispatch(
                    state = currentState,
                    action = KeyboardAction.Space,
                    settings = settingsRepository.settings.value,
                    nowMillis = System.currentTimeMillis(),
                ),
            )
        }
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        super.onFinishInputView(finishingInput)
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    // 系统默认实现在「设备带硬件键盘（模拟器/外接键盘）且未开启在硬件键盘下显示」时会判定不显示软键盘，
    // 导致点输入框后请求被拒（ImeTracker: onFailed at PHASE_IME_ON_SHOW_SOFT_INPUT_TRUE）。
    // 本输入法只提供屏上软键盘，因此始终允许显示。
    override fun onEvaluateInputViewShown(): Boolean = true

    override fun onShowInputRequested(flags: Int, configChange: Boolean): Boolean {
        if (!onEvaluateInputViewShown()) return false
        // 非全屏模式（onEvaluateFullscreenMode 恒为 false），跳过 super 的硬件键盘隐藏判断。
        return true
    }

    override fun onDestroy() {
        clipboardManager?.removePrimaryClipChangedListener(clipboardListener)
        serviceScope?.cancel()
        serviceScope = null
        composeViewRef = null
        runCatching { toneGenerator?.release() }
        toneGenerator = null
        toneGeneratorVolume = -1
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        vmStore.clear()
        super.onDestroy()
    }

    private fun onAction(action: KeyboardAction) {
        if (action == KeyboardAction.OpenClipboard) captureClipboard()
        val settings = settingsRepository.settings.value
        performFeedback(
            vibrate = settings.vibrateOnKey,
            sound = settings.soundOnKey,
            strength = settings.vibrationStrength,
            volume = settings.soundVolume,
        )
        val transition = KeyboardSession.dispatch(
            state = currentState,
            action = action,
            settings = settings,
            nowMillis = System.currentTimeMillis(),
        )
        applyTransition(transition)
    }

    private fun applyTransition(transition: Transition) {
        sessionState = transition.state
        for (effect in transition.effects) {
            execute(effect)
        }
    }

    private fun execute(effect: InputEffect) {
        when (effect) {
            is InputEffect.Commit -> currentInputConnection?.commitText(effect.text, 1)
            is InputEffect.SetComposing -> currentInputConnection?.setComposingText(effect.text, 1)
            InputEffect.FinishComposing -> currentInputConnection?.setComposingText("", 1)
            InputEffect.DeleteBackward -> deleteOneCharacter()
            InputEffect.EditorEnter -> performEnter()
            is InputEffect.PersistLayout -> settingsRepository.updateLayout(effect.layout)
            is InputEffect.RememberWord -> userLexiconRepository.record(
                effect.pinyin,
                effect.word,
                System.currentTimeMillis(),
            )
            is InputEffect.RememberEmoji -> emojiRepository.record(effect.emoji)
        }
    }

    private fun deleteOneCharacter() {
        val connection = currentInputConnection ?: return
        if (!connection.deleteSurroundingTextInCodePoints(1, 0)) {
            connection.deleteSurroundingText(1, 0)
        }
    }

    private fun performEnter() {
        val connection = currentInputConnection ?: return
        val info = currentInputEditorInfo
        if (info == null) {
            connection.commitText("\n", 1)
            return
        }
        val actionId = info.imeOptions and EditorInfo.IME_MASK_ACTION
        val noEnterAction = info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0
        if (actionId != EditorInfo.IME_ACTION_NONE &&
            actionId != EditorInfo.IME_ACTION_UNSPECIFIED &&
            !noEnterAction
        ) {
            connection.performEditorAction(actionId)
        } else {
            connection.commitText("\n", 1)
        }
    }

    private fun performFeedback(
        vibrate: Boolean,
        sound: Boolean,
        strength: VibrationStrength,
        volume: KeySoundVolume,
    ) {
        if (vibrate) vibrateOnce(strength)
        if (sound) playKeySound(volume)
    }

    private fun vibrateOnce(strength: VibrationStrength) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            runCatching {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(VIBRATE_DURATION_MS, strength.amplitude),
                )
            }
        }
    }

    private fun playKeySound(volume: KeySoundVolume) {
        val level = volume.toneVolume
        // ToneGenerator 的输出音量在构造时固定，档位变化时重建
        if (toneGenerator != null && toneGeneratorVolume != level) {
            runCatching { toneGenerator?.release() }
            toneGenerator = null
        }
        val tone = toneGenerator ?: runCatching {
            ToneGenerator(AudioManager.STREAM_SYSTEM, level)
        }.getOrNull()?.also {
            toneGenerator = it
            toneGeneratorVolume = level
        }
        val started = runCatching {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP, KEY_SOUND_DURATION_MS) ?: false
        }.getOrDefault(false)
        if (!started) {
            // 部分设备 ToneGenerator 不可用时退回系统点击音
            (composeViewRef ?: window?.window?.decorView)?.playSoundEffect(android.view.SoundEffectConstants.CLICK)
        }
    }

    private fun captureClipboard() {
        val manager = clipboardManager ?: return
        runCatching {
            val clip = manager.primaryClip ?: return@runCatching
            if (clip.itemCount <= 0) return@runCatching
            val text = clip.getItemAt(0).text?.toString() ?: return@runCatching
            if (text.isBlank()) return@runCatching
            clipboardHistoryRepository.record(text, System.currentTimeMillis())
        }
    }

    private fun openSettings() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(MainActivity.EXTRA_OPEN_SETTINGS, true)
        }
        runCatching { startActivity(intent) }
    }

    private companion object {
        const val VIBRATE_DURATION_MS = 18L
        const val KEY_SOUND_DURATION_MS = 40
    }
}
