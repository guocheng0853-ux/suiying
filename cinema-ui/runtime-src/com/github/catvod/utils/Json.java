package com.github.catvod.utils;

import android.text.TextUtils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Json {

    public static JsonElement parse(String json) {
        try {
            return JsonParser.parseString(json);
        } catch (Throwable e) {
            return new JsonParser().parse(json);
        }
    }

    public static boolean isObj(String text) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.jsoncheck.JsonCheckRules");
            return (Boolean) c.getMethod("isObj", String.class).invoke(null, text);
        } catch (Throwable e) {
            try {
                if (TextUtils.isEmpty(text)) return false;
                new JSONObject(text);
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }

    public static boolean isArray(String text) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.jsoncheck.JsonCheckRules");
            return (Boolean) c.getMethod("isArray", String.class).invoke(null, text);
        } catch (Throwable e) {
            try {
                if (TextUtils.isEmpty(text)) return false;
                new JSONArray(text);
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }

    public static boolean isEmpty(JsonObject obj, String key) {
        if (!obj.has(key)) return true;
        JsonElement element = obj.get(key);
        if (element.isJsonNull()) return true;
        if (element.isJsonArray()) {
            int size = element.getAsJsonArray().size();
            Boolean empty = (Boolean) invoke(Rules.IS_EMPTY, 1, size, "");
            return empty == null ? size == 0 : empty;
        }
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            String value = element.getAsString();
            Boolean empty = (Boolean) invoke(Rules.IS_EMPTY, 2, 0, value);
            return empty == null ? value.trim().isEmpty() : empty;
        }
        return true;
    }

    private static String rawString(JsonObject obj, String key) {
        try {
            String value = obj.getAsJsonPrimitive(key).getAsString();
            return value == null ? "" : value;
        } catch (Exception e) {
            return "";
        }
    }

    private static String trimmed(String value, long bounds) {
        return value.substring((int) (bounds >>> 32), value.length() - (int) bounds);
    }

    private static boolean needsTrim(String value) {
        return !value.isEmpty() && (value.charAt(0) <= ' ' || value.charAt(value.length() - 1) <= ' ');
    }

    public static String safeString(JsonObject obj, String key) {
        String value = rawString(obj, key);
        if (!needsTrim(value)) return value;
        Long bounds = (Long) invoke(Rules.TRIM, value);
        return bounds == null ? value.trim() : trimmed(value, bounds);
    }

    private static int listMode(JsonObject obj, String key) {
        boolean present = obj.has(key);
        boolean object = present && obj.get(key).isJsonObject();
        Integer mode = (Integer) invoke(Rules.LIST, present, object);
        return mode == null ? (!present ? 0 : object ? 1 : 2) : mode;
    }

    public static List<String> safeListString(JsonObject obj, String key) {
        List<String> result = new ArrayList<>();
        int mode = listMode(obj, key);
        if (mode == 1) result.add(safeString(obj, key));
        if (mode == 2) for (JsonElement opt : obj.getAsJsonArray(key)) result.add(opt.getAsString());
        return result;
    }

    public static List<JsonElement> safeListElement(JsonObject obj, String key) {
        List<JsonElement> result = new ArrayList<>();
        int mode = listMode(obj, key);
        if (mode == 1) result.add(obj.get(key).getAsJsonObject());
        if (mode == 2) for (JsonElement opt : obj.getAsJsonArray(key)) result.add(opt.getAsJsonObject());
        return result;
    }

    public static JsonObject safeObject(JsonElement element) {
        if (element instanceof JsonObject object) return object;
        try {
            boolean empty = element == null || element instanceof com.google.gson.JsonNull
                    || element instanceof com.google.gson.JsonArray;
            boolean primitive = element != null && element.isJsonPrimitive();
            Integer nativeMode = (Integer) invoke(Rules.OBJECT, empty, primitive);
            int mode = nativeMode == null ? (empty ? 0 : primitive ? 1 : 2) : nativeMode;
            if (mode == 0) return new JsonObject();
            if (mode == 1) element = parse(element.getAsJsonPrimitive().getAsString());
            return element.getAsJsonObject();
        } catch (Exception e) {
            return new JsonObject();
        }
    }

    public static Map<String, String> toMap(String json) {
        return TextUtils.isEmpty(json) ? null : toMap(parse(json));
    }

    public static Map<String, String> toMap(JsonElement element) {
        Map<String, String> map = new HashMap<>();
        JsonObject object = safeObject(element);
        List<String> trimKeys = null;
        List<String> trimValues = null;
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            String key = entry.getKey();
            String value = rawString(object, key);
            map.put(key, value);
            if (!needsTrim(value)) continue;
            if (trimKeys == null) {
                trimKeys = new ArrayList<>();
                trimValues = new ArrayList<>();
            }
            trimKeys.add(key);
            trimValues.add(value);
        }
        if (trimKeys == null) return map;
        String[] values = trimValues.toArray(new String[0]);
        long[] bounds = (long[]) invoke(Rules.TRIM_BATCH, (Object) values);
        for (int i = 0; i < values.length; i++) {
            map.put(trimKeys.get(i), bounds == null ? values[i].trim() : trimmed(values[i], bounds[i]));
        }
        return map;
    }

    private static Object invoke(java.lang.reflect.Method method, Object... args) {
        if (method == null) return null;
        try {
            return method.invoke(null, args);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    private static final class Rules {
        static final java.lang.reflect.Method IS_EMPTY = method("isEmpty", int.class, int.class, String.class);
        static final java.lang.reflect.Method TRIM = method("trimBounds", String.class);
        static final java.lang.reflect.Method TRIM_BATCH = method("trimBatch", String[].class);
        static final java.lang.reflect.Method LIST = method("listMode", boolean.class, boolean.class);
        static final java.lang.reflect.Method OBJECT = method("objectMode", boolean.class, boolean.class);

        private static java.lang.reflect.Method method(String name, Class<?>... types) {
            try {
                return Class.forName("com.guocheng.mediapocket.jsongson.JsonGsonRules").getMethod(name, types);
            } catch (ReflectiveOperationException | LinkageError e) {
                return null;
            }
        }
    }
}
