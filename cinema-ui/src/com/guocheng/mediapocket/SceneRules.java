package com.guocheng.mediapocket;

/**
 * 场景色调门面。纯逻辑在 {@link com.guocheng.mediapocket.scene.SceneRules}（rust-anything 可移植单元）。
 */
final class SceneRules {
  private SceneRules() {}

  static float progress(float offset, int width) {
    return com.guocheng.mediapocket.scene.SceneRules.progress(offset, width);
  }

  static float fade(float progress) {
    return com.guocheng.mediapocket.scene.SceneRules.fade(progress);
  }

  static int blend(int from, int to, float progress) {
    return com.guocheng.mediapocket.scene.SceneRules.blend(from, to, progress);
  }

  static int tone(int average, boolean light) {
    return com.guocheng.mediapocket.scene.SceneRules.tone(average, light);
  }
}
