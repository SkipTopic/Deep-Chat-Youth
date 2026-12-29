package com.skiptopic.dcy;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Network layer: DeepSeek Anthropic-compatible Messages API (streaming SSE) and
 * generic OpenAI-compatible /chat/completions (streaming SSE) over the pure-Java
 * TLS connection. No Android classes are used here.
 */
class Api {
    static final String DEFAULT_HOST = "api.deepseek.com";
    static String host = DEFAULT_HOST;
    static int port = 443;
    static boolean insecure = false; // debug only: local mock server
    /** Debug backdoor: redirect requests to host/port/insecure instead of the provider's host. */
    static boolean debugTarget = false;

    static final String MODEL_FLASH = "deepseek-flash";
    static final String MODEL_PRO = "deepseek-v4-pro";
    static final String SYSTEM_PROMPT = "该助手为DeepSeek，由深度求索公司创造。";

    static final String CUSTOM_BASE_URL_ERROR = "自定义 Base URL 未填写或格式不正确";

    private Api() {}

    static void resetDefaults() {
        host = DEFAULT_HOST;
        port = 443;
        insecure = false;
        debugTarget = false;
    }

    static class Call {
        volatile HttpClient.Response resp;
        volatile java.net.Socket sock;
        volatile boolean aborted;

        void abort() {
            aborted = true;
            HttpClient.Response r = resp;
            if (r != null) r.close();
            java.net.Socket s = sock;
            if (s != null) {
                try { s.close(); } catch (Throwable ignore) {}
            }
        }
    }

    static class StreamResult {
        String text = "";
        String thinking = "";
        String title;
        String error;
        boolean stopped;
        boolean refused;
        int code;
    }

    static class TranscribeResult {
        String text = "";
        String error;
        boolean stopped;
        int code;
    }

    interface Listener {
        void onThinking(String fullThinking);
        void onText(String fullText);
        void onTitle(String title);
        /** Optional progress hint, e.g. "正在联网搜索…" (may be called with "" to clear). */
        void onStatus(String status);
    }

    // ------------------------------------------------------------ target resolution

    private static String targetHost(Providers.Provider p) {
        return debugTarget ? host : (p != null ? p.host : DEFAULT_HOST);
    }

    private static int targetPort(Providers.Provider p) {
        return debugTarget ? port : (p != null ? p.port : 443);
    }

    private static boolean targetInsecure() {
        return debugTarget && insecure;
    }

    private static String targetChatPath(Providers.Provider p, String fallback) {
        if (p != null && p.chatPath != null && p.chatPath.length() > 0) return p.chatPath;
        return fallback;
    }

    private static String targetModelsPath(Providers.Provider p) {
        if (p != null && p.modelsPath != null && p.modelsPath.length() > 0) return p.modelsPath;
        return "/models";
    }

    private static String optStringValue(JSONObject o, String key) {
        if (o == null) return "";
        Object v = o.opt(key);
        return v instanceof String ? (String) v : "";
    }

    // ------------------------------------------------------------ verify key

    /** Returns null when the key works, otherwise a message for the user. */
    static String verifyKey(String key) {
        return verifyKey(Providers.find(Providers.DEEPSEEK), key);
    }

    /** Key verification for a specific provider (GET modelsPath with Bearer auth). */
    static String verifyKey(Providers.Provider p, String apiKey) {
        if (p == null) p = Providers.find(Providers.DEEPSEEK);
        if (p.host == null || p.host.length() == 0) return CUSTOM_BASE_URL_ERROR;
        Map<String, String> h = new HashMap<String, String>();
        h.put("Authorization", "Bearer " + apiKey);
        h.put("Accept", "application/json");
        HttpClient.Response resp = null;
        try {
            resp = HttpClient.request(targetHost(p), targetPort(p), targetInsecure(), "GET",
                    targetModelsPath(p), h, null, 15000, 20000);
            String body = resp.readBodyText(4096);
            if (resp.code == 200) return null;
            if (resp.code == 401) return "API Key 无效（401）";
            if (resp.code == 404 || resp.code == 405) {
                return "服务端未提供模型列表接口（HTTP " + resp.code + "），无法自动校验，可直接保存后发消息测试";
            }
            return "HTTP " + resp.code + errorFromBody(body);
        } catch (Throwable t) {
            return friendlyError(t);
        } finally {
            if (resp != null) resp.close();
        }
    }

