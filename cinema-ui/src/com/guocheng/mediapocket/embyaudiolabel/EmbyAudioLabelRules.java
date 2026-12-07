package com.guocheng.mediapocket.embyaudiolabel;

/** EmbyAudioLabelRules for the APK via {@link rustanything.EmbyaudiolabelRsNative} (ADR-010). */
public final class EmbyAudioLabelRules {
  private EmbyAudioLabelRules() {}

  public static String audioLabel(
      String displayTitle, String language, int channels, String codec) {
    return rustanything.EmbyaudiolabelRsNative.call_audioLabel(
        displayTitle == null ? "" : displayTitle,
        language == null ? "" : language,
        channels,
        codec == null ? "" : codec);
  }
}
