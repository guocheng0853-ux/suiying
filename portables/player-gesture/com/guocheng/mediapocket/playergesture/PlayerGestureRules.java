package com.guocheng.mediapocket.playergesture;

import java.util.Locale;

/**
 * 单指手势纯规则：三分区双击、半屏亮度/音量、横向拖动快进快退的映射。 Portable for
 * rust-anything. {@code volumeSwipe} returns {@code {system, boost, percent}} for JNI.
 */
public final class PlayerGestureRules {
  public static final int LEFT = 0, CENTER = 1, RIGHT = 2;
  public static final int NONE = 0, HORIZONTAL = 1, VERTICAL = 2;
  public static final int TAP_SEEK_MS = 10000;
  public static final long BURST_MS = 1300L;

  private PlayerGestureRules() {}

  /** 双击分区：左三分之一 / 中间 / 右三分之一。 */
  public static int third(float x, float width) {
    if (width <= 0) return CENTER;
    if (x < width / 3f) return LEFT;
    if (x > width * 2f / 3f) return RIGHT;
    return CENTER;
  }

  /** 竖向拖动：左半屏亮度，右半屏音量。 */
  public static boolean brightnessSide(float x, float width) {
    return width <= 0 || x < width / 2f;
  }

  /** 一次手势只锁定一个方向；夹角不明确（比值 < 1.2）时继续等待。 */
  public static int axis(float dx, float dy, float slop) {
    float ax = Math.abs(dx), ay = Math.abs(dy);
    if (ax >= slop && ax >= ay * 1.2f) return HORIZONTAL;
    if (ay >= slop && ay >= ax * 1.2f) return VERTICAL;
    return NONE;
  }

  public static int tapDelta(int third) {
    return tapDeltaStep(third, TAP_SEEK_MS);
  }

  public static int tapDelta(int third, int stepMs) {
    return tapDeltaStep(third, stepMs);
  }

  /** Non-overload export for rust-anything. */
  public static int tapDeltaStep(int third, int stepMs) {
    int step = stepMs <= 0 ? TAP_SEEK_MS : stepMs;
    return third == LEFT ? -step : third == RIGHT ? step : 0;
  }

  /** 锁屏后单击、双击、拖动、长按都不再生效。 */
  public static boolean gesturesOpen(boolean locked) {
    return !locked;
  }

  /** 双击左右后的短暂提示。累计值直接写成 +30s / -20s。 */
  public static String tapHint(int deltaMs) {
    int sec = (int) Math.round(Math.abs(deltaMs) / 1000.0);
    return (deltaMs < 0 ? "-" : "+") + sec + "s";
  }

  public static int burstDelta(int zone, int previousZone, int previousDelta, long elapsedMs) {
    return burstDeltaStep(zone, previousZone, previousDelta, elapsedMs, TAP_SEEK_MS);
  }

  public static int burstDelta(
      int zone, int previousZone, int previousDelta, long elapsedMs, int stepMs) {
    return burstDeltaStep(zone, previousZone, previousDelta, elapsedMs, stepMs);
  }

  /** Non-overload export for rust-anything. */
  public static int burstDeltaStep(
      int zone, int previousZone, int previousDelta, long elapsedMs, int stepMs) {
    int step = tapDeltaStep(zone, stepMs);
    if (step == 0) return 0;
    boolean live =
        previousDelta != 0
            && zone == previousZone
            && elapsedMs >= 0
            && elapsedMs <= BURST_MS;
    return live ? previousDelta + step : step;
  }

  /** 横向滑满整个屏幕对应片长的四分之一。 */
  public static int seekSpan(int durationMs) {
    if (durationMs <= 0) return 0;
    long span = durationMs / 4L;
    return span > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) span;
  }

  public static int clampSeek(long target, int durationMs) {
    if (durationMs <= 0) return (int) Math.max(0, target);
    long max = Math.max(0, durationMs - 1000L);
    return (int) Math.max(0, Math.min(max, target));
  }

  /** 从按下时的位置 start 开始，按横向位移 dx（右为正）求目标位置。 */
  public static int seekTarget(int startMs, int durationMs, float dx, float width) {
    if (width <= 0 || durationMs <= 0) return clampSeek(startMs, durationMs);
    long delta = Math.round(dx / width * seekSpan(durationMs));
    return clampSeek(startMs + delta, durationMs);
  }

  public static String time(long ms) {
    long s = Math.max(0, ms) / 1000, h = s / 3600, m = s / 60 % 60, sec = s % 60;
    return h > 0
        ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec)
        : String.format(Locale.ROOT, "%d:%02d", m, sec);
  }

  public static String seekLabel(int targetMs, int startMs, int durationMs) {
    int d = targetMs - startMs;
    return (d < 0 ? "⏪ -" : "⏩ +")
        + time(Math.abs(d))
        + "\n"
        + time(targetMs)
        + " / "
        + time(durationMs);
  }

  public static float brightness(float initial, float fraction) {
    float b = (initial < 0 ? 0.5f : initial) + fraction;
    return Math.max(0.01f, Math.min(1f, b));
  }

  public static int volume(int initial, int max, float fraction) {
    if (max <= 0) return 0;
    return Math.max(0, Math.min(max, Math.round(initial + fraction * max)));
  }

  /** 亮度：位移按短边归一化后再乘 2/3，结果限制在 0–1。dy 向上为正。 */
  public static float brightnessSwipe(float initial, float dy, float minSide) {
    float base = initial < 0f ? 0.5f : initial;
    float norm = minSide > 0f ? dy / minSide : 0f;
    float b = base + norm * (2f / 3f);
    if (b < 0f) b = 0f;
    if (b > 1f) b = 1f;
    return b;
  }

  /**
   * 竖滑音量。返回 {@code {system, boost, percent}}。 percent 相对系统最大音量，允许到 200；boost
   * 交给 LibVLC setVolume。
   */
  public static float[] volumeSwipe(
      float startPercent, float dy, float minSide, int systemMax, boolean allowBoost) {
    if (systemMax <= 0) return new float[] {0f, 0f, 0f};
    float span = minSide > 0f ? minSide : 1f;
    float next = startPercent + (dy / span) * 100f;
    float cap = allowBoost ? 200f : 100f;
    if (next < 0f) next = 0f;
    if (next > cap) next = cap;
    int steps = systemMax < 100 ? systemMax * 10 : systemMax;
    if (steps < 1) steps = 1;
    float quantum = 100f / steps;
    next = Math.round(next / quantum) * quantum;
    if (next < 0f) next = 0f;
    if (next > cap) next = cap;
    int system = Math.round(Math.min(100f, next) / 100f * systemMax);
    if (system < 0) system = 0;
    if (system > systemMax) system = systemMax;
    int boost = next <= 100f ? 100 : Math.round(next);
    if (boost > 200) boost = 200;
    if (boost < 0) boost = 0;
    return new float[] {system, boost, next};
  }
}
