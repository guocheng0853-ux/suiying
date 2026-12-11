package com.guocheng.mediapocket.embytags;

/**
 * Portable EmbyApi.primaryTag / backdropTag after ImageTags / BackdropImageTags flattened.
 */
public final class EmbyTagsRules {
  private EmbyTagsRules() {}

  public static String primaryTag(String imageTagsPrimary) {
    return imageTagsPrimary == null ? "" : imageTagsPrimary;
  }

  /** First BackdropImageTags entry, or empty. */
  public static String backdropTag(String firstBackdropTag) {
    return firstBackdropTag == null ? "" : firstBackdropTag;
  }
}
