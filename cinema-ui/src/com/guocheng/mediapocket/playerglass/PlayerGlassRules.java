package com.guocheng.mediapocket.playerglass;

/** PlayerGlassRules for the APK via {@link rustanything.PlayerGlassRsNative} (ADR-010). */
public final class PlayerGlassRules {
  private PlayerGlassRules() {}

  public static final boolean SKIP_KEYS = false;
  public static final int KEY_DP = 64, KEY_ICON_DP = 36;
  public static final int QUIET_TEXT = 0xB8FFFFFF;
  public static final String[] BAR_ORDER = {"subtitle", "audio", "episodes", "next", "rate"};
  public static final int TOUCH_DP = 48;
  public static final int GLASS_RGB = 0x1C1A18, AIRY_ALPHA = 0x8C, STRONG_ALPHA = 0xB3;
  public static final int REMAIN_TEXT = 0xFFE7E2D6, WHITE = 0xFFFFFFFF;
  public static final long SEEK_FLASH_MS = 1600L;
  public static final double MIN_CONTRAST = 4.5;
  public static final int DIM_ALPHA = 0x59;

  public static boolean speedAccent(float speed) {
    return rustanything.PlayerGlassRsNative.call_speedAccent(speed);
  }

  public static String remaining(long posMs, long durMs, float speed, long nowMs, String zoneId) {
    return rustanything.PlayerGlassRsNative.call_remaining(posMs, durMs, speed, nowMs, zoneId);
  }

  public static boolean seekKeysOn(long nowMs, long untilMs) {
    return rustanything.PlayerGlassRsNative.call_seekKeysOn(nowMs, untilMs);
  }

  public static boolean showsOnBar(String action) {
    return rustanything.PlayerGlassRsNative.call_showsOnBar(action);
  }

  public static boolean tuckedInMore(String action) {
    return rustanything.PlayerGlassRsNative.call_tuckedInMore(action);
  }

  public static String clockText(long ms) {
    return rustanything.PlayerGlassRsNative.call_clockText(ms);
  }

  public static String minus(long posMs, long durMs) {
    return rustanything.PlayerGlassRsNative.call_minus(posMs, durMs);
  }

  public static double channel(int c) {
    return rustanything.PlayerGlassRsNative.call_channel(c);
  }

  public static double luminance(int rgb) {
    return rustanything.PlayerGlassRsNative.call_luminance(rgb);
  }

  public static double contrast(int fg, int bg) {
    return rustanything.PlayerGlassRsNative.call_contrast(fg, bg);
  }

  public static int composite(int alpha, int sceneLuma) {
    return rustanything.PlayerGlassRsNative.call_composite(alpha, sceneLuma);
  }

  public static int glassAlpha(int sceneLuma, int fg) {
    return rustanything.PlayerGlassRsNative.call_glassAlpha(sceneLuma, fg);
  }

  public static int glassColor(int alpha) {
    return rustanything.PlayerGlassRsNative.call_glassColor(alpha);
  }

  public static int panelAlpha(int sceneLuma, boolean gold) {
    return rustanything.PlayerGlassRsNative.call_panelAlpha(sceneLuma, gold);
  }

  public static int playbackAccent(boolean gold) {
    return rustanything.PlayerGlassRsNative.call_playbackAccent(gold);
  }
}
