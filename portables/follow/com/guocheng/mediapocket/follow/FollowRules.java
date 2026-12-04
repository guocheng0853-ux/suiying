package com.guocheng.mediapocket.follow;

import java.util.List;

/**
 * Bridgeable subset of FollowRules. Portable for rust-anything.
 *
 * notice: hardened vs original — empty/null → null; short String[] no longer throws
 * ArrayIndexOutOfBoundsException (missing slots treated as "").
 */
public final class FollowRules {
  private FollowRules() {}

  /** 影视仓详情里第一条线路的集数。 */
  public static int fusionCount(String playUrl) {
    if (playUrl == null || playUrl.isEmpty()) return 0;
    String first = playUrl.split("\\$\\$\\$", -1)[0];
    int n = 0;
    for (String e : first.split("#")) {
      String[] p = e.split("\\$", 2);
      if (p.length < 2 || p[1].isEmpty()) continue;
      n++;
    }
    return n;
  }

  public static String fusionLatest(String playUrl) {
    if (playUrl == null) return "";
    String first = playUrl.split("\\$\\$\\$", -1)[0];
    String last = "";
    for (String e : first.split("#")) {
      String[] p = e.split("\\$", 2);
      if (p.length < 2 || p[1].isEmpty()) continue;
      last = p[0];
    }
    return last;
  }

  /**
   * 通知文案。空列表返回 empty（不用 null）：JNI/JSON 把 null 转 String[] 会踩
   * 「not an array」；调用方把 length==0 与 null 同等看待即可。
   */
  public static String[] notice(List<String[]> updates) {
    if (updates == null || updates.isEmpty()) return new String[0];
    if (updates.size() == 1) {
      String[] u = updates.get(0);
      String name = u != null && u.length > 0 && u[0] != null ? u[0] : "";
      String latest = u != null && u.length > 1 && u[1] != null ? u[1] : "";
      return new String[] {name + " 有更新", latest.isEmpty() ? "有新的剧集" : "更新到 " + latest};
    }
    StringBuilder b = new StringBuilder();
    for (int i = 0; i < updates.size() && i < 4; i++) {
      if (i > 0) b.append("、");
      String[] u = updates.get(i);
      b.append(u != null && u.length > 0 && u[0] != null ? u[0] : "");
    }
    if (updates.size() > 4) b.append(" 等");
    return new String[] {updates.size() + " 部收藏有更新", b.toString()};
  }

  /** 距离上次检查是否已过 hours 小时。 */
  public static boolean due(long last, long now, int hours) {
    return last <= 0 || now - last >= hours * 3600_000L || now < last;
  }
}
