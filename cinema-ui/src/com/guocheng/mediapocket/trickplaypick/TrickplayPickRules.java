package com.guocheng.mediapocket.trickplaypick;

/** TrickplayPickRules for the APK via {@link rustanything.TrickplaypickRsNative} (ADR-010). */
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
    return rustanything.TrickplaypickRsNative.call_pickIndex(
        widths == null ? new int[0] : widths,
        heights == null ? new int[0] : heights,
        tileWs == null ? new int[0] : tileWs,
        tileHs == null ? new int[0] : tileHs,
        counts == null ? new int[0] : counts,
        intervals == null ? new int[0] : intervals,
        targetWidth);
  }
}