    // ------------------------------------------------------------ streaming chat

    /** Old DeepSeek signature, kept for the current UI; delegates to the DeepSeek provider. */
    static StreamResult streamMessage(String apiKey, String model, String effort, boolean showThinking,
                                      String systemPrompt, JSONArray messages, boolean wantTitle, boolean webSearch,
                                      Listener listener, Call call) {
        return streamMessage(Providers.find(Providers.DEEPSEEK), apiKey, model, effort, showThinking,
                systemPrompt, messages, wantTitle, webSearch, listener, call);
    }

    /**
     * Streaming chat for any provider. Anthropic protocol keeps the DeepSeek
     * request/SSE format; OpenAI protocol sends only model/messages/stream and
     * parses choices[0].delta.{reasoning_content|reasoning, content}.
     */
    static StreamResult streamMessage(Providers.Provider p, String apiKey, String model, String effort,
                                      boolean showThinking, String systemPrompt, JSONArray messages,
                                      boolean wantTitle, boolean webSearch, Listener listener, Call call) {
        if (p == null) p = Providers.find(Providers.DEEPSEEK);
        Call c = call != null ? call : new Call();
        if (p.host == null || p.host.length() == 0) {
            StreamResult result = new StreamResult();
            result.error = CUSTOM_BASE_URL_ERROR;
            return result;
        }
        if (p.isOpenAi()) {
            return streamOpenAi(p, apiKey, model, showThinking, systemPrompt, messages, listener, c);
        }
        return streamAnthropic(p, apiKey, model, effort, showThinking, systemPrompt, messages,
                wantTitle, webSearch, listener, c);
    }

