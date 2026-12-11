package com.guocheng.mediapocket.embyimageref;

/**
 * Portable EmbyApi.fallbackImage flattened to field args.
 * Returns {@code {itemId, kind, tag}}.
 */
public final class EmbyImageRefRules {
  private EmbyImageRefRules() {}

  private static String nz(String s) {
    return s == null ? "" : s;
  }

  private static String[] ref(String itemId, String kind, String tag) {
    return new String[] {nz(itemId), kind == null || kind.isEmpty() ? "Primary" : kind, nz(tag)};
  }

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
    String want = wantKind == null || wantKind.isEmpty() ? "Primary" : wantKind;
    id = nz(id);
    seriesId = nz(seriesId);
    if ("Primary".equals(want)) {
      if (!nz(imageTagsPrimary).isEmpty()) return ref(id, "Primary", imageTagsPrimary);
      if (!nz(seriesPrimaryImageTag).isEmpty() && !seriesId.isEmpty()) {
        return ref(seriesId, "Primary", seriesPrimaryImageTag);
      }
      if (!nz(imageTagsSeriesPrimary).isEmpty()) {
        return ref(id, "SeriesPrimary", imageTagsSeriesPrimary);
      }
      if (!nz(primaryImageItemId).isEmpty()) {
        return ref(primaryImageItemId, "Primary", primaryImageTag);
      }
      if (!seriesId.isEmpty()) return ref(seriesId, "Primary", "");
      return ref(id, "Primary", "");
    }
    if ("Backdrop".equals(want)) {
      if (!nz(backdropTag).isEmpty()) return ref(id, "Backdrop", backdropTag);
      if (!nz(parentBackdropItemId).isEmpty()) {
        String ptag =
            !nz(parentBackdropImageTags0).isEmpty()
                ? parentBackdropImageTags0
                : parentBackdropImageTag;
        return ref(parentBackdropItemId, "Backdrop", ptag);
      }
      if (!nz(parentThumbItemId).isEmpty()) {
        return ref(parentThumbItemId, "Thumb", parentThumbImageTag);
      }
      return ref(id, "Backdrop", "");
    }
    if ("Logo".equals(want)) {
      if (!nz(imageTagsLogo).isEmpty()) return ref(id, "Logo", imageTagsLogo);
      if (!nz(parentLogoItemId).isEmpty()) {
        return ref(parentLogoItemId, "Logo", parentLogoImageTag);
      }
      return ref(id, "Logo", "");
    }
    return ref(id, want, imageTagsWant);
  }

  public static String[] addImage(String[] urls, String url) {
    if (url == null || url.isEmpty()) {
      return urls == null ? new String[0] : urls.clone();
    }
    if (urls == null || urls.length == 0) return new String[] {url};
    for (String have : urls) {
      if (url.equals(have)) return urls.clone();
    }
    String[] out = new String[urls.length + 1];
    System.arraycopy(urls, 0, out, 0, urls.length);
    out[urls.length] = url;
    return out;
  }
}
