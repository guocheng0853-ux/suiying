package com.guocheng.mediapocket.playbackpick;

/** PlaybackPickRules for the APK via {@link rustanything.PlaybackpickRsNative} (ADR-010). */
public final class PlaybackPickRules {
  private PlaybackPickRules() {}

  public static int index(String[] values, String v) {
    return rustanything.PlaybackpickRsNative.call_index(
        values == null ? new String[0] : values, v == null ? "" : v);
  }

  public static int pick(String[] names, int[] ids, int current, String pref) {
    if (pref == null || names == null || ids == null) return -1;
    return rustanything.PlaybackpickRsNative.call_pick(names, ids, current, pref);
  }

  public static String holdLabel(float v) {
    return rustanything.PlaybackpickRsNative.call_holdLabel(v);
  }
}
