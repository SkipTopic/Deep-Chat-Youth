package com.skiptopic.dcy;

/**
 * Multi-provider registry for v0.3: DeepSeek (Anthropic-compatible Messages API)
 * plus OpenAI-compatible providers and a user-defined OpenAI-compatible endpoint.
 * Pure Java, no Android classes.
 */
class Providers {
    static final String DEEPSEEK = "deepseek";
    static final String CUSTOM = "custom";

    private static final String PROTOCOL_ANTHROPIC = "anthropic";
    private static final String PROTOCOL_OPENAI = "openai";

    private static final String GENERIC_SYSTEM_PROMPT =
            "你是一个乐于助人的 AI 助手，请用简洁、准确的中文回答用户的问题。";

    private static final Model[] NO_MODELS = new Model[0];

    static class Model {
        public final String id;
        public final String name;
        public final boolean vision;

        public Model(String id, String name, boolean vision) {
            this.id = id;
            this.name = name;
            this.vision = vision;
        }

        public String toString() {
            return name;
        }
    }

    static class Provider {
        public final String id;
        public final String name;
        public final String protocol; // "anthropic" (DeepSeek only) or "openai"
        public final String host;
        public final int port;
        public final String basePath;   // e.g. "/v1", "/compatible-mode/v1", "" for root
        public final String chatPath;   // full path from root, e.g. "/v1/chat/completions"
        public final String modelsPath; // full path from root for key verification
        public final String keyTitle;
        public final String keyUrl;
        public final String keyHint;
        public final String note;
        public final String defaultModel;
        public final boolean custom;
        public final boolean asr; // DeepSeek only
        public final Model[] models;

        private Provider(String id, String name, String protocol, String host, int port,
                         String basePath, String chatPath, String modelsPath,
                         String keyTitle, String keyUrl, String keyHint, String note,
                         String defaultModel, boolean custom, boolean asr, Model[] models) {
            this.id = id;
            this.name = name;
            this.protocol = protocol;
            this.host = host;
            this.port = port;
            this.basePath = basePath;
            this.chatPath = chatPath;
            this.modelsPath = modelsPath;
            this.keyTitle = keyTitle;
            this.keyUrl = keyUrl;
            this.keyHint = keyHint;
            this.note = note;
            this.defaultModel = defaultModel;
            this.custom = custom;
            this.asr = asr;
            this.models = models == null ? NO_MODELS : models;
        }

        public boolean isOpenAi() {
            return PROTOCOL_OPENAI.equals(protocol);
        }

        public Model findModel(String modelId) {
            if (modelId == null || models == null) return null;
            for (int i = 0; i < models.length; i++) {
                Model m = models[i];
                if (m != null && modelId.equals(m.id)) return m;
            }
            return null;
        }

        public boolean supportsVision(String modelId) {
            if (custom) return true;
            Model m = findModel(modelId);
            return m != null && m.vision;
        }

        public boolean supportsWebSearch(String modelId) {
            return DEEPSEEK.equals(id) && "deepseek-flash".equals(modelId);
        }

        public String toString() {
            return name;
        }
    }

    private static final String CUSTOM_NAME = "自定义 OpenAI";
    private static final String CUSTOM_KEY_TITLE = "请填入你的 API Key";
    private static final String CUSTOM_KEY_URL = "服务商控制台";
    private static final String CUSTOM_KEY_HINT = "粘贴 API Key";
    private static final String CUSTOM_NOTE =
            "Base URL 只填到 /v1（不要带 /chat/completions）；DeepSeek 专属的语音、联网搜索在这里不可用。";

    private static final Provider CUSTOM_PRESET = new Provider(
            CUSTOM, CUSTOM_NAME, PROTOCOL_OPENAI, "", 443, "", "", "",
            CUSTOM_KEY_TITLE, CUSTOM_KEY_URL, CUSTOM_KEY_HINT, CUSTOM_NOTE,
            "", true, false, NO_MODELS);

