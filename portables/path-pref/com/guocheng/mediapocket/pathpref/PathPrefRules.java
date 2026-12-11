package com.guocheng.mediapocket.pathpref;

/**
 * Portable CatVod Path child names + Prefers Number routing (no File / SharedPreferences).
 */
public final class PathPrefRules {
  private PathPrefRules() {}

  /** CatVod {@code Path.wall(index)} child under files/. */
  public static String wallName(int index) {
    return "wallpaper_" + index;
  }

  /** CatVod {@code Path.wallCache()} child under files/. */
  public static String wallCacheName() {
    return "wallpaper_cache";
  }

  /**
   * CatVod {@code Prefers.put} Number branch: if {@code toString()} contains {@code '.'}, store as
   * float; otherwise int.
   */
  public static boolean numberIsFloat(String text) {
    return numberKind(text) == 1;
  }

  /** Storage choice for the remaining Number subclasses. */
  public static int numberKind(String text) {
    return text != null && text.contains(".") ? 1 : 0;
  }
}
