package com.guocheng.mediapocket.playbackmatch;

/** PlaybackMatchRules for the APK via {@link rustanything.PlaybackmatchRsNative} (ADR-010). */
public final class PlaybackMatchRules {
  private PlaybackMatchRules() {}

  public static boolean has(String n, String code) {
    return rustanything.PlaybackmatchRsNative.call_has(n == null ? "" : n, code == null ? "" : code);
  }

  public static boolean matches(String n, String pref) {
    return rustanything.PlaybackmatchRsNative.call_matches(
        n == null ? "" : n, pref == null ? "" : pref);
  }
}