    /** DeepSeek Anthropic-compatible Messages API (existing behavior preserved). */
    private static StreamResult streamAnthropic(Providers.Provider p, String apiKey, String model, String effort,
                                                boolean showThinking, String systemPrompt, JSONArray messages,
                                                boolean wantTitle, boolean webSearch, Listener listener, Call call) {
        StreamResult result = new StreamResult();
        StringBuffer text = new StringBuffer();
        StringBuffer thinking = new StringBuffer();
        HttpClient.Response resp = null;
        try {
            JSONObject root = new JSONObject();
            root.put("model", model);
            root.put("system", systemPrompt != null && systemPrompt.length() > 0 ? systemPrompt : SYSTEM_PROMPT);
            root.put("messages", messages);
            root.put("stream", true);
            boolean thinkingOff = "none".equals(effort);
            JSONObject thinkingCfg = new JSONObject();
            thinkingCfg.put("type", thinkingOff ? "disabled" : "enabled");
            root.put("thinking", thinkingCfg);
            if (!thinkingOff) {
                JSONObject outputCfg = new JSONObject();
                outputCfg.put("effort", "low".equals(effort) ? "low" : ("max".equals(effort) ? "max" : "high"));
                root.put("output_config", outputCfg);
            }
            if (wantTitle) {
                JSONObject titleCfg = new JSONObject();
                titleCfg.put("enabled", true);
                root.put("title", titleCfg);
            }
            if (webSearch) {
                // Extended mode: same fields the official chat-demo sends for web search.
                JSONObject safety = new JSONObject();
                safety.put("level", "high");
                root.put("safety_check", safety);
                JSONArray tools = new JSONArray();
                JSONObject readUrl = new JSONObject();
                readUrl.put("type", "deepseek_read_url");
                readUrl.put("name", "deepseek_read_url");
                tools.put(readUrl);
                JSONObject search = new JSONObject();
                search.put("type", "deepseek_web_search");
                search.put("name", "deepseek_web_search");
                tools.put(search);
                root.put("tools", tools);
            }
            byte[] bodyBytes = root.toString().getBytes("UTF-8");

            Map<String, String> h = new HashMap<String, String>();
            h.put("x-api-key", apiKey);
            h.put("Content-Type", "application/json");
            h.put("Accept", "text/event-stream");

            resp = HttpClient.request(targetHost(p), targetPort(p), targetInsecure(), "POST",
                    targetChatPath(p, "/anthropic/v1/messages"), h, bodyBytes, 15000, 120000, call);
            call.resp = resp;
            call.sock = null;
            result.code = resp.code;
            if (call.aborted) {
                result.stopped = true;
                return result;
            }
            if (resp.code != 200) {
                String body = resp.readBodyText(4096);
                result.error = httpError(resp.code, body);
                return result;
            }
            String ct = resp.header("content-type");
            if (ct == null || ct.toLowerCase(Locale.US).indexOf("text/event-stream") < 0) {
                String body = resp.readBodyText(2048);
                result.error = "服务器返回的不是流式数据（HTTP " + resp.code + "）" + errorFromBody(body);
                return result;
            }
            InputStream in = resp.body;
            String lastBlock = null;
            boolean gotStopReason = false;
            while (true) {
                HttpClient.SseEvent ev = HttpClient.nextSseEvent(in);
                if (ev == null) {
                    if (call.aborted) result.stopped = true;
                    else if (result.error == null && !gotStopReason) result.error = "连接中断，回复可能不完整";
                    break;
                }
                if (ev.data == null || ev.data.length() == 0) continue;
                JSONObject obj;
                try {
                    obj = new JSONObject(ev.data);
                } catch (Throwable pe) {
                    continue;
                }
                String type = obj.optString("type", ev.event != null ? ev.event : "");
                if (obj.has("error") && !obj.isNull("error")) {
                    JSONObject err = obj.optJSONObject("error");
                    result.error = err != null ? err.optString("message", "服务端错误")
                            : obj.optString("error", "服务端错误");
                    break;
                }
                if ("error".equals(type) || "error".equals(ev.event)) {
                    result.error = ev.data;
                    break;
                }
                if ("content_block_start".equals(type)) {
                    JSONObject cb = obj.optJSONObject("content_block");
                    if (cb != null) {
                        String ctype = cb.optString("type");
                        if ("thinking".equals(ctype)) {
                            String th = cb.optString("thinking", "");
                            lastBlock = "thinking";
                            if (th.length() > 0) {
                                thinking.append(th);
                                if (showThinking && listener != null) listener.onThinking(thinking.toString());
                            }
                        } else if ("text".equals(ctype)) {
                            String tx = cb.optString("text", "");
                            // The server starts a new text block after a citation; blocks are
                            // consecutive pieces of one answer, so concatenate directly.
                            lastBlock = "text";
                            if (tx.length() > 0) {
                                text.append(tx);
                                if (listener != null) listener.onText(text.toString());
                            }
                        } else if ("server_tool_use".equals(ctype)) {
                            String name = cb.optString("name", "");
                            lastBlock = "server_tool_use";
                            if (listener != null) {
                                if ("deepseek_web_search".equals(name)) listener.onStatus("正在联网搜索…");
                                else if ("deepseek_read_url".equals(name)) listener.onStatus("正在读取网页…");
                                else listener.onStatus("正在使用联网工具…");
                            }
                        } else {
                            lastBlock = ctype;
                        }
                    }
                } else if ("content_block_delta".equals(type)) {
                    JSONObject d = obj.optJSONObject("delta");
                    if (d != null) {
                        String dtype = d.optString("type");
                        if ("text_delta".equals(dtype)) {
                            String tx = d.optString("text", "");
                            if (tx.length() > 0) {
                                text.append(tx);
                                if (listener != null) listener.onText(text.toString());
                            }
                        } else if ("thinking_delta".equals(dtype)) {
                            String th = d.optString("thinking", "");
                            if (th.length() > 0) {
                                thinking.append(th);
                                if (showThinking && listener != null) listener.onThinking(thinking.toString());
                            }
                        }
                        // citations_delta / signature_delta / input_json_delta are ignored on this phone
                    }
                } else if ("message_delta".equals(type)) {
                    JSONObject d = obj.optJSONObject("delta");
                    if (d != null) {
                        String stopReason = d.optString("stop_reason", "");
                        if (stopReason.length() > 0) gotStopReason = true;
                        if ("refusal".equals(stopReason)) result.refused = true;
                        String title = d.optString("title", "");
                        if (title != null && title.trim().length() > 0) {
                            result.title = title.trim();
                            if (listener != null) listener.onTitle(result.title);
                        }
                    }
                } else if ("message_stop".equals(type)) {
                    break;
                }
            }
            if (result.refused) {
                // Protocol: discard streamed thinking/text on a safety refusal.
                text.setLength(0);
                thinking.setLength(0);
            }
            if (call.aborted) result.stopped = true;
            return result;
        } catch (Throwable t) {
            if (call.aborted) {
                result.stopped = true;
            } else {
                result.error = friendlyError(t);
            }
            return result;
        } finally {
            result.text = text.toString();
            result.thinking = thinking.toString();
            if (resp != null) resp.close();
        }
    }

