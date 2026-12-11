package com.guocheng.mediapocket.embysafe;

/** EmbySafeRules for the APK via {@link rustanything.EmbysafeRsNative} (ADR-010). */
public final class EmbySafeRules {
  private EmbySafeRules() {}

  public static String safe(String s) {
    return rustanything.EmbysafeRsNative.call_safe(s == null ? "x" : s);
  }
}
