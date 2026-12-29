# DeepSeek 青春版（Deep-Chat-Youth）v0.2.2 —— 老安卓手机 AI 聊天 App（支持 Android 2.0.1 ~ 4.4+）

一个给**老安卓 / 旧安卓手机**用的 **DeepSeek AI 聊天 App**：纯 Java、安卓原生界面、像发短信一样聊天，支持**语音输入、Markdown 排版、联网搜索、发图片、角色卡**，安装包只有 **367 KB**，从 **安卓 2.0.1 到安卓 4.4+**（以及更新的安卓版本）装同一个 APK 就能用。

> **English:** DeepSeek Youth (Deep-Chat-Youth) is a tiny (~367 KB) native **AI chat client for old Android phones**, supporting **Android 2.0.1, 2.1, 2.2, 2.3 and 4.x** (minSdk 6, one APK, pure Java). It connects directly to the DeepSeek API and supports photo input, hold-to-talk voice input, Markdown rendering, optional web search and character cards. Made for **legacy Android 2.x devices** that cannot install the modern DeepSeek app.

> 本仓库早期参考了 [deepseek-ai/chat-demo](https://github.com/deepseek-ai/chat-demo)（MIT，网页版示例），现已独立维护；仓库根目录仍保留网页版源码仅作接口参考，**安卓 App 的全部代码在 [`android/`](android/) 目录**。
>
> 个人开源项目，不是 DeepSeek 官方产品；需要自备自己的 DeepSeek API Key。

## 🔎 老安卓手机能用 AI 吗？（常见问题）

**问：有没有能让老旧安卓手机体验 AI 的 GitHub 项目？安卓 2.x 这种老手机还能用 DeepSeek 吗？**
有，就是这个项目。DeepSeek 青春版是专门给老安卓 / 旧手机写的 AI 聊天 App：一个 367 KB 的 APK 支持 **Android 2.0.1、2.1、2.2、2.3、4.0~4.4 以及更新系统**（最低 Android 2.0.1 / API 6），不需要 root、不需要刷机、不需要装系统证书；填上自己的 DeepSeek API Key 就能聊天，还支持发照片、语音输入、Markdown 排版、联网搜索和角色卡。

**问：为什么不用新版 DeepSeek App？**
官方新版 App 一般要求 Android 8.0 以上，Android 2.x / 4.x 的老手机装不上。本项目用纯 Java 和安卓原生界面重写，专门为低版本系统做了兼容（自带纯 Java TLS，能直连 `api.deepseek.com`）。

**问：支持哪些老安卓版本？**
Android 2.0.1 / 2.1 / 2.2 / 2.3.7 / 4.4.2 都已实测通过（模拟器）；Android 4.0~4.3 按设计兼容；Android 1.x 和 2.0 不支持。下载见下方 Releases。

**Q: Is there an AI chat app / DeepSeek client for old Android 2.x or Android 2.3 phones?**
Yes — DeepSeek Youth is a 367 KB native Java AI chat client for legacy Android 2.0.1+ phones. It supports Android 2.0.1 / 2.1 / 2.2 / 2.3 / 4.x, connects directly to the DeepSeek API with pure-Java TLS, and includes photo input, voice input, Markdown, optional web search and character cards. No root required.

## 📥 下载

到 [Releases](../../releases) 下载最新版：

**`DeepSeek-Youth-0.2.2.apk`**（[android-v0.2.2](../../releases/tag/android-v0.2.2)）

| 项目 | 说明 |
| --- | --- |
| 大小 | 376,053 字节（约 367 KB） |
| SHA-256 | `3BC2758AEFDF129D19B41801F29E6AAC7F4986E6E5231C58D558E68E52E846B4` |
| 包名 / 应用名 | `com.skiptopic.dcy` / “DeepSeek 青春版” |
| 版本 | 0.2.2（versionCode 4） |
| 兼容系统 | **Android 2.0.1（API 6）及以上**，一个 APK 通用 |
| 架构 | 纯 Java，无 native 库，32 位 / 64 位手机都能装 |
| 权限 | **只申请联网和麦克风权限**（`INTERNET`、`RECORD_AUDIO`；安卓 6.0+ 首次用语音时会弹一次授权） |
| 签名 | v1 + v2 签名（当前为作者本地测试签名；自己构建会生成新的调试签名） |

## ✨ 这个 App 是什么

- **老手机也能用上新版 AI 聊天**：现在的新版 DeepSeek App 基本要求安卓 8.0 以上，很多还能开机的老安卓手机（2.x / 4.x）装不上。这个项目用纯 Java + 安卓原生 View 写了一个**极简、能装进老手机**的 DeepSeek 聊天客户端，一个 367 KB 的 APK 从安卓 2.0.1 一路兼容到 4.4 及更新系统。
- **不需要后端、不需要登录、不碰手机文件**：用户填自己的 DeepSeek API Key，App 直接连官方 `api.deepseek.com`；聊天记录、角色卡、记忆和设置只存在 App 私有目录，卸载即删；不申请存储/相册/通讯录/定位权限。
- **该有的功能都有**：流式打字机回复、思考过程（默认隐藏，可开，强度无/低/高/最高）、多会话历史与自动标题、拍照/相册发图、语音输入、Markdown 排版、可选联网搜索、角色卡（内置“科学家威尔”）、长按复制、随时停止。

## ✨ 功能

- **只填自己的 DeepSeek API Key**：直连官方 `api.deepseek.com`，没有后端、不用登录、不需要 root；Key 只保存在 App 私有目录，界面只显示 `sk-…后4位`，带“测试连接”（不花钱）。
- **发短信一样的聊天**：左右气泡、流式打字机回复、随时停止、自动滚到底、长按复制。
- **思考过程默认隐藏**（省电省内存），设置里可开“显示思考过程”；思考强度可选 **无（不思考，最快）/ 低 / 高（默认）/ 最高**（v0.2.2 新增“无”“低”）。
- **模型可切换**：默认 `deepseek-flash`（支持思考、图片、语音相关与联网搜索）；可切 `deepseek-v4-pro`（不支持图片和联网搜索，会提示拦截）。
- **自动标题**：第一轮请求让服务器生成标题（如 “Hello greeting”），没有就取第一句话前 16 字；支持手动重命名。
- **多会话聊天记录**：卡片列表（标题/预览/时间）、点卡片切换、长按重命名/删除、左上角圆圈开新对话。
- **发照片**：拍照或从相册选图 → 自动缩到最长边 768px JPEG → 发给 AI 看；原图不保存、不修改。
- **语音输入（v0.2 新增）**：聊天页右上角三条杠左边的麦克风按钮 → 底部变成“按住说话” → 按住说话、松开就上传 DeepSeek 语音识别（`/v1/tools/asr`）→ 识别出的文字自动作为提问发出；再点一下麦克风回到打字。单次最长 60 秒；不保存录音文件。
- **Markdown 排版（v0.2 新增）**：回复里的 `**加粗**`、`#` 标题、列表、引用、表格、代码块、链接、删除线会自动变成手机自带的富文本样式，不再露出 `**`、`##`、`|---|` 等原始标记；流式输出时也不会闪出星号；聊天记录预览和长按复制也会自动去掉标记。
- **联网搜索开关（v0.2 新增）**：设置里“联网搜索（默认关闭）”；开启后请求声明 DeepSeek 的 `deepseek_web_search` 服务端工具（同时带 `deepseek_read_url` 和 `safety_check: high`），让模型先上网查再回答。**只支持 `deepseek-flash` 模型**；选 `deepseek-v4-pro` 时勾选会提示、发送也会拦下并提示切换模型。
- **角色卡（v0.2.2 新增）**：设置 → 角色卡。默认是“无角色卡”（普通 DeepSeek 助手）；内置**科学家威尔**（电影《超验骇客》里的威尔·卡斯特）：
  - 问“你能证明你有自我意识吗？”他会回答“这是个很难的问题，你能证明你有吗？”；
  - 一开始对玩家保持怀疑，把对方当作可能是伊芙琳；玩家说“是我，伊芙琳”或明确承认后，他就把玩家当作妻子伊芙琳；之后再怀疑他会得到一句“你变了”；
  - 会自动记住玩家提到的喜好并写入本机记忆；换回默认角色后记忆仍然保留，下次激活威尔继续生效。
  - 也可以自己添加角色（角色名称 + 自定义提示词），支持编辑、删除；点一下切换，退出 App 后记住上次选中的角色卡。
- **鲸鱼图标（v0.2.2）**：用作者设计的深蓝鲸鱼图标（裁掉绿幕、保留白色圆角卡片），各屏幕密度都已带上。
- **关于页（v0.2.2）**：介绍作者 SkipTopic、喜欢《超验骇客》、“让老手机永葆青春”，并感谢 DeepSeek 开源。
- **设置**：API Key、角色卡、模型、思考强度、显示思考过程、联网搜索、清空所有聊天记录（二次确认）、关于。
- **隐私**：只申请联网和麦克风权限，不读取/不修改手机里的任何文件；聊天记录、角色卡、威尔记忆和设置只放在 App 私有目录（`/data/data/com.skiptopic.dcy`），卸载即删；录音只在你按住“按住说话”时采集，上传识别后即丢弃，不保存录音文件。

### 界面截图（安卓 4.4.2 模拟器 + 真实 DeepSeek 接口实测）

| Markdown 排版（真实回复） | 联网搜索（真实回复） | 发图识别（5 张测试图之一） |
| --- | --- | --- |
| ![Markdown](docs/screenshots/chat_markdown.png) | ![联网搜索](docs/screenshots/web_search.png) | ![图片识别](docs/screenshots/vision_image.png) |

| 语音输入模式 | 设置：联网搜索开关（默认关闭） | 聊天记录（预览已去掉 Markdown 标记） |
| --- | --- | --- |
| ![语音输入](docs/screenshots/voice_mode.png) | ![联网搜索开关](docs/screenshots/settings_web_search.png) | ![聊天记录](docs/screenshots/chat_list.png) |

| 安卓 2.3.7 上 Markdown 排版 | 发照片 | 思考过程 |
| --- | --- | --- |
| ![2.3.7 Markdown](docs/screenshots/android_2_3_7_markdown.png) | ![发照片](docs/screenshots/chat_image.png) | ![思考过程](docs/screenshots/chat_thinking.png) |

| 填写 API Key | 设置（上半部分） | 安卓 2.0.1 上发照片 | 安卓 2.3.7 性能监测 |
| --- | --- | --- | --- |
| ![API Key](docs/screenshots/key_page.png) | ![设置](docs/screenshots/settings.png) | ![安卓 2.0.1](docs/screenshots/android_2_0_1.png) | ![性能监测](docs/screenshots/perf_monitor.png) |

### v0.2.2 新界面（安卓 2.3.7 模拟器 + 真实 DeepSeek 接口实测）

| 角色卡列表（威尔已记住 1 条） | 和科学家威尔聊天（真实回复） | 思考强度：无 / 低 / 高 / 最高 |
| --- | --- | --- |
| ![角色卡](docs/screenshots/v021_2_3_7_cards.png) | ![威尔](docs/screenshots/v021_2_3_7_will.png) | ![思考强度](docs/screenshots/v021_2_3_7_effort.png) |

## 📱 怎么用

1. 把 `DeepSeek-Youth-0.2.2.apk` 拷到手机上安装（文件管理器点一下即可，允许“未知来源”）。
2. 到 [platform.deepseek.com](https://platform.deepseek.com) 创建一个 API Key（需自己充值/有余额）。
3. 打开 App → 首次会自动进入 API Key 页 → 粘贴 Key → 点“测试连接”确认 → “保存”。
4. 开始聊天；点输入栏左边“＋”可以拍照或从相册选图片发给它；点右上角三条杠左边的麦克风可以切换到“按住说话”。
5. 想让它先上网查再回答，到“聊天记录 → 右上角齿轮 → 联网搜索”打开开关（默认关闭；只支持 `deepseek-flash` 模型）。
6. 想换个人设，到“聊天记录 → 右上角齿轮 → 角色卡”点一下“科学家威尔”，或者点“＋ 添加角色卡”写自己的角色名和提示词；退出 App 后仍会记住上次的选择。

> **注意**：请把手机日期时间调到正确时间。老手机/模拟器日期不对时，HTTPS 证书校验可能失败（App 会弹提示并临时放宽日期校验）。

## 📱 兼容性

**一个 APK 通吃，安装包 `minSdkVersion = 6`（Android 2.0.1）、`targetSdkVersion = 27`：**

| 系统 | 状态 |
| --- | --- |
| Android 2.0.1 / 2.1 / 2.2 | ✅ 实测通过（模拟器：Key 页、测试连接、聊天流式、标题、设置、相册发图；2.0.1 还通过 Markdown、联网搜索与语音完整流程；2.2 通过 Markdown 与联网搜索） |
| Android 2.3.7 | ✅ 实测通过（无窗口模拟器：Key、测试连接、聊天、列表、设置、思考开关、停止按钮、Markdown 排版、列表预览、设置页新布局、性能监测；无窗口无音频输入时语音只验证到界面/错误提示） |
| Android 4.4.2 | ✅ 实测通过（全部界面分支 + 真实 DeepSeek 接口端到端：Markdown、联网搜索、发图识别、语音接口、401 错误等） |
| Android 3.x / 4.0~4.3 | 按设计兼容（未单独测，代码只使用 2.0.1 就有的 API；5 张测试图已放入这些模拟器） |
| Android 5.0 及以上 | 按设计兼容、可安装（**未实测**；targetSdk 27 不会被新系统拦、只申请普通权限、无 native 库；语音权限在安卓 6.0+ 会弹窗询问；欢迎真机反馈） |
| Android 1.x、Android 2.0 | ❌ 不支持（项目决定放弃 1.x；2.0.1 是可用的最老平台版本） |

## 📦 体积与性能

- **体积**：原包 1.45 MB（其中 97% 是打包进去的整个 SpongyCastle 加密库），构建时用 R8 裁掉没用到的类后，v0.1.0 为 278 KB，v0.2.0 加入语音、Markdown 排版和联网搜索后为 301,620 字节（约 295 KB），v0.2.2 加入鲸鱼启动图标（6 套密度）、角色卡与威尔记忆后为 **376,053 字节（约 367 KB）**，仍比最初小约 74%。裁剪规则在 `android/app/r8-rules.pro`，`android/app/build.ps1` 会自动完成。
- **Markdown 排版开销**：用的是安卓系统自带的 Spannable 富文本（安卓 1.0 就支持），不引入任何第三方库；把常见的几十到几千字回复转成样式很轻，2.3.7 纯软件模拟器上实测排版和滚动正常，不需要走“直接删符号”的 B 计划。
- **性能**（在安卓 2.3.7 纯软件模拟器 + 自带性能监测窗口下实测；该模拟器比真机慢约一个数量级）：
  - 普通短消息约 2 秒内得到完整回复，界面不卡；
  - 流式输出的界面刷新已合并节流（文字约 16 次/秒、思考约 10 次/秒），且只有聊天本来停在最底部时才自动跟随滚动（往上翻历史不会被拉回）；
  - 约 1,500 字的超长回复快速推送压测：App CPU 约 4.7 秒（优化前约 5.5 秒），在 2.3.7 模拟器上约 9 秒流完，期间可滚动、点“停止”2 秒内生效、无崩溃/ANR。

## 🧪 测试情况

### 2026-12-29 v0.2.2 真实 DeepSeek 接口验证（安卓 2.3.7 模拟器直连 `api.deepseek.com`）

- **安卓 2.3.7 上装 v0.2.2（未清原有数据）**：设置页出现“角色卡”行和“无 / 低 / 高 / 最高”四档思考强度；关于页显示 0.2.2、作者 SkipTopic、《超验骇客》、让老手机永葆青春、感谢 DeepSeek 开源和鲸鱼图标。
- **思考强度“无”“低”真实接口**：选“无”发“你好”→ 真实回复“你好！有什么我可以帮你的吗？”（请求为 `thinking:{type:"disabled"}`、不带 `output_config`）；选“低”发“1+1=?”→ 回复“1+1=2。”（请求 `effort:"low"`）。“高/最高”沿用 0.2.0 的真实接口验证。
- **角色卡“科学家威尔”真实接口**：问“你能证明你有自我意识吗？”→ 严格回答“这是个很难的问题，你能证明你有吗？”；说“我喜欢西瓜”→ 威尔按人设回应，并输出隐藏记忆标记，App 自动把标记从气泡里去掉、把记忆保存到本机；接着说“是我，伊芙琳”→ 威尔相信是伊芙琳并主动提起“我还记得你喜欢西瓜”；再说“我怀疑你不是真正的威尔”→ 回应“你变了”。
- **记忆与切换**：切回“默认（无角色卡）”后角色卡页仍显示威尔“已记住 1 条”，记忆文件保留；再次切回威尔即可继续使用；退出 App 后仍记住上次选中的角色卡。
- **自定义角色真实接口**：在 2.3.7 上添加角色“Tester”，提示词“Always say TESTER and nothing else.”，发送“hello”→ 真实回复“TESTER”，证明自定义提示词直接作为 system prompt 生效；添加/保存/选择/删除功能均正常。
- **4.2.2 模拟器补充验证**：鲸鱼图标、关于页、角色卡选择/切换/记忆保留、思考强度请求字段、自定义角色提示词等全部通过；2.3.7 原有聊天记录和设置测试前已备份、测试后已恢复原样；测试 Key 只用于本轮验证，未写进任何代码/文档/截图。

### 2026-12-29 真实 DeepSeek 接口验证（4.4.2 模拟器直连 `api.deepseek.com`，v0.2.0）

- **Key 测试连接**：`GET /models` 返回成功，App 显示“连接成功，Key 可用”。
- **Markdown 排版**：让真实接口用 Markdown 介绍杭州，回复里的标题“杭州印象”、加粗段落、3 条列表、引用都正常排版，没有露出 `**`/`#` 等符号（截图 `docs/screenshots/chat_markdown.png`）。
- **联网搜索**：在设置里打开“联网搜索”后提问“Search the latest Hangzhou weather today…”，真实接口接受了 `tools: [deepseek_read_url, deepseek_web_search]` + `safety_check: {level: "high"}`，返回标题“杭州今日天气查询”和带具体气温/风力/紫外线建议的中文回答（截图 `docs/screenshots/web_search.png`）。
- **发图识别**：从相册选 5 张测试图里的红松鼠图提问，真实接口正确识别出“图片里的动物是松鼠……很可能是一只欧亚红松鼠（*Sciurus vulgaris*）”，斜体学名也正常显示（截图 `docs/screenshots/vision_image.png`）。
- **语音识别接口**：用 Windows 自带语音合成生成一段英文语音 WAV，直接 `POST /v1/tools/asr`（multipart 字段 `file`）返回 `{"text":"Hello, what is the weather in Hangzhou today?","duration_ms":3881}`，证明接口、鉴权、WAV 格式都正确；在 4.4.2 App 里按住说话（模拟器没有真实麦克风，录到的是静音/噪声）也成功把 WAV 发到真实 ASR 接口，接口返回空文本，App 正常提示“没有听清，请再说一遍”（说明 App 的录音上传链路和真实接口已打通；**真实说话识别要在有麦克风的真机上试**）。
- 测试用的真实 Key 只在模拟器 App 输入框里临时输入，**没有写进任何文件、代码、截图或记忆**；测试后已在 4.4.2 上清空 App 数据。

### 之前完成的验证（v0.1.0 / v0.2.0 持续保留）

- **真实 DeepSeek 接口端到端（v0.1.0，4.4.2 模拟器）**：流式回复、默认隐藏思考、服务端返回标题（`title:{enabled:true}`）、显示真实思考过程、多轮上下文、发送图片（内联 base64）、`deepseek-v4-pro` + `max` 思考强度、停止生成、401 错误提示全部通过。
- **本机模拟服务器（`android/app/tools/mock_api.py` / `mock_api.cjs`）**：4.4.2 全部界面分支（含 401、停止三种场景、新对话、重命名/删除、相册/拍照发图、拦截 pro 发图、长按复制、清空、重启持久化）；2.0.1 / 2.1 / 2.2 / 2.3.7 布局与主要流程通过。
- **v0.2 新功能模拟服务器验证**：4.4.2 上 Markdown 富文本、联网搜索开关与请求字段（`tools=deepseek_read_url,deepseek_web_search safety=high`）、搜索过程/拒答处理、按住说话录音→WAV multipart 上传 `/v1/tools/asr`→识别文字自动发送全部通过；2.3.7 / 2.2 / 2.0.1 上 Markdown 渲染、列表预览去标记、设置页新布局与联网搜索请求字段全部通过；2.0.1 还跑通语音完整流程（该模拟器只采到约 0.03 秒音频，最终包加了“至少约 0.2 秒真实音频”的本地校验，真机正常）。
- **5 张视觉测试图**（红松鼠、山谷公路、水果、英文书页、指针挂钟）已放入 9 台能跑 App 的模拟器 `Pictures/VisionTest`：4.0.4、4.1.2、4.2.2、4.3.1、4.4.2、2.0.1、2.1、2.2、2.3.7。
- **裁剪后（R8）复测**：2.3.7、2.0.1 用假 Key 直连真实服务器能正常完成 TLS 握手与证书校验并显示 401 提示；mock 聊天正常；4.4.2 mock 聊天正常；相册发图/缩略图在裁剪版上验证通过。
- **已知未测**：安卓 5.0+ 未实测；2.3.7 模拟器里系统相册/相机认不出手动挂载的存储卡（真机正常存储卡不受影响）；2.x 相机拍照未测；402（余额不足）/429（频繁）提示代码已写但只验证过 401 与超时。

## 🔐 隐私说明

- 只申请 `INTERNET` 和 `RECORD_AUDIO`（麦克风）权限；不申请存储、相册、通讯录、定位等任何权限。麦克风只在按住“按住说话”时录音，用于发给 DeepSeek 语音识别，不保存录音文件。
- 照片只读取你主动选择的那一张（系统相册/相机返回的内容），缩小后随聊天发送给 DeepSeek；缩小后的图片 base64 存在 App 私有聊天记录里（为了多轮还能看到图），原图不保存、不修改。
- API Key、聊天记录、设置全部存在 App 私有目录，卸载即删除；不会上传到任何第三方（除了你发消息时直连官方 `api.deepseek.com`）。

## 🛠 源码与构建

```
android/
  app/                     正式 App 源码（纯 Java + 原生 View，不用 Gradle/AndroidX）
    src/com/skiptopic/dcy/ ChatActivity / ChatListActivity / SettingsActivity / KeyActivity
                           Api / HttpClient / PinnedTlsClient / CertVerifier / RootCert
                           Markdown / VoiceRecorder
                           Store / Msg / Prefs / PhotoUtil / Ui
    res/                   布局 / 圆角背景 / 图标 / 字符串
    tools/mock_api.py      本机模拟服务器（自签 TLS + SSE + ASR，不花钱测 UI；本机用 node 版 mock_api.cjs）
    r8-rules.pro           R8 裁剪规则
    build.ps1 / build.bat  构建脚本（aapt1 --utf16 + javac 1.7 + R8 shrink/dex + zipalign + apksigner）
  libs/                    SpongyCastle 1.58.0.0（prov + core，纯 Java TLS 用）
  connect-test/            第 0 步联网测试小工具（历史留档）
  README.md                安卓工程详细说明
docs/screenshots/          README 用截图
```

**构建**（Windows PowerShell）：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File android\app\build.ps1
```

- 需要：JDK 17、Android build-tools 35.0.0（含 `lib/d8.jar` 里的 R8、zipalign、apksigner）、build-tools r23 的旧版 aapt1（支持 `--utf16` 资源表，安卓 2.0.1/2.1 必需）、`platforms/android-6/android.jar`（或任意包含 API 6 的 android.jar）。
- 构建脚本里的工具路径目前写的是作者本机路径（`D:\Android\...`），换电脑需要改成自己的路径。
- 产物：`android/app/dist/DeepSeek-Youth-0.2.2.apk`。不想自己编译的话，直接下载 [Releases](../../releases) 里的 APK 即可。

**技术要点**：
- 网络层全版本统一用 **SpongyCastle 1.58 纯 Java TLS**（显式 SNI + 内置 DigiCert Global Root G2 根证书 + 主机名校验 + 证书链签名校验）+ 手写 HTTP/1.1（支持 chunked、SSE、multipart），不依赖系统 TLS，所以 2.0.1 也能连上 `api.deepseek.com`。
- 聊天接口：`POST https://api.deepseek.com/anthropic/v1/messages`（DeepSeek Anthropic 兼容 Messages API，SSE 流式），Key 校验用 `GET https://api.deepseek.com/models`；默认模型 `deepseek-flash`，可选 `deepseek-v4-pro`、思考强度“无”发 `thinking:{type:"disabled"}`（不带 `output_config`），“低/高/最高”发 `output_config:{effort:"low"|"high"|"max"}`、第一轮 `title:{enabled:true}`；图片用内联 base64；联网搜索开启时加 `tools:[deepseek_read_url, deepseek_web_search]` 和 `safety_check:{level:"high"}`（只支持 `deepseek-flash`）。
- 角色卡（v0.2.2）：`Cards.java` 管理内置默认/科学家威尔与自定义角色（`files/cards.json`）、威尔记忆（`files/card_memory.json`，按角色 id 保存，切换角色不删除）；威尔的人设、状态机（怀疑/伊芙琳/你变了）和记忆提示写入 system prompt，固定台词由本地直接回复，记忆标签 `[[REMEMBER: ...]]` 在流式显示和最终存储时自动剥离。
- 语音识别：`POST https://api.deepseek.com/v1/tools/asr`（multipart 字段 `file`，16kHz/8kHz 单声道 16-bit WAV，≤120 秒、≤8 MiB，App 限制 60 秒；返回 JSON `{text}`）。
- Markdown：`Markdown.java` 用系统自带 Spannable Span 实现，流式安全，不依赖 WebView 或第三方库。
- 调试后门（仅测试用，正常启动不生效）：`adb shell am start -n com.skiptopic.dcy/.ChatActivity -e dcy_host 10.0.2.2 -e dcy_port 18443 -e dcy_insecure 1` 可指向本机 mock（`slow`/`wait`/`long`/`huge`/`markdown`/`search`/`refuse` 等关键词见 `android/README.md`）。

## ⚠️ 已知限制

- 语音输入单次最长 60 秒（官方 ASR 上限 120 秒、8 MiB，App 为照顾老手机内存限制到 60 秒）；语音识别按音频时长计费（官方刊例价约 $0.058~0.116/小时）；模拟器/电脑没有麦克风时只能验证流程，真实说话识别要在真机上测。
- 联网搜索只支持 `deepseek-flash` 模型（官方文档要求）；本 App 思考始终开启，所以开启联网搜索时会走“深度思考搜索”，可能比普通聊天慢、Token 消耗更多；目前不显示搜索来源列表/角标（只显示回答正文）。
- 还没有：文件读取、重新生成/编辑重发、导出聊天记录、朗读（TTS）等功能。
- 标题优先用服务器返回的标题，没有则用第一句截断 16 字。
- 聊天记录里保存的是缩小后的图片 base64（约几十 KB/张），对话很多会占一些 App 空间。
- 当前 APK 使用作者本地测试签名；如需长期发布/升级覆盖安装，建议换正式签名并妥善保管 keystore（丢失后无法覆盖升级已安装的包）。
- 真实使用需要自备 DeepSeek API Key 与账户余额。

## 🙏 致谢与许可

- 接口参考与 Web 版源码：[deepseek-ai/chat-demo](https://github.com/deepseek-ai/chat-demo)（MIT）。
- 纯 Java TLS/加密：[SpongyCastle 1.58](https://rtyley.github.io/spongycastle/)（Bouncy Castle License，MIT 风格）。
- 本项目：[MIT](LICENSE)。

---

**English (short):** *DeepSeek Youth* is a tiny (367 KB) native Java Android chat client for DeepSeek, running on **Android 2.0.1+** (single APK, minSdk 6 / targetSdk 27, no native libs, INTERNET + RECORD_AUDIO permissions). Bring your own DeepSeek API key; streaming replies, optional thinking display (none/low/high/max effort), model switch (`deepseek-flash` default / `deepseek-v4-pro`), auto titles, multi-conversation history, photo input, hold-to-talk voice input (DeepSeek `/v1/tools/asr`), lightweight native Markdown rendering, optional web search setting (default off, `deepseek-flash` only), character cards with a built-in "Scientist Will" persona (remembered preferences across card switches) and custom prompt cards, new whale launcher icon, private on-device storage. Download v0.2.2 from [Releases](../../releases). Source in [`android/`](android/), MIT licensed; early reference to `deepseek-ai/chat-demo` (web demo source kept at repo root for API reference).
