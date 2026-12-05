package com.guocheng.mediapocket;

/**
 * 内置 TorrentClaw 卸载识别门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.clawunpin.ClawUnpinRules}（rust-anything 可移植单元）。
 */
final class ClawUnpinRules {
  private ClawUnpinRules() {}

  static boolean isBundled(String base, String id) {
    return com.guocheng.mediapocket.clawunpin.ClawUnpinRules.isBundled(base, id);
  }
}
