package com.guocheng.mediapocket.followjson;

/**
 * Portable FollowRules JSON helpers without org.json: id membership, trackable flags, and
 * count/seen update math.
 */
public final class FollowJsonRules {
  private FollowJsonRules() {}

  public static boolean contains(String[] ids, String id) {
    if (ids == null || id == null) return false;
    for (String x : ids) if (id.equals(x)) return true;
    return false;
  }

  /** Emby series or fusion site entries are trackable. */
  public static boolean trackable(boolean hasEmbyServer, String embyType, boolean hasFusionSite) {
    if (hasEmbyServer) return "Series".equals(embyType == null ? "" : embyType);
    return hasFusionSite;
  }

  public static boolean hasNew(int count, int seen) {
    return count > seen;
  }

  public static int newCount(int count, int seen) {
    return Math.max(0, count - seen);
  }

  /**
   * CatVod {@code record} notify bit: after writing count, fire when {@code count > before && count
   * > seen}.
   */
  public static boolean recordNotify(int beforeCount, int seen, int count) {
    return count > beforeCount && count > seen;
  }

  /**
   * CatVod {@code seen}: returns {@code [seen, count]} after applying {@code opened} count. Missing
   * state is represented by {@code missing=true} (caller creates the object).
   */
  public static int[] seenUpdate(boolean missing, int curCount, int curSeen, int opened) {
    if (missing) {
      if (opened <= 0) return new int[] {0, 0};
      return new int[] {opened, opened};
    }
    int seen = Math.max(opened, curCount);
    int count = curCount;
    if (opened > count) count = opened;
    return new int[] {seen, count};
  }
}
