package com.guocheng.mediapocket.glass;

/**
 * GlassRules for the APK via {@link rustanything.GlassRsNative} (ADR-010 — only Native added).
 */
public final class GlassRules {
  private GlassRules() {}

  public static final int BLUR_DP = 28, RADIUS_DP = 20, EDGE_DP = 8;
  public static final float MENU_DIM = 0.25f;
  public static final int ROW_RADIUS_DP = 12,
      BAR_DP = 18,
      HOVER_SHIFT_DP = 4,
      HOVER_MS = 150,
      HOVER_FILL = 0x1Affffff,
      ACTIVE_FILL = 0x29ffffff,
      PRESS_RIPPLE = 0x33ffffff;
  public static final int ANCHOR_MS = 1500, DROP_GAP_DP = 6;
  public static final float DROP_DIM = 0.12f;

  public static int[] dropDown(
      int screenW, int screenH, int menuW, int anchorRight, int anchorBottom, int edge, int gap) {
    return (int[])
        rustanything.GlassRsNative.invoke(
            "dropDown",
            new rustanything.RustAnythingJson.TypeRef<int[]>() {}.type(),
            screenW,
            screenH,
            menuW,
            anchorRight,
            anchorBottom,
            edge,
            gap);
  }

  public static boolean player(boolean inPlayer, boolean paper) {
    return rustanything.GlassRsNative.call_player(inPlayer, paper);
  }

  public static int tint(boolean blur) {
    return (Integer)
        rustanything.GlassRsNative.invoke(
            "tint", new rustanything.RustAnythingJson.TypeRef<Integer>() {}.type(), blur);
  }

  public static double worstContrast(boolean blur) {
    return rustanything.GlassRsNative.call_worstContrast(blur);
  }

  public static int[] sideWindow(int screenH, int panelW, int edgePx) {
    return (int[])
        rustanything.GlassRsNative.invoke(
            "sideWindow",
            new rustanything.RustAnythingJson.TypeRef<int[]>() {}.type(),
            screenH,
            panelW,
            edgePx);
  }
}
