package com.guocheng.mediapocket;

/**
 * 播放页动效时长门面。纯逻辑在 {@link com.guocheng.mediapocket.playermotion.PlayerMotionRules}
 * （rust-anything 可移植单元）。
 */
final class PlayerMotionRules {
  static final int CHROME_IN_MS = com.guocheng.mediapocket.playermotion.PlayerMotionRules.chromeInMs();
  static final int CHROME_OUT_MS =
      com.guocheng.mediapocket.playermotion.PlayerMotionRules.chromeOutMs();
  static final int CONTROLS_TIMEOUT_MS =
      com.guocheng.mediapocket.playermotion.PlayerMotionRules.controlsTimeoutMs();
  static final int PANEL_IN_MS = com.guocheng.mediapocket.playermotion.PlayerMotionRules.panelInMs();
  static final int PANEL_OUT_MS =
      com.guocheng.mediapocket.playermotion.PlayerMotionRules.panelOutMs();
  static final int MENU_DIM_MS = com.guocheng.mediapocket.playermotion.PlayerMotionRules.menuDimMs();
  static final int MENU_OUT_MS = com.guocheng.mediapocket.playermotion.PlayerMotionRules.menuOutMs();
  static final int MENU_ROW_DP = com.guocheng.mediapocket.playermotion.PlayerMotionRules.menuRowDp();
  static final int MENU_TITLE_SP =
      com.guocheng.mediapocket.playermotion.PlayerMotionRules.menuTitleSp();
  static final int MENU_LABEL_SP =
      com.guocheng.mediapocket.playermotion.PlayerMotionRules.menuLabelSp();
  static final int MENU_VALUE_SP =
      com.guocheng.mediapocket.playermotion.PlayerMotionRules.menuValueSp();

  private PlayerMotionRules() {}
}
