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

    String getApiKey() {
        return sp.getString("api_key", "");
    }

    void setApiKey(String v) {
        sp.edit().putString("api_key", v == null ? "" : v).commit();
    }

    String getModel() {
        String m = sp.getString("model", Api.MODEL_FLASH);
        return Api.MODEL_PRO.equals(m) ? Api.MODEL_PRO : Api.MODEL_FLASH;
    }

    void setModel(String v) {
        sp.edit().putString("model", Api.MODEL_PRO.equals(v) ? Api.MODEL_PRO : Api.MODEL_FLASH).commit();
    }

    String getEffort() {
        return "max".equals(sp.getString("effort", "high")) ? "max" : "high";
    }

    void setEffort(String v) {
        sp.edit().putString("effort", "max".equals(v) ? "max" : "high").commit();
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
}
