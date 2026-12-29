# Deep-Chat-Youth · 安卓工程（android/）

这个目录放 Deep-Chat-Youth 的安卓原生代码（纯 Java，不用 Gradle/AndroidX，兼容老安卓，minSdk 6 = Android 2.0.1）。

```
android/
  libs/                 SpongyCastle 1.58.0.0（prov + core 两个 jar，纯 Java TLS 用；来源 Maven Central）
  connect-test/         第 0 步联网测试 App（8 台老模拟器全部打通 api.deepseek.com，见其 README.md）
  app/                  正式 App（DeepSeek 青春版，包名 com.skiptopic.dcy，v0.1.0）
    AndroidManifest.xml   minSdk 6 / targetSdk 27，只申请 INTERNET 权限
    src/com/skiptopic/dcy/
      ChatActivity.java       聊天页（流式渲染、停止、发图、新对话、长按复制、自动标题）
      ChatListActivity.java   聊天记录页（卡片、切换、长按重命名/删除）
      SettingsActivity.java   设置页（模型、思考强度、显示思考过程、清空记录、关于）
      KeyActivity.java        API Key 填写 / 测试连接
      Api.java / HttpClient.java / PinnedTlsClient.java / CertVerifier.java / RootCert.java
                              纯 Java TLS + 手写 HTTP/1.1 + Anthropic 兼容 Messages API + SSE
      Store.java / Msg.java / Prefs.java / PhotoUtil.java / Ui.java
    res/                    布局 / 圆角背景 / 图标 / 字符串
    tools/mock_api.py       本机模拟服务器（TLS 自签 + chunked SSE，不花钱测 UI）
    r8-rules.pro            R8 裁剪规则（保留 App 类、裁剪 SpongyCastle 未用类）
    build.ps1 / build.bat   构建脚本（aapt1 --utf16 + javac 1.7 + R8 裁剪与 dex（min-api 6）+ zipalign + apksigner v1/v2）
    dist/DeepSeek-Youth-0.1.0.apk   构建产物（285,004 字节 / 约 278 KB，未跟踪）
    test-shots/             模拟器实测截图 124 张（4.4.2、2.0.1、2.1、2.2、2.3.7、真实 API、R8 裁剪验证、性能监测）
```

## 正式 App v0.1.0（DeepSeek 青春版）

- **定位**：给安卓 2.0.1 ~ 4.4+ 老手机用的 DeepSeek 原生聊天 App。用户只需填自己的 DeepSeek API Key（直连官方 `api.deepseek.com`，无后端、无登录）；短信式左右气泡聊天；默认隐藏思考过程（设置里可开，思考强度 high/max 可选，模型默认 `deepseek-flash`，可切 `deepseek-v4-pro`）；第一轮自动生成标题；多会话聊天记录（长按重命名/删除）；拍照/相册发图（缩到 ≤768px JPEG base64，只放 App 私有目录）；清空记录；关于。
- **隐私**：只申请 `INTERNET` 权限，不读取/不修改手机里的任何文件；聊天记录和设置只存在 App 私有目录（`/data/data/com.skiptopic.dcy`），卸载即删。
- **构建**（本机已有 JDK17、build-tools 35.0.0、老 aapt1、thirdparty_2x 的 android-6 平台）：
  ```
  powershell -NoProfile -ExecutionPolicy Bypass -File C:\Users\admin\Desktop\小涂\Deep-Chat-Youth\android\app\build.ps1
  ```
  产物：`app\dist\DeepSeek-Youth-0.1.0.apk`（**285,004 字节 / 约 278 KB**，SHA-256 `871B5020BEF56EF90316D41CAB410F014921935659F1E0B19D0B6FA4B916C397`，v1+v2 签名，包名 `com.skiptopic.dcy`）。构建脚本里的 R8 会把整个 SpongyCastle 里没用到的类裁掉（原 1,452,364 字节 → 285,004 字节，缩小约 80%）；规则在 `r8-rules.pro`。
