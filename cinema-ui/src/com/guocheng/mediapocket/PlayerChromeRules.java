package com.guocheng.mediapocket;

/**
 * 底栏倍速按钮识别门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.playerchrome.PlayerChromeRules}（rust-anything 可移植单元）。
 */
final class PlayerChromeRules {
  private PlayerChromeRules() {}

  static boolean legacySpeed(String text, String description) {
    return com.guocheng.mediapocket.playerchrome.PlayerChromeRules.legacySpeed(text, description);
  }
}
