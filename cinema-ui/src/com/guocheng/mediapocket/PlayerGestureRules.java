package com.guocheng.mediapocket;

/**
 * 手势门面。纯逻辑在 {@link com.guocheng.mediapocket.playergesture.PlayerGestureRules}（rust-anything
 * 可移植单元）。
 */
final class PlayerGestureRules {
  static final int LEFT = com.guocheng.mediapocket.playergesture.PlayerGestureRules.LEFT;
  static final int CENTER = com.guocheng.mediapocket.playergesture.PlayerGestureRules.CENTER;
  static final int RIGHT = com.guocheng.mediapocket.playergesture.PlayerGestureRules.RIGHT;
  static final int NONE = com.guocheng.mediapocket.playergesture.PlayerGestureRules.NONE;
  static final int HORIZONTAL = com.guocheng.mediapocket.playergesture.PlayerGestureRules.HORIZONTAL;
  static final int VERTICAL = com.guocheng.mediapocket.playergesture.PlayerGestureRules.VERTICAL;
  static final int TAP_SEEK_MS = com.guocheng.mediapocket.playergesture.PlayerGestureRules.TAP_SEEK_MS;
  static final long BURST_MS = com.guocheng.mediapocket.playergesture.PlayerGestureRules.BURST_MS;

  private PlayerGestureRules() {}

  static int third(float x, float width) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.third(x, width);
  }

  static boolean brightnessSide(float x, float width) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.brightnessSide(x, width);
  }

  static int axis(float dx, float dy, float slop) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.axis(dx, dy, slop);
  }

  static int tapDelta(int third) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.tapDelta(third);
  }

  static int tapDelta(int third, int stepMs) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.tapDelta(third, stepMs);
  }

  static boolean gesturesOpen(boolean locked) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.gesturesOpen(locked);
  }

  static String tapHint(int deltaMs) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.tapHint(deltaMs);
  }

  static int burstDelta(int zone, int previousZone, int previousDelta, long elapsedMs) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.burstDelta(
        zone, previousZone, previousDelta, elapsedMs);
  }

  static int burstDelta(
      int zone, int previousZone, int previousDelta, long elapsedMs, int stepMs) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.burstDelta(
        zone, previousZone, previousDelta, elapsedMs, stepMs);
  }

  static int seekSpan(int durationMs) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.seekSpan(durationMs);
  }

  static int clampSeek(long target, int durationMs) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.clampSeek(target, durationMs);
  }

  static int seekTarget(int startMs, int durationMs, float dx, float width) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.seekTarget(
        startMs, durationMs, dx, width);
  }

  static String time(long ms) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.time(ms);
  }

  static String seekLabel(int targetMs, int startMs, int durationMs) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.seekLabel(
        targetMs, startMs, durationMs);
  }

  static float brightness(float initial, float fraction) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.brightness(initial, fraction);
  }

  static int volume(int initial, int max, float fraction) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.volume(initial, max, fraction);
  }

  static float brightnessSwipe(float initial, float dy, float minSide) {
    return com.guocheng.mediapocket.playergesture.PlayerGestureRules.brightnessSwipe(
        initial, dy, minSide);
  }

  /** 音量调节结果。percent 相对系统最大音量，允许到 200；boost 交给 LibVLC setVolume。 */
  static final class VolumeAdjust {
    final int system, boost;
    final float percent;

    VolumeAdjust(int system, int boost, float percent) {
      this.system = system;
      this.boost = boost;
      this.percent = percent;
    }
  }

  static VolumeAdjust volumeSwipe(
      float startPercent, float dy, float minSide, int systemMax, boolean allowBoost) {
    float[] a =
        com.guocheng.mediapocket.playergesture.PlayerGestureRules.volumeSwipe(
            startPercent, dy, minSide, systemMax, allowBoost);
    return new VolumeAdjust((int) a[0], (int) a[1], a[2]);
  }
}
