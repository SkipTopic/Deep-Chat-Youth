# DCY 联网测试 App（第 0 步）

一个最小的安卓测试 App：在 **Android 1.1 / 1.5 / 1.6 / 2.0.1 / 2.1 / 2.2 / 2.3.7 / 4.4.2** 上验证能否连上 DeepSeek 官方接口。

- 包名：`com.skiptopic.dcy.connecttest`
- 应用名：DCY联网测试
- minSdk 2 / targetSdk 27；只申请 `INTERNET` 权限，不读写手机文件
- 打开后自动开始测试（约 1 秒后），也可以点“重新测试”；结果同时显示在界面上并写到 logcat（tag `DCYTEST`）
- 不带 API Key 请求 `GET https://api.deepseek.com/models`，收到 **HTTP 401** 就说明 DNS → TCP → TLS（SNI + 证书校验）→ HTTP 全通

## 测试项

| 编号 | 内容 | 说明 |
| --- | --- | --- |
| T1 | DNS 解析 | 系统解析 `api.deepseek.com` 得到哪些地址（v4/v6），取第一个 IPv4 |
| T2a/T2b | TCP 连接 443 | 直连 IPv4 / 按域名连接 |
| T5 | **SpongyCastle 纯 Java TLS** | 自带 TLS 模块，显式发送 SNI，校验证书链到内置的 DigiCert Global Root G2 根证书 + 主机名；不依赖系统 TLS |
| T3 | 系统 HTTPS（默认信任） | `HttpsURLConnection`，用系统自带证书库 |
| T4a | 系统 HTTPS + 内置根证书 | `HttpsURLConnection` + 自定义 `X509TrustManager`（只信内置根证书 + 主机名） |
| T4b | 系统 SSLSocket + 内置根证书 | 在已连好的 IPv4 socket 上用 `SSLSocketFactory.createSocket(sock, host, port, true)`，看系统 TLS 会不会带 SNI |

> 顺序上 T5 排在系统 TLS 测试之前：实测 Android 1.x 的系统 `SSLSocket` 关闭后可能有残留字节写到下一个被复用的 socket 上，会污染后面的连接（不是 App 本身的问题；最终 App 在 1.x/2.x 只用 T5 的纯 Java TLS，不会碰系统 TLS）。

## 实测结果（2026-12-28，8 台模拟器全部通过 T5）

| 系统 | T3 系统默认信任 | T4a 系统 HTTPS + 内置根证书 | T5 SpongyCastle 纯 Java TLS | 结论 |
| --- | --- | --- | --- | --- |
| 1.1 | 失败（不认识根证书） | 失败（服务器给 `*.unionpayintl.com` 证书：系统 TLS 不带 SNI） | ✅ HTTP 401，0.51s | 必须用自带 TLS |
| 1.5 | 失败 | 失败（同上，无 SNI） | ✅ 401，0.62s | 必须用自带 TLS |
| 1.6 | 失败 | 失败（同上，无 SNI） | ✅ 401，0.51s | 必须用自带 TLS |
| 2.0.1 | 失败 | 失败（同上，无 SNI） | ✅ 401，0.56s | 必须用自带 TLS |
| 2.1 | 失败 | 失败（同上，无 SNI） | ✅ 401，0.50s | 必须用自带 TLS |
| 2.2 | 失败 | 失败（同上，无 SNI） | ✅ 401，0.58s | 必须用自带 TLS |
| 2.3.7 | 失败（根证书不在系统库） | ✅ TLS+SNI 正常、到 401（0.60s）；2.x 的 `HttpsURLConnection` 遇到“401 且无 WWW-Authenticate”会抛 `Received authentication challenge is null`（有 Key 正常 200 时不受影响） | ✅ 401，1.98s（含首次加载类） | 系统 TLS 或自带 TLS 都行 |
| 4.4.2 | 失败（根证书不在系统库） | ✅ HTTP 401 OK，0.41s | ✅ 401，1.51s（含首次加载类） | 系统 TLS 或自带 TLS 都行 |

T5 在 8 台上协商结果一致：TLS 1.2 + `TLS_RSA_WITH_AES_256_CBC_SHA`，证书链 `api.deepseek.com -> TrustAsia DV TLS RSA CA 2025 -> DigiCert Global Root G2`，响应体是 DeepSeek 的 `authentication_error` JSON。

**注意（模拟器时钟）**：2.3.7 / 4.4.2 这两台 30.3.5 引擎的模拟器开机时间是 1970 年（1.1~2.2 老模拟器时间正常）。时间不对会导致证书“尚未生效”校验失败，所以测试 App 在发现系统时间早于 2024 年时会在日志里打 `WARN` 并**放宽日期校验**（签名、证书链、主机名照常校验）。真机如果时间不对，最终 App 应提示用户把日期调对。

## 构建

不需要 Gradle/Android Studio，用本机已有工具（JDK 17 + build-tools 35.0.0 + 老版 aapt1）：

```bat
:: 双击 build.bat，或：
powershell -NoProfile -ExecutionPolicy Bypass -File C:\Users\admin\Desktop\小涂\Deep-Chat-Youth\android\connect-test\build.ps1
```

