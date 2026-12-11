package com.guocheng.mediapocket;

/** 音量 / 亮度药丸的尺寸和安全区位置。横竖屏都避开挖孔和系统栏。 */
final class LevelHudMetrics {
  static final int PAD_H = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.PAD_H,
      PAD_V = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.PAD_V,
      ICON = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.ICON,
      BAR_H = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.BAR_H,
      GAP = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.GAP,
      TEXT_W = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.TEXT_W,
      WIDTH = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.WIDTH,
      HEIGHT = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.HEIGHT,
      RADIUS = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.RADIUS;
  static final int FG = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.FG,
      TRACK = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.TRACK,
      FILL = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.FILL,
      BOOST = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.BOOST,
      PILL = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.PILL,
      STROKE = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.STROKE;
  static final int FADE_IN_MS = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.FADE_IN_MS,
      FADE_OUT_MS = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.FADE_OUT_MS,
      HOLD_MS = com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.HOLD_MS;

  private LevelHudMetrics() {}

  static int top(float density, int cutTop, boolean portrait) {
    return com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.top(density, cutTop, portrait);
  }

  static int side(float density, int cut) {
    return com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.side(density, cut);
  }

  /** 药丸左边缘：在去掉左右切口后的安全区里水平居中。 */
  static int x(int hostW, int pillW, float density, int cutL, int cutR) {
    return com.guocheng.mediapocket.levelhud.LevelHudMetricsRules.x(hostW, pillW, density, cutL, cutR);
  }
}