    /**
     * OpenAI-compatible /chat/completions streaming SSE. Request body contains
     * only model, messages (system prompt prepended as a system message) and stream.
     */
    private static StreamResult streamOpenAi(Providers.Provider p, String apiKey, String model,
                                             boolean showThinking, String systemPrompt, JSONArray messages,
                                             Listener listener, Call call) {
        StreamResult result = new StreamResult();
        StringBuffer text = new StringBuffer();
        StringBuffer thinking = new StringBuffer();
        HttpClient.Response resp = null;
        try {
            JSONObject root = new JSONObject();
            root.put("model", model == null ? "" : model);
            JSONArray msgs = new JSONArray();
            if (systemPrompt != null && systemPrompt.length() > 0) {
                JSONObject sys = new JSONObject();
                sys.put("role", "system");
                sys.put("content", systemPrompt);
                msgs.put(sys);
            }
            if (messages != null) {
                for (int i = 0; i < messages.length(); i++) {
                    Object m = messages.opt(i);
                    if (m != null && m != JSONObject.NULL) msgs.put(m);
                }
            }
            root.put("messages", msgs);
            root.put("stream", true);
            byte[] bodyBytes = root.toString().getBytes("UTF-8");

            Map<String, String> h = new HashMap<String, String>();
            h.put("Authorization", "Bearer " + apiKey);
            h.put("Content-Type", "application/json");
            h.put("Accept", "text/event-stream");

            resp = HttpClient.request(targetHost(p), targetPort(p), targetInsecure(), "POST",
                    targetChatPath(p, "/chat/completions"), h, bodyBytes, 15000, 120000, call);
            call.resp = resp;
            call.sock = null;
            result.code = resp.code;
            if (call.aborted) {
                result.stopped = true;
                return result;
            }
            if (resp.code != 200) {
                String body = resp.readBodyText(4096);
                result.error = httpError(resp.code, body);
                return result;
            }
            String ct = resp.header("content-type");
            if (ct == null || ct.toLowerCase(Locale.US).indexOf("text/event-stream") < 0) {
                String body = resp.readBodyText(2048);
                result.error = "服务器返回的不是流式数据（HTTP " + resp.code + "）" + errorFromBody(body);
                return result;
            }
            InputStream in = resp.body;
            boolean gotStopReason = false;
            while (true) {
                HttpClient.SseEvent ev = HttpClient.nextSseEvent(in);
                if (ev == null) {
                    if (call.aborted) result.stopped = true;
                    else if (result.error == null && !gotStopReason) result.error = "连接中断，回复可能不完整";
                    break;
                }
                if (ev.data == null) continue;
                String data = ev.data.trim();
                if (data.length() == 0) continue;
                if ("[DONE]".equals(data)) {
                    gotStopReason = true;
                    break;
                }
                JSONObject obj;
                try {
                    obj = new JSONObject(data);
                } catch (Throwable pe) {
                    continue;
                }
                // Some gateways (OpenRouter etc.) report errors inside an HTTP 200 stream.
                Object errObj = obj.opt("error");
                if (errObj != null && errObj != JSONObject.NULL) {
                    result.error = errorMessageFromValue(errObj, data);
                    break;
                }
                JSONArray choices = obj.optJSONArray("choices");
                if (choices == null || choices.length() == 0) continue; // usage-only chunk
                JSONObject c0 = choices.optJSONObject(0);
                if (c0 == null) continue;
                JSONObject delta = c0.optJSONObject("delta");
                if (delta != null) {
                    // Never use optString here: old Android org.json turns JSON null into "null".
                    String th = optStringValue(delta, "reasoning_content");
                    if (th.length() == 0) th = optStringValue(delta, "reasoning");
                    if (th.length() > 0) {
                        thinking.append(th);
                        if (showThinking && listener != null) listener.onThinking(thinking.toString());
                    }
                    String tx = optStringValue(delta, "content");
                    if (tx.length() > 0) {
                        text.append(tx);
                        if (listener != null) listener.onText(text.toString());
                    }
                }
                Object frObj = c0.opt("finish_reason");
                if (frObj instanceof String) {
                    String fr = (String) frObj;
                    if (fr.length() > 0) {
                        gotStopReason = true;
                        if ("refusal".equals(fr) || "content_filter".equals(fr)) result.refused = true;
                    }
                }
            }
            if (result.refused) {
                text.setLength(0);
                thinking.setLength(0);
            }
            if (call.aborted) result.stopped = true;
            return result;
        } catch (Throwable t) {
            if (call.aborted) {
                result.stopped = true;
            } else {
                result.error = friendlyError(t);
            }
            return result;
        } finally {
            result.text = text.toString();
            result.thinking = thinking.toString();
            if (resp != null) resp.close();
        }
    }

