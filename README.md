# ZenKit 输入法（ZenKit Keyboard）

面向国内使用习惯的 Android 原生离线拼音输入法，全简体中文界面，无 GMS、无广告、不申请网络权限、无统计，是 ZenKit 中文化工具套件的一员。

当前版本：`0.1.0`（MVP）。

## 功能

- 标准 `InputMethodService` 软键盘：26 键拼音键盘与 9 键（T9）布局，可在键盘候选栏或设置页切换
- 本地拼音候选词：内置离线词库（音节表 + 多字词表），支持全拼、前缀补全、音节切分组合与 9 键数字编码匹配，不联网
- 候选词栏：显示拼音提示、横滑候选词、首选高亮，点候选上屏；空格上屏首选，回车提交首选（无组合时执行编辑器动作或换行）
- 中文 / 英文切换：英文直接上屏；Shift 单击大写一次、350ms 内双击锁定大写、再点取消；中文状态下 Shift 不生效
- 大小写、退格、回车、空格、中英文标点；9 键下 `1` 输入「，」、`0` 为空格
- 数字与符号页（5 行符号 + 控制行）、常用 Emoji 页（32 个常用表情 + 控制行）
- 设置页：主题（跟随系统 / 浅色 / 深色）、键盘布局（26 键 / 9 键）、按键震动、按键音效、候选词数量（3 / 5 / 7 / 9）
- 浅色 / 深色主题：暖橙强调色与渐变背景，沿用 ZenKit 设计规范；按键按压缩放（spring 动画）与颜色过渡反馈
- 应用主页：输入法启用状态与默认输入法状态检测（回到前台自动刷新）、去启用、设为默认、三步引导、内置试用输入框、隐私说明
- 从键盘候选栏齿轮可直接打开设置页
- 自定义 Canvas 矢量图标，不依赖扩展图标库
- 应用图标：已接入 ZenKit v2 图标包 `keyboard`（石板蓝 #5D6B84，圆角键盘机身 + 三行镂空按键与空格键）：432×432 自适应前景 / 背景 PNG（`mipmap-xxxhdpi`）+ 五档密度传统 `ic_launcher.png` / `ic_launcher_round.png` 兜底 + `mipmap-anydpi-v26` 自适应配置，Manifest 使用 `@mipmap/ic_launcher` / `@mipmap/ic_launcher_round`；图标包未提供 monochrome 单色层，未接入 API 33+ 主题图标。

## 已知限制（MVP）

- 9 键仅支持中文拼音：9 键下切换到英文会自动回到 26 键；英文状态下切到 9 键会强制切回中文
- 本地词库为轻量内置词库，只覆盖常用字词与拼写组合，不含完整大词库、模糊音、云输入与用户词频学习
- 无剪贴板、无长按符号面板、无按键气泡放大预览、无手写 / 语音
- 未适配平板分屏与横屏专用布局

## 技术栈

- Kotlin 2.4.21，AGP 9.4.1，Gradle 9.8.2，JVM 17
- Jetpack Compose + Material 3，Activity Compose，Lifecycle / StateFlow
- `minSdk 26`，`compileSdk / targetSdk 36`
- 共享 `com.zenkit:common`（通过 `-PzenkitCommonPath=...` 的 `includeBuild` 接入，本仓库未修改 `zenkit-common`）
- 纯 Kotlin 状态机（`KeyboardSession`）与拼音引擎（`PinyinEngine`），不依赖 Android 类型，便于单元测试

## 工程结构

