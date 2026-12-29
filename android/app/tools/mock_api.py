"""Local mock of api.deepseek.com for UI / protocol testing without a real API key.

Listens on 0.0.0.0:18443 with TLS (self-signed cert generated with openssl).
Handles GET /models and POST /anthropic/v1/messages (chunked SSE stream).
The app is pointed here with:
  adb shell am start -n com.skiptopic.dcy/.ChatActivity \
      -e dcy_host 10.0.2.2 -e dcy_port 18443 -e dcy_insecure 1

Any API key works except keys containing "bad" (returns HTTP 401).
Message text hints:
  "slow"  -> streams many chunks slowly (tests the stop button)
  "wait"  -> sends headers then pauses 8 seconds before any content (tests stopping before any text)
  "long"  -> longer reply
  "huge"  -> ~1500-char reply streamed fast (performance / jank test)
  image   -> reply mentions the received image size
"""
import json
import os
import socket
import ssl
import subprocess
import sys
import threading
import time

HERE = os.path.dirname(os.path.abspath(__file__))
CERT = os.path.join(HERE, "mock_cert.pem")
KEY = os.path.join(HERE, "mock_key.pem")
PORT = int(sys.argv[1]) if len(sys.argv) > 1 else 18443


def ensure_cert():
    if os.path.exists(CERT) and os.path.exists(KEY):
        return
    subprocess.check_call([
        "openssl", "req", "-x509", "-newkey", "rsa:2048", "-nodes",
        "-keyout", KEY, "-out", CERT, "-days", "3650",
        "-subj", "/CN=api.deepseek.com",
    ], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)


def log(*a):
    print(time.strftime("%H:%M:%S"), *a, flush=True)


def read_http_request(conn):
    f = conn.makefile("rb")
    line = f.readline()
    if not line:
        return None
    request_line = line.decode("latin1").strip()
    headers = {}
    while True:
        h = f.readline()
        if not h or h in (b"\r\n", b"\n"):
            break
        s = h.decode("latin1").strip()
        if ":" in s:
            k, v = s.split(":", 1)
            headers[k.strip().lower()] = v.strip()
    body = b""
    cl = headers.get("content-length")
    if cl:
        try:
            n = int(cl)
            body = f.read(n)
        except ValueError:
            pass
    return request_line, headers, body


def send_json(conn, code, reason, obj):
    data = json.dumps(obj, ensure_ascii=False).encode("utf-8")
    head = ("HTTP/1.1 %d %s\r\nContent-Type: application/json\r\nContent-Length: %d\r\nConnection: close\r\n\r\n"
            % (code, reason, len(data))).encode("latin1")
    conn.sendall(head + data)


def chunk(conn, text):
    data = text.encode("utf-8")
    conn.sendall(("%x\r\n" % len(data)).encode("latin1") + data + b"\r\n")


def sse_event(conn, event, obj):
    payload = json.dumps(obj, ensure_ascii=False)
    chunk(conn, "event: %s\ndata: %s\n\n" % (event, payload))


def describe_request(path, body):
    if not body:
        return ""
    try:
        o = json.loads(body.decode("utf-8"))
    except Exception:
        return "(non-json body %d bytes)" % len(body)
    msgs = o.get("messages", [])
    last = msgs[-1] if msgs else {}
    content = last.get("content")
    tools = [t.get("name") or t.get("type") for t in (o.get("tools") or []) if isinstance(t, dict)]
    summary = "model=%s effort=%s thinking=%s stream=%s title=%s msgs=%d tools=%s safety=%s" % (
        o.get("model"), (o.get("output_config") or {}).get("effort"),
        (o.get("thinking") or {}).get("type"), o.get("stream"),
        (o.get("title") or {}).get("enabled"), len(msgs),
        tools if tools else "-", (o.get("safety_check") or {}).get("level") or "-")
    if isinstance(content, list):
        kinds = []
        for blk in content:
            t = blk.get("type")
            if t == "image":
                kinds.append("image(len=%d)" % len(((blk.get("source") or {}).get("data") or "")))
            elif t == "text":
                kinds.append("text=%r" % (blk.get("text", "")[:40],))
        summary += " last=[%s]" % ", ".join(kinds)
    else:
        summary += " last=%r" % (str(content)[:60],)
    return summary


