package com.guocheng.mediapocket.playertouch;

/** PlayerTouchRules portable subset. No Android. */
public final class PlayerTouchRules {
  private PlayerTouchRules() {}

  public static final int NONE = 0, HORIZONTAL = 1, VERTICAL = 2;
  public static final int ACTION_UP = 1, ACTION_CANCEL = 3, ACTION_POINTER_DOWN = 5, ACTION_POINTER_UP = 6;

  public static int axis(float dx, float dy, float slop) {
    float ax = Math.abs(dx), ay = Math.abs(dy), gate = Math.max(0f, slop);
    if (ay >= gate && ay >= ax) return VERTICAL;
    if (ax >= gate && ax > ay) return HORIZONTAL;
    return NONE;
  }

  public static boolean reset(int action) {
    return action == ACTION_UP
        || action == ACTION_CANCEL
        || action == ACTION_POINTER_DOWN
        || action == ACTION_POINTER_UP;
  }

  /** 返回扁平 [left,top,right,bottom, ...]；空为 length 0。 */
  public static int[] exclusionFlat(int width, int height, int edgePx, int maxBandPx) {
    if (width <= 1 || height <= 1) return new int[0];
    int edge = Math.max(0, Math.min(edgePx, width / 4));
    int band = maxBandPx <= 0 ? height : maxBandPx;
    int mid = width / 2;
    int left0 = edge, left1 = Math.max(left0 + 1, mid);
    int right1 = width - edge, right0 = Math.min(right1 - 1, Math.max(mid, left1));
    if (right0 >= right1) right0 = Math.max(0, right1 - 1);
    java.util.ArrayList<Integer> out = new java.util.ArrayList<>();
    for (int top = 0; top < height; top += band) {
      int bot = Math.min(height, top + band);
      out.add(left0);
      out.add(top);
      out.add(left1);
      out.add(bot);
      out.add(right0);
      out.add(top);
      out.add(right1);
      out.add(bot);
    }
    int[] a = new int[out.size()];
    for (int i = 0; i < a.length; i++) a[i] = out.get(i);
    return a;
  }
}
