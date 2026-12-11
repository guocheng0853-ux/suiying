package com.guocheng.mediapocket.embyimageref;

/** EmbyImageRefRules for the APK via {@link rustanything.EmbyimagerefRsNative} (ADR-010). */
public final class EmbyImageRefRules {
  private EmbyImageRefRules() {}

  public static String[] fallbackImage(
      String id,
      String wantKind,
      String imageTagsPrimary,
      String imageTagsSeriesPrimary,
      String imageTagsLogo,
      String imageTagsWant,
      String seriesId,
      String seriesPrimaryImageTag,
      String primaryImageItemId,
      String primaryImageTag,
      String backdropTag,
      String parentBackdropItemId,
      String parentBackdropImageTags0,
      String parentBackdropImageTag,
      String parentThumbItemId,
      String parentThumbImageTag,
      String parentLogoItemId,
      String parentLogoImageTag) {
    return rustanything.EmbyimagerefRsNative.call_fallbackImage(
        nz(id),
        nz(wantKind),
        nz(imageTagsPrimary),
        nz(imageTagsSeriesPrimary),
        nz(imageTagsLogo),
        nz(imageTagsWant),
        nz(seriesId),
        nz(seriesPrimaryImageTag),
        nz(primaryImageItemId),
        nz(primaryImageTag),
        nz(backdropTag),
        nz(parentBackdropItemId),
        nz(parentBackdropImageTags0),
        nz(parentBackdropImageTag),
        nz(parentThumbItemId),
        nz(parentThumbImageTag),
        nz(parentLogoItemId),
        nz(parentLogoImageTag));
  }

  public static String[] addImage(String[] urls, String url) {
    return rustanything.EmbyimagerefRsNative.call_addImage(
        urls == null ? new String[0] : urls, url == null ? "" : url);
  }

  private static String nz(String s) {
    return s == null ? "" : s;
  }
}