    private static final Provider[] ALL = new Provider[]{
            new Provider(
                    DEEPSEEK, "DeepSeek", PROTOCOL_ANTHROPIC,
                    "api.deepseek.com", 443, "",
                    "/anthropic/v1/messages", "/models",
                    "请填入你的 DeepSeek API Key", "platform.deepseek.com", "sk-...",
                    "deepseek-flash 支持深度思考、图片和联网搜索；deepseek-v4-pro 不支持图片。语音、联网搜索、思考强度仅 DeepSeek 可用。",
                    "deepseek-flash", false, true,
                    new Model[]{
                            new Model("deepseek-flash", "DeepSeek Flash", true),
                            new Model("deepseek-v4-pro", "DeepSeek V4 Pro", false)
                    }),
            new Provider(
                    "qwen", "通义千问 Qwen", PROTOCOL_OPENAI,
                    "dashscope.aliyuncs.com", 443, "/compatible-mode/v1",
                    "/compatible-mode/v1/chat/completions", "/compatible-mode/v1/models",
                    "请填入你的通义千问 API Key", "bailian.console.aliyun.com", "sk-...",
                    "推荐 qwen3.8-flash，便宜且支持图片；新用户通常每个模型有免费额度（以控制台为准）。",
                    "qwen3.8-flash", false, false,
                    new Model[]{
                            new Model("qwen3.8-flash", "Qwen3.8-Flash", true),
                            new Model("qwen4-max", "Qwen4-Max", true),
                            new Model("qwen3.7-plus", "Qwen3.7-Plus", true),
                            new Model("qwen3.5-flash", "Qwen3.5-Flash", true),
                            new Model("qwen3-vl-plus", "Qwen3-VL-Plus", true)
                    }),
            new Provider(
                    "kimi", "Kimi", PROTOCOL_OPENAI,
                    "api.moonshot.cn", 443, "/v1",
                    "/v1/chat/completions", "/v1/models",
                    "请填入你的 Kimi API Key", "platform.kimi.com", "sk-...",
                    "Kimi 无永久免费额度，首次充值最低 10 元；K3 系列默认开启深度思考且不能关闭。国内站与国际站 Key 不通用。",
                    "kimi-k3.2-flash", false, false,
                    new Model[]{
                            new Model("kimi-k3.2-flash", "Kimi K3.2 Flash", true),
                            new Model("kimi-k3.1-pro", "Kimi K3.1 Pro", true),
                            new Model("kimi-k3.1-pro-highspeed", "Kimi K3.1 Pro 高速", true),
                            new Model("kimi-k3", "Kimi K3", true)
                    }),
            new Provider(
                    "zhipu", "智谱 GLM", PROTOCOL_OPENAI,
                    "open.bigmodel.cn", 443, "/api/paas/v4",
                    "/api/paas/v4/chat/completions", "/api/paas/v4/models",
                    "请填入你的智谱 API Key", "open.bigmodel.cn", "粘贴 API Key",
                    "glm-4.7-flash、glm-4.6v-flash 免费但并发较低；glm-5.3-flash 支持图片、效果好但收费。",
                    "glm-5.3-flash", false, false,
                    new Model[]{
                            new Model("glm-5.3-flash", "GLM-5.3-Flash", true),
                            new Model("glm-4.7-flash", "GLM-4.7-Flash 免费", false),
                            new Model("glm-4.6v-flash", "GLM-4.6V-Flash 免费", true),
                            new Model("glm-5.4", "GLM-5.4", true),
                            new Model("glm-4.7", "GLM-4.7", false)
                    }),
            new Provider(
                    "mimo", "小米 MiMo", PROTOCOL_OPENAI,
                    "api.xiaomimimo.com", 443, "/v1",
                    "/v1/chat/completions", "/v1/models",
                    "请填入你的小米 MiMo API Key", "mimo.mi.com", "sk-... 或 tp-...",
                    "按量 Key 以 sk- 开头，Token Plan Key 以 tp- 开头，两者不通用；Flash 最便宜，模型默认开启思考。",
                    "mimo-v2.6-flash", false, false,
                    new Model[]{
                            new Model("mimo-v2.6-flash", "MiMo-V2.6-Flash", true),
                            new Model("mimo-v2.6-pro", "MiMo-V2.6-Pro", true),
                            new Model("mimo-v2.6-pro-ultraspeed", "MiMo-V2.6-Pro 极速", true)
                    }),
            new Provider(
                    "siliconflow", "硅基流动", PROTOCOL_OPENAI,
                    "api.siliconflow.cn", 443, "/v1",
                    "/v1/chat/completions", "/v1/models",
                    "请填入你的硅基流动 API Key", "cloud.siliconflow.cn", "sk-...",
                    "Qwen/Qwen3-8B、THUDM/GLM-Z1-9B-0414 免费（需实名、有限速）；DeepSeek-V4.1-Flash 便宜且支持图片。",
                    "deepseek-ai/DeepSeek-V4.1-Flash", false, false,
                    new Model[]{
                            new Model("deepseek-ai/DeepSeek-V4.1-Flash", "DeepSeek-V4.1-Flash", true),
                            new Model("zai-org/GLM-5.3-Flash", "GLM-5.3-Flash", true),
                            new Model("Qwen/Qwen3.8-27B", "Qwen3.8-27B", true),
                            new Model("Qwen/Qwen3-8B", "Qwen3-8B 免费", false),
                            new Model("THUDM/GLM-Z1-9B-0414", "GLM-Z1-9B 免费", false),
                            new Model("deepseek-ai/DeepSeek-V4-Pro", "DeepSeek-V4-Pro", false)
                    }),
            new Provider(
                    "openrouter", "OpenRouter", PROTOCOL_OPENAI,
                    "openrouter.ai", 443, "/api/v1",
                    "/api/v1/chat/completions", "/api/v1/key",
                    "请填入你的 OpenRouter API Key", "openrouter.ai/keys", "sk-or-...",
                    "免费模型有每分钟/每天次数限制；中国大陆访问和美元充值门槛较高，国内用户建议优先用其他家。",
                    "deepseek/deepseek-v4.1-flash-1214", false, false,
                    new Model[]{
                            new Model("deepseek/deepseek-v4.1-flash-1214", "DeepSeek V4.1 Flash", true),
                            new Model("openrouter/free", "Free Router 免费", true),
                            new Model("z-ai/glm-5.3:free", "GLM 5.3 免费", false),
                            new Model("google/gemma-4-31b-it:free", "Gemma 4 31B 免费", true),
                            new Model("moonshotai/kimi-k3.2-flash", "Kimi K3.2 Flash", true),
                            new Model("anthropic/claude-sonnet-5.6", "Claude Sonnet 5.6", true)
                    }),
            new Provider(
                    "minimax", "MiniMax", PROTOCOL_OPENAI,
                    "api.minimax.cn", 443, "/v1",
                    "/v1/chat/completions", "/v1/models",
                    "请填入你的 MiniMax API Key", "platform.minimax.cn", "sk-api-...",
                    "MiniMax-M3.1-Flash 最便宜且支持图片；M4 系列默认最高思考强度，老手机较慢；大陆站与国际站 Key 不通用。",
                    "MiniMax-M3.1-Flash", false, false,
                    new Model[]{
                            new Model("MiniMax-M3.1-Flash", "MiniMax M3.1 Flash", true),
                            new Model("MiniMax-M4", "MiniMax M4", true),
                            new Model("MiniMax-M4-Highspeed", "MiniMax M4 高速", true),
                            new Model("MiniMax-M3", "MiniMax M3", true),
                            new Model("DeepSeek-Flash", "DeepSeek-Flash", true)
                    }),
            new Provider(
                    "antmaas", "蚂蚁 MaaS", PROTOCOL_OPENAI,
                    "maas-api.antdigital.com", 443, "/v1",
                    "/v1/chat/completions", "/compatible-mode/v1/models",
                    "请填入你的蚂蚁 MaaS API Key", "maas.antdigital.com", "sk-...",
                    "一个 Key 可调 Qwen、DeepSeek、GLM、Kimi、MiniMax、Ling 等模型；ling-3.2-air 最省额度，qwen4-max 等旗舰倍率较高。",
                    "ling-3.2-air", false, false,
                    new Model[]{
                            new Model("ling-3.2-air", "Ling-3.2-air", true),
                            new Model("qwen3.8-flash", "Qwen3.8-Flash", true),
                            new Model("qwen4-max", "Qwen4-Max", true),
                            new Model("deepseek-flash", "DeepSeek-Flash", true),
                            new Model("glm-5.4", "GLM-5.4", true),
                            new Model("kimi-k3.1-pro", "Kimi K3.1 Pro", true),
                            new Model("minimax-m4", "MiniMax-M4", true)
                    }),
            CUSTOM_PRESET
    };

