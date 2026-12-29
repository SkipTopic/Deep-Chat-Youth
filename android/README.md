# 常青 AI（Evergreen Chat）· 安卓工程（android/）

这个目录放 **常青 AI（Evergreen Chat，原名 DeepSeek 青春版）** 的安卓原生代码（纯 Java，不用 Gradle/AndroidX，兼容老安卓，minSdk 6 = Android 2.0.1）。仓库名仍是 `Deep-Chat-Youth`。

```
android/
  libs/                 SpongyCastle 1.58.0.0（prov + core 两个 jar，纯 Java TLS 用；来源 Maven Central）
  connect-test/         第 0 步联网测试 App（8 台老模拟器全部打通 api.deepseek.com，见其 README.md）
  app/                  正式 App（应用名“常青 AI”，英文副名 Evergreen Chat，包名 com.skiptopic.dcy，v0.3.0 多服务商）
    AndroidManifest.xml   minSdk 6 / targetSdk 27，只申请 INTERNET + RECORD_AUDIO 权限；versionCode 5 / versionName 0.3.0
    src/com/skiptopic/dcy/
      ChatActivity.java       聊天页（流式渲染、Markdown 排版、停止、发图、语音输入、新对话、长按复制、自动标题；按服务商/模型拦截能力、OpenAI 消息格式）
      ChatListActivity.java   聊天记录页（卡片、切换、长按重命名/删除）
      SettingsActivity.java   设置页（角色卡、服务商下拉、模型下拉、自定义 Base URL/模型名、思考强度（仅 DeepSeek）、显示思考过程、联网搜索（仅 DeepSeek）、清空记录、关于）
      KeyActivity.java        API Key 填写 / 测试连接（服务商下拉、模型下拉、自定义 Base URL/模型名、动态文案）
      Providers.java          v0.3 多服务商预设表（10 家：DeepSeek / Qwen / Kimi / 智谱 / 小米 MiMo / 硅基流动 / OpenRouter / MiniMax / 蚂蚁 MaaS / 自定义 OpenAI）
      CardsActivity.java      角色卡列表/切换（默认、科学家威尔、自定义角色；长按威尔查看/清空记忆）
      CardEditActivity.java   添加/编辑/删除自定义角色卡（名称 + 提示词）
      Cards.java              角色卡与威尔记忆存储（cards.json / card_memory.json）、威尔人设与状态机、隐藏记忆标记解析、按服务商生成默认系统提示词
      Markdown.java           轻量 Markdown → Android Spannable 富文本（不依赖第三方库，流式安全）
      VoiceRecorder.java      AudioRecord 录音（16kHz 单声道 16-bit WAV，失败自动退 8kHz，最长 60 秒）
      Api.java / HttpClient.java / PinnedTlsClient.java / CertVerifier.java / RootCert.java
                              纯 Java TLS（ECDHE-RSA/ECDHE-ECDSA + RSA CBC，4 个根证书）+ 手写 HTTP/1.1
                              + DeepSeek Anthropic 兼容 Messages API + OpenAI 兼容 /chat/completions SSE + ASR multipart
      Store.java / Msg.java / Prefs.java / PhotoUtil.java / Ui.java
    res/                    布局 / 圆角背景 / 图标（含麦克风 ic_mic）/ 字符串 / spinner_item.xml / spinner_dropdown_item.xml
    tools/mock_api.py       本机模拟服务器（TLS 自签 + chunked SSE + /v1/tools/asr，不花钱测 UI）
    tools/mock_api.cjs      同上 Node 版（本机没有 Python 时用 node 跑；v0.3 新增 OpenAI 兼容 /chat/completions、/models、/key 路由）
    r8-rules.pro            R8 裁剪规则（保留 App 类、裁剪 SpongyCastle 未用类）
    build.ps1 / build.bat   构建脚本（aapt1 --utf16 + javac 1.7 + R8 裁剪与 dex（min-api 6）+ zipalign + apksigner v1/v2）
    dist/Changqing-AI-0.3.0.apk   构建产物（396,688 字节 / 约 387 KB，SHA-256 474A4A9B…0012，未跟踪）；已发布为 GitHub Release android-v0.3.0
    test-shots/             模拟器实测截图（4.4.2、2.0.1、2.1、2.2、2.3.7、真实 API、R8 裁剪验证、性能监测、v2_* 新功能、v03/ 多服务商）
  vision-test/            视觉测试用 5 张图片（01_animal / 02_landscape / 03_food / 04_text_sign / 05_chart_clock）
```

