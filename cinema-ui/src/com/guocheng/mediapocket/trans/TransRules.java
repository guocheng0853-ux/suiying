package com.guocheng.mediapocket.trans;

/** TransRules for the APK via {@link rustanything.TransRsNative} (ADR-010). */
public final class TransRules {
  private TransRules() {}

  public static String s2t(boolean pass, String text) {
    if (text == null) return null;
    return rustanything.TransRsNative.call_s2t(pass, text);
  }

  public static String t2s(boolean pass, String text) {
    if (text == null) return null;
    return rustanything.TransRsNative.call_t2s(pass, text);
  }
}
