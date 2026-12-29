package com.skiptopic.dcy;

import android.content.Context;
import android.content.SharedPreferences;

/** Settings and API key in the app private SharedPreferences (commit, not apply: API 6 safe). */
class Prefs {
    private static final String NAME = "dcy";
    private final SharedPreferences sp;

    Prefs(Context c) {
        sp = c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    // ------------------------------------------------------------ provider

    String getProvider() {
        String id = sp.getString("provider", Providers.DEEPSEEK);
        return Providers.find(id).id;
    }

    void setProvider(String id) {
        sp.edit().putString("provider", Providers.find(id).id).commit();
    }

    // ------------------------------------------------------------ API keys

    /** Key of the currently selected provider (old signature kept for the UI). */
    String getApiKey() {
        return getApiKey(getProvider());
    }

    /** Saves the key for the currently selected provider (old signature kept for the UI). */
    void setApiKey(String v) {
        setApiKey(getProvider(), v);
    }

    /**
     * Per-provider key under "api_key_<id>". DeepSeek reads fall back to the
     * legacy "api_key" key; writes also update it so downgrading never loses data.
     */
    String getApiKey(String providerId) {
        String pid = Providers.find(providerId).id;
        if (Providers.DEEPSEEK.equals(pid)) {
            String k = sp.getString("api_key_deepseek", null);
            if (k == null) k = sp.getString("api_key", "");
            return k == null ? "" : k;
        }
        String k = sp.getString("api_key_" + pid, "");
        return k == null ? "" : k;
    }

    void setApiKey(String providerId, String v) {
        String pid = Providers.find(providerId).id;
        String val = v == null ? "" : v;
        SharedPreferences.Editor e = sp.edit();
        e.putString("api_key_" + pid, val);
        if (Providers.DEEPSEEK.equals(pid)) e.putString("api_key", val);
        e.commit();
    }

    // ------------------------------------------------------------ models

    /** Model of the currently selected provider (old signature kept for the UI). */
    String getModel() {
        return getModel(getProvider());
    }

    /** Saves the model for the currently selected provider (old signature kept for the UI). */
    void setModel(String v) {
        setModel(getProvider(), v);
    }

    /**
     * Per-provider model under "model_<id>" (custom uses "model_custom").
     * DeepSeek falls back to the legacy "model" key and only accepts flash/pro;
     * other presets fall back to their default model when the stored value is
     * unknown; custom returns the raw string.
     */
    String getModel(String providerId) {
        Providers.Provider p = Providers.find(providerId);
        String key = "model_" + p.id;
        if (Providers.CUSTOM.equals(p.id)) {
            String m = sp.getString(key, "");
            return m == null ? "" : m;
        }
        String m = sp.getString(key, null);
        if (m == null && Providers.DEEPSEEK.equals(p.id)) {
            m = sp.getString("model", null);
        }
        if (m != null && p.findModel(m) != null) return m;
        return p.defaultModel == null ? "" : p.defaultModel;
    }

    void setModel(String providerId, String v) {
        Providers.Provider p = Providers.find(providerId);
        String val;
        if (Providers.DEEPSEEK.equals(p.id)) {
            val = Api.MODEL_PRO.equals(v) ? Api.MODEL_PRO : Api.MODEL_FLASH;
        } else {
            val = v == null ? "" : v;
        }
        SharedPreferences.Editor e = sp.edit();
        e.putString("model_" + p.id, val);
        if (Providers.DEEPSEEK.equals(p.id)) e.putString("model", val);
        e.commit();
    }

    // ------------------------------------------------------------ custom base url

    String getCustomBaseUrl() {
        String v = sp.getString("base_url_custom", "");
        return v == null ? "" : v;
    }

    void setCustomBaseUrl(String v) {
        sp.edit().putString("base_url_custom", v == null ? "" : v).commit();
    }

    // ------------------------------------------------------------ existing settings

    String getEffort() {
        String v = sp.getString("effort", "high");
        if ("none".equals(v) || "low".equals(v) || "max".equals(v)) return v;
        return "high";
    }

    void setEffort(String v) {
        if (!"none".equals(v) && !"low".equals(v) && !"max".equals(v)) v = "high";
        sp.edit().putString("effort", v).commit();
    }

    boolean isShowThinking() {
        return sp.getBoolean("show_thinking", false);
    }

    void setShowThinking(boolean v) {
        sp.edit().putBoolean("show_thinking", v).commit();
    }

    boolean isWebSearch() {
        return sp.getBoolean("web_search", false);
    }

    void setWebSearch(boolean v) {
        sp.edit().putBoolean("web_search", v).commit();
    }

    String getCurrentConvId() {
        return sp.getString("current_conv", "");
    }

    void setCurrentConvId(String v) {
        sp.edit().putString("current_conv", v == null ? "" : v).commit();
    }

    String getCardId() {
        return sp.getString("card_id", "");
    }

    void setCardId(String v) {
        sp.edit().putString("card_id", v == null ? "" : v).commit();
    }
}
