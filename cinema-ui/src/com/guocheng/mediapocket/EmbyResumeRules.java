package com.guocheng.mediapocket;

/**
 * Emby 续播位置门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.embyresume.EmbyResumeRules}（rust-anything 可移植单元）。
 */
final class EmbyResumeRules {
  private EmbyResumeRules() {}

  static int keep(boolean replace, String current, String requested, int position) {
    return com.guocheng.mediapocket.embyresume.EmbyResumeRules.keep(
        replace, current, requested, position);
  }
}
