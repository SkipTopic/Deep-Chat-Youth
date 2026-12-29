# Deep-Chat-Youth · 安卓工程（android/）

这个目录放 Deep-Chat-Youth 的安卓原生代码（纯 Java，不用 Gradle/AndroidX，兼容老安卓，minSdk 6 = Android 2.0.1）。

```
android/
  libs/                 SpongyCastle 1.58.0.0（prov + core 两个 jar，纯 Java TLS 用；来源 Maven Central）
  connect-test/         第 0 步联网测试 App（8 台老模拟器全部打通 api.deepseek.com，见其 README.md）
  app/                  正式 App（DeepSeek 青春版，包名 com.skiptopic.dcy，v0.2.2）
    AndroidManifest.xml   minSdk 6 / targetSdk 27，只申请 INTERNET + RECORD_AUDIO 权限
    src/com/skiptopic/dcy/
      ChatActivity.java       聊天页（流式渲染、Markdown 排版、停止、发图、语音输入、新对话、长按复制、自动标题）
      ChatListActivity.java   聊天记录页（卡片、切换、长按重命名/删除）
      SettingsActivity.java   设置页（角色卡、模型、思考强度（无/低/高/最高）、显示思考过程、联网搜索、清空记录、关于）
      CardsActivity.java      角色卡列表/切换（默认、科学家威尔、自定义角色；长按威尔查看/清空记忆）
      CardEditActivity.java   添加/编辑/删除自定义角色卡（名称 + 提示词）
      Cards.java              角色卡与威尔记忆存储（cards.json / card_memory.json）、威尔人设与状态机、隐藏记忆标记解析
      KeyActivity.java        API Key 填写 / 测试连接
      Markdown.java           轻量 Markdown → Android Spannable 富文本（不依赖第三方库，流式安全）
      VoiceRecorder.java      AudioRecord 录音（16kHz 单声道 16-bit WAV，失败自动退 8kHz，最长 60 秒）
      Api.java / HttpClient.java / PinnedTlsClient.java / CertVerifier.java / RootCert.java
                              纯 Java TLS + 手写 HTTP/1.1 + Anthropic 兼容 Messages API + SSE + ASR multipart
      Store.java / Msg.java / Prefs.java / PhotoUtil.java / Ui.java
    res/                    布局 / 圆角背景 / 图标（含麦克风 ic_mic）/ 字符串
    tools/mock_api.py       本机模拟服务器（TLS 自签 + chunked SSE + /v1/tools/asr，不花钱测 UI）
    tools/mock_api.cjs      同上 Node 版（本机没有 Python 时用 node 跑）
    r8-rules.pro            R8 裁剪规则（保留 App 类、裁剪 SpongyCastle 未用类）
    build.ps1 / build.bat   构建脚本（aapt1 --utf16 + javac 1.7 + R8 裁剪与 dex（min-api 6）+ zipalign + apksigner v1/v2）
    dist/DeepSeek-Youth-0.2.2.apk   构建产物（376,053 字节 / 约 367 KB，未跟踪）
    test-shots/             模拟器实测截图（4.4.2、2.0.1、2.1、2.2、2.3.7、真实 API、R8 裁剪验证、性能监测、v2_* 新功能）
  vision-test/            视觉测试用 5 张图片（01_animal / 02_landscape / 03_food / 04_text_sign / 05_chart_clock）
```

## 正式 App v0.2.2（DeepSeek 青春版）

