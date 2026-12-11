package com.guocheng.mediapocket.subtitlecue;

/** SubtitleCueClockRules for the APK via {@link rustanything.SubtitlecueRsNative} (ADR-010). */
public final class SubtitleCueClockRules {
  private SubtitleCueClockRules() {}

  public static long scheduleShowAt(long arrivedAtMs, int offsetMs) {
    return rustanything.SubtitlecueRsNative.call_scheduleShowAt(arrivedAtMs, offsetMs);
  }

  public static String scheduleText(String text) {
    return rustanything.SubtitlecueRsNative.call_scheduleText(text);
  }

  public static String showing(long[] showAts, String[] texts, long nowMs) {
    return rustanything.SubtitlecueRsNative.call_showing(showAts, texts, nowMs);
  }

  public static long[] trimShowAts(long[] showAts, String[] texts, long nowMs) {
    return rustanything.SubtitlecueRsNative.call_trimShowAts(showAts, texts, nowMs);
  }

  public static String[] trimTexts(long[] showAts, String[] texts, long nowMs) {
    return rustanything.SubtitlecueRsNative.call_trimTexts(showAts, texts, nowMs);
  }

  public static String textAt(int[] starts, int[] ends, String[] texts, int positionMs, int offsetMs) {
    return rustanything.SubtitlecueRsNative.call_textAt(starts, ends, texts, positionMs, offsetMs);
  }
}
