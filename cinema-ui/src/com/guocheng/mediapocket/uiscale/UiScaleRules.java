package com.guocheng.mediapocket.uiscale;

/** UiScaleRules for the APK via {@link rustanything.UiscaleRsNative} (ADR-010). */
public final class UiScaleRules {
  private UiScaleRules() {}

  public static final int CAPTION = 12, SMALL = 14, BODY = 16, SECTION = 20, DISPLAY = 28;
  public static final int S1 = 4, S2 = 8, S3 = 16, S4 = 24, S5 = 32;
  public static final int R_S = 8, R_M = 12, R_L = 20;
  public static final int TOUCH = 48, ICON = 24;

  public static int sp(int legacy) {
    return rustanything.UiscaleRsNative.call_sp(legacy);
  }

  public static int radius(int legacy) {
    return rustanything.UiscaleRsNative.call_radius(legacy);
  }

  public static String plain(String label) {
    if (label == null) return "";
    return rustanything.UiscaleRsNative.call_plain(label);
  }

  public static boolean hadArrow(String label) {
    if (label == null) return false;
    return rustanything.UiscaleRsNative.call_hadArrow(label);
  }
}
