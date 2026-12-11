package com.guocheng.mediapocket.playermotion;

/** PlayerMotionRules for the APK via {@link rustanything.PlayermotionRsNative} (ADR-010). */
public final class PlayerMotionRules {
  private PlayerMotionRules() {}

  public static int chromeInMs() {
    return rustanything.PlayermotionRsNative.call_chromeInMs();
  }

  public static int chromeOutMs() {
    return rustanything.PlayermotionRsNative.call_chromeOutMs();
  }

  public static int controlsTimeoutMs() {
    return rustanything.PlayermotionRsNative.call_controlsTimeoutMs();
  }

  public static int panelInMs() {
    return rustanything.PlayermotionRsNative.call_panelInMs();
  }

  public static int panelOutMs() {
    return rustanything.PlayermotionRsNative.call_panelOutMs();
  }

  public static int menuDimMs() {
    return rustanything.PlayermotionRsNative.call_menuDimMs();
  }

  public static int menuOutMs() {
    return rustanything.PlayermotionRsNative.call_menuOutMs();
  }

  public static int menuRowDp() {
    return rustanything.PlayermotionRsNative.call_menuRowDp();
  }

  public static int menuTitleSp() {
    return rustanything.PlayermotionRsNative.call_menuTitleSp();
  }

  public static int menuLabelSp() {
    return rustanything.PlayermotionRsNative.call_menuLabelSp();
  }

  public static int menuValueSp() {
    return rustanything.PlayermotionRsNative.call_menuValueSp();
  }
}
