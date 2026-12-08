package com.guocheng.mediapocket.translite;

/** TransLiteRules for the APK via {@link rustanything.TransliteRsNative} (ADR-010). */
public final class TransLiteRules {
  private TransLiteRules() {}

  public static String s2t(String text) {
    if (text == null) return null;
    return rustanything.TransliteRsNative.call_s2t(text);
  }

  public static String t2s(String text) {
    if (text == null) return null;
    return rustanything.TransliteRsNative.call_t2s(text);
  }
}