    private static String errorMessageFromValue(Object errObj, String rawData) {
        if (errObj instanceof JSONObject) {
            JSONObject e = (JSONObject) errObj;
            String m = optStringValue(e, "message");
            if (m.length() == 0) m = optStringValue(e, "msg");
            if (m.length() == 0) m = optStringValue(e, "detail");
            if (m.length() == 0) m = optStringValue(e, "code");
            if (m.length() > 0) return m;
        } else if (errObj instanceof String) {
            String s = (String) errObj;
            if (s.length() > 0) return s;
        }
        return rawData.length() > 200 ? rawData.substring(0, 200) + "…" : rawData;
    }

    /**
     * Speech recognition: POST /v1/tools/asr (multipart file field, WAV mono
     * 16-bit PCM, <= 120 s / 8 MiB), returns JSON {text}. DeepSeek only.
     */
    static TranscribeResult transcribe(String apiKey, byte[] wav, Call call) {
        TranscribeResult result = new TranscribeResult();
        HttpClient.Response resp = null;
        try {
            String boundary = "----DCYBoundary" + Long.toString(System.currentTimeMillis(), 36);
            ByteArrayOutputStream bos = new ByteArrayOutputStream(wav.length + 512);
            String head = "--" + boundary + "\r\n"
                    + "Content-Disposition: form-data; name=\"file\"; filename=\"recording.wav\"\r\n"
                    + "Content-Type: audio/wav\r\n\r\n";
            bos.write(head.getBytes("UTF-8"));
            bos.write(wav);
            bos.write(("\r\n--" + boundary + "--\r\n").getBytes("UTF-8"));
            byte[] body = bos.toByteArray();

            Map<String, String> h = new HashMap<String, String>();
            h.put("Authorization", "Bearer " + apiKey);
            h.put("Content-Type", "multipart/form-data; boundary=" + boundary);
            h.put("Accept", "application/json");

            resp = HttpClient.request(host, port, insecure, "POST", "/v1/tools/asr", h, body,
                    15000, 300000, call);
            if (call != null) {
                call.resp = resp;
                call.sock = null;
            }
            if (call != null && call.aborted) {
                result.stopped = true;
                return result;
            }
            result.code = resp.code;
            String rb = resp.readBodyText(131072);
            if (resp.code != 200) {
                result.error = httpError(resp.code, rb);
                return result;
            }
            try {
                JSONObject o = new JSONObject(rb);
                result.text = o.optString("text", "").trim();
            } catch (Throwable pe) {
                result.error = "语音识别返回格式不对";
            }
            return result;
        } catch (Throwable t) {
            if (call != null && call.aborted) result.stopped = true;
            else result.error = friendlyError(t);
            return result;
        } finally {
            if (resp != null) resp.close();
        }
    }

