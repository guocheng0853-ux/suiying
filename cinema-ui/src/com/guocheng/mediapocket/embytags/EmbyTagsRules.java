package com.guocheng.mediapocket.embytags;

/** EmbyTagsRules for the APK via {@link rustanything.EmbytagsRsNative} (ADR-010). */
public final class EmbyTagsRules {
  private EmbyTagsRules() {}

  public static String primaryTag(String imageTagsPrimary) {
    return rustanything.EmbytagsRsNative.call_primaryTag(
        imageTagsPrimary == null ? "" : imageTagsPrimary);
  }

  public static String backdropTag(String firstBackdropTag) {
    return rustanything.EmbytagsRsNative.call_backdropTag(
        firstBackdropTag == null ? "" : firstBackdropTag);
  }
}
