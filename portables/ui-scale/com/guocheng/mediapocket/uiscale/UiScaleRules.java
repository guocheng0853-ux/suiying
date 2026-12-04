package com.guocheng.mediapocket.uiscale;

/**
 * App-wide type/spacing/radius scale. {@code onFill} stays in the Java facade (needs contrast).
 */
public final class UiScaleRules {
  private UiScaleRules() {}

  public static final int CAPTION = 12, SMALL = 14, BODY = 16, SECTION = 20, DISPLAY = 28;
  public static final int S1 = 4, S2 = 8, S3 = 16, S4 = 24, S5 = 32;
  public static final int R_S = 8, R_M = 12, R_L = 20;
  public static final int TOUCH = 48, ICON = 24;

  /** Snap a legacy sp size onto the five-step scale. */
  public static int sp(int legacy) {
    if (legacy <= 12) return CAPTION;
    if (legacy <= 14) return SMALL;
    if (legacy <= 17) return BODY;
    if (legacy <= 22) return SECTION;
    return DISPLAY;
  }

  /** Snap a legacy radius onto three steps; 0 stays square, ≥100 stays pill/circle. */
  public static int radius(int legacy) {
    if (legacy <= 0) return 0;
    if (legacy >= 100) return legacy;
    if (legacy <= 8) return R_S;
    if (legacy <= 14) return R_M;
    return R_L;
  }

  /** Strip trailing › / → decoration from labels. */
  public static String plain(String label) {
    if (label == null) return "";
    return label.replaceAll("\\s*[›→]\\s*$", "");
  }

  public static boolean hadArrow(String label) {
    return label != null && label.matches(".*[›→]\\s*$");
  }
}
