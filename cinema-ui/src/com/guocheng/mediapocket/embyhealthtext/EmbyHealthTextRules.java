package com.guocheng.mediapocket.embyhealthtext;

/** EmbyHealthTextRules for the APK via {@link rustanything.EmbyhealthtextRsNative} (ADR-010). */
public final class EmbyHealthTextRules {
  private EmbyHealthTextRules() {}

  public static String httpReason(int code) {
    return rustanything.EmbyhealthtextRsNative.call_httpReason(code);
  }

  public static String stateName(int s) {
    return rustanything.EmbyhealthtextRsNative.call_stateName(s);
  }
}