## 正式 App v0.3.0（常青 AI / Evergreen Chat，多服务商）

- **更名与发布（2026-12-29）**：应用显示名已由“DeepSeek 青春版”正式更名为 **常青 AI**（英文副名 **Evergreen Chat**，原名仅在“原名/前身”说明里保留）。v0.3.0 已发布到 GitHub：tag `android-v0.3.0`，Release 页面 https://github.com/SkipTopic/Deep-Chat-Youth/releases/tag/android-v0.3.0 ，附件 `Changqing-AI-0.3.0.apk`，APK 直链 https://github.com/SkipTopic/Deep-Chat-Youth/releases/download/android-v0.3.0/Changqing-AI-0.3.0.apk 。根 README 已补充面向搜索的“老安卓手机能用 AI 吗？”常见问题与关键词，英文摘要同步更新为 Evergreen Chat (常青 AI)。
- **定位**：给安卓 2.0.1 ~ 4.4+ 老手机用的原生 AI 聊天 App。**v0.3 起支持多服务商多模型**：
  - 设置页和 Key 页都有**服务商下拉 + 模型下拉**，自定义服务商显示 Base URL / 模型名输入框；
  - 预设 10 项：**DeepSeek、通义千问 Qwen、Kimi、智谱 GLM、小米 MiMo、硅基流动、OpenRouter、MiniMax、蚂蚁 MaaS、自定义 OpenAI**；每家的域名/路径/模型列表/图片能力/文案都在 `Providers.java`（模型数据以它为准）；
  - 每个服务商分别保存 Key（`api_key_<id>`）和模型（`model_<id>`），自定义 Base URL 存在 `base_url_custom`；旧 v0.2.2 的 `api_key` / `model` 无损兼容（DeepSeek 读取回退旧键、写入双写）；
  - **DeepSeek 专属能力不变**：语音输入、联网搜索、思考强度（无/低/高/最高）只在 DeepSeek 显示；非 DeepSeek 隐藏麦克风和设置页的思考强度/联网搜索；图片按模型 `vision` 能力放行；
  - 协议：DeepSeek 仍走 Anthropic 兼容 `/anthropic/v1/messages`；其余 9 项走 OpenAI 兼容 `/chat/completions` SSE（`delta.content`、`reasoning_content`/`reasoning`、`[DONE]`、error chunk、空 `choices`、`finish_reason`）；错误体兼容常见格式；
  - TLS：SpongyCastle 1.58 增加 ECDHE-RSA / ECDHE-ECDSA 套件（AES-GCM、ChaCha20-Poly1305、AES-CBC）并保留 RSA+AES-CBC；`RootCert.java` 内置 4 个根证书（DigiCert Global Root G2、GlobalSign Root R46、USERTrust RSA、GTS Root R4）；支持交叉签名根（主题+公钥匹配）、修复通配符主机名匹配、老安卓 JCA 不能验 ECDSA 证书时回退 SpongyCastle 轻量验签；
  - 自定义 OpenAI：Base URL 只接受 `https://主机[:端口][/路径]`，只填到 `/v1`（不带 `/chat/completions`），且只信任内置的 4 个根证书；
  - v0.2.2 的其余功能都保留：短信式左右气泡、流式回复、默认隐藏思考（可开）、自动标题、多会话记录（长按重命名/删除）、发照片（缩到 ≤768px JPEG base64）、语音输入（DeepSeek）、Markdown 富文本、联网搜索开关（DeepSeek `deepseek-flash`）、角色卡（默认 / 科学家威尔 / 自定义）、鲸鱼启动图标、关于页（更新为 0.3.0 多服务商介绍）。
