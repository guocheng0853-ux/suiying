package com.guocheng.mediapocket.jsonquery;

/** JsonQueryRules for the APK via {@link rustanything.JsonqueryRsNative} (ADR-010). */
public final class JsonQueryRules {
  private JsonQueryRules() {}

  public static boolean isObj(String json) {
    if (json == null) return false;
    return rustanything.JsonqueryRsNative.call_isObj(json);
  }

  public static boolean isArray(String json) {
    if (json == null) return false;
    return rustanything.JsonqueryRsNative.call_isArray(json);
  }

  public static boolean isEmpty(String json, String key) {
    if (json == null || key == null) return true;
    return rustanything.JsonqueryRsNative.call_isEmpty(json, key);
  }

  public static String safeString(String json, String key) {
    if (json == null || key == null) return "";
    return rustanything.JsonqueryRsNative.call_safeString(json, key);
  }

  public static String safeListString(String json, String key) {
    if (json == null || key == null) return "[]";
    return rustanything.JsonqueryRsNative.call_safeListString(json, key);
  }

  public static String toMap(String json) {
    if (json == null) return "{}";
    return rustanything.JsonqueryRsNative.call_toMap(json);
  }
}
