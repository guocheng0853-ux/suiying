package com.guocheng.mediapocket.playbackspeed;

/**
 * Portable PlaybackPrefs speed helpers (no SharedPreferences / Android).
 */
public final class PlaybackSpeedRules {
  private PlaybackSpeedRules() {}

  static final float[] SPEEDS = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f};

  public static float normalizeSpeed(float v) {
    float best = 1f, gap = Float.MAX_VALUE;
    if (Float.isNaN(v) || v <= 0) return 1f;
    for (float s : SPEEDS) {
      float d = Math.abs(s - v);
      if (d < gap) {
        gap = d;
        best = s;
      }
    }
    return best;
  }

  public static float nextSpeed(float v) {
    float n = normalizeSpeed(v);
    for (int i = 0; i < SPEEDS.length; i++)
      if (SPEEDS[i] == n) return SPEEDS[(i + 1) % SPEEDS.length];
    return 1f;
  }

  /** 右侧竖条：最上最快、最下最慢。无效坐标返回 -1。 */
  public static int indexFromTrack(float y, float height) {
    int n = SPEEDS.length;
    if (n == 0 || !(height > 0f) || Float.isNaN(y) || Float.isInfinite(y)) return -1;
    if (y < 0f) return n - 1;
    if (y >= height) return 0;
    int fromTop = (int) (y / height * n);
    if (fromTop < 0) fromTop = 0;
    if (fromTop >= n) fromTop = n - 1;
    return n - 1 - fromTop;
  }

  public static float speedFromTrack(float y, float height) {
    int i = indexFromTrack(y, height);
    return i < 0 ? Float.NaN : SPEEDS[i];
  }

  public static float clampRate(float v) {
    if (Float.isNaN(v) || Float.isInfinite(v)) return 1f;
    if (v < 0.1f) v = 0.1f;
    if (v > 8f) v = 8f;
    return Math.round(v * 100f) / 100f;
  }

  public static String speedLabel(float v) {
    float n = clampRate(v);
    return (n == (int) n ? String.valueOf((int) n) : String.valueOf(n)) + "×";
  }
}