- **隐私**：只申请 `INTERNET` + `RECORD_AUDIO` 权限，不读取/不修改手机里的任何文件；聊天记录、Key 和设置只存在 App 私有目录（`/data/data/com.skiptopic.dcy`），卸载即删；录音只在按住说话时采集（仅 DeepSeek），上传识别后即丢弃，不保存录音文件。
- **构建**（本机已有 JDK17、build-tools 35.0.0、老 aapt1、thirdparty_2x 的 android-6 平台）：
  ```
  powershell -NoProfile -ExecutionPolicy Bypass -File C:\Users\admin\Desktop\小涂\Deep-Chat-Youth\android\app\build.ps1
  ```
  产物：`app\dist\Changqing-AI-0.3.0.apk`（**396,688 字节 / 约 387 KB**，SHA-256 `474A4A9BEA3C47C64AB62A9E73ACDE7447BCC74DA4CA62B738EE1FC736DA0012`，versionCode 5 / versionName 0.3.0，v1+v2 签名，包名 `com.skiptopic.dcy`，应用名 **常青 AI** / Evergreen Chat，minSdk 6 / targetSdk 27，权限 INTERNET + RECORD_AUDIO）。更名前构建的旧 APK 已作废，不要分发。构建脚本里的 R8 会把整个 SpongyCastle 里没用到的类裁掉；规则在 `r8-rules.pro`。
- **用本机模拟服务器测试（不花钱）**：
  ```
  :: 启动模拟服务器（0.0.0.0:18443，自签 TLS；Key 里含 bad 返回 401；消息含 slow/wait/long/huge 有特殊流式行为）
  cd /d C:\Users\admin\Desktop\小涂\Deep-Chat-Youth\android\app
  python tools\mock_api.py 18443
  :: 本机没有 Python 时用 Node 版（功能更全）：
  node tools\mock_api.cjs 18443

  :: 调试后门：启动时带参数指向本机 mock（正常点图标启动不生效，仍连所选服务商的正常地址）
  adb shell am start -n com.skiptopic.dcy/.ChatActivity -e dcy_host 10.0.2.2 -e dcy_port 18443 -e dcy_insecure 1
  ```
  mock 路由：DeepSeek Anthropic 兼容的 `GET /models`、`POST /anthropic/v1/messages`、`POST /v1/tools/asr`；v0.3 新增 OpenAI 兼容（按路径后缀匹配）`GET .../models`、`GET .../key`（OpenRouter 风格）、`POST .../chat/completions`（SSE `reasoning_content` + `content` + `[DONE]`）。消息关键词：`slow` = 慢速流式（测停止按钮）；`wait` = 发完响应头先停 8 秒（测“一个字没收到时停止”）；`long` = 长回复；`huge` = 约 1,480 字的长回复并快速推送（性能/卡顿压测）；`markdown` = 返回标题/加粗/斜体/代码/列表/引用/表格/链接/删除线/公式等富文本测试回复；`search` = 当请求带 `deepseek_web_search` 工具时返回搜索过程事件（`server_tool_use` + `web_search_tool_result`）与搜索结果回答；`refuse` = 以 `stop_reason: refusal`（OpenAI 为 `finish_reason: content_filter`）结束（测拒答）；带图片时回复提到图片 base64 长度；第一轮带 `title` 参数时返回标题“关于水管的问题”。`POST /v1/tools/asr` 会校验 multipart 里是 WAV（含 RIFF/WAVE）并返回 `{"text":"语音测试：杭州今天天气怎么样"}`。
