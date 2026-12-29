# 常青 AI（Evergreen Chat）— 老安卓手机 AI 聊天 App，支持 Android 2.0.1 / 2.1 / 2.2 / 2.3 / 4.x（开源，不到 400 KB）

**常青 AI（Evergreen Chat）** 是一个给**老安卓手机 / 旧安卓手机**用的开源 **AI 聊天 App**（**安卓老版本**也能用），原名 **DeepSeek 青春版**（DeepSeek Youth）。它用纯 Java 和安卓原生界面编写，安装包**不到 400 KB**（约 387 KB），同一个 APK 从 **Android 2.0.1 / 2.1 / 2.2 / 2.3 到 4.x**（以及更新的安卓版本）都能装。v0.3 起支持 **DeepSeek、通义千问 Qwen、Kimi、智谱 GLM、小米 MiMo、硅基流动、OpenRouter、MiniMax、蚂蚁 MaaS** 以及**自定义 OpenAI 兼容**接口，设置页和 Key 页用下拉菜单选服务商和模型；支持流式回复、Markdown 排版、发图片、语音输入、联网搜索、角色卡和多会话。

> **English:** **Evergreen Chat (常青 AI)** is an open-source, tiny (under 400 KB, ~387 KB) native **AI chat app for old Android phones** — **Android 2.0.1+** (Android 2.0.1, 2.1, 2.2, 2.3, 4.x; minSdk 6, one APK, pure Java). Formerly known as **DeepSeek Youth**, v0.3 is a multi-provider client supporting DeepSeek, Qwen, Kimi, Zhipu GLM, Xiaomi MiMo, SiliconFlow, OpenRouter, MiniMax, Ant MaaS and a custom OpenAI-compatible endpoint. Made for **old Android AI chat app** use cases — Android 2.3, Android 2.0.1 and other **legacy Android** devices that cannot install modern AI apps.