- **定位**：给安卓 2.0.1 ~ 4.4+ 老手机用的 DeepSeek 原生聊天 App。用户只需填自己的 DeepSeek API Key（直连官方 `api.deepseek.com`，无后端、无登录）；短信式左右气泡聊天；默认隐藏思考过程（设置里可开，思考强度 无/低/高/最高 可选，模型默认 `deepseek-flash`，可切 `deepseek-v4-pro`）；第一轮自动生成标题；多会话聊天记录（长按重命名/删除）；拍照/相册发图（缩到 ≤768px JPEG base64，只放 App 私有目录）；**语音输入**（麦克风按钮 → 按住说话 → DeepSeek ASR `/v1/tools/asr` → 自动作为提问发送）；**Markdown 富文本渲染**（原生 Spannable，不加第三方库）；**设置页联网搜索开关**（默认关闭，开启后请求带 `deepseek_web_search` + `deepseek_read_url` + `safety_check: high`，仅支持 `deepseek-flash`）；**v0.2.2 新增：鲸鱼启动图标（去绿幕）、角色卡（默认/科学家威尔/自定义角色）、威尔状态机与持久记忆、思考强度“无”“低”、新关于页（SkipTopic/《超验骇客》/感谢 DeepSeek 开源）**；清空记录；关于。
- **隐私**：只申请 `INTERNET` + `RECORD_AUDIO` 权限，不读取/不修改手机里的任何文件；聊天记录和设置只存在 App 私有目录（`/data/data/com.skiptopic.dcy`），卸载即删；录音只在按住说话时采集，上传识别后即丢弃，不保存录音文件。
- **构建**（本机已有 JDK17、build-tools 35.0.0、老 aapt1、thirdparty_2x 的 android-6 平台）：
  ```
  powershell -NoProfile -ExecutionPolicy Bypass -File C:\Users\admin\Desktop\小涂\Deep-Chat-Youth\android\app\build.ps1
  ```
  产物：`app\dist\DeepSeek-Youth-0.2.2.apk`（**376,053 字节 / 约 367 KB**，SHA-256 `3BC2758AEFDF129D19B41801F29E6AAC7F4986E6E5231C58D558E68E52E846B4`，versionCode 4 / versionName 0.2.2，v1+v2 签名，包名 `com.skiptopic.dcy`）。构建脚本里的 R8 会把整个 SpongyCastle 里没用到的类裁掉；规则在 `r8-rules.pro`。
- **用本机模拟服务器测试（不花钱）**：
  ```
  :: 启动模拟服务器（0.0.0.0:18443，自签 TLS；Key 里含 bad 返回 401；消息含 slow/wait/long/huge 有特殊流式行为）
  cd /d C:\Users\admin\Desktop\小涂\Deep-Chat-Youth\android\app
  python tools\mock_api.py 18443
  :: 本机没有 Python 时用 Node 版（功能更全）：
  node tools\mock_api.cjs 18443

  :: 调试后门：启动时带参数指向本机 mock（正常点图标启动不生效，仍连 api.deepseek.com:443）
  adb shell am start -n com.skiptopic.dcy/.ChatActivity -e dcy_host 10.0.2.2 -e dcy_port 18443 -e dcy_insecure 1
  ```
  mock 消息关键词：`slow` = 慢速流式（测停止按钮）；`wait` = 发完响应头先停 8 秒（测“一个字没收到时停止”）；`long` = 长回复；`huge` = 约 1,480 字的长回复并快速推送（性能/卡顿压测）；`markdown` = 返回标题/加粗/斜体/代码/列表/引用/表格/链接/删除线/公式等富文本测试回复；`search` = 当请求带 `deepseek_web_search` 工具时返回搜索过程事件（`server_tool_use` + `web_search_tool_result`）与搜索结果回答；`refuse` = 以 `stop_reason: refusal` 结束（测拒答）；带图片时回复提到图片 base64 长度；第一轮带 `title` 参数时返回标题“关于水管的问题”。`POST /v1/tools/asr` 会校验 multipart 里是 WAV（含 RIFF/WAVE）并返回 `{"text":"语音测试：杭州今天天气怎么样"}`。
