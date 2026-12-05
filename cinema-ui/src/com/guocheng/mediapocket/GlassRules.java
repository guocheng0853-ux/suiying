package com.guocheng.mediapocket;

/**
 * 玻璃面板门面。纯逻辑在 {@link com.guocheng.mediapocket.glass.GlassRules}（rust-anything 可移植单元）。
 */
final class GlassRules {
  private GlassRules() {}

  static final int BLUR_DP = com.guocheng.mediapocket.glass.GlassRules.BLUR_DP;
  static final int RADIUS_DP = com.guocheng.mediapocket.glass.GlassRules.RADIUS_DP;
  static final int EDGE_DP = com.guocheng.mediapocket.glass.GlassRules.EDGE_DP;
  static final float MENU_DIM = com.guocheng.mediapocket.glass.GlassRules.MENU_DIM;
  static final int ROW_RADIUS_DP = com.guocheng.mediapocket.glass.GlassRules.ROW_RADIUS_DP;
  static final int BAR_DP = com.guocheng.mediapocket.glass.GlassRules.BAR_DP;
  static final int HOVER_SHIFT_DP = com.guocheng.mediapocket.glass.GlassRules.HOVER_SHIFT_DP;
  static final int HOVER_MS = com.guocheng.mediapocket.glass.GlassRules.HOVER_MS;
  static final int HOVER_FILL = com.guocheng.mediapocket.glass.GlassRules.HOVER_FILL;
  static final int ACTIVE_FILL = com.guocheng.mediapocket.glass.GlassRules.ACTIVE_FILL;
  static final int PRESS_RIPPLE = com.guocheng.mediapocket.glass.GlassRules.PRESS_RIPPLE;
  static final int ANCHOR_MS = com.guocheng.mediapocket.glass.GlassRules.ANCHOR_MS;
  static final int DROP_GAP_DP = com.guocheng.mediapocket.glass.GlassRules.DROP_GAP_DP;
  static final float DROP_DIM = com.guocheng.mediapocket.glass.GlassRules.DROP_DIM;

  static int[] dropDown(
      int screenW, int screenH, int menuW, int anchorRight, int anchorBottom, int edge, int gap) {
    return com.guocheng.mediapocket.glass.GlassRules.dropDown(
        screenW, screenH, menuW, anchorRight, anchorBottom, edge, gap);
  }

  static boolean player(boolean inPlayer, boolean paper) {
    return com.guocheng.mediapocket.glass.GlassRules.player(inPlayer, paper);
  }

  static int tint(boolean blur) {
    return com.guocheng.mediapocket.glass.GlassRules.tint(blur);
  }

  static double worstContrast(boolean blur) {
    return com.guocheng.mediapocket.glass.GlassRules.worstContrast(blur);
  }

  static int[] sideWindow(int screenH, int panelW, int edgePx) {
    return com.guocheng.mediapocket.glass.GlassRules.sideWindow(screenH, panelW, edgePx);
  }
}
