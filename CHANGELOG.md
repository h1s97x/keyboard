# Changelog

All notable changes to ZenKit Keyboard will be documented in this file.

The format is based on Keep a Changelog.

## [Unreleased]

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
