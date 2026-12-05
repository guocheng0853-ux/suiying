package com.guocheng.mediapocket;

/**
 * Media3 错误文案门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.media3error.Media3ErrorRules}（rust-anything 可移植单元）。
 */
final class Media3ErrorRules {
  private Media3ErrorRules() {}

  static String message(int code, int status) {
    return com.guocheng.mediapocket.media3error.Media3ErrorRules.message(code, status);
  }
}