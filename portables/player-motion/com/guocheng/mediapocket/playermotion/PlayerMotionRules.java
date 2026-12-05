package com.guocheng.mediapocket.playermotion;

/**
 * 播放页动效时长。纯常量 + 访问器，JVM 可测。
 */
public final class PlayerMotionRules {
  private PlayerMotionRules() {}

  public static final int CHROME_IN_MS = 280, CHROME_OUT_MS = 260, CONTROLS_TIMEOUT_MS = 4000;
  public static final int PANEL_IN_MS = 220, PANEL_OUT_MS = 180;
  public static final int MENU_DIM_MS = 180, MENU_OUT_MS = 150;
  public static final int MENU_ROW_DP = 48, MENU_TITLE_SP = 15, MENU_LABEL_SP = 15, MENU_VALUE_SP = 13;

  public static int chromeInMs() {
    return CHROME_IN_MS;
  }

  public static int chromeOutMs() {
    return CHROME_OUT_MS;
  }

  public static int controlsTimeoutMs() {
    return CONTROLS_TIMEOUT_MS;
  }

  public static int panelInMs() {
    return PANEL_IN_MS;
  }

  public static int panelOutMs() {
    return PANEL_OUT_MS;
  }

  public static int menuDimMs() {
    return MENU_DIM_MS;
  }

  public static int menuOutMs() {
    return MENU_OUT_MS;
  }

  public static int menuRowDp() {
    return MENU_ROW_DP;
  }

  public static int menuTitleSp() {
    return MENU_TITLE_SP;
  }

  public static int menuLabelSp() {
    return MENU_LABEL_SP;
  }

  public static int menuValueSp() {
    return MENU_VALUE_SP;
  }
}
