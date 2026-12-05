package com.guocheng.mediapocket.levelhud;

/** LevelHudMetricsRules for the APK via {@link rustanything.LevelhudRsNative} (ADR-010). */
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
    return rustanything.LevelhudRsNative.call_top(density, cutTop, portrait);
  }

  public static int side(float density, int cut) {
    return rustanything.LevelhudRsNative.call_side(density, cut);
  }

  public static int x(int hostW, int pillW, float density, int cutL, int cutR) {
    return rustanything.LevelhudRsNative.call_x(hostW, pillW, density, cutL, cutR);
  }
}
