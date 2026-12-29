# TODO

## 输入与词库

- [ ] 扩充本地拼音词库（多音字、词组、常用姓名与地名词），加入简拼（声母首字母）候选
- [ ] 用户词频记忆与自造词（仅本机存储，不联网）
- [ ] 9 键英文输入支持（当前 9 键仅中文拼音，切英文自动回 26 键）
- [ ] 英文联想与拼写纠错
- [ ] 中文状态下长按字母输入数字/符号、长按标点展开符号面板
- [x] 按键气泡放大预览（key preview popup）：`KeySurface` 按下时在键帽上方弹出放大字符气泡（`KeyboardMotion.KeyPreviewSpring`），普通单字符键自动启用，特殊功能键不弹出
- [ ] 中文空格/回车行为可配置（当前空格上屏首选、回车提交首选）

## 界面与交互

- [ ] 候选词栏支持滑动翻页指示与更多候选展开
- [ ] Emoji 分类、最近使用与肤色变体
- [ ] 剪贴板历史（仅本机）
- [ ] 横屏 / 平板 / 折叠屏专用布局
- [ ] 震动强度与按键音音量细项设置

## 验证记录

- [x] 单元测试 `:app:testDebugUnitTest`：34 项全部通过（KeyboardSettingsCodecTest 5、KeyboardSessionTest 20、PinyinEngineTest 9）
- [x] Debug 构建 `:app:assembleDebug` 通过，产物 `app/build/outputs/apk/debug/app-debug.apk`
- [ ] 上机实测（留待统一安排，本轮按要求未运行模拟器）：按键气泡预览观感、候选栏高亮、26 键 / 9 键 / 符号 / Emoji 页切换、深色与冷启动底色、震动与按键音、页面转场逐帧效果

## 工程

- [ ] 增加仪器化 UI 测试（候选栏点击、布局切换、主题切换截图回归）
- [ ] 发布构建签名配置与 R8 规则（当前仅 debug 构建验证）

## 图标

- [x] 已接入 ZenKit v2 图标包 `keyboard` 正式图标（石板蓝 #5D6B84，圆角键盘机身 + 三行镂空按键与空格键）：432×432 自适应前景 / 背景 PNG（`mipmap-xxxhdpi`）+ 五档密度传统 `ic_launcher.png` / `ic_launcher_round.png` 兜底 + `mipmap-anydpi-v26` 自适应配置，移除原有占位矢量 drawable。图标包未提供 monochrome 单色层，未接入 API 33+ 主题图标。
