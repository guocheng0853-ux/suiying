package com.guocheng.mediapocket.debugtext;

/** DebugTextRules for the APK via {@link rustanything.DebugtextRsNative} (ADR-010). */
public final class DebugTextRules {
  private DebugTextRules() {}

  public static String sanitize(String s) {
    if (s == null) return "";
    return rustanything.DebugtextRsNative.call_sanitize(s);
  }
}
