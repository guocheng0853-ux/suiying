package com.guocheng.mediapocket.speedhold;

import java.util.Locale;

/**
 * SpeedHold bridgeable subset. {@code clampRate} inlined from PlaybackPrefs (0.1–8.0, 2dp).
 */
public final class SpeedHoldRules {
  private SpeedHoldRules() {}

  public static final float HOLD = 2f;
  public static final float SPAN = 8f;

  public static float clampRate(float v) {
    if (Float.isNaN(v) || Float.isInfinite(v)) return 1f;
    if (v < 0.1f) v = 0.1f;
    if (v > 8f) v = 8f;
    return Math.round(v * 100f) / 100f;
  }

  public static float tuned(float dx, float width, float deadPx, float base) {
    float hold = clampRate(base);
    if (!(width > 0f) || Float.isNaN(dx)) return hold;
    float dead = deadPx > 0f ? deadPx : 0f;
    if (Math.abs(dx) <= dead) return hold;
    float signed = dx > 0f ? dx - dead : dx + dead;
    return clampRate(hold + (signed / width) * SPAN);
  }

  public static String capsule(float rate) {
    return String.format(Locale.ROOT, "加速 %.1f×", clampRate(rate));
  }
}
