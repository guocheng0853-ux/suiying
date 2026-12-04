package com.guocheng.mediapocket.playertouch;

/** PlayerTouchRules for the APK via {@link rustanything.PlayerTouchRsNative} (ADR-010). */
public final class PlayerTouchRules {
  private PlayerTouchRules() {}

  public static final int NONE = 0, HORIZONTAL = 1, VERTICAL = 2;
  public static final int ACTION_UP = 1, ACTION_CANCEL = 3, ACTION_POINTER_DOWN = 5, ACTION_POINTER_UP = 6;

  public static int axis(float dx, float dy, float slop) {
    return rustanything.PlayerTouchRsNative.call_axis(dx, dy, slop);
  }

  public static boolean reset(int action) {
    return rustanything.PlayerTouchRsNative.call_reset(action);
  }

  public static int[][] exclusion(int width, int height, int edgePx, int maxBandPx) {
    int[] flat = rustanything.PlayerTouchRsNative.call_exclusionFlat(width, height, edgePx, maxBandPx);
    if (flat == null || flat.length == 0) return new int[0][];
    int n = flat.length / 4;
    int[][] out = new int[n][];
    for (int i = 0; i < n; i++) {
      int o = i * 4;
      out[i] = new int[] {flat[o], flat[o + 1], flat[o + 2], flat[o + 3]};
    }
    return out;
  }
}
