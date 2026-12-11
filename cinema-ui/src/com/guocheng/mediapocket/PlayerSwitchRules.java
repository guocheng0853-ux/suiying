package com.guocheng.mediapocket;

/**
 * 播放开关规则门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.playerswitch.PlayerSwitchRules}（rust-anything 可移植单元）。
 */
final class PlayerSwitchRules {
  static final int[] SEEK_SECONDS =
      com.guocheng.mediapocket.playerswitch.PlayerSwitchRules.SEEK_SECONDS;

  private PlayerSwitchRules() {}

  static int seekSeconds(int saved) {
    return com.guocheng.mediapocket.playerswitch.PlayerSwitchRules.seekSeconds(saved);
  }

  static int seekMs(int seconds) {
    return com.guocheng.mediapocket.playerswitch.PlayerSwitchRules.seekMs(seconds);
  }

  static int fastestMode(
      int[] widths, int[] heights, float[] rates, int currentW, int currentH, float currentRate) {
    return com.guocheng.mediapocket.playerswitch.PlayerSwitchRules.fastestMode(
        widths, heights, rates, currentW, currentH, currentRate);
  }

  static String buffer(float bytesPerSec) {
    return com.guocheng.mediapocket.playerswitch.PlayerSwitchRules.buffer(bytesPerSec);
  }

  static String seekLabel(int seconds) {
    return com.guocheng.mediapocket.playerswitch.PlayerSwitchRules.seekLabel(seconds);
  }
}