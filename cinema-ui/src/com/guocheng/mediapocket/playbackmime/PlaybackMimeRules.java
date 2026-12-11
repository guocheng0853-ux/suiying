package com.guocheng.mediapocket.playbackmime;

/** PlaybackMimeRules for the APK via {@link rustanything.PlaybackmimeRsNative} (ADR-010). */
public final class PlaybackMimeRules {
  private PlaybackMimeRules() {}

  public static String mime(String codec) {
    return rustanything.PlaybackmimeRsNative.call_mime(codec == null ? "" : codec);
  }
}
