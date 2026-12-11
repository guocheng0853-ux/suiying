package com.guocheng.mediapocket.speedhold;

/** SpeedHoldRules for the APK via {@link rustanything.SpeedholdRsNative} (ADR-010). */
public final class SpeedHoldRules {
  private SpeedHoldRules() {}

  public static final float HOLD = 2f;
  public static final float SPAN = 8f;

  public static float clampRate(float v) {
    return rustanything.SpeedholdRsNative.call_clampRate(v);
  }

  public static float tuned(float dx, float width, float deadPx, float base) {
    return rustanything.SpeedholdRsNative.call_tuned(dx, width, deadPx, base);
  }

  public static String capsule(float rate) {
    return rustanything.SpeedholdRsNative.call_capsule(rate);
  }
}