```
app/src/main/kotlin/com/zenkit/keyboard/
├── AppContainer.kt / KeyboardApplication.kt / MainActivity.kt
├── domain/       模型、离线拼音词库、拼音引擎、键盘状态机（纯 Kotlin）
├── data/         KeyValueStore、SharedPreferences 存储、设置编解码与设置仓库
├── ime/          KeyboardImeService（InputMethodService + Compose）、KeyboardBoard 键盘界面
└── ui/           KeyboardApp、theme/ 主题配色、components/ Canvas 图标与键帽、screen/ 主页与设置页
app/src/test/java/com/zenkit/keyboard/
├── domain/       PinyinEngineTest、KeyboardSessionTest
└── data/         KeyboardSettingsCodecTest
app/src/main/res/
├── mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/  # 五档密度传统 ic_launcher.png / ic_launcher_round.png 兜底
├── mipmap-xxxhdpi/              # 432×432 自适应前景 / 背景 PNG（ic_launcher_foreground.png / ic_launcher_background.png）
└── mipmap-anydpi-v26/           # Adaptive Icon 配置（ic_launcher.xml / ic_launcher_round.xml）
```

## 构建与测试

需要本机 Android SDK（`ANDROID_HOME` 或 `local.properties`）与 JDK 17+。构建时指定独立的 Gradle 缓存目录和 `zenkit-common` 路径：

```bash
GRADLE_USER_HOME=F:/gradle ./gradlew :app:testDebugUnitTest :app:assembleDebug \
  -PzenkitCommonPath=F:/code/h1s97x/zenkit-common --offline
```

产物：`app/build/outputs/apk/debug/app-debug.apk`。

## 隐私

- `AndroidManifest.xml` 仅声明 `android.permission.VIBRATE`，**不申请 `INTERNET` 权限**
- 拼音词库内置在安装包中，输入内容与候选计算全部在本机完成
- 设置仅保存在本机 `SharedPreferences`（`keyboard_prefs`），使用版本化文本格式 `v1|theme=...`，损坏或未知版本自动回退默认值

## 图标说明

启动图标使用 ZenKit v2 图标包 `keyboard` 正式资产（石板蓝 `#5D6B84` 渐变底，圆角键盘机身 + 三行镂空按键与空格键）：

- `res/mipmap-xxxhdpi/ic_launcher_foreground.png` / `ic_launcher_background.png`：432×432 自适应前景 / 背景层，逐字节复制自 `zenkit-app-icons-v2/png/keyboard-foreground.png` 与 `keyboard-background.png`
- `res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` / `ic_launcher_round.png`：48 / 72 / 96 / 144 / 192 px 传统图标兜底，由 `zenkit-app-icons-v2/png/keyboard.png`（1024×1024）LANCZOS 缩放
- `res/mipmap-anydpi-v26/ic_launcher.xml` / `ic_launcher_round.xml`：自适应图标配置，引用 `@mipmap/ic_launcher_background` 与 `@mipmap/ic_launcher_foreground`

图标包未提供 monochrome 单色层，因此未接入 API 33+ 主题图标。

## 开源参考声明

动手前调研了以下开源 Android 输入法的结构与实现思路，**仅借鉴分层与交互设计，未复制任何代码**（其中 Fossify Keyboard、Trime 为 GPL-3.0，fcitx5-android 为 LGPL-2.1，均与本项目 Apache-2.0 不兼容）：

- [FossifyOrg/Keyboard](https://github.com/FossifyOrg/Keyboard)（GPL-3.0）：单一 IME 服务 + 独立键盘视图与设置存储、离线无网络权限、布局与视图分离
- AOSP LatinIME（GitHub 镜像 `aosp-mirror/platform_packages_inputmethods_LatinIME` 访问返回 404，未取到源码；仅参考公开已知结构）：InputMethodService、输入会话、布局资源与字典建议逻辑分离
- [Trime](https://github.com/osfans/trime)（GPL-3.0）：Kotlin 输入法前端与输入引擎分离
- [fcitx5-android](https://github.com/fcitx5-android/fcitx5-android)（LGPL-2.1）：输入法前端壳 + 引擎按输入码产出候选、前端只负责渲染与上屏的分层

本仓库全部代码为原创实现，采用 Apache License 2.0。

## 许可

[Apache-2.0](LICENSE) © 2026 H1S97X
