package com.guocheng.mediapocket;

/** 播放页触摸门面。纯逻辑在 {@link com.guocheng.mediapocket.playertouch.PlayerTouchRules}。 */
final class PlayerTouchRules {
  private PlayerTouchRules() {}

  static final int NONE = com.guocheng.mediapocket.playertouch.PlayerTouchRules.NONE;
  static final int HORIZONTAL = com.guocheng.mediapocket.playertouch.PlayerTouchRules.HORIZONTAL;
  static final int VERTICAL = com.guocheng.mediapocket.playertouch.PlayerTouchRules.VERTICAL;
  static final int ACTION_UP = com.guocheng.mediapocket.playertouch.PlayerTouchRules.ACTION_UP;
  static final int ACTION_CANCEL = com.guocheng.mediapocket.playertouch.PlayerTouchRules.ACTION_CANCEL;
  static final int ACTION_POINTER_DOWN =
      com.guocheng.mediapocket.playertouch.PlayerTouchRules.ACTION_POINTER_DOWN;
  static final int ACTION_POINTER_UP =
      com.guocheng.mediapocket.playertouch.PlayerTouchRules.ACTION_POINTER_UP;

  static int axis(float dx, float dy, float slop) {
    return com.guocheng.mediapocket.playertouch.PlayerTouchRules.axis(dx, dy, slop);
  }

  static boolean reset(int action) {
    return com.guocheng.mediapocket.playertouch.PlayerTouchRules.reset(action);
  }

  static int[][] exclusion(int width, int height, int edgePx, int maxBandPx) {
    return com.guocheng.mediapocket.playertouch.PlayerTouchRules.exclusion(
        width, height, edgePx, maxBandPx);
  }
}
