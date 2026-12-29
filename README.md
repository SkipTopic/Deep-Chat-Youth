# DeepSeek 青春版（Deep-Chat-Youth）

一个给老安卓手机用的 **DeepSeek 原生聊天 App**：纯 Java、安卓原生界面、像发短信一样聊天，安装包只有 **278 KB**，从 **安卓 2.0.1 到安卓 4.4+**（以及更新的安卓版本）装同一个 APK 就能用。

> 本仓库 fork 自 [deepseek-ai/chat-demo](https://github.com/deepseek-ai/chat-demo)（MIT，网页版示例）。仓库根目录仍保留上游网页版源码仅作接口参考；**安卓 App 的全部代码在 [`android/`](android/) 目录**。

## 📥 下载

到 [Releases](../../releases) 下载最新版：

**`DeepSeek-Youth-0.1.0.apk`**

| 项目 | 说明 |
| --- | --- |
| 大小 | 285,004 字节（约 278 KB） |
| SHA-256 | `871B5020BEF56EF90316D41CAB410F014921935659F1E0B19D0B6FA4B916C397` |
| 包名 / 应用名 | `com.skiptopic.dcy` / “DeepSeek 青春版” |
| 版本 | 0.1.0（versionCode 1） |
| 兼容系统 | **Android 2.0.1（API 6）及以上**，一个 APK 通用 |
| 架构 | 纯 Java，无 native 库，32 位 / 64 位手机都能装 |
| 权限 | **只申请联网权限**（`INTERNET`） |
| 签名 | v1 + v2 签名（当前为作者本地测试签名；自己构建会生成新的调试签名） |

## ✨ 功能

- **只填自己的 DeepSeek API Key**：直连官方 `api.deepseek.com`，没有后端、不用登录、不需要 root；Key 只保存在 App 私有目录，界面只显示 `sk-…后4位`，带“测试连接”（不花钱）。
- **发短信一样的聊天**：左右气泡、流式打字机回复、随时停止、自动滚到底、长按复制。
- **思考过程默认隐藏**（省电省内存），设置里可开“显示思考过程”；思考强度 `high`（默认）/ `max` 可选。
- **模型可切换**：默认 `deepseek-flash`（支持思考和图片）；可切 `deepseek-v4-pro`（不支持图片，会提示拦截）。
- **自动标题**：第一轮请求让服务器生成标题（如 “Hello greeting”），没有就取第一句话前 16 字；支持手动重命名。
- **多会话聊天记录**：卡片列表（标题/预览/时间）、点卡片切换、长按重命名/删除、左上角圆圈开新对话。
- **发照片**：拍照或从相册选图 → 自动缩到最长边 768px JPEG → 发给 AI 看；原图不保存、不修改。
- **设置**：API Key、模型、思考强度、显示思考过程、清空所有聊天记录（二次确认）、关于。
- **隐私**：只申请联网权限，不读取/不修改手机里的任何文件；聊天记录和设置只放在 App 私有目录（`/data/data/com.skiptopic.dcy`），卸载即删。

### 界面截图

| 聊天（显示思考过程） | 发照片 | 设置 |
| --- | --- | --- |
| ![聊天](docs/screenshots/chat_thinking.png) | ![发照片](docs/screenshots/chat_image.png) | ![设置](docs/screenshots/settings.png) |

| 填写 API Key | 聊天记录 | 安卓 2.3.7 上 |
| --- | --- | --- |
| ![API Key](docs/screenshots/key_page.png) | ![聊天记录](docs/screenshots/chat_list.png) | ![安卓 2.3.7](docs/screenshots/android_2_3_7.png) |

安卓 2.0.1 上发照片：![安卓 2.0.1](docs/screenshots/android_2_0_1.png)
安卓 2.3.7 性能监测（流式输出中）：![性能监测](docs/screenshots/perf_monitor.png)

## 📱 怎么用

1. 把 `DeepSeek-Youth-0.1.0.apk` 拷到手机上安装（文件管理器点一下即可，允许“未知来源”）。
2. 到 [platform.deepseek.com](https://platform.deepseek.com) 创建一个 API Key（需自己充值/有余额）。
3. 打开 App → 首次会自动进入 API Key 页 → 粘贴 Key → 点“测试连接”确认 → “保存”。
4. 开始聊天；点输入栏左边“＋”可以拍照或从相册选图片发给它。

> **注意**：请把手机日期时间调到正确时间。老手机/模拟器日期不对时，HTTPS 证书校验可能失败（App 会弹提示并临时放宽日期校验）。

## 📱 兼容性

**一个 APK 通吃，安装包 `minSdkVersion = 6`（Android 2.0.1）、`targetSdkVersion = 27`：**

| 系统 | 状态 |
| --- | --- |
| Android 2.0.1 / 2.1 / 2.2 | ✅ 实测通过（模拟器：Key 页、测试连接、聊天流式、标题、设置、相册发图等） |
| Android 2.3.7 | ✅ 实测通过（无窗口模拟器：Key、测试连接、聊天、列表、设置、思考开关、停止按钮、性能监测） |
| Android 4.4.2 | ✅ 实测通过（全部界面分支 + 真实 DeepSeek 接口端到端） |
| Android 3.x / 4.0~4.3 | 按设计兼容（未单独测，代码只使用 2.0.1 就有的 API） |
| Android 5.0 及以上 | 按设计兼容、可安装（**未实测**；targetSdk 27 不会被新系统拦、只申请普通权限、无 native 库；欢迎真机反馈） |
| Android 1.x、Android 2.0 | ❌ 不支持（项目决定放弃 1.x；2.0.1 是可用的最老平台版本） |

## 📦 体积与性能

- **体积**：原包 1.45 MB（其中 97% 是打包进去的整个 SpongyCastle 加密库），构建时用 R8 裁掉没用到的类后为 **278 KB**（降低约 80%）。裁剪规则在 `android/app/r8-rules.pro`，`android/app/build.ps1` 会自动完成。
- **性能**（在安卓 2.3.7 纯软件模拟器 + 自带性能监测窗口下实测；该模拟器比真机慢约一个数量级）：
  - 普通短消息约 2 秒内得到完整回复，界面不卡；
  - 流式输出的界面刷新已合并节流（文字约 16 次/秒、思考约 10 次/秒），且只有聊天本来停在最底部时才自动跟随滚动（往上翻历史不会被拉回）；
  - 约 1,500 字的超长回复快速推送压测：App CPU 约 4.7 秒（优化前约 5.5 秒），在 2.3.7 模拟器上约 9 秒流完，期间可滚动、点“停止”2 秒内生效、无崩溃/ANR。

## 🧪 测试情况

- **真实 DeepSeek 接口端到端（安卓 4.4.2 模拟器直连 `api.deepseek.com`）全部通过**：Key 测试连接、流式回复、默认隐藏思考、服务端返回标题（`title:{enabled:true}`）、显示真实思考过程、多轮上下文、**发送图片（内联 base64，AI 准确识别图片内容）**、`deepseek-v4-pro` + `max` 思考强度、停止生成、401 错误提示。真实接口接受当前全部请求字段（不需要 `tools` / `safety_check`）。
- **本机模拟服务器（`android/app/tools/mock_api.py`）**：4.4.2 全部界面分支（含 401、停止三种场景、新对话、重命名/删除、相册/拍照发图、拦截 pro 发图、长按复制、清空、重启持久化）；2.0.1 / 2.1 / 2.2 / 2.3.7 布局与主要流程通过。
- **裁剪后（R8）复测**：2.3.7、2.0.1 用假 Key 直连真实服务器能正常完成 TLS 握手与证书校验并显示 401 提示；mock 聊天正常；4.4.2 mock 聊天正常；相册发图/缩略图在裁剪版上验证通过。
- **已知未测**：2.3.7 模拟器里系统相册/相机认不出手动挂载的存储卡，所以图片发送未在 2.3.7 上验证（真机正常存储卡不受影响）；2.x 相机拍照未测；安卓 5.0+ 未实测；402（余额不足）/429（频繁）提示代码已写但只验证过 401 与超时。

## 🔐 隐私说明

- 只申请 `INTERNET` 权限；不申请存储、相册、通讯录、定位等任何权限。
- 照片只读取你主动选择的那一张（系统相册/相机返回的内容），缩小后随聊天发送给 DeepSeek；缩小后的图片 base64 存在 App 私有聊天记录里（为了多轮还能看到图），原图不保存、不修改。
- API Key、聊天记录、设置全部存在 App 私有目录，卸载即删除；不会上传到任何第三方（除了你发消息时直连官方 `api.deepseek.com`）。

## 🛠 源码与构建

```
android/
  app/                     正式 App 源码（纯 Java + 原生 View，不用 Gradle/AndroidX）
    src/com/skiptopic/dcy/ ChatActivity / ChatListActivity / SettingsActivity / KeyActivity
                           Api / HttpClient / PinnedTlsClient / CertVerifier / RootCert
                           Store / Msg / Prefs / PhotoUtil / Ui
    res/                   布局 / 圆角背景 / 图标 / 字符串
    tools/mock_api.py      本机模拟服务器（自签 TLS + SSE，不花钱测 UI）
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
- 不想自己编译的话，直接下载 [Releases](../../releases) 里的 APK 即可。

**技术要点**：
- 网络层全版本统一用 **SpongyCastle 1.58 纯 Java TLS**（显式 SNI + 内置 DigiCert Global Root G2 根证书 + 主机名校验 + 证书链签名校验）+ 手写 HTTP/1.1（支持 chunked、SSE），不依赖系统 TLS，所以 2.0.1 也能连上 `api.deepseek.com`。
- 接口：`POST https://api.deepseek.com/anthropic/v1/messages`（DeepSeek Anthropic 兼容 Messages API，SSE 流式），Key 校验用 `GET https://api.deepseek.com/models`；默认模型 `deepseek-flash`，可选 `deepseek-v4-pro`、`thinking:{type:"enabled"}`、`output_config:{effort:"high"|"max"}`、第一轮 `title:{enabled:true}`；图片用内联 base64。
- 调试后门（仅测试用，正常启动不生效）：`adb shell am start -n com.skiptopic.dcy/.ChatActivity -e dcy_host 10.0.2.2 -e dcy_port 18443 -e dcy_insecure 1` 可指向本机 `mock_api.py`（`slow`/`wait`/`long`/`huge` 等关键词见 `android/README.md`）。

## ⚠️ 已知限制

- 没有联网搜索、语音、文件读取、Markdown 富文本、重新生成/编辑重发、导出聊天记录等功能（第一版只做聊天 + 思考 + 发图片）。
- 标题优先用服务器返回的标题，没有则用第一句截断 16 字。
- 聊天记录里保存的是缩小后的图片 base64（约几十 KB/张），对话很多会占一些 App 空间。
- 当前 APK 使用作者本地测试签名；如需长期发布/升级覆盖安装，建议换正式签名并妥善保管 keystore（丢失后无法覆盖升级已安装的包）。
- 真实使用需要自备 DeepSeek API Key 与账户余额。

## 🙏 致谢与许可

- 接口参考与 Web 版源码：[deepseek-ai/chat-demo](https://github.com/deepseek-ai/chat-demo)（MIT）。
- 纯 Java TLS/加密：[SpongyCastle 1.58](https://rtyley.github.io/spongycastle/)（Bouncy Castle License，MIT 风格）。
- 本项目：[MIT](LICENSE)。

---

**English (short):** *DeepSeek Youth* is a tiny (278 KB) native Java Android chat client for DeepSeek, running on **Android 2.0.1+** (single APK, minSdk 6 / targetSdk 27, no native libs, only INTERNET permission). Bring your own DeepSeek API key; streaming replies, optional thinking display (high/max effort), model switch (`deepseek-flash` default / `deepseek-v4-pro`), auto titles, multi-conversation history, photo input, private on-device storage. Download from [Releases](../../releases). Source in [`android/`](android/), MIT licensed; fork of `deepseek-ai/chat-demo` (web demo source kept at repo root for API reference).
