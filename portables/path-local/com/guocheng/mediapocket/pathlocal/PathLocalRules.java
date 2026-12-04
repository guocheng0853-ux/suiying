package com.guocheng.mediapocket.pathlocal;

/** CatVod path rules over observations made by the Java File API. */
public final class PathLocalRules {
  private PathLocalRules() {}

  public static boolean existsNonEmpty(boolean exists, long length) {
    return exists && length > 0;
  }

  public static String stripFileSlash(String path) {
    if (path == null) return "";
    return path.replace("file:/", "");
  }

  /** The sentinel requests the original JVM comparator for Unicode names. */
  public static int sortCompare(boolean directoryBeforeFile, boolean fileAfterDirectory,
                                String first, String second) {
    if (directoryBeforeFile) return -1;
    if (fileAfterDirectory) return 1;
    for (int i = 0; i < first.length(); i++) if (first.charAt(i) > 127) return Integer.MIN_VALUE;
    for (int i = 0; i < second.length(); i++) if (second.charAt(i) > 127) return Integer.MIN_VALUE;
    return first.compareToIgnoreCase(second);
  }
}
