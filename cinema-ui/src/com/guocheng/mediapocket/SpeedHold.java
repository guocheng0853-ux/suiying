package com.guocheng.mediapocket;

/**
 * 长按临时加速。可移植子集在 {@link com.guocheng.mediapocket.speedhold.SpeedHoldRules}。
 */
final class SpeedHold {
  static final float HOLD = com.guocheng.mediapocket.speedhold.SpeedHoldRules.HOLD;
  static final float SPAN = com.guocheng.mediapocket.speedhold.SpeedHoldRules.SPAN;

  private SpeedHold() {}

  static float tuned(float dx, float width) {
    return tuned(dx, width, 0f);
  }

  static float tuned(float dx, float width, float deadPx) {
    return tuned(dx, width, deadPx, HOLD);
  }

  static float tuned(float dx, float width, float deadPx, float base) {
    return com.guocheng.mediapocket.speedhold.SpeedHoldRules.tuned(dx, width, deadPx, base);
  }

  /** 顶部胶囊文案，例如「加速 2.0×」。 */
  static String capsule(float rate) {
    return com.guocheng.mediapocket.speedhold.SpeedHoldRules.capsule(rate);
  }
}
