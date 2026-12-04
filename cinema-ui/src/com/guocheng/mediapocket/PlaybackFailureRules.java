package com.guocheng.mediapocket;

/**
 * 播放失败恢复面板门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules}（rust-anything 可移植单元）。
 */
final class PlaybackFailureRules {
  private PlaybackFailureRules() {}

  static final int SIDE = com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.SIDE;
  static final int MAX_WIDTH =
      com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.MAX_WIDTH;
  static final int TOUCH = com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.TOUCH;

  static int width(int viewport, int left, int right) {
    return com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.width(
        viewport, left, right);
  }

  static int bottom(int height, int top, int inset, int controls, int panel) {
    return com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.bottom(
        height, top, inset, controls, panel);
  }

  static String title() {
    return com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.title();
  }

  static String hint() {
    return com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.hint();
  }
}
