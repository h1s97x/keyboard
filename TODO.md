# TODO

## 输入与词库

- [x] 扩充本地拼音词库（多音字、词组、常用姓名与地名词），加入简拼（声母首字母）候选：补充多音字次读音、姓名、省市地名、节日与应用词条，合并重复的 `chengshi` 词条；引擎按合法音节切分建立声母首字母索引，输入 2 个字母起可匹配
- [x] 用户词频记忆与自造词（仅本机存储，不联网）：新增 `UserLexicon` 与 `UserLexiconRepository`，记录上屏候选的拼音、词频与最近使用时间，候选按词频加权并持久化到本机，自造词随用户上屏自动进入候选
- [x] 9 键英文输入支持：9 键英文下数字 2-9 按 T9 映射匹配英文词表，数字 1 输入逗号，空格上屏首选词并补空格；9 键 / 26 键切换保持当前语言
- [x] 英文联想与拼写纠错：26 键英文改为组合输入，候选栏首位保留原文，随后给出前缀补全与单次编辑 / 相邻换位纠错候选，按输入大小写还原
- [x] 中文状态下长按字母输入数字/符号、长按标点展开符号面板：26 键顶行长按输入 1-0，其余字母长按输入常用符号，逗号/句号与 9 键数字 1 长按打开符号面板
- [x] 按键气泡放大预览（key preview popup）：`KeySurface` 按下时在键帽上方弹出放大字符气泡（`KeyboardMotion.KeyPreviewSpring`），普通单字符键自动启用，特殊功能键不弹出
- [x] 中文空格/回车行为可配置：设置页「输入习惯」可选空格上屏首选/上屏拼音、回车仅上屏/上屏并换行

## 界面与交互

- [x] 候选词栏支持滑动翻页指示与更多候选展开：候选按每页 5 个分页横滑，底部显示页码圆点；候选超出当前数量时可点「更多」展开至最多 30 个并支持收起
- [x] Emoji 分类、最近使用与肤色变体：6 个分类（表情 / 手势 / 动植物 / 美食 / 活动 / 符号）加「最近」页，最近使用去重保留 24 条，支持 5 档肤色循环切换并本地持久化
- [x] 剪贴板历史（仅本机）：记录最多 30 条、单条 5000 字文本，候选栏剪贴板入口进入历史页，点击粘贴、单条删除与清空
- [x] 横屏 / 平板 / 折叠屏专用布局：新增 `KeyboardLayoutMetrics` 按可用宽高划分窄屏 / 竖屏 / 横屏 / 宽屏四档，动态调整键行与候选栏高度、宽屏内容居中限宽
- [x] 震动强度与按键音音量细项设置：轻/中/强三档震动振幅与低/中/高三档按键音音量

## 验证记录

- [x] 单元测试 `:app:testDebugUnitTest`：87 项全部通过（ClipboardHistoryRepositoryTest 2、EmojiRepositoryTest 2、KeyboardSettingsCodecTest 5、UserLexiconRepositoryTest 2、ClipboardHistoryTest 4、EmojiCatalogTest 5、EnglishEngineTest 6、KeyLongPressTest 3、KeyboardLayoutMetricsTest 5、KeyboardSessionTest 36、PinyinEngineTest 12、UserLexiconTest 5）
- [x] Debug 构建 `:app:assembleDebug` 通过，产物 `app/build/outputs/apk/debug/app-debug.apk`
- [ ] 上机实测（留待统一安排，本轮按要求未运行模拟器）：按键气泡预览观感、候选栏高亮与分页展开、26 键 / 9 键 / 符号 / Emoji / 剪贴板页切换、英文 26 键联想纠错与 9 键 T9、用户词频、Emoji 分类 / 最近 / 肤色、剪贴板监听与粘贴、横屏 / 平板 / 折叠屏自适应、深色与冷启动底色、震动与按键音、页面转场逐帧效果

## 工程

- [ ] 增加仪器化 UI 测试（候选栏点击、布局切换、主题切换截图回归）：需要真机或模拟器运行 Android 仪器化测试，本轮按要求不开模拟器 / AVD，留待设备实测阶段
- [ ] 发布构建签名配置与 R8 规则（当前仅 debug 构建验证）：需要发布签名密钥与发布渠道约定，仓库未包含密钥材料，暂不编写

## 图标

- [x] 已接入 ZenKit v2 图标包 `keyboard` 正式图标（石板蓝 #5D6B84，圆角键盘机身 + 三行镂空按键与空格键）：432×432 自适应前景 / 背景 PNG（`mipmap-xxxhdpi`）+ 五档密度传统 `ic_launcher.png` / `ic_launcher_round.png` 兜底 + `mipmap-anydpi-v26` 自适应配置，移除原有占位矢量 drawable。图标包未提供 monochrome 单色层，未接入 API 33+ 主题图标。
