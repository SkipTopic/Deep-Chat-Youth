package com.skiptopic.dcy;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import org.json.JSONArray;
import org.json.JSONObject;

import android.content.Context;

/**
 * Chat history stored as JSON files in the app private directory
 * (/data/data/com.skiptopic.dcy/files/convs). Never touches SD card or
 * user files; uninstalling the app removes everything.
 */
class Store {
    private static final String DIR = "convs";

    private Store() {}

    private static File dir(Context c) {
        File d = new File(c.getFilesDir(), DIR);
        if (!d.exists()) d.mkdirs();
        return d;
    }

    static Conv create(Context c) {
        Conv conv = new Conv();
        long now = System.currentTimeMillis();
        conv.id = String.valueOf(now);
        conv.title = "";
        conv.created = now;
        conv.updated = now;
        return conv;
    }

    static void save(Context c, Conv conv) {
        try {
            conv.updated = System.currentTimeMillis();
            JSONObject o = new JSONObject();
            o.put("id", conv.id);
            o.put("title", conv.title == null ? "" : conv.title);
            o.put("titleLocked", conv.titleLocked);
            o.put("created", conv.created);
            o.put("updated", conv.updated);
            o.put("willState", conv.willState);
            JSONArray arr = new JSONArray();
            for (int i = 0; i < conv.messages.size(); i++) {
                Msg m = conv.messages.get(i);
                JSONObject mo = new JSONObject();
                mo.put("role", m.role);
                mo.put("text", m.text == null ? "" : m.text);
                if (m.thinking != null && m.thinking.length() > 0) mo.put("thinking", m.thinking);
                if (m.image != null) mo.put("image", m.image);
                if (m.errMsg != null) mo.put("errMsg", m.errMsg);
                if (m.refused) mo.put("refused", true);
                mo.put("ts", m.ts);
                arr.put(mo);
            }
            o.put("messages", arr);
            byte[] data = o.toString().getBytes("UTF-8");

            File f = new File(dir(c), conv.id + ".json");
            File tmp = new File(dir(c), conv.id + ".json.tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(data);
            fos.flush();
            fos.close();
            if (!tmp.renameTo(f)) {
                if (f.exists()) f.delete();
                if (!tmp.renameTo(f)) {
                    FileOutputStream fos2 = new FileOutputStream(f);
                    fos2.write(data);
                    fos2.flush();
                    fos2.close();
                    tmp.delete();
                }
            }
        } catch (Throwable t) {
            // history is best effort
        }
    }

    static Conv load(Context c, String id) {
        if (id == null || id.length() == 0) return null;
        File f = new File(dir(c), id + ".json");
        if (!f.exists()) return null;
        try {
            JSONObject o = new JSONObject(readText(f));
            Conv conv = new Conv();
            conv.id = o.optString("id", id);
            conv.title = o.optString("title", "");
            conv.titleLocked = o.optBoolean("titleLocked", false);
            conv.created = o.optLong("created", 0);
            conv.updated = o.optLong("updated", 0);
            conv.willState = o.optInt("willState", 0);
            JSONArray arr = o.optJSONArray("messages");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject mo = arr.optJSONObject(i);
                    if (mo == null) continue;
                    Msg m = new Msg();
                    m.role = mo.optInt("role", 0);
                    m.text = mo.optString("text", "");
                    m.thinking = mo.optString("thinking", "");
                    m.image = mo.has("image") && !mo.isNull("image") ? mo.optString("image", null) : null;
                    m.errMsg = mo.has("errMsg") && !mo.isNull("errMsg") ? mo.optString("errMsg", null) : null;
                    m.refused = mo.optBoolean("refused", false);
                    m.ts = mo.optLong("ts", 0);
                    conv.messages.add(m);
                }
            }
            return conv;
        } catch (Throwable t) {
            return null;
        }
    }

    static ArrayList<Conv> list(Context c) {
        ArrayList<Conv> out = new ArrayList<Conv>();
        File[] files = dir(c).listFiles();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                String n = files[i].getName();
                if (n.endsWith(".json")) {
                    Conv conv = load(c, n.substring(0, n.length() - 5));
                    if (conv != null && conv.messages.size() > 0) out.add(conv);
                }
            }
        }
        Collections.sort(out, new Comparator<Conv>() {
            public int compare(Conv a, Conv b) {
                if (a.updated == b.updated) return 0;
                return a.updated > b.updated ? -1 : 1;
            }
        });
        return out;
    }

    static void delete(Context c, String id) {
        if (id == null) return;
        try {
            new File(dir(c), id + ".json").delete();
            new File(dir(c), id + ".json.tmp").delete();
        } catch (Throwable ignore) {
        }
    }

    static void deleteAll(Context c) {
        try {
            File[] files = dir(c).listFiles();
            if (files != null) {
                for (int i = 0; i < files.length; i++) files[i].delete();
            }
        } catch (Throwable ignore) {
        }
    }

    static String fallbackTitle(Conv conv) {
        for (int i = 0; i < conv.messages.size(); i++) {
            Msg m = conv.messages.get(i);
            if (m.role == Msg.ROLE_USER) {
                if (m.text != null && m.text.trim().length() > 0) {
                    String s = m.text.replace('\n', ' ').replace('\r', ' ').trim();
                    if (s.length() > 16) s = s.substring(0, 16) + "…";
                    return s;
                }
                if (m.image != null) return "图片消息";
            }
        }
        return "新对话";
    }

    static String preview(Conv conv) {
        for (int i = conv.messages.size() - 1; i >= 0; i--) {
            Msg m = conv.messages.get(i);
            String s;
            if (m.role == Msg.ROLE_AI) {
                if (m.errMsg != null && (m.text == null || m.text.trim().length() == 0)) s = "（出错了）";
                else if (m.text != null && m.text.trim().length() > 0) s = Markdown.render(m.text).toString();
                else s = "…";
            } else {
                if (m.text != null && m.text.trim().length() > 0) s = m.text;
                else if (m.image != null) s = "[图片]";
                else s = "";
            }
            s = s.replace('\n', ' ').replace('\r', ' ').trim();
            if (s.length() == 0) continue;
            if (s.length() > 40) s = s.substring(0, 40) + "…";
            return s;
        }
        return "";
    }

    private static String readText(File f) throws Exception {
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
}