- **用本机模拟服务器测试（不花钱）**：
  ```
  :: 启动模拟服务器（0.0.0.0:18443，自签 TLS；Key 里含 bad 返回 401；消息含 slow/wait/long/huge 有特殊流式行为）
  cd /d C:\Users\admin\Desktop\小涂\Deep-Chat-Youth\android\app
  python tools\mock_api.py 18443

  :: 调试后门：启动时带参数指向本机 mock（正常点图标启动不生效，仍连 api.deepseek.com:443）
  adb shell am start -n com.skiptopic.dcy/.ChatActivity -e dcy_host 10.0.2.2 -e dcy_port 18443 -e dcy_insecure 1
  ```
  `mock_api.py` 消息关键词：`slow` = 慢速流式（测停止按钮）；`wait` = 发完响应头先停 8 秒（测“一个字没收到时停止”）；`long` = 长回复；`huge` = 约 1,480 字的长回复并快速推送（性能/卡顿压测）；带图片时回复提到图片 base64 长度；第一轮带 `title` 参数时返回标题“关于水管的问题”。
- **测试情况**：
  - **真实 DeepSeek API 端到端（2026-12-29，4.4.2 模拟器直连 api.deepseek.com，全部通过）**：Key 测试连接、真实流式回复、默认隐藏思考、服务端返回标题（`title:{enabled:true}` → “Hello greeting”）、打开思考显示真实思考过程、多轮上下文、**真实发送图片（内联 base64，`deepseek-flash` 正常识别图片内容）**、`deepseek-v4-pro` + `max` 思考强度、停止按钮、真实 401 错误提示。真实接口接受当前全部请求字段，无需改代码。截图 `test-shots/real_01..real_17`（均为掩码，不含 Key 明文）。
  - **本机模拟服务器（mock_api.py）实测**：**Android 4.4.2** 全部界面分支（Key 页 401/成功、聊天流式/标题/多轮、401 红字报错、设置切换 pro/max/思考、停止（流式中/未出字/连接中）、新对话、列表重命名/删除、相册发图、拍照发图、pro 拦图片、长按复制、关于、清空、重启持久化）；**Android 2.0.1**（全流程含相册发图）；**Android 2.1**（冒烟：Key/聊天/回复/标题）；**Android 2.2**（Key/聊天/回复/标题/相册发图/列表/设置）；**Android 2.3.7**（无窗口：Key/聊天/回复/标题/列表/设置/思考开关重绘/停止；相册和相机受该模拟器手动挂载 sdcard 限制没有媒体，图片发送未测）。截图在 `app/test-shots/`（共 124 张）。
  - **体积裁剪（R8）与性能优化后复测**：裁剪+优化后的最终包（285 KB）在 2.3.7（假 Key 直连真实 api.deepseek.com 返回 401 + mock 聊天/压测/停止）、2.0.1（真实 401 + mock 聊天）、4.4.2（mock 聊天、历史图片缩略图）均通过；发图在裁剪版原型上验证过（同一套 R8 规则）。性能监测结果：2.3.7 软件模拟器上普通对话 2 秒内完成不卡；1,480 字超长回复压测优化后 App CPU 约 4.7 秒（原约 5.5 秒）、约 9 秒流完，可滚动可停止；流式刷新已合并节流到约 16 次/秒且仅靠近底部才自动滚动（详见工作区 16 号文档）。
  - **还没做**：2.3.7 图片发送（模拟器环境限制）；2.x 相机拍照；弱网/402/429 等错误场景（UI 代码已处理，仅 mock 验证过 401）；2.1/2.2 未复测裁剪版；安卓 5.0+ 未实测。详见工作区 `15-交接文档-正式App第一版.md` 第七、八、九节与 `16-交接文档-DeepSeek青春版v0.1.0.md`。
- **交接记录**：工作区 `14-交接文档-联网测试.md`、`15-交接文档-正式App第一版.md`、`16-交接文档-DeepSeek青春版v0.1.0.md`（最新收尾）。
