package com.sevtinge.cemiuiler.utils;

import android.content.SharedPreferences;

import java.util.Map;

/** Mirrors the module's local preferences into libxposed remote preferences for hook processes. */
public final class PrefsBridge {
    public static final String REMOTE_PREFS_GROUP = "cemiuiler_prefs_remote";

    private static SharedPreferences sLocal;
    private static SharedPreferences sRemote;

    // SharedPreferences 内部用 WeakHashMap 持有 listener，匿名 lambda 没有强引用会被 GC，
    // 导致开关改动不再同步到远程 prefs（关掉开关不生效）。用 static final 强引用保活。
    private static final SharedPreferences.OnSharedPreferenceChangeListener sListener =
        (prefs, key) -> syncAll();

    private PrefsBridge() {
    }

    public static void init(SharedPreferences local) {
        if (sLocal != null) {
            sLocal.unregisterOnSharedPreferenceChangeListener(sListener);
        }
        sLocal = local;
        if (sLocal != null) {
            sLocal.registerOnSharedPreferenceChangeListener(sListener);
        }
    }

    public static void setRemotePrefs(SharedPreferences remote) {
        sRemote = remote;
        syncAll();
    }

    public static SharedPreferences getRemotePrefs() {
        return sRemote;
    }

    public static synchronized void syncAll() {
        if (sLocal == null || sRemote == null) return;
        SharedPreferences.Editor editor = sRemote.edit();
        for (Map.Entry<String, ?> entry : sLocal.getAll().entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Boolean) editor.putBoolean(entry.getKey(), (Boolean) value);
            else if (value instanceof Integer) editor.putInt(entry.getKey(), (Integer) value);
            else if (value instanceof Long) editor.putLong(entry.getKey(), (Long) value);
            else if (value instanceof Float) editor.putFloat(entry.getKey(), (Float) value);
            else if (value instanceof String) editor.putString(entry.getKey(), (String) value);
            else if (value instanceof java.util.Set) {
                @SuppressWarnings("unchecked")
                java.util.Set<String> set = (java.util.Set<String>) value;
                editor.putStringSet(entry.getKey(), set);
            }
        }
        editor.apply();
    }
}
