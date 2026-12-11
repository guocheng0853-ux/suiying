package com.guocheng.mediapocket.subtitlestore;

/** Portable ExternalSubtitleStore path helpers (no Android I/O). */
public final class SubtitleStoreRules {
  private SubtitleStoreRules() {}

  public static boolean isLocal(String path) {
    return path != null && (path.startsWith("/") || path.startsWith("file:"));
  }

  public static String choiceKey(String id) {
    return "subtitle.choice:" + (id == null ? "" : id);
  }

  /** Strip {@code file:} / {@code file://} prefix for reading a local path. */
  public static String filePath(String path) {
    if (path == null) return "";
    if (path.startsWith("file://")) return path.substring(7);
    if (path.startsWith("file:")) return path.substring(5);
    return path;
  }

  /** CatVod {@code Path.exists(String)} path normalize. */
  public static String stripFileUri(String path) {
    if (path == null) return "";
    return path.replace("file://", "");
  }

  /** CatVod {@code Path.local} first replace. */
  public static String stripFileSlash(String path) {
    if (path == null) return "";
    return path.replace("file:/", "");
  }
}
