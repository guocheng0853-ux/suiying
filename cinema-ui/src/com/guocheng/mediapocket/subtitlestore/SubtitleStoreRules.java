package com.guocheng.mediapocket.subtitlestore;

/** SubtitleStoreRules for the APK via {@link rustanything.SubtitlestoreRsNative} (ADR-010). */
public final class SubtitleStoreRules {
  private SubtitleStoreRules() {}

  public static boolean isLocal(String path) {
    return rustanything.SubtitlestoreRsNative.call_isLocal(path);
  }

  public static String choiceKey(String id) {
    return rustanything.SubtitlestoreRsNative.call_choiceKey(id);
  }

  public static String filePath(String path) {
    return rustanything.SubtitlestoreRsNative.call_filePath(path);
  }

  public static String stripFileUri(String path) {
    return rustanything.SubtitlestoreRsNative.call_stripFileUri(path);
  }

  public static String stripFileSlash(String path) {
    return rustanything.SubtitlestoreRsNative.call_stripFileSlash(path);
  }
}
