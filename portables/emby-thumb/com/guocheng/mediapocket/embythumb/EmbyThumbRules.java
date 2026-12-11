package com.guocheng.mediapocket.embythumb;

/**
 * Portable EmbyApi.thumbnailTicks / thumbnailTags (flattened PositionTicks rows).
 * {@code hasPosition[i]} means the i-th item had a PositionTicks field.
 */
public final class EmbyThumbRules {
  private EmbyThumbRules() {}

  public static long[] thumbnailTicks(boolean[] hasPosition, long[] ticks) {
    if (hasPosition == null || ticks == null) return new long[0];
    int n = Math.min(hasPosition.length, ticks.length);
    int count = 0;
    for (int i = 0; i < n; i++) if (hasPosition[i]) count++;
    long[] out = new long[count];
    int w = 0;
    for (int i = 0; i < n; i++) if (hasPosition[i]) out[w++] = ticks[i];
    return out;
  }

  public static String[] thumbnailTags(boolean[] hasPosition, String[] tags) {
    if (hasPosition == null || tags == null) return new String[0];
    int n = Math.min(hasPosition.length, tags.length);
    java.util.ArrayList<String> list = new java.util.ArrayList<>();
    for (int i = 0; i < n; i++) {
      if (!hasPosition[i]) continue;
      list.add(tags[i] == null ? "" : tags[i]);
    }
    return list.toArray(new String[0]);
  }
}
