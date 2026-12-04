package com.guocheng.mediapocket.levelhud;

/**
 * Volume / brightness pill size and safe-area placement. Portrait and landscape both clear
 * cutouts and system bars. Portable subset of {@code LevelHudMetrics}.
 */
public final class LevelHudMetricsRules {
  private LevelHudMetricsRules() {}

  public static final int PAD_H = 14,
      PAD_V = 10,
      ICON = 22,
      BAR_H = 6,
      GAP = 10,
      TEXT_W = 48,
      WIDTH = 208,
      HEIGHT = 48,
      RADIUS = 24;
  public static final int FG = 0xFFFAF9F5,
      TRACK = 0x33FAF9F5,
      FILL = 0xFFE6A58D,
      BOOST = 0xFFD97757,
      PILL = 0xF2141413,
      STROKE = 0x44B0AEA5;
  public static final int FADE_IN_MS = 160, FADE_OUT_MS = 280, HOLD_MS = 1000;

  public static int top(float density, int cutTop, boolean portrait) {
    float d = density <= 0f ? 1f : density;
    return Math.max(0, cutTop) + Math.round((portrait ? 28 : 16) * d);
  }

  public static int side(float density, int cut) {
    float d = density <= 0f ? 1f : density;
    return Math.max(Math.round(16 * d), Math.max(0, cut) + Math.round(8 * d));
  }

  /** Left edge of the pill: horizontally centered in the safe area after left/right cutouts. */
  public static int x(int hostW, int pillW, float density, int cutL, int cutR) {
    int left = side(density, cutL), right = side(density, cutR);
    int safe = Math.max(0, hostW - left - right);
    return left + Math.max(0, (safe - pillW) / 2);
  }
}