def handle_stream(conn, body, headers):
    key = headers.get("x-api-key", "")
    if (not key) or ("bad" in key):
        send_json(conn, 401, "Unauthorized", {"error": {"message": "Authentication Fails (mock invalid key)", "type": "authentication_error"}})
        return
    try:
        o = json.loads(body.decode("utf-8"))
    except Exception:
        send_json(conn, 400, "Bad Request", {"error": {"message": "invalid json"}})
        return
    msgs = o.get("messages", [])
    last = msgs[-1] if msgs else {}
    content = last.get("content")
    text = ""
    img_len = 0
    if isinstance(content, list):
        for blk in content:
            if blk.get("type") == "text":
                text += blk.get("text", "")
            elif blk.get("type") == "image":
                img_len = len(((blk.get("source") or {}).get("data") or ""))
    else:
        text = str(content or "")

    tools = [t.get("name") or t.get("type") for t in (o.get("tools") or []) if isinstance(t, dict)]
    if "markdown" in text:
        reply = ("## 标题测试\n\n这是**加粗文字**和*斜体文字*，还有`行内代码`。\n\n"
                 "- 第一项 **重点**\n- 第二项\n  - 子项目\n\n"
                 "1. 第一步\n2. 第二步\n\n"
                 "> 这是一段引用文字\n\n"
                 "| 名称 | 数量 |\n| --- | --- |\n| 苹果 | 3 |\n| 香蕉 | 5 |\n\n"
                 "```python\nprint(\"hello\")\nfor i in range(3):\n    print(i)\n```\n\n"
                 "---\n\n"
                 "链接：[DeepSeek](https://www.deepseek.com)，删除线：~~旧内容~~，引用标记[citation:1]。\n"
                 "公式：$x^2 + y^2 = z^2$")
    elif "refuse" in text:
        reply = "这段文字在拒绝时应该被丢弃。"
    elif "search" in text and "deepseek_web_search" in tools:
        reply = "这是**联网搜索**后的回答：今天杭州天气晴，约 12 度[citation:1]。\n\n- 来源：示例网页"
    elif "slow" in text:
        reply = "这是一个慢速回复，用来测试停止按钮。" * 30
    elif "huge" in text:
        reply = ("这是一段用于压力测试的长回复，用来观察快速流式输出时聊天页面会不会卡顿。" * 40) + "结束。"
    elif "long" in text:
        reply = ("这是一段比较长的回复，用来检查气泡的自动换行和滚动。\n" * 6) + "结束。"
    elif img_len > 0:
        reply = "我看到你发的图片了（base64 长度约 %d 个字符）。看起来是一张测试图片。" % img_len
    else:
        reply = "你好！我是 DeepSeek（本地模拟服务器）。你刚才说：“%s”。" % text[:60]
    thinking_text = "用户发来消息，我需要先想一想怎么回答。让我组织一下语言，给出一个清楚、友好的回复。"

    conn.sendall(("HTTP/1.1 200 OK\r\nContent-Type: text/event-stream; charset=utf-8\r\n"
                  "Cache-Control: no-cache\r\nTransfer-Encoding: chunked\r\nConnection: close\r\n\r\n").encode("latin1"))
    if "wait" in text:
        time.sleep(8)
    sse_event(conn, "message_start", {"type": "message_start", "message": {"id": "msg_mock", "model": o.get("model", "deepseek-flash"), "usage": {"input_tokens": 10, "output_tokens": 0}}})
    sse_event(conn, "content_block_start", {"type": "content_block_start", "index": 0, "content_block": {"type": "thinking", "thinking": ""}})
    delay = 0.25 if "slow" in text else (0.01 if "huge" in text else 0.03)
    step = 4
    for i in range(0, len(thinking_text), step):
        sse_event(conn, "content_block_delta", {"type": "content_block_delta", "index": 0, "delta": {"type": "thinking_delta", "thinking": thinking_text[i:i + step]}})
        time.sleep(delay)
    sse_event(conn, "content_block_stop", {"type": "content_block_stop", "index": 0})
    if "search" in text and "deepseek_web_search" in tools:
        # Simulate extended-mode server tool blocks before the final answer.
        sse_event(conn, "content_block_start", {"type": "content_block_start", "index": 1, "content_block": {
            "type": "server_tool_use", "id": "srvtoolu_s_0_" + "0" * 32,
            "name": "deepseek_web_search", "input": {"action": "search", "queries": ["杭州天气"]},
            "caller": {"type": "direct"}, "kind": "search"}})
        sse_event(conn, "content_block_start", {"type": "content_block_start", "index": 2, "content_block": {
            "type": "web_search_tool_result", "tool_use_id": "srvtoolu_s_0_" + "0" * 32,
            "content": [{"type": "web_search_result", "title": "杭州天气预报", "url": "https://example.com/weather",
                         "snippet": "今天晴，12 度", "site_icon": None, "site_name": "示例天气",
                         "encrypted_content": "x", "page_age": None}], "kind": "search"}})
        sse_event(conn, "content_block_start", {"type": "content_block_start", "index": 3, "content_block": {"type": "text", "text": ""}})
        sse_event(conn, "content_block_delta", {"type": "content_block_delta", "index": 3, "delta": {"type": "text_delta", "text": "先查一下天气。\n\n"}})
        sse_event(conn, "content_block_stop", {"type": "content_block_stop", "index": 3})
        idx_text = 4
    else:
        idx_text = 1
    sse_event(conn, "content_block_start", {"type": "content_block_start", "index": idx_text, "content_block": {"type": "text", "text": ""}})
    for i in range(0, len(reply), step):
        sse_event(conn, "content_block_delta", {"type": "content_block_delta", "index": idx_text, "delta": {"type": "text_delta", "text": reply[i:i + step]}})
        time.sleep(delay)
    sse_event(conn, "content_block_stop", {"type": "content_block_stop", "index": idx_text})
    delta = {"stop_reason": "refusal" if "refuse" in text else "end_turn", "stop_sequence": None}
    if (o.get("title") or {}).get("enabled"):
        delta["title"] = "关于水管的问题"
    sse_event(conn, "message_delta", {"type": "message_delta", "delta": delta, "usage": {"output_tokens": 20}})
    sse_event(conn, "message_stop", {"type": "message_stop"})
    conn.sendall(b"0\r\n\r\n")


