package com.guocheng.mediapocket.previewfetchkey;

/** Portable PreviewFetch.key: the lock and cache id for one BIF, null parts read as empty. */
public final class PreviewFetchKeyRules {
  private PreviewFetchKeyRules() {}

  public static String key(String sid, String item, String media) {
    return (sid == null ? "" : sid) + "|" + (item == null ? "" : item) + "|" + (media == null ? "" : media);
  }
}