    private Providers() {}

    /** The 9 built-in providers in display order, followed by the custom OpenAI entry. */
    static Provider[] all() {
        return ALL.clone();
    }

    /** Never returns null: unknown ids fall back to DeepSeek. */
    static Provider find(String id) {
        if (id != null) {
            for (int i = 0; i < ALL.length; i++) {
                if (id.equals(ALL[i].id)) return ALL[i];
            }
        }
        return ALL[0];
    }

    /** The active provider, with the custom entry resolved from saved Base URL + model. */
    static Provider current(Prefs prefs) {
        if (prefs == null) return find(DEEPSEEK);
        return resolve(find(prefs.getProvider()), prefs);
    }

    /** Non-custom providers are returned as-is; custom is rebuilt from prefs. */
    static Provider resolve(Provider p, Prefs prefs) {
        if (p == null) return find(DEEPSEEK);
        if (!p.custom) return p;
        String base = prefs == null ? "" : prefs.getCustomBaseUrl();
        String model = prefs == null ? "" : prefs.getModel(CUSTOM);
        return custom(base, model);
    }

    /**
     * Builds a custom OpenAI-compatible provider. When baseUrl is invalid the
     * returned provider has an empty host (callers use that to show an error).
     */
    static Provider custom(String baseUrl, String model) {
        String m = model == null ? "" : model;
        ParsedUrl u = parseBaseUrl(baseUrl);
        if (u == null) {
            return new Provider(
                    CUSTOM, CUSTOM_NAME, PROTOCOL_OPENAI, "", 443, "", "", "",
                    CUSTOM_KEY_TITLE, CUSTOM_KEY_URL, CUSTOM_KEY_HINT, CUSTOM_NOTE,
                    m, true, false, NO_MODELS);
        }
        return new Provider(
                CUSTOM, CUSTOM_NAME, PROTOCOL_OPENAI, u.host, u.port, u.basePath,
                u.basePath + "/chat/completions", u.basePath + "/models",
                CUSTOM_KEY_TITLE, CUSTOM_KEY_URL, CUSTOM_KEY_HINT, CUSTOM_NOTE,
                m, true, false, NO_MODELS);
    }

