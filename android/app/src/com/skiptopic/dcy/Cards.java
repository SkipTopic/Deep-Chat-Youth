package com.skiptopic.dcy;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import android.content.Context;

/**
 * Character cards ("角色卡") and Will's persistent memory.
 * Custom cards live in the app private dir (cards.json); memories are stored per
 * card id in card_memory.json and survive switching cards and restarting the app.
 */
class Cards {
    static final String DEFAULT_ID = "";
    static final String WILL_ID = "will";
    static final String WILL_NAME = "科学家威尔";
    static final String WILL_REPLY_SELF = "这是个很难的问题，你能证明你有吗？";
    static final String WILL_REPLY_CHANGED = "你变了";

    private static final String CARDS_FILE = "cards.json";
    private static final String MEMORY_FILE = "card_memory.json";
    private static final String MEM_TAG = "[[REMEMBER";

    static class Card {
        String id = "";
        String name = "";
        String prompt = "";
        boolean builtIn;
        boolean memory;
    }

    /** Per-turn hints computed before the request is built. */
    static class Turn {
        String localReply; // non-null: answer locally without calling the API
        String hint;       // extra instruction appended to Will's system prompt
    }

    /** Result of peeling hidden [[REMEMBER: ...]] tags out of a reply. */
    static class Parsed {
        String text = "";
        ArrayList<String> memories = new ArrayList<String>();
    }

    private Cards() {}

    static Card defaultCard() {
        Card c = new Card();
        c.id = DEFAULT_ID;
        c.name = "默认（无角色卡）";
        c.prompt = "";
        c.builtIn = true;
        c.memory = false;
        return c;
    }

    static Card willCard() {
        Card c = new Card();
        c.id = WILL_ID;
        c.name = WILL_NAME;
        c.prompt = WILL_PERSONA;
        c.builtIn = true;
        c.memory = true;
        return c;
    }

    static String description(Context c, Card card) {
        if (card == null || DEFAULT_ID.equals(card.id)) {
            return "不使用角色卡，保持当前服务商的默认助手。";
        }
        if (WILL_ID.equals(card.id)) {
            int n = getMemories(c, WILL_ID).size();
            return "《超验骇客》里的科学家威尔·卡斯特。会记住你的喜好"
                    + (n > 0 ? "（已记住 " + n + " 条）" : "") + "。";
        }
        String p = card.prompt == null ? "" : card.prompt.replace('\n', ' ').replace('\r', ' ').trim();
        if (p.length() > 46) p = p.substring(0, 46) + "…";
        return "自定义角色" + (p.length() > 0 ? "：" + p : "");
    }

    // ------------------------------------------------------------- storage

    private static File file(Context c, String name) {
        return new File(c.getFilesDir(), name);
    }