- **测试情况**：
  - **2026-12-29 v0.3.0 多服务商实测（安卓 2.3.7 窗口模式模拟器，用户临时提供真实 Key，未落盘）**：
    - 覆盖安装保留旧数据：旧会话仍在、旧 DeepSeek Key 直接可用（无 Key 提示）；
    - mock：DeepSeek Anthropic 流式 + 自动标题“关于水管的问题”；自定义 OpenAI 连接测试成功、流式回复、reasoning 默认隐藏、多轮消息格式正确；
    - 真实 API：DeepSeek 新 Key → “Hello! How can I help you today?” + 服务器自动标题 “Hello greeting”；MiniMax `MiniMax-M3.1-Flash` 真实回复；蚂蚁 MaaS `ling-3.2-air` 真实回复；蚂蚁 MaaS 切 `Qwen4-Max` 真实回复成功；
    - 假 Key 测试连接（预期 401，全部通过，证明 2.3.7 上 TLS/路径/鉴权头通）：通义千问 `dashscope.aliyuncs.com`、Kimi `api.moonshot.cn`、智谱 `open.bigmodel.cn`、小米 MiMo `api.xiaomimimo.com`、硅基流动 `api.siliconflow.cn`、OpenRouter `openrouter.ai`（`/api/v1/key`，ECDSA 证书 + GTS Root R4）；
    - 模型下拉：DeepSeek Flash ↔ V4 Pro 切换保存正常；能力显隐：非 DeepSeek 隐藏麦克风、设置页隐藏思考强度/联网搜索；
    - 稳定性：无 App `FATAL EXCEPTION`、无 `OutOfMemoryError`；`GC_CONCURRENT` 正常，App 堆约 3.7MB/6.8MB、PSS 约 7.3MB；出现过一次 `ChatListActivity` ANR（主线程停在 `addCard` 创建 TextView，软件模拟太慢导致，不是死循环/内存泄漏）；测试收尾进程退出是主动 `kill -9` 还原数据，不是闪退；
    - 测试后已还原 2.3.7 原始 `/data/data/com.skiptopic.dcy`（原始 shared_prefs/dcy.xml + 2 个旧会话）、删除备份目录、恢复拼音输入法、关闭模拟器并清锁文件；截图在 `test-shots/v03/`（git 忽略），挑选 11 张干净图放 `docs/screenshots/v03_*.png`（只有空 Key、假 Key `sk-test-123456` 或掩码 Key）。
  - **真实 DeepSeek API 端到端（2026-12-29，4.4.2 模拟器直连 api.deepseek.com，全部通过）**：Key 测试连接、真实流式回复、默认隐藏思考、服务端返回标题（`title:{enabled:true}` → “Hello greeting”）、打开思考显示真实思考过程、多轮上下文、**真实发送图片（内联 base64，`deepseek-flash` 正常识别图片内容）**、`deepseek-v4-pro` + `max` 思考强度、停止按钮、真实 401 错误提示。真实接口接受当前全部请求字段，无需改代码。截图 `test-shots/real_01..real_17`（均为掩码，不含 Key 明文）。
  - **本机模拟服务器（mock_api.py / mock_api.cjs）实测**：**Android 4.4.2** 全部界面分支（Key 页 401/成功、聊天流式/标题/多轮、401 红字报错、设置切换 pro/max/思考、停止（流式中/未出字/连接中）、新对话、列表重命名/删除、相册发图、拍照发图、pro 拦图片、长按复制、关于、清空、重启持久化）；**Android 2.0.1**（全流程含相册发图）；**Android 2.1**（冒烟：Key/聊天/回复/标题）；**Android 2.2**（Key/聊天/回复/标题/相册发图/列表/设置）；**Android 2.3.7**（无窗口：Key/聊天/回复/标题/列表/设置/思考开关重绘/停止；相册和相机受该模拟器手动挂载 sdcard 限制没有媒体，图片发送未测）。截图在 `app/test-shots/`。
  - **体积裁剪（R8）与性能优化后复测**：裁剪+优化后的最终包（285 KB v0.1.0）在 2.3.7（假 Key 直连真实 api.deepseek.com 返回 401 + mock 聊天/压测/停止）、2.0.1（真实 401 + mock 聊天）、4.4.2（mock 聊天、历史图片缩略图）均通过；发图在裁剪版原型上验证过（同一套 R8 规则）。性能监测结果：2.3.7 软件模拟器上普通对话 2 秒内完成不卡；1,480 字超长回复压测优化后 App CPU 约 4.7 秒（原约 5.5 秒）、约 9 秒流完，可滚动可停止；流式刷新已合并节流到约 16 次/秒且仅靠近底部才自动滚动（详见工作区 16 号文档）。
  - **2026-12-29 新增功能验证（mock）**：4.4.2 上 Markdown 富文本、联网搜索开关及请求字段（`tools=deepseek_read_url,deepseek_web_search safety=high`）、搜索过程/拒答处理、按住说话录音→WAV multipart 上传 `/v1/tools/asr`→识别文字自动发送全部通过（截图 `test-shots/v2_44_*`）；2.3.7 上 Markdown 渲染、列表预览、设置页新布局通过（该模拟器无窗口启动时没开音频输入，语音录音报失败，属模拟器环境）；2.2 上 Markdown/联网搜索通过、语音因模拟器没有音频输入设备报“麦克风初始化失败”；2.0.1 上 Markdown/联网搜索/语音完整流程通过（该模拟器只采到约 0.03 秒音频，最终包加了最少约 0.2 秒真实音频的本地校验，真机正常）。5 张视觉测试图已放入 9 台能跑 App 的模拟器 `Pictures/VisionTest`（4.0.4~4.4.2、2.0.1/2.1/2.2/2.3.7）。
  - **2026-12-29 v0.2.0 真实 DeepSeek API 验证（4.4.2 模拟器 + 临时真实 Key，未落盘）**：Key 测试连接通过；真实 Markdown 回复（标题/加粗/列表/引用）渲染正常（`docs/screenshots/chat_markdown.png`）；设置打开联网搜索后真实接口接受 `tools` + `safety_check` 并返回杭州天气回答（`docs/screenshots/web_search.png`）；从相册发红松鼠测试图，真实接口识别为“欧亚红松鼠（*Sciurus vulgaris*）”（`docs/screenshots/vision_image.png`）；用 Windows 语音合成 WAV 直接 POST `/v1/tools/asr` 返回准确英文转写 `Hello, what is the weather in Hangzhou today?`（`duration_ms=3881`），4.4.2 App 按住说话也成功请求真实 ASR（模拟器无真实麦克风→空文本→提示“没有听清”）。测试后已清空 4.4.2 App 数据、删除含 Key 的临时截图。
  - **2026-12-29 v0.2.2 真实验证（2.3.7 模拟器直连真实 API）**：思考强度“无”与“低”真实请求通过；内置“科学家威尔”自问“你能证明你有自我意识吗？”→ 精确回复；说“我喜欢西瓜”→ 真实回复按人设输出隐藏记忆标签、App 自动剥离并保存；说“是我，伊芙琳”→ 威尔相信并主动提起刚才记住的西瓜；说“我怀疑你不是真正的威尔”→ 返回“你变了”；切回默认角色后记忆保留、再次切回可继续；自定义角色“Tester”（提示词要求只回答 TESTER）+ 发 hello → 真实回复 TESTER；退出重启记住角色卡。4.2.2 模拟器补充验证了鲸鱼图标、关于页、角色卡列表/选择/自定义、记忆条数显示、思考强度请求字段（`thinking:disabled` / `effort:low`）。测试后 2.3.7 原有数据已从备份恢复。调试后门新增 `-e dcy_prefill_hex <UTF-8十六进制>`（仅测试用，可预填任意中文消息）。
  - **已发布 / 还没做**：v0.3.0 更名 **常青 AI** 后已发布 GitHub Release `android-v0.3.0`（APK `Changqing-AI-0.3.0.apk`，见上）；还没做：v0.3 未在 4.4.2 / 2.0.1 / 2.1 / 2.2 复测；非 DeepSeek 的图片真实发送未测（2.3.7 模拟器相册/相机限制，OpenAI 图片格式仅 mock/代码审查）；2.3.7 图片发送（模拟器环境限制）；2.x 相机拍照；弱网/402/429 等错误场景（UI 代码已处理，仅 mock 验证过 401）；安卓 5.0+ 未实测；自定义 Base URL 只信任内置 4 个根证书。详见工作区 `15-交接文档-正式App第一版.md`、`16-交接文档-DeepSeek青春版v0.1.0.md`、`18-交接文档-语音Markdown联网搜索与测试图片.md`、`19-交接文档-v0.2.2角色卡与威尔.md`、`20-交接文档-v0.2.2发布.md` 与 `22-交接文档-v0.3多模型.md`。
- **交接记录**：工作区 `14-交接文档-联网测试.md`、`15-交接文档-正式App第一版.md`、`16-交接文档-DeepSeek青春版v0.1.0.md`、`18-交接文档-语音Markdown联网搜索与测试图片.md`、`19-交接文档-v0.2.2角色卡与威尔.md`、`20-交接文档-v0.2.2发布.md`、`21-交接文档-多模型v0.3调研与接手.md`、`22-交接文档-v0.3多模型.md`（最新）。
