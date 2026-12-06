package com.sevtinge.cemiuiler.compat.xposed;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Reads module SharedPreferences directly from disk. Legacy XSharedPreferences used
 * a framework-provided reader which does not exist in libxposed API 102.
 */
public class XSharedPreferences {

    private static boolean sLoggedProvider;

    private final File mFile;
    private String mPackageName;
    private String mName;

    public XSharedPreferences(String packageName, String name) {
        this(new File("/data/user_de/0/" + packageName + "/shared_prefs/" + name + ".xml"));
        mPackageName = packageName;
        mName = name;
    }

    public XSharedPreferences(File file) {
        mFile = file;
    }

    public File getFile() {
        return mFile;
    }

    public boolean makeWorldReadable() {
        try {
            return mFile.setReadable(true, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public Map<String, ?> getAll() {
        Map<String, Object> result = new HashMap<>();
        android.util.Log.i("CemiuilerCompat", "getAll called: " + mFile + " exists=" + mFile.exists());
        File file = mFile.exists() ? mFile : fallbackFile();
        if (file != null && file.exists()) try (FileInputStream in = new FileInputStream(file)) {
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(in, "utf-8");
            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && "string".equals(parser.getName())) {
                    result.put(parser.getAttributeValue(null, "name"), parser.nextText());
                } else if (event == XmlPullParser.START_TAG && "set".equals(parser.getName())) {
                    Set<String> values = new HashSet<>();
                    int inner = parser.next();
                    while (inner != XmlPullParser.END_TAG && inner != XmlPullParser.END_DOCUMENT) {
                        if (inner == XmlPullParser.START_TAG && "string".equals(parser.getName())) {
                            values.add(parser.nextText());
                        }
                        inner = parser.next();
                    }
                    result.put(parser.getAttributeValue(null, "name"), values);
                } else if (event == XmlPullParser.START_TAG) {
                    String name = parser.getAttributeValue(null, "name");
                    String value = parser.getAttributeValue(null, "value");
                    if (name != null && value != null) {
                        switch (parser.getName()) {
                            case "boolean":
                                result.put(name, Boolean.parseBoolean(value));
                                break;
                            case "int":
                                result.put(name, Integer.parseInt(value));
                                break;
                            case "long":
                                result.put(name, Long.parseLong(value));
                                break;
                            case "float":
                                result.put(name, Float.parseFloat(value));
                                break;
                            default:
                                break;
                        }
                    }
                }
                event = parser.next();
            }
        } catch (Throwable ignored) {
        }
        android.util.Log.i("CemiuilerCompat", "after file parse rows=" + result.size());
        if (result.isEmpty()) {
            result.putAll(readFromProvider());
        }
        android.util.Log.i("CemiuilerCompat", "getAll final rows=" + result.size());
        return result;
    }

    /** API 102 hook processes read preferences through libxposed remote preferences. */
    private Map<String, Object> readFromProvider() {
        Map<String, Object> result = new HashMap<>();
        try {
            android.content.SharedPreferences remote = XposedBridge.getXposedInterface()
                    .getRemotePreferences("cemiuiler_prefs_remote");
            result.putAll(remote.getAll());
            android.util.Log.i("CemiuilerCompat", "remote prefs rows=" + result.size());
            return result;
        } catch (Throwable t) {
            android.util.Log.i("CemiuilerCompat", "remote prefs failed: " + t);
        }
        Context context = android.app.AndroidAppHelper.anyContext();
        if (context == null) {
            logOnce("XSharedPreferences: no context for provider fallback");
            return result;
        }
        String authority = (mPackageName == null ? "com.sevtinge.cemiuiler" : mPackageName)
                + ".provider.sharedprefs";
        Uri uri = Uri.parse("content://" + authority + "/all");
        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(uri, null, null, null, null);
            if (cursor == null) {
                logOnce("XSharedPreferences: provider query returned null for " + uri);
                return result;
            }
            int nameIndex = cursor.getColumnIndex("name");
            int typeIndex = cursor.getColumnIndex("type");
            int valueIndex = cursor.getColumnIndex("value");
            while (cursor.moveToNext()) {
                String name = cursor.getString(nameIndex);
                String type = cursor.getString(typeIndex);
                String value = cursor.getString(valueIndex);
                if (name == null) continue;
                switch (type == null ? "string" : type) {
                    case "boolean":
                        result.put(name, Boolean.parseBoolean(value));
                        break;
                    case "int":
                        result.put(name, Integer.parseInt(value));
                        break;
                    case "long":
                        result.put(name, Long.parseLong(value));
                        break;
                    case "float":
                        result.put(name, Float.parseFloat(value));
                        break;
                    case "set":
                        result.put(name, new HashSet<>(java.util.Arrays.asList(value.split("\n"))));
                        break;
                    default:
                        result.put(name, value);
                        break;
                }
            }
        } catch (Throwable t) {
            logOnce("XSharedPreferences: provider query failed: " + t);
        } finally {
            if (cursor != null) try {
                cursor.close();
            } catch (Throwable ignored) {
            }
        }
        logOnce("XSharedPreferences: provider fallback rows=" + result.size());
        return result;
    }

    private static void logOnce(String message) {
        if (sLoggedProvider) return;
        sLoggedProvider = true;
        try {
            android.util.Log.i("CemiuilerCompat", message);
        } catch (Throwable ignored) {
        }
    }

    private File fallbackFile() {
        String path = mFile.getPath();
        if (path.startsWith("/data/user_de/0/")) {
            return new File(path.replace("/data/user_de/0/", "/data/data/"));
        }
        if (path.startsWith("/data/data/")) {
            return new File(path.replace("/data/data/", "/data/user_de/0/"));
        }
        return null;
    }

    /** Preferences are re-read on every access, so no cached state needs refreshing. */
    public void reload() {
    }

    public boolean contains(String key) {
        return getAll().containsKey(key);
    }

    public boolean getBoolean(String key, boolean def) {
        Object value = getAll().get(key);
        return value instanceof Boolean ? (Boolean) value : def;
    }

    public int getInt(String key, int def) {
        Object value = getAll().get(key);
        return value instanceof Integer ? (Integer) value : def;
    }

    public long getLong(String key, long def) {
        Object value = getAll().get(key);
        return value instanceof Long ? (Long) value : def;
    }

    public float getFloat(String key, float def) {
        Object value = getAll().get(key);
        return value instanceof Float ? (Float) value : def;
    }

    public String getString(String key, String def) {
        Object value = getAll().get(key);
        return value instanceof String ? (String) value : def;
    }
}
