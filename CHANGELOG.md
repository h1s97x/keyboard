# Changelog

All notable changes to ZenKit Keyboard will be documented in this file.

The format is based on Keep a Changelog.

## [Unreleased]

### Changed

- 启动图标接入 ZenKit v2 图标包 `keyboard` 正式资产（石板蓝 #5D6B84，圆角键盘机身 + 三行镂空按键与空格键）：432×432 自适应前景 / 背景 PNG（`mipmap-xxxhdpi`）、五档密度 `ic_launcher.png` / `ic_launcher_round.png` 兜底与 `mipmap-anydpi-v26` 自适应配置，移除原有占位矢量 drawable；图标包未提供 monochrome 单色层，未接入 API 33+ 主题图标。

### Fixed

- 设备存在硬件键盘（如模拟器、外接键盘）时点击输入框后软键盘不弹出：`KeyboardImeService` 覆写 `onEvaluateInputViewShown` / `onShowInputRequested`，始终允许显示屏上软键盘。
- 首次弹出软键盘时崩溃（`ViewTreeLifecycleOwner not found from android.widget.LinearLayout{... #android:id/parentPanel}`）：在 `onCreateInputView` 为输入法窗口 decorView 同步挂载 Lifecycle / ViewModelStore / SavedStateRegistry 所有者。
- 主页读取输入法状态在 targetSdk 34+ 触发 `SecurityException`（受限设置 `enabled_input_methods`）：改用 `InputMethodManager` 公开接口，并兼容三种 IME service id 写法。

## [0.1.0] - 2026-12-29

### Added

- Repository scaffold for Android-native ZenKit Keyboard (Kotlin 2.4.21, AGP 9.4.1, Gradle 9.8.2, Compose, Material 3, `zenkit-common` via `-PzenkitCommonPath`).
- Pure Kotlin domain: keyboard models (`ThemeMode`, `LayoutMode`, `InputLanguage`, `KeyboardPage`, `ShiftState`, `KeyboardSettings`, `Candidate`), built-in offline `PinyinDictionary`, `PinyinEngine` (full pinyin, prefix completion, syllable segmentation, T9 digit codes) and `KeyboardSession` state machine with `InputEffect` output.
- Unit tests for pinyin engine (26-key and 9-key candidates), keyboard session behaviors (composing, candidates, shift, layout/language switching, symbols/emoji, settings sync) and settings codec/repository.
- Data layer: `KeyValueStore` / `SharedPreferencesStore`, versioned corruption-tolerant `KeyboardSettingsCodec`, `KeyboardSettingsRepository` (`StateFlow` + persistence).
- IME: `KeyboardImeService` (`InputMethodService` hosting a `ComposeView` with lifecycle/saved-state/view-model owners) and `KeyboardBoard` with 26-key QWERTY, 9-key T9, symbol page, emoji page, candidate bar, layout switch and settings entry.
- App UI: home screen with IME enabled/default status, quick enable/default actions, usage steps, try-it input field and privacy note; settings screen for theme, layout, vibration, key sound and candidate count; light/dark palettes with press scale/color animations; Canvas-drawn glyphs.
- Offline-only manifest: `VIBRATE` permission only, no `INTERNET` permission; self-drawn placeholder launcher icon (no keyboard asset in ZenKit icon packs).
- Project documentation: README (including open-source reference notes), TODO, Apache-2.0 LICENSE.