def handle(conn, addr):
    try:
        req = read_http_request(conn)
        if not req:
            return
        request_line, headers, body = req
        parts = request_line.split(" ")
        method, path = parts[0], (parts[1] if len(parts) > 1 else "/")
        log("REQ", method, path, "from", addr[0], describe_request(path, body))
        if method == "GET" and path == "/models":
            auth = headers.get("authorization", "")
            if "bad" in auth or len(auth) < 10:
                send_json(conn, 401, "Unauthorized", {"error": {"message": "Authentication Fails (mock invalid key)", "type": "authentication_error"}})
            else:
                send_json(conn, 200, "OK", {"object": "list", "data": [{"id": "deepseek-flash"}, {"id": "deepseek-v4-pro"}]})
        elif method == "POST" and path == "/anthropic/v1/messages":
            handle_stream(conn, body, headers)
        elif method == "POST" and path == "/v1/tools/asr":
            auth = headers.get("authorization", "")
            if "bad" in auth or len(auth) < 10:
                send_json(conn, 401, "Unauthorized", {"error": {"message": "Authentication Fails (mock invalid key)"}})
            elif b"RIFF" not in body or b"WAVE" not in body:
                log("  ASR bad audio: content-type=%s len=%d" % (headers.get("content-type", ""), len(body)))
                send_json(conn, 400, "Bad Request", {"error": {"message": "file must be WAV"}})
            else:
                log("  ASR ok: content-type=%s len=%d riff=%s" % (
                    headers.get("content-type", ""), len(body), body.find(b"RIFF") >= 0))
                send_json(conn, 200, "OK", {"text": "语音测试：杭州今天天气怎么样"})
        else:
            send_json(conn, 404, "Not Found", {"error": {"message": "not found: " + path}})
    except Exception as e:
        log("ERR", repr(e))
    finally:
        try:
            conn.close()
        except Exception:
            pass


def main():
    ensure_cert()
    ctx = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    ctx.load_cert_chain(CERT, KEY)
    try:
        ctx.set_ciphers("AES256-SHA:AES128-SHA:@SECLEVEL=0")
    except Exception as e:
        log("set_ciphers failed:", e)
    ctx.minimum_version = ssl.TLSVersion.TLSv1_2
    srv = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    srv.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    srv.bind(("0.0.0.0", PORT))
    srv.listen(8)
    log("mock api listening on 0.0.0.0:%d (TLS, self-signed)" % PORT)
    while True:
        raw, addr = srv.accept()
        try:
            conn = ctx.wrap_socket(raw, server_side=True)
        except Exception as e:
            log("TLS handshake failed from", addr, repr(e))
            try:
                raw.close()
            except Exception:
                pass
            continue
        threading.Thread(target=handle, args=(conn, addr), daemon=True).start()


if __name__ == "__main__":
    main()
