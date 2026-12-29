# Changelog

All notable changes to Keyboard will be documented in this file.

The format is based on Keep a Changelog.

## [Unreleased]

### Added

- 用户词频记忆与自造词：新增 `UserLexicon` 与 `UserLexiconRepository`，记录上屏中文候选的拼音、词频与最近使用时间，候选按词频加权并支持自造词，仅存本机。
- 9 键英文输入：英文状态下 9 键数字 2-9 按 T9 匹配内置英文词表，数字 1 输入逗号，空格上屏首选词并补空格；9 键与 26 键切换保持当前语言。
- 英文 26 键联想与拼写纠错：英文改为组合输入，候选栏首位保留原文，随后给出前缀补全与单次编辑 / 相邻换位纠错候选，按输入大小写风格还原；空格上屏并补空格，回车先上屏再执行编辑器动作。
- 候选词栏滑动分页与更多候选：候选按每页 5 个分页横滑并显示页码圆点，候选较多时显示「更多」展开至最多 30 个，可「收起」还原，继续输入或上屏自动收起。
- Emoji 分类、最近使用与肤色变体：新增离线 `EmojiCatalog`（6 个分类加「最近」页）与 `EmojiRepository`，最近使用去重保留 24 条，手势 / 人物表情支持 5 档肤色循环切换并本地持久化。
- 本机剪贴板历史：新增 `ClipboardHistory` 与 `ClipboardHistoryRepository`，最多保留 30 条、单条 5000 字，候选栏新增剪贴板入口，支持点击粘贴、单条删除与清空；输入法服务监听系统剪贴板变更并本地保存。
- 横屏 / 平板 / 折叠屏自适应布局：新增纯函数 `KeyboardLayoutMetrics`，按可用宽高划分窄屏 / 竖屏 / 横屏 / 宽屏四档，动态调整键行、候选栏、Emoji 行与剪贴板列表高度，宽屏内容居中限宽。
- 键盘按键气泡放大预览（key preview popup）：按下字母 / 符号 / 标点键帽时，在键帽上方以弹簧动画弹出放大字符气泡，松手即收起；物理键帽按压缩放改用统一弹簧与背景色过渡。
- 通用 ColorOS 风格交互组件（`ui/components/KeyboardInteractions.kt`）：按压回弹 `pressBounce` / `PressableSurface`、列表错峰入场 `StaggerReveal`、统一卡片 `SurfaceCard`（22dp 圆角 + 1dp 发丝描边）、圆形图标按钮 `RoundIconButton`，以及轻量触感 `KeyboardHaptics`（轻点 `CLOCK_TICK` / 确认 `CONFIRM` / 长按 `LONG_PRESS`）。
- 动效令牌 `KeyboardMotion`：统一 160 / 260 / 380ms 时长、标准与强调缓动曲线，以及按压 / 弹跳 / 收敛 / 键帽 / 气泡预览弹簧参数。
- 冷启动窗口底色资源 `res/values/colors.xml` 与 `res/values-night/colors.xml`，通过主题 `android:windowBackground` 绑定，深浅色下避免启动白闪。
- 输入习惯设置：空格键行为（上屏首选 / 上屏拼音）与回车键行为（仅上屏 / 上屏并换行），状态机按配置提交候选、原始拼音或追加换行。
- 输入反馈细项设置：震动强度（轻 / 中 / 强，对应 `VibrationEffect` 振幅）与按键音音量（低 / 中 / 高，对应 `ToneGenerator` 音量，切档时重建）。
- 本地词库扩充：多音字次读音、常用姓名与省市地名词、多音字词组、节日与应用词汇；新增简拼（声母首字母）候选，输入 2 个字母起可匹配（如 `nh` → 你好、`wsm` → 为什么）；合并重复的 `chengshi` 词条为「城市 诚实」。
- 长按操作：26 键顶行字母长按输入数字 1-0，其余字母长按输入常用符号；长按逗号 / 句号（及 9 键数字 1）展开符号面板，带长按触感反馈。

### Changed

- 设置页 9 键布局说明文案更新为支持中文拼音与英文 T9 输入，切换英文不再自动回到 26 键。
- 界面视觉升级为 ColorOS 风格：浅色底 `#E3E4E6`、深色底 `#1E1E20`，白色 / 深灰卡片与强调橙 `#FE8B28`（深色 `#FF9A45`）配色层次；去阴影改用 tonal 底色 + 发丝描边，圆角卡片 22dp、胶囊 999、分段 14dp、键帽 10dp。
- 主页：标题与设置图标按钮、状态卡、步骤卡、试用卡、隐私卡错峰上浮入场；状态胶囊颜色渐变与设置圆按钮按压回弹；试用输入框聚焦时描边渐变为强调橙；清空与操作按钮统一为可按压胶囊。
- 设置页：返回按钮改为圆角图标按钮；主题 / 布局 / 候选数量分段选项选中渐变为强调橙并带按压缩放与选中触感；开关使用统一配色并在切换时触感确认；主页与设置页之间增加推入淡入的页面转场。
- 键盘：候选栏首选候选 accentSoft 胶囊高亮、候选与设置 / Emoji 图标按钮添加按压回弹；26 键 / 9 键 / 符号 / Emoji 页面切换使用淡入淡出过渡；补充空格、Shift、退格、回车、返回及符号 / 表情切换键的无障碍 `contentDescription` 与 `Role.Button` 语义。
- 应用名称与用户可见文案统一为「输入法」，去掉「ZenKit 输入法」前缀（内部包名与主题标识保留）。
- 启动图标接入 ZenKit v2 图标包 `keyboard` 正式资产（石板蓝 #5D6B84，圆角键盘机身 + 三行镂空按键与空格键）：432×432 自适应前景 / 背景 PNG（`mipmap-xxxhdpi`）、五档密度 `ic_launcher.png` / `ic_launcher_round.png` 兜底与 `mipmap-anydpi-v26` 自适应配置，移除原有占位矢量 drawable；图标包未提供 monochrome 单色层，未接入 API 33+ 主题图标。

### Fixed

- 设备存在硬件键盘（如模拟器、外接键盘）时点击输入框后软键盘不弹出：`KeyboardImeService` 覆写 `onEvaluateInputViewShown` / `onShowInputRequested`，始终允许显示屏上软键盘。
- 首次弹出软键盘时崩溃（`ViewTreeLifecycleOwner not found from android.widget.LinearLayout{... #android:id/parentPanel}`）：在 `onCreateInputView` 为输入法窗口 decorView 同步挂载 Lifecycle / ViewModelStore / SavedStateRegistry 所有者。
- 主页读取输入法状态在 targetSdk 34+ 触发 `SecurityException`（受限设置 `enabled_input_methods`）：改用 `InputMethodManager` 公开接口，并兼容三种 IME service id 写法。

## [0.0.1] - 2026-12-29

### 变更

- 套件统一发布：版本号统一为 `0.0.1`（`VERSION_NAME=0.0.1`，`VERSION_CODE=1`），与 ZenKit 其余 App 对齐。
- 包名 / `applicationId` 未改动，功能与代码逻辑无变更。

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
