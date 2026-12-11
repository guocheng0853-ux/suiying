package com.guocheng.mediapocket.embypath;

import java.net.URLEncoder;

/**
 * Portable EmbyApi auth header + path helpers (no JSONObject / URI server join).
 * Constants match {@code EmbyApi}.
 */
public final class EmbyPathRules {
  public static final String VERSION = "0.1.72";
  public static final String CLIENT = "MediaPocket";
  public static final long TICKS_PER_MS = 10000L;

  private EmbyPathRules() {}

  private static String clean(String v) {
    return v == null
        ? ""
        : v.replace("\"", "").replace("\r", "").replace("\n", "").replace(",", "").trim();
  }

  private static String enc(String s) {
    try {
      return URLEncoder.encode(s == null ? "" : s, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  private static int roundUp100(int px) {
    if (px <= 0) return 100;
    int m = px % 100;
    return m == 0 ? px : px + (100 - m);
  }

  private static long ticksToMs(long ticks) {
    if (ticks <= 0) return 0L;
    return ticks / TICKS_PER_MS;
  }

  /** MediaBrowser 鉴权头。token 空则不加 Token 字段。 */
  public static String authorization(
      String client, String device, String deviceId, String version, String token) {
    String name = clean(client);
    if (name.isEmpty()) name = CLIENT;
    StringBuilder h =
        new StringBuilder("MediaBrowser Client=\"")
            .append(name)
            .append("\", Device=\"")
            .append(clean(device))
            .append("\", DeviceId=\"")
            .append(clean(deviceId))
            .append("\", Version=\"")
            .append(clean(version == null || version.isEmpty() ? VERSION : version))
            .append("\"");
    if (token != null && !token.trim().isEmpty()) {
      h.append(", Token=\"")
          .append(token.trim().replace("\"", "").replace("\r", "").replace("\n", ""))
          .append("\"");
    }
    return h.toString();
  }

  public static String hideResumePath(String userId, String itemId, boolean hide) {
    return "/Users/"
        + enc(userId)
        + "/Items/"
        + enc(itemId)
        + "/HideFromResume?Hide="
        + (hide ? "true" : "false");
  }

  public static String thumbnailSetPath(String itemId, String mediaSourceId, int width) {
    String q =
        "/Items/"
            + enc(itemId)
            + "/ThumbnailSet?Width="
            + roundUp100(Math.max(100, width));
    if (mediaSourceId != null && !mediaSourceId.isEmpty()) {
      q += "&MediaSourceId=" + enc(mediaSourceId);
    }
    return q;
  }

  public static String bifPath(String itemId, String mediaSourceId) {
    String q = "/Videos/" + enc(itemId) + "/index.bif?width=320";
    if (mediaSourceId != null && !mediaSourceId.isEmpty()) {
      q += "&mediaSourceId=" + enc(mediaSourceId);
    }
    return q;
  }

  /** 二分查找不超过目标时刻的最后一张。没有则 -1。 */
  public static int thumbnailIndex(long[] ticks, long target) {
    if (ticks == null || ticks.length == 0) return -1;
    int lo = 0, hi = ticks.length - 1, ans = -1;
    while (lo <= hi) {
      int mid = (lo + hi) >>> 1;
      if (ticks[mid] <= target) {
        ans = mid;
        lo = mid + 1;
      } else {
        hi = mid - 1;
      }
    }
    return ans;
  }

  public static String runtimeLabel(long ticks) {
    long min = ticksToMs(ticks) / 60000L;
    if (min <= 0) return "";
    long h = min / 60, m = min % 60;
    return h > 0 ? (m > 0 ? h + "h " + m + "m" : h + "h") : min + " min";
  }
}
