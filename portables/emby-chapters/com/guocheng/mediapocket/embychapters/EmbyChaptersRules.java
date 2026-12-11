package com.guocheng.mediapocket.embychapters;

/**
 * Portable EmbyCue.chapters keep/filter + display name.
 * Marker check matches EmbyCueRules.isMarker (Intro/Credits markers).
 */
public final class EmbyChaptersRules {
  private EmbyChaptersRules() {}

  /** Same rule as EmbyCueRules.isMarker. */
  public static boolean isMarker(String marker) {
    if (marker == null || marker.isEmpty()) return false;
    return "IntroStart".equalsIgnoreCase(marker)
        || "IntroEnd".equalsIgnoreCase(marker)
        || "CreditsStart".equalsIgnoreCase(marker);
  }

  /**
   * Source indices to keep (not marker; name or imageTag non-empty).
   * Null arrays treated as empty.
   */
  public static int[] keepIndices(String[] markers, String[] names, String[] imageTags) {
    if (markers == null) return new int[0];
    int n = markers.length;
    java.util.ArrayList<Integer> out = new java.util.ArrayList<>();
    for (int i = 0; i < n; i++) {
      String marker = markers[i];
      if (isMarker(marker)) continue;
      String name = names != null && i < names.length && names[i] != null ? names[i] : "";
      String tag =
          imageTags != null && i < imageTags.length && imageTags[i] != null ? imageTags[i] : "";
      if (name.isEmpty() && tag.isEmpty()) continue;
      out.add(i);
    }
    int[] arr = new int[out.size()];
    for (int i = 0; i < out.size(); i++) arr[i] = out.get(i);
    return arr;
  }

  /** Empty name → {@code 章节 (outIndex+1)} where outIndex is 0-based position in kept list. */
  public static String displayName(String name, int outIndex) {
    if (name != null && !name.isEmpty()) return name;
    return "章节 " + (outIndex + 1);
  }
}
