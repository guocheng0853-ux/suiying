package com.guocheng.mediapocket.danmu;

import java.util.Locale;

/** DanmuRules bridgeable subset. layout/Config stay in app. */
public final class DanmuRules {
  private DanmuRules() {}

  public static final int SCROLL = 1, BOTTOM = 4, TOP = 5;

  public static int clamp(int v, int min, int max) {
    return v < min ? min : v > max ? max : v;
  }

  public static int alpha(int opacity) {
    return clamp(opacity, 0, 100) * 255 / 100;
  }

  public static boolean blocked(String text, String words) {
    if (text == null || text.isEmpty()) return true;
    if (words == null || words.trim().isEmpty()) return false;
    String hay = text.toLowerCase(Locale.ROOT);
    for (String part : words.split("[,，;；\\n\\r]+")) {
      String w = part.trim().toLowerCase(Locale.ROOT);
      if (!w.isEmpty() && hay.contains(w)) return true;
    }
    return false;
  }

  public static long clearTime(float textWidth, int viewWidth, long travel) {
    float span = viewWidth + textWidth;
    if (span <= 1f) return travel;
    return Math.max(1L, Math.round(travel * textWidth / span));
  }

  public static float clampSpeed(float speedSec) {
    return speedSec < 4f ? 4f : speedSec > 20f ? 20f : speedSec;
  }

  public static String normalizeMatch(String match) {
    return "manual".equals(match) ? "manual" : "auto";
  }
}
