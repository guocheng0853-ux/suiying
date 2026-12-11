package com.guocheng.mediapocket.playbackspeed;

/** PlaybackSpeedRules for the APK via {@link rustanything.PlaybackspeedRsNative} (ADR-010). */
public final class PlaybackSpeedRules {
  private PlaybackSpeedRules() {}

  public static float normalizeSpeed(float v) {
    return rustanything.PlaybackspeedRsNative.call_normalizeSpeed(v);
  }

  public static float nextSpeed(float v) {
    return rustanything.PlaybackspeedRsNative.call_nextSpeed(v);
  }

  public static int indexFromTrack(float y, float height) {
    return rustanything.PlaybackspeedRsNative.call_indexFromTrack(y, height);
  }

  public static float speedFromTrack(float y, float height) {
    return rustanything.PlaybackspeedRsNative.call_speedFromTrack(y, height);
  }

  public static float clampRate(float v) {
    return rustanything.PlaybackspeedRsNative.call_clampRate(v);
  }

  public static String speedLabel(float v) {
    return rustanything.PlaybackspeedRsNative.call_speedLabel(v);
  }
}
