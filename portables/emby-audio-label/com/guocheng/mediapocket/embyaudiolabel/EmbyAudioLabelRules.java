package com.guocheng.mediapocket.embyaudiolabel;

import java.util.Locale;

/**
 * Portable EmbyApi.audio() label line: DisplayTitle/Language + channels + codec.
 */
public final class EmbyAudioLabelRules {
  private EmbyAudioLabelRules() {}

  public static String audioLabel(
      String displayTitle, String language, int channels, String codec) {
    String label =
        displayTitle != null && !displayTitle.isEmpty()
            ? displayTitle
            : (language != null && !language.isEmpty() ? language : "音轨");
    if (channels > 0) label = label + " · " + channels + "声道";
    if (codec != null && !codec.isEmpty()) label = label + " · " + codec.toUpperCase(Locale.ROOT);
    return label;
  }
}
