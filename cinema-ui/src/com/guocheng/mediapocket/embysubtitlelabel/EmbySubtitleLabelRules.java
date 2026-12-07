package com.guocheng.mediapocket.embysubtitlelabel;

/** EmbySubtitleLabelRules for the APK via {@link rustanything.EmbysubtitlelabelRsNative} (ADR-010). */
public final class EmbySubtitleLabelRules {
  private EmbySubtitleLabelRules() {}

  public static String subtitleLabel(String seed, boolean external) {
    return rustanything.EmbysubtitlelabelRsNative.call_subtitleLabel(
        seed == null ? "" : seed, external);
  }
}