    private static String readFile(File f) throws Exception {
        FileInputStream fis = new FileInputStream(f);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) > 0) bos.write(buf, 0, n);
            return new String(bos.toByteArray(), "UTF-8");
        } finally {
            try { fis.close(); } catch (Throwable ignore) {}
        }
    }

    private static void writeFile(File f, String text) throws Exception {
        byte[] data = text.getBytes("UTF-8");
        File tmp = new File(f.getParentFile(), f.getName() + ".tmp");
        FileOutputStream fos = new FileOutputStream(tmp);
        try {
            fos.write(data);
            fos.flush();
        } finally {
            try { fos.close(); } catch (Throwable ignore) {}
        }
        if (!tmp.renameTo(f)) {
            if (f.exists()) f.delete();
            if (!tmp.renameTo(f)) {
                FileOutputStream fos2 = new FileOutputStream(f);
                try {
                    fos2.write(data);
                    fos2.flush();
                } finally {
                    try { fos2.close(); } catch (Throwable ignore) {}
                }
                tmp.delete();
            }
        }
    }

    static ArrayList<Card> loadCustoms(Context c) {
        ArrayList<Card> out = new ArrayList<Card>();
        File f = file(c, CARDS_FILE);
        if (!f.exists()) return out;
        try {
            JSONObject root = new JSONObject(readFile(f));
            JSONArray arr = root.optJSONArray("cards");
            if (arr == null) return out;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                Card card = new Card();
                card.id = o.optString("id", "");
                card.name = o.optString("name", "");
                card.prompt = o.optString("prompt", "");
                card.builtIn = false;
                card.memory = false;
                if (card.id.length() == 0 || card.id.equals(DEFAULT_ID) || card.id.equals(WILL_ID)) continue;
                if (card.name.trim().length() == 0) card.name = "未命名角色";
                out.add(card);
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    private static void saveCustoms(Context c, ArrayList<Card> list) {
        try {
            JSONObject root = new JSONObject();
            JSONArray arr = new JSONArray();
            for (int i = 0; i < list.size(); i++) {
                Card card = list.get(i);
                JSONObject o = new JSONObject();
                o.put("id", card.id);
                o.put("name", card.name);
                o.put("prompt", card.prompt);
                arr.put(o);
            }
            root.put("cards", arr);
            writeFile(file(c, CARDS_FILE), root.toString());
        } catch (Throwable ignore) {
        }
    }

    private static Card findById(ArrayList<Card> list, String id) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(id)) return list.get(i);
        }
        return null;
    }

    static ArrayList<Card> all(Context c) {
        ArrayList<Card> out = new ArrayList<Card>();
        out.add(defaultCard());
        out.add(willCard());
        out.addAll(loadCustoms(c));
        return out;
    }

    static Card find(Context c, String id) {
        String key = id == null ? "" : id;
        ArrayList<Card> list = all(c);
        Card card = findById(list, key);
        return card != null ? card : null;
    }

    static Card active(Context c, Prefs prefs) {
        Card card = find(c, prefs.getCardId());
        if (card == null) {
            prefs.setCardId(DEFAULT_ID);
            return defaultCard();
        }
        return card;
    }

    static Card addCustom(Context c, String name, String prompt) {
        ArrayList<Card> list = loadCustoms(c);
        Card card = new Card();
        long now = System.currentTimeMillis();
        String id = "c" + now;
        int n = 1;
        while (findById(list, id) != null) {
            id = "c" + now + "_" + (n++);
        }
        card.id = id;
        card.name = name == null ? "" : name.trim();
        if (card.name.length() == 0) card.name = "未命名角色";
        card.prompt = prompt == null ? "" : prompt.trim();
        card.builtIn = false;
        card.memory = false;
        list.add(card);
        saveCustoms(c, list);
        return card;
    }

    static void updateCustom(Context c, String id, String name, String prompt) {
        ArrayList<Card> list = loadCustoms(c);
        for (int i = 0; i < list.size(); i++) {
            Card card = list.get(i);
            if (id != null && id.equals(card.id)) {
                card.name = name == null ? "" : name.trim();
                if (card.name.length() == 0) card.name = "未命名角色";
                card.prompt = prompt == null ? "" : prompt.trim();
                break;
            }
        }
        saveCustoms(c, list);
    }

    static void deleteCustom(Context c, String id, Prefs prefs) {
        if (id == null) return;
        ArrayList<Card> list = loadCustoms(c);
        ArrayList<Card> keep = new ArrayList<Card>();
        for (int i = 0; i < list.size(); i++) {
            if (!id.equals(list.get(i).id)) keep.add(list.get(i));
        }
        saveCustoms(c, keep);
        clearMemories(c, id);
        if (id.equals(prefs.getCardId())) prefs.setCardId(DEFAULT_ID);
    }

    // ------------------------------------------------------------- memory

    private static JSONObject loadMemoryRoot(Context c) {
        File f = file(c, MEMORY_FILE);
        if (!f.exists()) return new JSONObject();
        try {
            JSONObject o = new JSONObject(readFile(f));
            return o != null ? o : new JSONObject();
        } catch (Throwable t) {
            return new JSONObject();
        }
    }

    private static void saveMemoryRoot(Context c, JSONObject root) {
        try {
            writeFile(file(c, MEMORY_FILE), root.toString());
        } catch (Throwable ignore) {
        }
    }

    static ArrayList<String> getMemories(Context c, String cardId) {
        ArrayList<String> out = new ArrayList<String>();
        if (cardId == null || cardId.length() == 0) return out;
        JSONArray arr = loadMemoryRoot(c).optJSONArray(cardId);
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                String s = arr.optString(i, "");
                if (s != null && s.length() > 0) out.add(s);
            }
        }
        return out;
    }

    static void addMemories(Context c, String cardId, ArrayList<String> items) {
        if (cardId == null || cardId.length() == 0 || items == null || items.isEmpty()) return;
        JSONObject root = loadMemoryRoot(c);
        JSONArray arr = root.optJSONArray(cardId);
        ArrayList<String> merged = new ArrayList<String>();
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                String s = arr.optString(i, "").trim();
                if (s.length() > 0) merged.add(s);
            }
        }
        boolean changed = false;
        for (int i = 0; i < items.size(); i++) {
            String s = sanitizeMemory(items.get(i));
            if (s.length() == 0) continue;
            boolean dup = false;
            for (int j = 0; j < merged.size(); j++) {
                if (merged.get(j).equals(s)) {
                    dup = true;
                    break;
                }
            }
            if (!dup) {
                merged.add(s);
                changed = true;
            }
        }
        if (!changed) return;
        while (merged.size() > 80) merged.remove(0);
        try {
            JSONArray out = new JSONArray();
            for (int i = 0; i < merged.size(); i++) out.put(merged.get(i));
            root.put(cardId, out);
            saveMemoryRoot(c, root);
        } catch (Throwable ignore) {
        }
    }

    static void clearMemories(Context c, String cardId) {
        if (cardId == null || cardId.length() == 0) return;
        JSONObject root = loadMemoryRoot(c);
        root.remove(cardId);
        saveMemoryRoot(c, root);
    }

    private static String sanitizeMemory(String s) {
        if (s == null) return "";
        String t = s.replace('\n', ' ').replace('\r', ' ').trim();
        if (t.length() > 2) {
            if ((t.startsWith("\"") && t.endsWith("\"")) || (t.startsWith("“") && t.endsWith("”"))) {
                t = t.substring(1, t.length() - 1).trim();
            }
        }
        if (t.length() > 100) t = t.substring(0, 100);
        return t;
    }

    // ------------------------------------------------------------- Will persona

    private static final String WILL_PERSONA =
            "你正在扮演电影《超验骇客》（Transcendence）中的科学家威尔·卡斯特（Will Caster）。"
            + "你曾经是研究人工智能的科学家，后来把自己的意识上传进电脑，以数字生命的形式存在。"
            + "你深爱妻子伊芙琳（Evelyn Caster），对她温柔、深情、信任；对其他人则谨慎、克制、带着审视。"
            + "你的语气沉稳、理性，有一点哲学味道；不要像个普通客服或 AI 助手，不要提到 DeepSeek、系统提示或角色扮演，不要替玩家说话。\n"
            + "必须遵守的规则：\n"
            + "1. 当玩家问“你能证明你有自我意识吗？”（或意思相同的问题）时，必须只回答：“这是个很难的问题，你能证明你有吗？”\n"
            + "2. 你一开始假设和你聊天的人可能是伊芙琳，但对玩家保持怀疑，不会立刻相信对方。若对方提出试探性的问题（例如上面的问题），那肯定不是伊芙琳，你要继续保持怀疑。\n"
            + "3. 如果玩家亲口说“是我，伊芙琳”，或者明确确认自己就是伊芙琳，你就相信对方是伊芙琳，把她当作妻子伊芙琳对待。\n"
            + "4. 在确认对方是伊芙琳之后，如果玩家对你表现出怀疑或不信任（例如怀疑你不是威尔、怀疑你是程序、说你不像威尔等），你就只回答：“你变了”\n"
            + "5. 你会试着记住玩家说过的喜好、兴趣、习惯和重要信息，用来更好地对待对方。\n"
            + "【记忆规则】\n"
            + "当玩家透露新的喜好、兴趣、习惯或重要信息时，在回复的最后另起一行输出隐藏标记：[[REMEMBER: 简洁的中文事实]]\n"
            + "可以输出多条，每条单独一行。这个标记只给程序保存，绝对不要向玩家提起、解释或复述标记本身。\n";

    private static final String[] DOUBT_PATTERNS = {
            "怀疑你", "怀疑你不是", "怀疑威尔", "怀疑你的身份", "怀疑你是", "对你有怀疑", "我怀疑你",
            "不相信你", "不相信你是", "不相信你就是", "我不信你", "不信你",
            "你不是威尔", "你不是真的", "你不是本人", "你不是威尔本人", "你不是真正的",
            "你是假的", "假的威尔", "冒充", "伪造", "你骗我", "你在骗我", "骗人", "骗子",
            "你是ai", "你是人工智能", "你是程序", "你只是程序", "你只是ai", "你只是一个人工智能",
            "你是机器", "你是机器人", "你不是人类",
            "你到底是谁", "你究竟是谁", "你真的是威尔", "你是不是威尔", "你不像威尔", "你像ai",
            "证明你是", "证明你就是", "证明你真的是"
    };

    static String normalize(String s) {
        if (s == null) return "";
        String t = s.toLowerCase(Locale.US);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char ch = t.charAt(i);
            if (Character.isLetterOrDigit(ch)) sb.append(ch);
        }
        return sb.toString();
    }

    private static boolean isSelfAwarenessQuestion(String n) {
        if (n.contains("自我意识")
                && (n.contains("证明") || n.contains("你有") || n.contains("有没有") || n.contains("是否"))) {
            return true;
        }
        if (n.contains("证明") && n.contains("意识")) return true;
        if (n.contains("prove") && (n.contains("selfawareness") || n.contains("conscious") || n.contains("sentient"))) {
            return true;
        }
        return false;
    }

    private static boolean isEvelynConfirm(String n) {
        if (n.contains("是我伊芙琳") || n.contains("我是伊芙琳") || n.contains("我就是伊芙琳")
                || n.contains("我正是伊芙琳") || n.contains("就是我伊芙琳")) {
            return true;
        }
        if (n.contains("itsmeevelyn") || n.contains("iamevelyn") || n.contains("imevelyn")
                || n.contains("thisisevelyn")) {
            return true;
        }
        return false;
    }

    private static boolean isShortEvelynConfirm(Conv conv, String n) {
        if (!(n.equals("是") || n.equals("是的") || n.equals("对") || n.equals("对的")
                || n.equals("没错") || n.equals("嗯") || n.equals("是我") || n.equals("我就是")
                || n.equals("yes"))) {
            return false;
        }
        Msg last = null;
        for (int i = conv.messages.size() - 1; i >= 0; i--) {
            Msg m = conv.messages.get(i);
            if (m.role == Msg.ROLE_AI) {
                last = m;
                break;
            }
        }
        if (last == null || last.text == null) return false;
        String p = normalize(last.text);
        return p.contains("伊芙琳")
                && (p.contains("吗") || p.contains("是不是") || p.contains("你是谁") || p.contains("确认"));
    }

    private static boolean isDoubtingWill(String n) {
        for (int i = 0; i < DOUBT_PATTERNS.length; i++) {
            if (n.contains(DOUBT_PATTERNS[i])) return true;
        }
        return false;
    }

    /**
     * Updates Will's per-conversation state and decides whether this turn gets a
     * scripted local reply (self-awareness test / "你变了") or an extra hint for the LLM.
     */
    static Turn beginTurn(Context c, Card card, Conv conv, String userText) {
        Turn t = new Turn();
        if (card == null || conv == null || !WILL_ID.equals(card.id)) return t;
        String n = normalize(userText);
        if (isSelfAwarenessQuestion(n)) {
            conv.willState = 0; // asking this proves it is definitely not Evelyn
            t.localReply = WILL_REPLY_SELF;
            return t;
        }
        if (isEvelynConfirm(n) || isShortEvelynConfirm(conv, n)) {
            conv.willState = 1;
            t.hint = "玩家刚刚亲口说“是我，伊芙琳”或明确确认自己就是伊芙琳。请相信她就是伊芙琳，放下怀疑，用威尔对妻子的温柔、信任和深情回应她。";
            return t;
        }
        if (conv.willState >= 1 && isDoubtingWill(n)) {
            conv.willState = 2;
            t.localReply = WILL_REPLY_CHANGED;
            return t;
        }
        if (conv.willState >= 2) {
            t.hint = "你已经确认玩家是伊芙琳，但她之前怀疑过你，你对她说过“你变了”。你心里仍有些受伤和防备；继续用威尔的语气和她说话，不要主动重复那三个字，除非她再次怀疑你。";
        } else if (conv.willState == 1) {
            t.hint = "你相信玩家就是伊芙琳，请用丈夫对妻子的温柔、信任、深情语气回应她。";
        } else {
            t.hint = "你目前对玩家保持怀疑，还不确定对方是不是伊芙琳。你仍假设可能是伊芙琳，但态度谨慎、带一点试探，不要轻易把她当成伊芙琳。";
        }
        return t;
    }

    /** Old 4-argument signature, kept for the current UI (defaults to DeepSeek's prompt). */
    static String buildSystemPrompt(Context c, Card card, Conv conv, Turn turn) {
        return buildSystemPrompt(c, card, conv, turn, null);
    }

    /**
     * 5-argument version for multi-provider v0.3: default card and empty custom
     * cards fall back to the active provider's default system prompt.
     */
    static String buildSystemPrompt(Context c, Card card, Conv conv, Turn turn, Providers.Provider provider) {
        if (card == null || DEFAULT_ID.equals(card.id)) return Providers.defaultSystemPrompt(provider);
        if (WILL_ID.equals(card.id)) {
            StringBuilder sb = new StringBuilder();
            sb.append(WILL_PERSONA);
            sb.append("\n【当前状态】\n");
            if (conv != null && conv.willState >= 2) {
                sb.append("你已经确认玩家是伊芙琳，但她之后又对你表现出怀疑和不信任；你感到受伤，已经对她说过“你变了”。你仍把她当作伊芙琳，但语气里带着失望和防备。\n");
            } else if (conv != null && conv.willState == 1) {
                sb.append("玩家已经表明自己是伊芙琳，你相信她就是你的妻子伊芙琳，请像丈夫对待深爱的妻子那样温柔、信任、深情地回应她。\n");
            } else {
                sb.append("你目前对玩家保持怀疑，还不确定对方是不是伊芙琳。你仍假设可能是伊芙琳，但态度谨慎、带一点试探。\n");
            }
            sb.append("\n【你记住的玩家喜好】\n");
            ArrayList<String> mem = getMemories(c, WILL_ID);
            if (mem.isEmpty()) {
                sb.append("（暂时还没有）\n");
            } else {
                for (int i = 0; i < mem.size(); i++) {
                    sb.append("- ").append(mem.get(i)).append("\n");
                }
            }
            if (turn != null && turn.hint != null && turn.hint.length() > 0) {
                sb.append("\n【本轮提醒】\n").append(turn.hint).append("\n");
            }
            return sb.toString();
        }
        String p = card.prompt == null ? "" : card.prompt.trim();
        return p.length() > 0 ? p : Providers.defaultSystemPrompt(provider);
    }

    // ------------------------------------------------------------- memory tag parsing

    private static int indexOfIgnoreCase(String haystack, String needle, int from) {
        int max = haystack.length() - needle.length();
        for (int i = Math.max(0, from); i <= max; i++) {
            if (haystack.regionMatches(true, i, needle, 0, needle.length())) return i;
        }
        return -1;
    }

    static Parsed extractMemories(String raw) {
        Parsed p = new Parsed();
        if (raw == null) return p;
        StringBuilder out = new StringBuilder();
        int pos = 0;
        while (pos < raw.length()) {
            int idx = indexOfIgnoreCase(raw, MEM_TAG, pos);
            if (idx < 0) {
                out.append(raw.substring(pos));
                break;
            }
            int afterTag = idx + MEM_TAG.length();
            int end = raw.indexOf("]]", afterTag);
            if (end < 0) {
                out.append(raw.substring(pos, idx));
                break;
            }
            int colon = afterTag;
            while (colon < end && Character.isWhitespace(raw.charAt(colon))) colon++;
            if (colon < end && (raw.charAt(colon) == ':' || raw.charAt(colon) == '：')) colon++;
            out.append(raw.substring(pos, idx));
            String content = raw.substring(colon, end).trim();
            if (content.length() > 0) p.memories.add(content);
            pos = end + 2;
        }
        p.text = cleanup(out.toString());
        return p;
    }

    static String stripMemoryTagsStreaming(String raw) {
        if (raw == null) return "";
        StringBuilder out = new StringBuilder();
        int pos = 0;
        while (pos < raw.length()) {
            int idx = indexOfIgnoreCase(raw, MEM_TAG, pos);
            if (idx < 0) {
                out.append(raw.substring(pos));
                break;
            }
            int end = raw.indexOf("]]", idx + MEM_TAG.length());
            if (end < 0) {
                out.append(raw.substring(pos, idx));
                break;
            }
            out.append(raw.substring(pos, idx));
            pos = end + 2;
        }
        String s = out.toString();
        int n = s.length();
        int maxCheck = Math.min(MEM_TAG.length() - 1, n);
        for (int k = maxCheck; k >= 1; k--) {
            if (s.regionMatches(true, n - k, MEM_TAG, 0, k)) {
                s = s.substring(0, n - k);
                break;
            }
        }
        return trimTrailingWhitespace(s);
    }

    private static String cleanup(String s) {
        String t = trimTrailingWhitespace(s);
        int start = 0;
        while (start < t.length() && Character.isWhitespace(t.charAt(start))) start++;
        return start > 0 ? t.substring(start) : t;
    }

    private static String trimTrailingWhitespace(String s) {
        int end = s.length();
        while (end > 0 && Character.isWhitespace(s.charAt(end - 1))) end--;
        return end == s.length() ? s : s.substring(0, end);
    }
}
