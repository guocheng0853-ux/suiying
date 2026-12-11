package com.guocheng.mediapocket.trackaudio;

/** TrackAudioRules for the APK via {@link rustanything.TrackaudioRsNative} (ADR-010). */
public final class TrackAudioRules {
  private TrackAudioRules() {}

  public static String audioLanguage(String text, String audioPref) {
    return rustanything.TrackaudioRsNative.call_audioLanguage(
        text == null ? "" : text, audioPref == null ? "" : audioPref);
  }

  public static String observedAudio(String name) {
    return rustanything.TrackaudioRsNative.call_observedAudio(name == null ? "" : name);
  }

  public static String resolveAudio(
      String hinted, String audioPref, String[] names, int[] ids, int current) {
    String out =
        rustanything.TrackaudioRsNative.call_resolveAudio(
            hinted == null ? "" : hinted,
            audioPref == null ? "" : audioPref,
            names,
            ids,
            current);
    if (hinted == null && out != null && out.isEmpty()) return "unknown";
    return out;
  }
}