    /** Default system prompt for a provider (DeepSeek keeps its original prompt). */
    static String defaultSystemPrompt(Provider p) {
        if (p == null || DEEPSEEK.equals(p.id)) return Api.SYSTEM_PROMPT;
        return GENERIC_SYSTEM_PROMPT;
    }

    /** True for https://host[:port][/path] with a non-empty host and valid port. */
    static boolean isValidBaseUrl(String baseUrl) {
        return parseBaseUrl(baseUrl) != null;
    }

    private static final class ParsedUrl {
        final String host;
        final int port;
        final String basePath;

        ParsedUrl(String host, int port, String basePath) {
            this.host = host;
            this.port = port;
            this.basePath = basePath;
        }
    }

    private static ParsedUrl parseBaseUrl(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.length() == 0) return null;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i))) return null;
        }
        if (!s.regionMatches(true, 0, "https://", 0, 8)) return null;
        String rest = s.substring(8);
        if (rest.length() == 0) return null;
        int slash = rest.indexOf('/');
        String hostPort;
        String path;
        if (slash < 0) {
            hostPort = rest;
            path = "";
        } else {
            hostPort = rest.substring(0, slash);
            path = rest.substring(slash);
        }
        if (hostPort.length() == 0) return null;
        String host;
        int port = 443;
        int colon = hostPort.indexOf(':');
        if (colon >= 0) {
            if (hostPort.indexOf(':', colon + 1) >= 0) return null;
            host = hostPort.substring(0, colon);
            String portStr = hostPort.substring(colon + 1);
            if (host.length() == 0 || portStr.length() == 0) return null;
            try {
                port = Integer.parseInt(portStr);
            } catch (Throwable t) {
                return null;
            }
            if (port < 1 || port > 65535) return null;
        } else {
            host = hostPort;
        }
        if (host.length() == 0) return null;
        if (host.indexOf('@') >= 0 || host.indexOf('?') >= 0 || host.indexOf('#') >= 0
                || host.indexOf('\\') >= 0) {
            return null;
        }
        // Ignore query/fragment in the path, then strip trailing slashes.
        int q = path.indexOf('?');
        if (q >= 0) path = path.substring(0, q);
        int h = path.indexOf('#');
        if (h >= 0) path = path.substring(0, h);
        String basePath = path;
        while (basePath.endsWith("/")) {
            basePath = basePath.substring(0, basePath.length() - 1);
        }
        return new ParsedUrl(host, port, basePath);
    }
}