- **测试情况**：
  - **真实 DeepSeek API 端到端（2026-12-29，4.4.2 模拟器直连 api.deepseek.com，全部通过）**：Key 测试连接、真实流式回复、默认隐藏思考、服务端返回标题（`title:{enabled:true}` → “Hello greeting”）、打开思考显示真实思考过程、多轮上下文、**真实发送图片（内联 base64，`deepseek-flash` 正常识别图片内容）**、`deepseek-v4-pro` + `max` 思考强度、停止按钮、真实 401 错误提示。真实接口接受当前全部请求字段，无需改代码。截图 `test-shots/real_01..real_17`（均为掩码，不含 Key 明文）。
  - **本机模拟服务器（mock_api.py）实测**：**Android 4.4.2** 全部界面分支（Key 页 401/成功、聊天流式/标题/多轮、401 红字报错、设置切换 pro/max/思考、停止（流式中/未出字/连接中）、新对话、列表重命名/删除、相册发图、拍照发图、pro 拦图片、长按复制、关于、清空、重启持久化）；**Android 2.0.1**（全流程含相册发图）；**Android 2.1**（冒烟：Key/聊天/回复/标题）；**Android 2.2**（Key/聊天/回复/标题/相册发图/列表/设置）；**Android 2.3.7**（无窗口：Key/聊天/回复/标题/列表/设置/思考开关重绘/停止；相册和相机受该模拟器手动挂载 sdcard 限制没有媒体，图片发送未测）。截图在 `app/test-shots/`（共 124 张）。
  - **体积裁剪（R8）与性能优化后复测**：裁剪+优化后的最终包（285 KB）在 2.3.7（假 Key 直连真实 api.deepseek.com 返回 401 + mock 聊天/压测/停止）、2.0.1（真实 401 + mock 聊天）、4.4.2（mock 聊天、历史图片缩略图）均通过；发图在裁剪版原型上验证过（同一套 R8 规则）。性能监测结果：2.3.7 软件模拟器上普通对话 2 秒内完成不卡；1,480 字超长回复压测优化后 App CPU 约 4.7 秒（原约 5.5 秒）、约 9 秒流完，可滚动可停止；流式刷新已合并节流到约 16 次/秒且仅靠近底部才自动滚动（详见工作区 16 号文档）。
  - **2026-12-29 新增功能验证（mock）**：4.4.2 上 Markdown 富文本、联网搜索开关及请求字段（`tools=deepseek_read_url,deepseek_web_search safety=high`）、搜索过程/拒答处理、按住说话录音→WAV multipart 上传 `/v1/tools/asr`→识别文字自动发送全部通过（截图 `test-shots/v2_44_*`）；2.3.7 上 Markdown 渲染、列表预览、设置页新布局通过（该模拟器无窗口启动时没开音频输入，语音录音报失败，属模拟器环境）；2.2 上 Markdown/联网搜索通过、语音因模拟器没有音频输入设备报“麦克风初始化失败”；2.0.1 上 Markdown/联网搜索/语音完整流程通过（该模拟器只采到约 0.03 秒音频，最终包加了最少约 0.2 秒真实音频的本地校验，真机正常）。5 张视觉测试图已放入 9 台能跑 App 的模拟器 `Pictures/VisionTest`（4.0.4~4.4.2、2.0.1/2.1/2.2/2.3.7）。
  - **2026-12-29 v0.2.0 真实 DeepSeek API 验证（4.4.2 模拟器 + 临时真实 Key，未落盘）**：Key 测试连接通过；真实 Markdown 回复（标题/加粗/列表/引用）渲染正常（`docs/screenshots/chat_markdown.png`）；设置打开联网搜索后真实接口接受 `tools` + `safety_check` 并返回杭州天气回答（`docs/screenshots/web_search.png`）；从相册发红松鼠测试图，真实接口识别为“欧亚红松鼠（*Sciurus vulgaris*）”（`docs/screenshots/vision_image.png`）；用 Windows 语音合成 WAV 直接 POST `/v1/tools/asr` 返回准确英文转写 `Hello, what is the weather in Hangzhou today?`（`duration_ms=3881`），4.4.2 App 按住说话也成功请求真实 ASR（模拟器无真实麦克风→空文本→提示“没有听清”）。测试后已清空 4.4.2 App 数据、删除含 Key 的临时截图。
  - **2026-12-29 v0.2.2 真实验证（2.3.7 模拟器直连真实 API）**：思考强度“无”与“低”真实请求通过；内置“科学家威尔”自问“你能证明你有自我意识吗？”→ 精确回复；说“我喜欢西瓜”→ 真实回复按人设输出隐藏记忆标签、App 自动剥离并保存；说“是我，伊芙琳”→ 威尔相信并主动提起刚才记住的西瓜；说“我怀疑你不是真正的威尔”→ 返回“你变了”；切回默认角色后记忆保留、再次切回可继续；自定义角色“Tester”（提示词要求只回答 TESTER）+ 发 hello → 真实回复 TESTER；退出重启记住角色卡。4.2.2 模拟器补充验证了鲸鱼图标、关于页、角色卡列表/选择/自定义、记忆条数显示、思考强度请求字段（`thinking:disabled` / `effort:low`）。测试后 2.3.7 原有数据已从备份恢复。调试后门新增 `-e dcy_prefill_hex <UTF-8十六进制>`（仅测试用，可预填任意中文消息）。
  - **还没做**：2.3.7 图片发送（模拟器环境限制）；2.x 相机拍照；弱网/402/429 等错误场景（UI 代码已处理，仅 mock 验证过 401）；安卓 5.0+ 未实测。详见工作区 `15-交接文档-正式App第一版.md`、`16-交接文档-DeepSeek青春版v0.1.0.md`、`18-交接文档-语音Markdown联网搜索与测试图片.md` 与 `19-交接文档-v0.2.2角色卡与威尔.md`。
- **交接记录**：工作区 `14-交接文档-联网测试.md`、`15-交接文档-正式App第一版.md`、`16-交接文档-DeepSeek青春版v0.1.0.md`、`18-交接文档-语音Markdown联网搜索与测试图片.md`、`19-交接文档-v0.2.2角色卡与威尔.md`（最新）。
