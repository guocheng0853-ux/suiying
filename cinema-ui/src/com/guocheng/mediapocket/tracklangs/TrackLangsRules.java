package com.guocheng.mediapocket.tracklangs;

/** TrackLangsRules for the APK via {@link rustanything.TracklangsRsNative} (ADR-010). */
public final class TrackLangsRules {
  private TrackLangsRules() {}

  public static String script(String n) {
    return rustanything.TracklangsRsNative.call_script(n == null ? "" : n);
  }

  public static String[] languages(String text) {
    return rustanything.TracklangsRsNative.call_languages(text == null ? "" : text);
  }
}
