package com.guocheng.mediapocket.trickplaypick;

/**
 * Portable TrickplayRules.pick over already-flattened resolution rows (no JSONObject). Returns the
 * best index or -1.
 */
public final class TrickplayPickRules {
  private TrickplayPickRules() {}

  public static int pickIndex(
      int[] widths,
      int[] heights,
      int[] tileWs,
      int[] tileHs,
      int[] counts,
      int[] intervals,
      int targetWidth) {
    if (widths == null) return -1;
    int n = widths.length;
    int best = -1;
    for (int i = 0; i < n; i++) {
      int w = widths[i];
      int h = heights == null || i >= heights.length ? 0 : heights[i];
      int tw = tileWs == null || i >= tileWs.length ? 1 : Math.max(1, tileWs[i]);
      int th = tileHs == null || i >= tileHs.length ? 1 : Math.max(1, tileHs[i]);
      int c = counts == null || i >= counts.length ? 0 : counts[i];
      int iv = intervals == null || i >= intervals.length ? 0 : intervals[i];
      if (w <= 0 || h <= 0 || c <= 0 || iv <= 0) continue;
      // tw/th validated like Java Math.max(1, …) but unused for ranking
      if (tw < 1 || th < 1) continue;
      if (best < 0 || Math.abs(w - targetWidth) < Math.abs(widths[best] - targetWidth)) best = i;
    }
    return best;
  }
}
