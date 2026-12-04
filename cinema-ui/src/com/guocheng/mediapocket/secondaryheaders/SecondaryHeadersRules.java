package com.guocheng.mediapocket.secondaryheaders;

/** SecondaryHeadersRules for the APK via {@link rustanything.SecondaryheadersRsNative} (ADR-010). */
public final class SecondaryHeadersRules {
  private SecondaryHeadersRules() {}

  public static String canonical(String key) {
    return rustanything.SecondaryheadersRsNative.call_canonical(key == null ? "" : key);
  }

  public static boolean keep(String key, String value) {
    return rustanything.SecondaryheadersRsNative.call_keep(
        key == null ? "" : key, value == null ? "" : value);
  }
}