package com.guocheng.mediapocket.playbackorientation;

/** PlaybackOrientationRules for the APK via {@link rustanything.PlaybackorientationRsNative} (ADR-010). */
public final class PlaybackOrientationRules {
  private PlaybackOrientationRules() {}

  public static int forVideo(int w, int h) {
    return rustanything.PlaybackorientationRsNative.call_forVideo(w, h);
  }
}
