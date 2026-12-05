package com.guocheng.mediapocket;

import java.util.TimeZone;

/**
 * 播放器玻璃门面。纯逻辑在 {@link com.guocheng.mediapocket.playerglass.PlayerGlassRules}（rust-anything
 * 可移植单元）。
 */
final class PlayerGlassRules {
  private PlayerGlassRules() {}

  static final boolean SKIP_KEYS = com.guocheng.mediapocket.playerglass.PlayerGlassRules.SKIP_KEYS;
  static final int KEY_DP = com.guocheng.mediapocket.playerglass.PlayerGlassRules.KEY_DP;
  static final int KEY_ICON_DP = com.guocheng.mediapocket.playerglass.PlayerGlassRules.KEY_ICON_DP;
  static final int QUIET_TEXT = com.guocheng.mediapocket.playerglass.PlayerGlassRules.QUIET_TEXT;
  static final String[] BAR_ORDER = com.guocheng.mediapocket.playerglass.PlayerGlassRules.BAR_ORDER;
  static final int TOUCH_DP = com.guocheng.mediapocket.playerglass.PlayerGlassRules.TOUCH_DP;
  static final int GLASS_RGB = com.guocheng.mediapocket.playerglass.PlayerGlassRules.GLASS_RGB;
  static final int AIRY_ALPHA = com.guocheng.mediapocket.playerglass.PlayerGlassRules.AIRY_ALPHA;
  static final int STRONG_ALPHA = com.guocheng.mediapocket.playerglass.PlayerGlassRules.STRONG_ALPHA;
  static final int REMAIN_TEXT = com.guocheng.mediapocket.playerglass.PlayerGlassRules.REMAIN_TEXT;
  static final int WHITE = com.guocheng.mediapocket.playerglass.PlayerGlassRules.WHITE;
  static final long SEEK_FLASH_MS =
      com.guocheng.mediapocket.playerglass.PlayerGlassRules.SEEK_FLASH_MS;
  static final double MIN_CONTRAST =
      com.guocheng.mediapocket.playerglass.PlayerGlassRules.MIN_CONTRAST;
  static final int DIM_ALPHA = com.guocheng.mediapocket.playerglass.PlayerGlassRules.DIM_ALPHA;

  static boolean speedAccent(float speed) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.speedAccent(speed);
  }

  static String remaining(long posMs, long durMs, float speed, long nowMs, TimeZone zone) {
    String zoneId = zone == null ? null : zone.getID();
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.remaining(
        posMs, durMs, speed, nowMs, zoneId);
  }

  static boolean seekKeysOn(long nowMs, long untilMs) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.seekKeysOn(nowMs, untilMs);
  }

  static boolean showsOnBar(String action) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.showsOnBar(action);
  }

  static boolean tuckedInMore(String action) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.tuckedInMore(action);
  }

  static String clockText(long ms) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.clockText(ms);
  }

  static String minus(long posMs, long durMs) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.minus(posMs, durMs);
  }

  static double channel(int c) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.channel(c);
  }

  static double luminance(int rgb) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.luminance(rgb);
  }

  static double contrast(int fg, int bg) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.contrast(fg, bg);
  }

  static int composite(int alpha, int sceneLuma) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.composite(alpha, sceneLuma);
  }

  static int glassAlpha(int sceneLuma, int fg) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.glassAlpha(sceneLuma, fg);
  }

  static int glassColor(int alpha) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.glassColor(alpha);
  }

  static int panelAlpha(int sceneLuma, boolean gold) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.panelAlpha(sceneLuma, gold);
  }

  static int playbackAccent(boolean gold) {
    return com.guocheng.mediapocket.playerglass.PlayerGlassRules.playbackAccent(gold);
  }
}
