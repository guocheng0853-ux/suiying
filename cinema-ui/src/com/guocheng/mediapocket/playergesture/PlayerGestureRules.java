package com.guocheng.mediapocket.playergesture;

/** PlayerGestureRules for the APK via {@link rustanything.PlayerGestureRsNative} (ADR-010). */
public final class PlayerGestureRules {
  private PlayerGestureRules() {}

  public static final int LEFT = 0, CENTER = 1, RIGHT = 2;
  public static final int NONE = 0, HORIZONTAL = 1, VERTICAL = 2;
  public static final int TAP_SEEK_MS = 10000;
  public static final long BURST_MS = 1300L;

  public static int third(float x, float width) {
    return rustanything.PlayerGestureRsNative.call_third(x, width);
  }

  public static boolean brightnessSide(float x, float width) {
    return rustanything.PlayerGestureRsNative.call_brightnessSide(x, width);
  }

  public static int axis(float dx, float dy, float slop) {
    return rustanything.PlayerGestureRsNative.call_axis(dx, dy, slop);
  }

  /** Overload kept in Java (rust-anything skips overloaded names). */
  public static int tapDelta(int third) {
    return tapDelta(third, TAP_SEEK_MS);
  }

  public static int tapDelta(int third, int stepMs) {
    return (Integer)
        rustanything.PlayerGestureRsNative.invoke("tapDeltaStep", Integer.TYPE, third, stepMs);
  }

  public static boolean gesturesOpen(boolean locked) {
    return rustanything.PlayerGestureRsNative.call_gesturesOpen(locked);
  }

  public static String tapHint(int deltaMs) {
    return rustanything.PlayerGestureRsNative.call_tapHint(deltaMs);
  }

  /** Overload kept in Java. */
  public static int burstDelta(int zone, int previousZone, int previousDelta, long elapsedMs) {
    return burstDelta(zone, previousZone, previousDelta, elapsedMs, TAP_SEEK_MS);
  }

  public static int burstDelta(
      int zone, int previousZone, int previousDelta, long elapsedMs, int stepMs) {
    return (Integer)
        rustanything.PlayerGestureRsNative.invoke(
            "burstDeltaStep",
            Integer.TYPE,
            zone,
            previousZone,
            previousDelta,
            elapsedMs,
            stepMs);
  }

  public static int seekSpan(int durationMs) {
    return rustanything.PlayerGestureRsNative.call_seekSpan(durationMs);
  }

  public static int clampSeek(long target, int durationMs) {
    return rustanything.PlayerGestureRsNative.call_clampSeek(target, durationMs);
  }

  public static int seekTarget(int startMs, int durationMs, float dx, float width) {
    return rustanything.PlayerGestureRsNative.call_seekTarget(startMs, durationMs, dx, width);
  }

  public static String time(long ms) {
    return rustanything.PlayerGestureRsNative.call_time(ms);
  }

  public static String seekLabel(int targetMs, int startMs, int durationMs) {
    return rustanything.PlayerGestureRsNative.call_seekLabel(targetMs, startMs, durationMs);
  }

  public static float brightness(float initial, float fraction) {
    return rustanything.PlayerGestureRsNative.call_brightness(initial, fraction);
  }

  public static int volume(int initial, int max, float fraction) {
    return rustanything.PlayerGestureRsNative.call_volume(initial, max, fraction);
  }

  public static float brightnessSwipe(float initial, float dy, float minSide) {
    return rustanything.PlayerGestureRsNative.call_brightnessSwipe(initial, dy, minSide);
  }

  public static float[] volumeSwipe(
      float startPercent, float dy, float minSide, int systemMax, boolean allowBoost) {
    return (float[])
        rustanything.PlayerGestureRsNative.invoke(
            "volumeSwipe",
            new rustanything.RustAnythingJson.TypeRef<float[]>() {}.type(),
            startPercent,
            dy,
            minSide,
            systemMax,
            allowBoost);
  }
}