    static String httpError(int code, String body) {
        String extra = errorFromBody(body);
        if (code == 401) return "API Key 无效或已失效（401）" + extra;
        if (code == 402) return "账户余额不足（402）" + extra;
        if (code == 408) return "上传超时（408）" + extra;
        if (code == 413) return "录音文件太大（413）" + extra;
        if (code == 429) return "请求太频繁或额度受限（429）" + extra;
        if (code == 400) return "请求参数有误（400）" + extra;
        if (code == 500 || code == 502 || code == 503 || code == 504) {
            return "服务器暂时不可用（" + code + "）" + extra;
        }
        return "请求失败（HTTP " + code + "）" + extra;
    }

    /**
     * Extracts a user-readable error message from a JSON error body. Supports
     * {"error":{"message":...}}, {"error":"..."}, {"code":...,"message":...}
     * and {"error":{"code":"...","message":"..."}}. Returns "" when nothing fits.
     */
    static String errorFromBody(String body) {
        if (body == null) return "";
        String msg = null;
        try {
            JSONObject o = new JSONObject(body);
            Object err = o.opt("error");
            if (err instanceof JSONObject) {
                JSONObject e = (JSONObject) err;
                msg = optStringValue(e, "message");
                if (msg.length() == 0) msg = optStringValue(e, "msg");
                if (msg.length() == 0) msg = optStringValue(e, "detail");
                if (msg.length() == 0) msg = optStringValue(e, "code");
            } else if (err instanceof String) {
                msg = (String) err;
            }
            if (msg == null || msg.length() == 0) {
                String m2 = optStringValue(o, "message");
                if (m2.length() == 0) m2 = optStringValue(o, "msg");
                if (m2.length() == 0) m2 = optStringValue(o, "error_msg");
                if (m2.length() == 0) m2 = optStringValue(o, "error_description");
                if (m2.length() > 0) msg = m2;
            }
        } catch (Throwable ignore) {
            msg = null;
        }
        if (msg == null) return "";
        msg = msg.trim();
        if (msg.length() == 0) return "";
        if (msg.length() > 200) msg = msg.substring(0, 200) + "…";
        return "：" + msg;
    }

    static String friendlyError(Throwable t) {
        String m = t.getMessage();
        if (m == null) m = "";
        if (t instanceof java.net.UnknownHostException) return "无法解析域名，请检查网络";
        if (t instanceof java.net.SocketTimeoutException) return "网络超时，请检查网络后重试";
        if (t instanceof java.net.ConnectException) return "连接不上服务器，请检查网络";
        if (m.indexOf("证书校验失败") >= 0) return m + "（请检查手机日期是否正确）";
        return "网络错误：" + t.getClass().getSimpleName() + (m.length() > 0 ? " " + m : "");
    }
}