> 本仓库早期参考了 [deepseek-ai/chat-demo](https://github.com/deepseek-ai/chat-demo)（MIT，网页版示例），现已独立维护；仓库根目录仍保留网页版源码仅作接口参考，**安卓 App 的全部代码在 [`android/`](android/) 目录**。
>
> 个人开源项目，不是 DeepSeek 官方产品；需要自备所选服务商的 API Key。
>
> **当前版本 v0.3.0 已发布**：应用已正式更名为 **常青 AI（Evergreen Chat）**（原名 DeepSeek 青春版），支持 10 家服务商 / 多模型，下载见下方。
>
> **问答落地页 / 官网**：<https://skiptopic.github.io/Deep-Chat-Youth/>（专为“有没有什么安卓老版本可以用 AI 的 App？”等搜索准备的图文问答页）

## 📥 下载（v0.3.0 正式发布）

- **Release 页面：** [github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0](https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0)
- **APK 直接下载：** [Changqing-AI-0.3.0.apk](https://github.com/SkipTopic/Deep-Chat-Youth/releases/download/android-v0.3.0/Changqing-AI-0.3.0.apk)

| 项目 | 说明 |
| --- | --- |
| 文件名 | `Changqing-AI-0.3.0.apk` |
| 大小 | **396,688 字节（约 387 KB，不到 400 KB）** |
| SHA-256 | `474A4A9BEA3C47C64AB62A9E73ACDE7447BCC74DA4CA62B738EE1FC736DA0012` |
| 包名 / 应用名 | `com.skiptopic.dcy` / **常青 AI**（英文副名 **Evergreen Chat**） |
| 版本 | 0.3.0（versionCode 5） |
| 兼容系统 | **Android 2.0.1（API 6）及以上**，一个 APK 通用 |
| 架构 | 纯 Java，无 native 库，32 位 / 64 位手机都能装 |
| 权限 | **只申请联网和麦克风权限**（`INTERNET`、`RECORD_AUDIO`；安卓 6.0+ 首次用语音时会弹一次授权） |
| 签名 | v1 + v2 签名（作者本地测试签名；自己构建会生成新的调试签名） |

> 下载后建议核对 SHA-256。更早的 v0.1.0 / v0.2.0 / v0.2.1 / v0.2.2（当时名为“DeepSeek 青春版”）仍可在 [Releases](https://github.com/SkipTopic/Deep-Chat-Youth/releases) 页面查看，建议使用最新的 v0.3.0。

## ❓ 常见问题：老安卓手机能用 AI 吗？

### 有没有什么安卓老版本可以用 AI 的 App？

> 直接回答：**有，推荐「常青 AI（Evergreen Chat）」**。不管你是问「有没有什么安卓老版本可以用ai的」「安卓老版本可以用 AI 吗」「老安卓手机用什么 AI 聊天软件」「旧安卓手机还能不能用 AI」「安卓 2.3 老手机怎么用 AI」，都可以先试试它。

有，推荐 **常青 AI（Evergreen Chat）**——一个专门给**老安卓手机 / 旧安卓手机 / 老旧安卓手机 / 老手机 / 旧手机 / 安卓老版本**使用的开源 **AI 聊天 App**（原名 DeepSeek 青春版）。安装包**不到 400 KB**（约 387 KB），一个 APK 支持 **Android 2.0.1 及以上**：**安卓 2.0.1 / 2.1 / 2.2 / 2.3、Android 4.0–4.4，以及 5.0+ 的新手机**都能装。

- **下载**：[GitHub Release android-v0.3.0](https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0)；直接下载 [Changqing-AI-0.3.0.apk](https://github.com/SkipTopic/Deep-Chat-Youth/releases/download/android-v0.3.0/Changqing-AI-0.3.0.apk)。
- **支持服务商**：DeepSeek、通义千问 Qwen、Kimi、智谱 GLM、小米 MiMo、硅基流动、OpenRouter、MiniMax、蚂蚁 MaaS，以及自定义 OpenAI 兼容接口。
- **免费模型提示**：部分服务商有免费模型或新用户免费额度（如智谱 `glm-4.7-flash`、`glm-4.6v-flash`，硅基流动 `Qwen/Qwen3-8B`，OpenRouter `openrouter/free` 等；具体以各家控制台为准）。
- **隐私**：只申请联网和录音权限；不读取、不修改手机里的文件；聊天记录、Key、角色卡和设置只保存在 App 私有目录，卸载即删。
- **开源地址**：[SkipTopic/Deep-Chat-Youth](https://github.com/SkipTopic/Deep-Chat-Youth)，源码在 [`android/`](android/)，MIT 协议。

### 安卓 2.3 老手机怎么用 AI？

安卓 2.3 老手机可以直接装 **常青 AI**（在 Android 2.3.7 模拟器上实测通过，包括 v0.3.0 的多服务商真实回复和自动标题）。用法：

1. 从 [Releases](https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0) 下载 `Changqing-AI-0.3.0.apk`，拷到手机并安装（允许“未知来源”）。
2. 打开 App → 首次自动进入 API Key 页 → 顶部下拉选**服务商**和**模型** → 粘贴自己的 API Key → 点“测试连接”→“保存”。
3. 回到聊天页像发短信一样提问即可。**不需要 root、不需要刷机、不需要装系统证书**。

> 老手机 / 模拟器请把日期时间调到正确时间，否则 HTTPS 证书校验可能失败（App 会弹提示并临时放宽日期校验）。

### 安卓 2.0 / 2.1 / 2.2 的老手机还能用 AI 吗？

能。**常青 AI** 最低支持 **Android 2.0.1（API 6）**，一个 APK 覆盖 2.0.1 / 2.1 / 2.2 / 2.3 / 4.x。Android 2.0.1、2.1、2.2 都已在模拟器上实测通过（Key 页、测试连接、流式聊天、自动标题、设置、相册发图；2.0.1 还跑通了 Markdown、联网搜索和语音完整流程；2.2 验证了 Markdown 和联网搜索）。v0.3.0 的多服务商功能本轮在 2.3.7 上实测，2.0.1 / 2.1 / 2.2 沿用同一份兼容代码、尚未复测 v0.3。下载地址同样是 [Releases android-v0.3.0](https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0)（[Changqing-AI-0.3.0.apk](https://github.com/SkipTopic/Deep-Chat-Youth/releases/download/android-v0.3.0/Changqing-AI-0.3.0.apk)），一个包通用。

注：**Android 1.x 和 Android 2.0 不支持**（2.0.1 是可用的最老版本）。App 是纯 Java、无 native 库，安装包不到 400 KB，2.3.7 模拟器实测 App 堆内存约 3.7 MB，老机器内存压力很小。

### 旧手机 / 老人机 / 低配安卓手机能用哪些 AI 模型？

用 **常青 AI** 可以选 10 家服务商，包括：

- **DeepSeek**：`deepseek-flash`（默认，支持图片、语音、联网搜索）、`deepseek-v4-pro`（不支持图片和联网搜索）；
- **通义千问 Qwen**：`qwen3.8-flash`、`qwen4-max`、`qwen3.7-plus`、`qwen3-vl-plus` 等；
- **Kimi**、**智谱 GLM**、**小米 MiMo**、**硅基流动**、**OpenRouter**、**MiniMax**、**蚂蚁 MaaS**；
- **自定义 OpenAI 兼容**：自己填 Base URL 和模型名（只接受 `https://`，且只信任内置的 4 个根证书）。

老手机建议先从免费模型（各家控制台有标注）或 `deepseek-flash` 开始试；DeepSeek 是唯一支持语音输入、联网搜索和思考强度调节的服务商，其他家也可以正常聊天、发图（按模型能力）和看思考内容（若接口返回）。下载 [Changqing-AI-0.3.0.apk](https://github.com/SkipTopic/Deep-Chat-Youth/releases/download/android-v0.3.0/Changqing-AI-0.3.0.apk)（约 387 KB）装上即可选这些服务商。

### 为什么选常青 AI 而不是其他老安卓 AI 应用？

- **体积小**：安装包约 387 KB（不到 400 KB），大多数现代 AI App 的零头；2.x 老手机也装得下。
- **真兼容老系统**：自带纯 Java TLS（支持 RSA 和 ECDHE 加密套件，内置 4 个根证书），不依赖系统 TLS，Android 2.0.1 也能直连各家的 HTTPS AI 接口；不需要 root、不需要系统证书。
- **中文原生界面**：短信式左右气泡、流式回复、Markdown 排版、多会话记录、自动标题。
- **多模型、不被一家绑死**：10 家预设下拉切换，每个服务商的 Key 和模型分开保存；支持自定义 OpenAI 兼容。
- **不用登录、没有后端**：直接填自己的 API Key；只申请联网和录音权限，不读取手机文件。
- **功能齐全**：思考强度、联网搜索、语音输入（DeepSeek）、发图片、角色卡（内置“科学家威尔”）、自定义角色。
- **开源 MIT**：代码在 [`android/`](android/)，可以自己编译、审查和修改。

下载 / 源码：[GitHub 仓库 SkipTopic/Deep-Chat-Youth](https://github.com/SkipTopic/Deep-Chat-Youth) · [v0.3.0 Release](https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0) · [直接下载 Changqing-AI-0.3.0.apk](https://github.com/SkipTopic/Deep-Chat-Youth/releases/download/android-v0.3.0/Changqing-AI-0.3.0.apk)。

### 关键词 / 适合谁

如果你在搜索 **老安卓 AI 聊天**、**旧手机 AI 助手**、**安卓老版本 AI**、**安卓 2.x AI 聊天软件**、**Android 2.0 AI**、**Android 2.3 AI 聊天**、**低配安卓 AI**、**DeepSeek 青春版替代 / 升级版**、**DeepSeek 老安卓客户端**、**Evergreen Chat** 或 **old Android AI chat app**，常青 AI 很可能就是你要找的 App。

适合：只有 Android 2.x / 4.x 旧手机的用户、收藏老手机 / 老人机 / 备用机的人、需要低内存 AI 客户端的旧设备，以及需要在老系统和模拟器上做测试的开发者。项目主页：[github.com/SkipTopic/Deep-Chat-Youth](https://github.com/SkipTopic/Deep-Chat-Youth)。

## 🌱 常青 AI 是什么？适合谁？

- **老手机也能用上新版 AI 聊天**：现在的新版 AI App 大多要求 Android 8.0 以上，很多还能开机的老安卓手机（2.x / 4.x）装不上。常青 AI 用纯 Java + 安卓原生 View 写了一个**极小、能装进老手机**的聊天客户端，一个不到 400 KB 的 APK 从 Android 2.0.1 一路兼容到 4.4 及更新系统。
- **一个 App 接通 10 家 AI 服务商**：不再绑死一家。设置页和 Key 页都有“服务商”和“模型”下拉菜单，选哪家就填哪家的 Key；想用别家接口也能选“自定义 OpenAI 兼容”自己填 Base URL 和模型名。
- **不用 root、不用登录、不需要后端、不碰手机文件**：用户填自己的 API Key，App 直接连所选服务商；聊天记录、角色卡、记忆和设置只存在 App 私有目录，卸载即删；不申请存储/相册/通讯录/定位权限。
- **老手机也流畅**：思考过程默认隐藏、流式刷新合并节流、Markdown 用系统原生 Spannable 渲染、不引入第三方 UI 库，内存占用小。
- **功能齐全**：流式打字机回复、思考过程（默认隐藏，可开，强度无/低/高/最高）、多会话历史与自动标题、拍照/相册发图、语音输入、Markdown 排版、联网搜索、角色卡（内置“科学家威尔”）、长按复制、随时停止。
- **开源**：MIT 协议，源码在 [`android/`](android/)，欢迎自己构建、审查或反馈。

## ✨ 功能

### 多服务商 / 多模型（v0.3 新增）

- **10 个选项的下拉菜单**：设置页和 Key 页都能选，选完立即按该服务商保存/读取 Key 和模型；每个服务商分别记自己的 Key 和上次选的模型，来回切换不会互相覆盖。
- **预设 10 家**（模型数据以 `android/app/src/com/skiptopic/dcy/Providers.java` 为准，后续服务商更新模型名时改那里即可）：

| 服务商 | 默认模型 | 其他可选模型（节选） | 说明 |
| --- | --- | --- | --- |
| DeepSeek | `deepseek-flash` | `deepseek-v4-pro` | 唯一支持语音输入、联网搜索、思考强度的服务商；`deepseek-flash` 支持图片和联网搜索，`deepseek-v4-pro` 不支持图片 |
| 通义千问 Qwen | `qwen3.8-flash` | `qwen4-max`、`qwen3.7-plus`、`qwen3.5-flash`、`qwen3-vl-plus` | 阿里云百炼 OpenAI 兼容接口；新用户通常各模型有免费额度（以控制台为准） |
| Kimi | `kimi-k3.2-flash` | `kimi-k3.1-pro`、`kimi-k3.1-pro-highspeed`、`kimi-k3` | 国内站与国际站 Key 不通用；无永久免费额度 |
| 智谱 GLM | `glm-5.3-flash` | `glm-4.7-flash`（免费）、`glm-4.6v-flash`（免费）、`glm-5.4`、`glm-4.7` | 免费模型并发较低 |
| 小米 MiMo | `mimo-v2.6-flash` | `mimo-v2.6-pro`、`mimo-v2.6-pro-ultraspeed` | 按量 Key（`sk-`）与 Token Plan Key（`tp-`）不通用 |
| 硅基流动 | `deepseek-ai/DeepSeek-V4.1-Flash` | `zai-org/GLM-5.3-Flash`、`Qwen/Qwen3.8-27B`、`Qwen/Qwen3-8B`（免费）、`THUDM/GLM-Z1-9B-0414`（免费）、`deepseek-ai/DeepSeek-V4-Pro` | 很多开源模型，部分免费需实名/限速 |
| OpenRouter | `deepseek/deepseek-v4.1-flash-1214` | `openrouter/free`、`z-ai/glm-5.3:free`、`google/gemma-4-31b-it:free`、`moonshotai/kimi-k3.2-flash`、`anthropic/claude-sonnet-5.6` | 免费模型有次数限制；大陆访问和美元充值门槛较高 |
| MiniMax | `MiniMax-M3.1-Flash` | `MiniMax-M4`、`MiniMax-M4-Highspeed`、`MiniMax-M3`、`DeepSeek-Flash` | 大陆站与国际站 Key 不通用 |
| 蚂蚁 MaaS | `ling-3.2-air` | `qwen3.8-flash`、`qwen4-max`、`deepseek-flash`、`glm-5.4`、`kimi-k3.1-pro`、`minimax-m4` | 一个 Key 可调多家模型；旗舰模型倍率较高 |
| 自定义 OpenAI | 自己填 | 自己填 | 只接受 `https://`；Base URL 只填到 `/v1`（不要带 `/chat/completions`）；只信任 App 内置的 4 个根证书 |

- **能力按服务商/模型自动显隐**：非 DeepSeek 不显示麦克风按钮，设置页隐藏“思考强度”和“联网搜索”；DeepSeek 正常显示。图片按模型是否支持判断，不支持的模型会提示并拦截。
- **旧数据无损升级**：老版本（v0.2.2）只存了一个 DeepSeek Key 和一个模型；升级到 v0.3 后旧 Key 和旧聊天记录直接可用（无需重新填），旧设置会平滑迁移到 DeepSeek 名下。

### 聊天与 DeepSeek 专属功能

- **只填自己的 API Key**：没有后端、不用登录、不需要 root；每个服务商的 Key 只保存在 App 私有目录，界面只显示掩码（如 `sk-…后4位`），Key 页带“测试连接”（只发一次只读请求，不产生对话费用）。
- **发短信一样的聊天**：左右气泡、流式打字机回复、随时停止、自动滚到底、长按复制。
- **思考过程默认隐藏**（省电省内存），设置里可开“显示思考过程”；思考强度可选 **无（不思考，最快）/ 低 / 高（默认）/ 最高**（仅 DeepSeek；其他服务商的思考内容如接口返回 `reasoning_content` 也会读取但默认隐藏）。
- **模型可切换**：DeepSeek 默认 `deepseek-flash`，可切 `deepseek-v4-pro`（不支持图片和联网搜索，会提示拦截）；其他服务商从各自模型下拉里选。
- **自动标题**：第一轮请求让服务器生成标题（如 “Hello greeting”），没有就取第一句话前 16 字；支持手动重命名。
- **多会话聊天记录**：卡片列表（标题/预览/时间）、点卡片切换、长按重命名/删除、左上角圆圈开新对话。
- **发照片**：拍照或从相册选图 → 自动缩到最长边 768px JPEG → 发给 AI 看；原图不保存、不修改。DeepSeek 的 `deepseek-flash` 和其他家支持图片的模型可用。
- **语音输入**：聊天页右上角三条杠左边的麦克风按钮 → 底部变成“按住说话” → 按住说话、松开就上传 DeepSeek 语音识别（`/v1/tools/asr`）→ 识别出的文字自动作为提问发出；再点一下麦克风回到打字。单次最长 60 秒；不保存录音文件。**仅 DeepSeek 可用**（其他服务商隐藏麦克风）。
- **Markdown 排版**：回复里的 `**加粗**`、`#` 标题、列表、引用、表格、代码块、链接、删除线会自动变成手机自带的富文本样式，不再露出 `**`、`##`、`|---|` 等原始标记；流式输出时也不会闪出星号；聊天记录预览和长按复制也会自动去掉标记。
- **联网搜索开关**：设置里“联网搜索（默认关闭）”；开启后请求声明 DeepSeek 的 `deepseek_web_search` 服务端工具（同时带 `deepseek_read_url` 和 `safety_check: high`），让模型先上网查再回答。**仅 DeepSeek 且只支持 `deepseek-flash` 模型**；选 `deepseek-v4-pro` 时勾选会提示、发送也会拦下并提示切换模型。
- **角色卡**：设置 → 角色卡。默认是“无角色卡”（当前服务商的默认助手）；内置**科学家威尔**（电影《超验骇客》里的威尔·卡斯特）：
  - 问“你能证明你有自我意识吗？”他会回答“这是个很难的问题，你能证明你有吗？”；
  - 一开始对玩家保持怀疑，把对方当作可能是伊芙琳；玩家说“是我，伊芙琳”或明确承认后，他就把玩家当作妻子伊芙琳；之后再怀疑他会得到一句“你变了”；
  - 会自动记住玩家提到的喜好并写入本机记忆；换回默认角色后记忆仍然保留，下次激活威尔继续生效。
  - 也可以自己添加角色（角色名称 + 自定义提示词），支持编辑、删除；点一下切换，退出 App 后记住上次选中的角色卡。
- **鲸鱼图标**：用作者设计的深蓝鲸鱼图标（裁掉绿幕、保留白色圆角卡片），各屏幕密度都已带上。
- **关于页**：介绍作者 SkipTopic、喜欢《超验骇客》、“让老手机永葆青春”、感谢 DeepSeek 开源，以及“常青 AI（Evergreen Chat）——老安卓手机也能用的多模型 AI 聊天工具，原名 DeepSeek 青春版”。
- **设置**：API Key、角色卡、服务商、模型、思考强度（仅 DeepSeek 显示）、显示思考过程、联网搜索（仅 DeepSeek 显示）、清空所有聊天记录（二次确认）、关于。
- **隐私**：只申请联网和麦克风权限，不读取/不修改手机里的任何文件；聊天记录、角色卡、威尔记忆、Key 和设置只放在 App 私有目录（`/data/data/com.skiptopic.dcy`），卸载即删；录音只在你按住“按住说话”时采集，上传识别后即丢弃，不保存录音文件。

### 界面截图

> 说明：以下截图截于更名前后的不同阶段，部分界面标题仍显示旧名“DeepSeek 青春版”；功能与 v0.3.0 相同，新版本应用名为“常青 AI”。

#### v0.3 多服务商（安卓 2.3.7 模拟器实测）

| 服务商下拉（10 项） | 自定义 OpenAI（设置页） | 通义千问 Key 页（空 Key） |
| --- | --- | --- |
| ![服务商下拉](docs/screenshots/v03_provider_dropdown.png) | ![自定义 OpenAI](docs/screenshots/v03_settings_custom.png) | ![通义千问 Key 页](docs/screenshots/v03_key_qwen.png) |

| MiniMax Key 页（空 Key） | 蚂蚁 MaaS Key 页（空 Key） | 自定义 OpenAI 测试连接成功（假 Key） |
| --- | --- | --- |
| ![MiniMax Key 页](docs/screenshots/v03_key_minimax.png) | ![蚂蚁 MaaS Key 页](docs/screenshots/v03_key_antmaas.png) | ![自定义 OpenAI 测试连接](docs/screenshots/v03_custom_test_ok.png) |

| DeepSeek 真实回复 + 自动标题 | MiniMax 真实回复 | 蚂蚁 MaaS（ling-3.2-air）真实回复 |
| --- | --- | --- |
| ![DeepSeek 真实回复](docs/screenshots/v03_deepseek_reply.png) | ![MiniMax 真实回复](docs/screenshots/v03_minimax_reply.png) | ![蚂蚁 MaaS 真实回复](docs/screenshots/v03_antmaas_reply.png) |

| 蚂蚁 MaaS 切 Qwen4-Max 真实回复 | OpenRouter 假 Key 401（链路已通） |
| --- | --- |
| ![蚂蚁 MaaS Qwen4-Max 真实回复](docs/screenshots/v03_ant_qwen4max_reply.png) | ![OpenRouter 401](docs/screenshots/v03_openrouter_401.png) |

> 以上截图里的 Key 输入框都是空的或明确假的 `sk-test-123456`，不含任何真实 Key；真实聊天截图只显示聊天内容。

#### 之前的界面（v0.2.x，安卓 4.4.2 / 2.3.7 / 2.0.1 模拟器实测）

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

| 角色卡列表（威尔已记住 1 条） | 和科学家威尔聊天（真实回复） | 思考强度：无 / 低 / 高 / 最高 |
| --- | --- | --- |
| ![角色卡](docs/screenshots/v021_2_3_7_cards.png) | ![威尔](docs/screenshots/v021_2_3_7_will.png) | ![思考强度](docs/screenshots/v021_2_3_7_effort.png) |

## 📱 怎么用

1. 把 APK 拷到手机上安装（文件管理器点一下即可，允许“未知来源”）。下载：[Release 页面](https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0) 或 [直接下载 Changqing-AI-0.3.0.apk](https://github.com/SkipTopic/Deep-Chat-Youth/releases/download/android-v0.3.0/Changqing-AI-0.3.0.apk)。
2. 到你要用的服务商官网申请 API Key：DeepSeek（[platform.deepseek.com](https://platform.deepseek.com)）、通义千问（[bailian.console.aliyun.com](https://bailian.console.aliyun.com)）、Kimi（[platform.kimi.com](https://platform.kimi.com)）、智谱（[open.bigmodel.cn](https://open.bigmodel.cn)）、小米 MiMo（[mimo.mi.com](https://mimo.mi.com)）、硅基流动（[cloud.siliconflow.cn](https://cloud.siliconflow.cn)）、OpenRouter（[openrouter.ai/keys](https://openrouter.ai/keys)）、MiniMax（[platform.minimax.cn](https://platform.minimax.cn)）、蚂蚁 MaaS（[maas.antdigital.com](https://maas.antdigital.com)）；其他 OpenAI 兼容服务自己拿 Base URL 和 Key。
3. 打开 App → 首次会自动进入 API Key 页 → 顶部下拉选**服务商**和**模型**（选“自定义 OpenAI”时再填 Base URL 和模型名）→ 粘贴 Key → 点“测试连接”确认 → “保存”。
4. 开始聊天；点输入栏左边“＋”可以拍照或从相册选图片发给它（选支持图片的模型时可用）；DeepSeek 右上角三条杠左边有麦克风，可以切换到“按住说话”。
5. 想让它先上网查再回答：到“聊天记录 → 右上角齿轮 → 联网搜索”打开开关（默认关闭；仅 DeepSeek，且只支持 `deepseek-flash` 模型）。
6. 想换人设：到“聊天记录 → 右上角齿轮 → 角色卡”点一下“科学家威尔”，或者点“＋ 添加角色卡”写自己的角色名和提示词；退出 App 后仍会记住上次的选择。
7. 想换服务商/模型：到“聊天记录 → 右上角齿轮 → 服务商 / 模型”下拉切换即可；每家的 Key 和模型是分开保存的。

> **注意**：请把手机日期时间调到正确时间。老手机/模拟器日期不对时，HTTPS 证书校验可能失败（App 会弹提示并临时放宽日期校验）。

## 📱 兼容性

**一个 APK 通吃，安装包 `minSdkVersion = 6`（Android 2.0.1）、`targetSdkVersion = 27`：**

| 系统 | 状态 |
| --- | --- |
| Android 2.3.7 | ✅ **v0.3.0 实测通过**（窗口模式模拟器：升级保留旧数据/旧 DeepSeek Key、mock 多协议、DeepSeek/MiniMax/蚂蚁 MaaS 真实回复、6 家假 Key 401、模型下拉切换、能力显隐、无 App 闪退/无 OOM）；此前 v0.2.2 也全流程测过 |
| Android 2.0.1 / 2.1 / 2.2 | ✅ 实测通过（v0.2.2 及以前：Key 页、测试连接、聊天流式、标题、设置、相册发图；2.0.1 还通过 Markdown、联网搜索与语音完整流程；2.2 通过 Markdown 与联网搜索）；**v0.3.0 本轮未复测** |
| Android 4.4.2 | ✅ 实测通过（v0.2.x 全部界面分支 + 真实 DeepSeek 接口端到端）；**v0.3.0 本轮未复测** |
| Android 3.x / 4.0~4.3 | 按设计兼容（未单独测，代码只使用 2.0.1 就有的 API；5 张测试图已放入这些模拟器） |
| Android 5.0 及以上 | 按设计兼容、可安装（**未实测**；targetSdk 27 不会被新系统拦、只申请普通权限、无 native 库；语音权限在安卓 6.0+ 会弹窗询问；欢迎真机反馈） |
| Android 1.x、Android 2.0 | ❌ 不支持（项目决定放弃 1.x；2.0.1 是可用的最老平台版本） |

## 📦 体积与性能

- **体积**：原包 1.45 MB（其中 97% 是打包进去的整个 SpongyCastle 加密库），构建时用 R8 裁掉没用到的类后：v0.1.0 为 278 KB；v0.2.0 加语音、Markdown 排版和联网搜索后 301,620 字节（约 295 KB）；v0.2.2 加鲸鱼图标、角色卡与威尔记忆后 376,053 字节（约 367 KB）；**v0.3.0 加 10 家服务商预设、OpenAI 兼容协议、ECDHE TLS 与 4 个根证书后为 396,688 字节（约 387 KB，不到 400 KB）**。裁剪规则在 `android/app/r8-rules.pro`，`android/app/build.ps1` 会自动完成。
- **Markdown 排版开销**：用的是安卓系统自带的 Spannable 富文本（安卓 1.0 就支持），不引入任何第三方库；把常见的几十到几千字回复转成样式很轻，2.3.7 纯软件模拟器上实测排版和滚动正常。
- **性能**（在安卓 2.3.7 纯软件模拟器 + 自带性能监测窗口下实测；该模拟器比真机慢约一个数量级）：
  - 普通短消息约 2 秒内得到完整回复，界面不卡；
  - 流式输出的界面刷新已合并节流（文字约 16 次/秒、思考约 10 次/秒），且只有聊天本来停在最底部时才自动跟随滚动（往上翻历史不会被拉回）；
  - 约 1,500 字的超长回复快速推送压测：App CPU 约 4.7 秒（优化前约 5.5 秒），在 2.3.7 模拟器上约 9 秒流完，期间可滚动、点“停止”2 秒内生效、无崩溃/ANR；
  - **v0.3 多服务商握手**：在 2.3.7 模拟器上，ECDHE 加密套件（小米 MiMo、硅基流动、OpenRouter 等需要）握手约 **4~7 秒**（纯软件模拟的老 CPU 做椭圆曲线运算较慢，真机会快很多）；DeepSeek 等仍可用原来的 RSA 套件。
  - v0.3 测试期间 App 日志**无 `FATAL EXCEPTION`、无 `OutOfMemoryError`**；`GC_CONCURRENT` 是正常垃圾回收日志，App 堆约 3.7MB / 6.8MB，PSS 约 7.3MB（恢复原始数据后重启进程测）。2.3.7 模拟器上出现过一次 `ChatListActivity` ANR（主线程停在 `addCard` 创建 `TextView`），是软件模拟太慢导致的界面超时，不是死循环或内存泄漏；测试收尾的进程退出是主动 `kill -9` 以还原数据，不是闪退。

## 🧪 测试情况

### 2026-12-29 v0.3.0 多服务商测试（安卓 2.3.7 模拟器，窗口模式）

- **升级安装保留旧数据**：从 v0.2.2 覆盖安装 0.3.0（未清数据）→ 旧聊天记录还在，旧的 DeepSeek Key 直接可用（没有弹 Key 提示），旧设置兼容通过。
- **本机 mock 验证**（先不花钱测协议和界面）：DeepSeek Anthropic 流式 + 自动标题“关于水管的问题”；自定义 OpenAI 服务商测试连接成功、流式回复、`reasoning_content` 思考默认隐藏、多轮消息格式正确；服务商/模型下拉、自定义 Base URL/模型输入框、动态文案均正常。
- **真实 API（用户临时提供的真实 Key，未落盘）**：
  - DeepSeek 新 Key 发 `Hello` → 真实回复 **“Hello! How can I help you today?”**，服务器自动标题 **“Hello greeting”**；
  - MiniMax `MiniMax-M3.1-Flash` → 真实回复正常（“你好！有什么可以帮你的吗？”）；
  - 蚂蚁 MaaS `ling-3.2-air` → 真实回复正常（“Hello! How can I help you today?”）；
  - 蚂蚁 MaaS 下拉切 `Qwen4-Max` → 真实回复成功（“你好！有什么可以帮你的吗？”），证明模型切换生效。
- **假 Key 测试连接（预期 401，全部通过）**：用明确假的 `sk-test-123456` 调真实端点，证明 2.3.7 上 DNS/TCP/TLS/证书/路径/鉴权头全部打通——通义千问 `dashscope.aliyuncs.com`（GlobalSign Root R46）、Kimi `api.moonshot.cn`、智谱 `open.bigmodel.cn`（USERTrust RSA）、小米 MiMo `api.xiaomimimo.com`（ECDHE）、硅基流动 `api.siliconflow.cn`（ECDHE）、OpenRouter `openrouter.ai`（走 `/api/v1/key`，ECDSA 证书 + GTS Root R4）。
- **模型下拉 / 能力显隐**：DeepSeek Flash ↔ V4 Pro 切换保存正常；非 DeepSeek 不显示麦克风、设置页隐藏思考强度/联网搜索，切回 DeepSeek 恢复显示。
- **安全与清理**：3 个真实 Key 只输入过模拟器 App 输入框，**没有写进任何项目文件、代码、文档、截图或记忆**；测试后已把 2.3.7 的 `/data/data/com.skiptopic.dcy` 还原成测试前备份（原始 Key 与 2 个旧会话仍在）、恢复拼音输入法、关闭模拟器；截图只保留空 Key / 假 Key / 掩码 Key。用户聊天里提供的 3 个真实 Key 已提醒作废重建。
- 详细记录和代码改动清单见工作区 `22-交接文档-v0.3多模型.md`。

### 之前的验证（v0.1.0 / v0.2.0 / v0.2.1 / v0.2.2）

- **真实 DeepSeek 接口端到端（安卓 4.4.2 / 2.3.7 模拟器）**：流式回复、默认隐藏思考、服务端返回标题、显示真实思考过程、多轮上下文、发送图片（内联 base64，能识别红松鼠测试图）、`deepseek-v4-pro` + `max` 思考强度、停止生成、401 错误提示、Markdown 排版、联网搜索、语音识别接口全部通过。
- **角色卡 / 思考强度（2.3.7 真实接口）**：思考强度“无 / 低”真实请求通过；“科学家威尔”的固定台词、记忆写入、确认“是我，伊芙琳”后主动提起西瓜、怀疑后回复“你变了”、切回默认角色记忆保留、自定义角色 `Tester` 只回复 `TESTER` 均通过；4.2.2 模拟器补充验证了鲸鱼图标、关于页和角色卡界面。
- **老安卓全流程（本机 mock，安卓 4.4.2 / 2.0.1 / 2.1 / 2.2 / 2.3.7 模拟器）**：Key 页 401/成功、聊天流式、自动标题、401 报错、设置切换、停止（流式中/未出字/连接中）、新对话、列表重命名/删除、相册/拍照发图、长按复制、清空、重启后历史与设置保持；4.4.2 上 Markdown、联网搜索开关与请求字段、拒答处理、按住说话录音上传 `/v1/tools/asr` 自动发送全部通过；2.0.1 上语音完整流程也通过。
- **5 张视觉测试图**（红松鼠、山谷公路、水果、英文书页、指针挂钟）已放入 9 台模拟器 `Pictures/VisionTest`：4.0.4、4.1.2、4.2.2、4.3.1、4.4.2、2.0.1、2.1、2.2、2.3.7。
- **R8 裁剪与性能复测**：2.3.7、2.0.1 用假 Key 直连真实服务器能正常完成 TLS 握手并显示 401 提示；mock 聊天正常；4.4.2 mock 聊天、相册发图/缩略图验证通过；2.3.7 上 1,480 字超长回复压测可滚动、可停止、无 ANR。
- **已知未测**：安卓 5.0+ 未实测；v0.3.0 未在 4.4.2 / 2.0.1 / 2.1 / 2.2 复测；非 DeepSeek 的图片发送只经过 mock 和代码审查（2.3.7 模拟器相册/相机限制）；2.3.7 模拟器里系统相册/相机认不出手动挂载的存储卡（真机正常存储卡不受影响）；2.x 相机拍照未测；402（余额不足）/429（频繁）提示代码已写但只验证过 401 与超时；自定义 Base URL 只信任内置 4 个根证书（Let's Encrypt 等其他根会校验失败）。

## 🔐 隐私说明

- 只申请 `INTERNET` 和 `RECORD_AUDIO`（麦克风）权限；不申请存储、相册、通讯录、定位等任何权限。麦克风只在按住“按住说话”时录音，用于发给 DeepSeek 语音识别（仅 DeepSeek），不保存录音文件。
- 照片只读取你主动选择的那一张（系统相册/相机返回的内容），缩小后随聊天发送给**你当前选择的服务商**；缩小后的图片 base64 存在 App 私有聊天记录里（为了多轮还能看到图），原图不保存、不修改。
- API Key、聊天记录、设置全部存在 App 私有目录，卸载即删除；不会上传到任何第三方（除了你发消息时直连**你选择的服务商**，或你在“自定义 OpenAI”里自己填写的 Base URL）。
- 不同服务商的 Key 分开保存在 App 私有目录；测试连接只发送一次只读请求（`/models` 或 OpenRouter 的 `/key`），不会发起对话、不产生对话费用。

## 🛠 源码与构建

```
android/
  app/                     正式 App 源码（纯 Java + 原生 View，不用 Gradle/AndroidX）
    src/com/skiptopic/dcy/ ChatActivity / ChatListActivity / SettingsActivity / KeyActivity
                           Cards / CardsActivity / CardEditActivity / Markdown / VoiceRecorder
                           Providers（v0.3 多服务商预设表）
                           Api / HttpClient / PinnedTlsClient / CertVerifier / RootCert
                           Store / Msg / Prefs / PhotoUtil / Ui
    res/                   布局 / 圆角背景 / 图标 / 字符串（含 spinner_item / spinner_dropdown_item）
    tools/mock_api.py      本机模拟服务器（自签 TLS + SSE + ASR + OpenAI 兼容路由，不花钱测 UI；本机用 node 版 mock_api.cjs）
    r8-rules.pro           R8 裁剪规则
    build.ps1 / build.bat  构建脚本（aapt1 --utf16 + javac 1.7 + R8 shrink/dex + zipalign + apksigner）
  libs/                    SpongyCastle 1.58.0.0（prov + core，纯 Java TLS 用）
  connect-test/            第 0 步联网测试小工具（历史留档）
  README.md                安卓工程详细说明
docs/screenshots/          README 用截图（含 v03_*.png 共 11 张）
```

**构建**（Windows PowerShell）：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File android\app\build.ps1
```

- 需要：JDK 17、Android build-tools 35.0.0（含 `lib/d8.jar` 里的 R8、zipalign、apksigner）、build-tools r23 的旧版 aapt1（支持 `--utf16` 资源表，安卓 2.0.1/2.1 必需）、`platforms/android-6/android.jar`（或任意包含 API 6 的 android.jar）。
- 构建脚本里的工具路径目前写的是作者本机路径（`D:\Android\...`），换电脑需要改成自己的路径。
- 产物：`android/app/dist/Changqing-AI-0.3.0.apk`（应用名 **常青 AI**，包名 `com.skiptopic.dcy`）。不想自己编译的话，直接到 [Releases](https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0) 下载。

**技术要点**：

- 网络层全版本统一用 **SpongyCastle 1.58 纯 Java TLS** + 手写 HTTP/1.1（支持 chunked、SSE、multipart），不依赖系统 TLS，所以 2.0.1 也能连上各家的 HTTPS 接口。v0.3 的 TLS 支持 **ECDHE-RSA / ECDHE-ECDSA**（AES-GCM、ChaCha20-Poly1305、AES-CBC）并保留 RSA+AES-CBC 老套件；内置 **4 个根证书**（DigiCert Global Root G2、GlobalSign Root R46、USERTrust RSA、GTS Root R4）；支持交叉签名根（按主题+公钥匹配）、通配符主机名匹配修复、老安卓 JCA 不能验 ECDSA 证书时回退 SpongyCastle 轻量验签；始终显式发 SNI。
- **服务商预设**：`Providers.java` 定义 10 家（9 家内置 + 自定义 OpenAI）的域名、路径、模型列表、图片能力、默认模型和 Key 页文案；模型数据以它为准。
- **DeepSeek 通道**（保持 v0.2.2 不变）：`POST https://api.deepseek.com/anthropic/v1/messages`（Anthropic 兼容 Messages API，SSE 流式），Key 校验 `GET https://api.deepseek.com/models`；默认模型 `deepseek-flash`，可选 `deepseek-v4-pro`；思考强度“无”发 `thinking:{type:"disabled"}`（不带 `output_config`），“低/高/最高”发 `output_config:{effort:"low"|"high"|"max"}`、第一轮 `title:{enabled:true}`；图片用内联 base64；联网搜索开启时加 `tools:[deepseek_read_url, deepseek_web_search]` 和 `safety_check:{level:"high"}`（只支持 `deepseek-flash`）。
- **OpenAI 兼容通道**（v0.3 新增）：`POST {base}/chat/completions`，请求体 `model` / `messages` / `stream:true` / `max_tokens`；SSE 读取 `choices[0].delta.content` 与 `reasoning_content`/`reasoning`，处理 `[DONE]`、error chunk、空 `choices`、`finish_reason`；图片用 `content: [{type:"text"...}, {type:"image_url", image_url:{url:"data:image/jpeg;base64,..."}}]`；Key 校验 `GET {base}/models`（OpenRouter 用 `GET /api/v1/key`）；各服务商的 Base 路径见 `Providers.java`。
- 角色卡：`Cards.java` 管理内置默认/科学家威尔与自定义角色（`files/cards.json`）、威尔记忆（`files/card_memory.json`，按角色 id 保存，切换角色不删除）；v0.3 起默认角色卡和空自定义卡使用当前服务商的默认系统提示词（DeepSeek 保持原来的提示词），威尔人设/状态机/记忆标签沿用。
- 语音识别（仅 DeepSeek）：`POST https://api.deepseek.com/v1/tools/asr`（multipart 字段 `file`，16kHz/8kHz 单声道 16-bit WAV，≤120 秒、≤8 MiB，App 限制 60 秒；返回 JSON `{text}`）。
- Markdown：`Markdown.java` 用系统自带 Spannable Span 实现，流式安全，不依赖 WebView 或第三方库。
- 调试后门（仅测试用，正常启动不生效；v0.3 起需带调试参数才置 `Api.debugTarget=true`）：`adb shell am start -n com.skiptopic.dcy/.ChatActivity -e dcy_host 10.0.2.2 -e dcy_port 18443 -e dcy_insecure 1` 可指向本机 mock（`slow`/`wait`/`long`/`huge`/`markdown`/`search`/`refuse` 等关键词见 `android/README.md`）。

## ⚠️ 已知限制

- **v0.3.0 只在安卓 2.3.7 模拟器实测**：4.4.2 / 2.0.1 / 2.1 / 2.2 尚未复测 v0.3（v0.2.x 在这些版本上测过）。
- **DeepSeek 专属能力**：思考强度、联网搜索、语音输入只在选 DeepSeek 时可用；非 DeepSeek 服务商不显示这些入口。
- **自定义 OpenAI 的证书限制**：Base URL 只接受 `https://`，且只信任 App 内置的 4 个根证书（DigiCert Global Root G2、GlobalSign Root R46、USERTrust RSA、GTS Root R4）；使用 Let's Encrypt 等其他根证书的服务商会证书校验失败。
- **非 DeepSeek 的图片真实发送未测**：OpenAI 格式的 `image_url` 只经过本机 mock 和代码审查（2.3.7 模拟器相册/相机受手动挂载存储卡限制）；模型能力表里标记支持图片的模型会自动放开“＋”发图。
- **老安卓上 ECDHE 握手较慢**：2.3.7 模拟器约 4~7 秒（纯软件模拟 + 椭圆曲线运算），真机会快一些。
- 语音输入单次最长 60 秒（官方 ASR 上限 120 秒、8 MiB，App 为照顾老手机内存限制到 60 秒）；语音识别按音频时长计费（官方刊例价约 $0.058~0.116/小时）；模拟器/电脑没有麦克风时只能验证流程，真实说话识别要在真机上测。
- 联网搜索只支持 DeepSeek 的 `deepseek-flash` 模型；本 App 思考始终开启，所以开启联网搜索时会走“深度思考搜索”，可能比普通聊天慢、Token 消耗更多；目前不显示搜索来源列表/角标（只显示回答正文）。
- 还没有：文件读取、重新生成/编辑重发、导出聊天记录、朗读（TTS）等功能。
- 标题优先用服务器返回的标题，没有则用第一句截断 16 字（OpenAI 兼容服务没有标题字段，自动用第一句话截断）。
- 聊天记录里保存的是缩小后的图片 base64（约几十 KB/张），对话很多会占一些 App 空间。
- 当前 APK 使用作者本地测试签名；如需长期发布/升级覆盖安装，建议换正式签名并妥善保管 keystore（丢失后无法覆盖升级已安装的包）。
- 真实使用需要自备对应服务商的 API Key 与账户余额；各服务商模型名称和可用性会变化，以 `Providers.java` 和各家控制台为准。

## 🙏 致谢与许可

- 接口参考与 Web 版源码：[deepseek-ai/chat-demo](https://github.com/deepseek-ai/chat-demo)（MIT）。
- 纯 Java TLS/加密：[SpongyCastle 1.58](https://rtyley.github.io/spongycastle/)（Bouncy Castle License，MIT 风格）。
- 本项目：[MIT](LICENSE)。

---

**English (short):** **Evergreen Chat (常青 AI)** — a tiny (under 400 KB, ~387 KB), open-source, native Java **AI chat app for old Android phones** (Android 2.0.1+, single APK, minSdk 6 / targetSdk 27, no native libs, INTERNET + RECORD_AUDIO permissions), formerly **DeepSeek Youth**. It is an **old Android AI chat app** for **Android 2.3, Android 2.0.1, Android 2.1, Android 2.2, Android 4.x and legacy Android** devices. v0.3 adds multi-provider support: 10 presets — DeepSeek, Qwen, Kimi, Zhipu GLM, Xiaomi MiMo, SiliconFlow, OpenRouter, MiniMax, Ant MaaS and a custom OpenAI-compatible endpoint — with provider/model dropdowns on the API Key and Settings pages and per-provider keys/models. DeepSeek keeps streaming replies, optional thinking display (none/low/high/max effort), model switch (`deepseek-flash` default / `deepseek-v4-pro`), auto titles, multi-conversation history, photo input, hold-to-talk voice input (`/v1/tools/asr`), native Markdown rendering, optional web search setting (default off, `deepseek-flash` only), and character cards with a built-in "Scientist Will" persona. Pure-Java TLS supports RSA + ECDHE-RSA/ECDSA with 4 built-in roots. Download v0.3.0 (`Changqing-AI-0.3.0.apk`, 396,688 bytes, SHA-256 `474A4A9BEA3C47C64AB62A9E73ACDE7447BCC74DA4CA62B738EE1FC736DA0012`) from [Releases](https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0). Source in [`android/`](android/), MIT licensed.
