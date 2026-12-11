package com.guocheng.mediapocket.jsoncheck;

/** JsonCheckRules for the APK via {@link rustanything.JsoncheckRsNative} (ADR-010). */
public final class JsonCheckRules {
  private JsonCheckRules() {}

  public static boolean isObj(String text) {
    if (text == null || text.isEmpty()) return false;
    return rustanything.JsoncheckRsNative.call_isObj(text);
  }

  public static boolean isArray(String text) {
    if (text == null || text.isEmpty()) return false;
    return rustanything.JsoncheckRsNative.call_isArray(text);
  }
}