产物：`dist\DCY-ConnectTest.apk`（约 1.4 MB，v1+v2 签名；`build\` 是中间产物，`keystore\` 是调试签名，都被 .gitignore 忽略）。

构建要点：
- 资源用老版 aapt1（`D:\Android\thirdparty_2x\old-build-tools\aapt.exe`）+ `--utf16`，保证 2.0.1/2.1 和 1.x 能读（1.1 实测中文显示正常）；aapt 的 `-I` 用 android-6 的 jar（要认识 `targetSdkVersion` 属性），javac 的 `-bootclasspath` 用 android-2 的 jar（防止代码用到新 API）
- 源码 `-source 1.7 -target 1.7`，`d8 --min-api 2` 产出 dex 035
- SpongyCastle 的 `prov-1.58.0.0.jar` + `core-1.58.0.0.jar` 一起进 dex（包名 `org.spongycastle`，避开老系统自带的 `org.bouncycastle` 冲突）
- 签名 `--v1-signing-enabled true --min-sdk-version 2`

## 安装与运行（模拟器）

```bat
adb -s emulator-5570 install -r dist\DCY-ConnectTest.apk
adb -s emulator-5570 logcat -c
adb -s emulator-5570 shell am start -n com.skiptopic.dcy.connecttest/.MainActivity
adb -s emulator-5570 logcat -d | findstr DCYTEST
```

- 端口：1.1/1.5/1.6/2.0.1/2.1/2.2 都是 `emulator-5570`（`D:\Android\thirdparty_2x`，一次只能开一台）；2.3.7 = `emulator-5554`；4.4.2 = `emulator-5556`
- **Android 1.1 模拟器要先设 DNS**：`adb -s emulator-5570 shell setprop net.dns1 10.0.2.3`（1.1 的解析器读 `net.dns1`，开机只自动设了 `net.eth0.dns1`；1.5 起不用管）
- 第三方的老模拟器（1.x/2.x）如果从命令行/脚本直接启动会报 `SocketWaiter.cpp ... isValidFd(fd). fd 1956 max1024`（继承句柄太多），用双击 `D:\Android\thirdparty_2x\启动安卓*.bat`（或 `explorer.exe 那个bat`）启动就正常
- 2.3.7 / 4.4.2 用 30.3.5 引擎 `-no-window` 无窗口模式跑最稳（命令见 AGENTS.md 第四节）
- 调试用 Intent 参数（可选）：`-e host 域名`、`-e ip 目标IP`、`-e port 端口`、`-e only t5`（只跑 T5）

## 目录结构

```
connect-test/
  AndroidManifest.xml
  res/layout/main.xml            简单界面：标题、两个按钮、可滚动日志
  res/values/strings.xml
  src/com/skiptopic/dcy/connecttest/
    MainActivity.java            界面 + 后台线程 + logcat(tag DCYTEST)
    TestRunner.java              T1~T5 测试流程（超时 15s 连接 / 20s 读取）
    PinnedTlsClient.java         SpongyCastle TlsClient：SNI + 校验回调
    PinnedTrustManager.java      系统 TLS 用的自定义 X509TrustManager
    CertVerifier.java            证书链/有效期/主机名校验（只用老 API）
    RootCert.java                内置 DigiCert Global Root G2 PEM
  build.ps1 / build.bat
  tools/
    TlsProbe.java                同一套 SpongyCastle 客户端在电脑 JVM 上跑，做对照实验
    local_listener.py            本机监听 18443，看模拟器发来的字节
    tcp_proxy.py                 本机转发到 api.deepseek.com:443，双向打印字节（排查用）
  test-results/android-*.txt     8 台模拟器的完整 logcat 结果
  test-shots/                    截图：android11.png（1.1 界面）、android44.png（4.4.2 界面）
  dist/DCY-ConnectTest.apk       构建产物
```

## 对第 1 步（正式 App）的结论

1. **1.1 ~ 2.2 系统 TLS 完全没戏**（不带 SNI，服务器给的是 `*.unionpayintl.com` 证书；也不认识 DigiCert G2 根证书），必须用 App 自带的纯 Java TLS。
2. **SpongyCastle 1.58 的 `TlsClientProtocol` 在 8 台模拟器（1.1 ~ 4.4.2）全部可用**，显式 SNI + 内置根证书 + 主机名校验；握手 0.36~0.5 秒（1.x/2.x 模拟器），首次加载类约 1.4~2 秒（2.3/4.4 模拟器）；APK 增加约 1.4 MB；在 1.1（32MB 堆）上跑没有内存问题。
3. **建议正式 App 统一用 SpongyCastle 这一套 TLS + 自己写 HTTP/1.1**（GET/POST、SSE 流式解析、base64 图片）给所有版本用：只有一条代码路径，不用管各版本系统 TLS 的差异；2.3 的 `401 无 WWW-Authenticate` 怪异常也就不会遇到。
   备选：2.3+ 用系统 `HttpsURLConnection` + 自定义 TrustManager（0.4~0.6 秒，APK 更小），≤2.2 用 SpongyCastle；代价是两套网络代码 + 要处理 2.3 的 401 异常。
4. 发消息/带 Key 的真实请求（`POST /anthropic/v1/messages`）第 1 步再测；本次只验证了不带 Key 的 `GET /models`（401 即通）。
