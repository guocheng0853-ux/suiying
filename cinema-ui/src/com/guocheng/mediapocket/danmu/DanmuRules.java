package com.guocheng.mediapocket.danmu;

/** DanmuRules for the APK via {@link rustanything.DanmuRsNative} (ADR-010). */
public final class DanmuRules {
  private DanmuRules() {}

  public static final int SCROLL = 1, BOTTOM = 4, TOP = 5;

  public static int clamp(int v, int min, int max) {
    return rustanything.DanmuRsNative.call_clamp(v, min, max);
  }

  public static int alpha(int opacity) {
    return rustanything.DanmuRsNative.call_alpha(opacity);
  }

  public static boolean blocked(String text, String words) {
    return rustanything.DanmuRsNative.call_blocked(text, words);
  }

  public static long clearTime(float textWidth, int viewWidth, long travel) {
    return rustanything.DanmuRsNative.call_clearTime(textWidth, viewWidth, travel);
  }

  public static float clampSpeed(float speedSec) {
    return rustanything.DanmuRsNative.call_clampSpeed(speedSec);
  }

  public static String normalizeMatch(String match) {
    return rustanything.DanmuRsNative.call_normalizeMatch(match);
  }
}
