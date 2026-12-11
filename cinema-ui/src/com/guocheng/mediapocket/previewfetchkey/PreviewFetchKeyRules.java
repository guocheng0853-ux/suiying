package com.guocheng.mediapocket.previewfetchkey;

/** PreviewFetchKeyRules for the APK via {@link rustanything.PreviewfetchkeyRsNative} (ADR-010). */
public final class PreviewFetchKeyRules {
  private PreviewFetchKeyRules() {}

  public static String key(String sid, String item, String media) {
    return rustanything.PreviewfetchkeyRsNative.call_key(
        sid == null ? "" : sid,
        item == null ? "" : item,
        media == null ? "" : media);
  }
}
