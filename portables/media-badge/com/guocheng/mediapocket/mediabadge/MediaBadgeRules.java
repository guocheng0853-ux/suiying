package com.guocheng.mediapocket.mediabadge;

import java.util.Locale;

/**
 * Bridgeable helpers from MediaBadgeRules (badges/JSON stay in app). Portable for rust-anything.
 */
public final class MediaBadgeRules {
  private MediaBadgeRules() {}

  public static String resolution(int w, int h) {
    int s = Math.max(w, h * 16 / 9);
    if (s <= 0) return "";
    if (s >= 3500) return "4K";
    if (s >= 2400) return "2K";
    if (s >= 1800) return "1080p";
    if (s >= 1200) return "720p";
    return "标清";
  }

  public static String videoCodec(String c) {
    String v = c == null ? "" : c.toLowerCase(Locale.ROOT);
    if (v.equals("hevc") || v.equals("h265")) return "HEVC";
    if (v.equals("h264") || v.equals("avc")) return "H.264";
    if (v.equals("av1")) return "AV1";
    if (v.equals("vp9")) return "VP9";
    if (v.equals("mpeg2video")) return "MPEG-2";
    return "";
  }

  public static String channels(int n, String layout) {
    String l = layout == null ? "" : layout.toLowerCase(Locale.ROOT);
    if (l.startsWith("7.1") || n >= 8) return "7.1";
    if (l.startsWith("5.1") || n == 6) return "5.1";
    if (n == 2 || l.equals("stereo")) return "立体声";
    if (n == 1 || l.equals("mono")) return "单声道";
    return "";
  }

  public static String audioCodec(String c, String profile) {
    String v = c == null ? "" : c.toLowerCase(Locale.ROOT),
        p = profile == null ? "" : profile.toLowerCase(Locale.ROOT);
    if (v.equals("truehd")) return "TrueHD";
    if (v.equals("eac3")) return "DD+";
    if (v.equals("ac3")) return "杜比数字";
    if (v.startsWith("dts")) return p.contains("ma") || p.contains("hd") ? "DTS-HD" : "DTS";
    if (v.equals("flac")) return "FLAC";
    if (v.equals("aac")) return "AAC";
    if (v.equals("opus")) return "Opus";
    return "";
  }

  /** 剧集卡片右侧第二行。 */
  public static String episodeLine(long runtimeTicks, long positionTicks, boolean played) {
    long total = runtimeTicks / 600_000_000L;
    if (played) return total > 0 ? total + " 分钟 · 已看完" : "已看完";
    if (positionTicks > 0 && runtimeTicks > positionTicks) {
      long left = Math.max(1, (runtimeTicks - positionTicks) / 600_000_000L);
      return "剩 " + left + " 分钟";
    }
    return total > 0 ? total + " 分钟" : "";
  }

  /** 进度条比例 0–1。 */
  public static float progress(long runtimeTicks, long positionTicks, boolean played) {
    if (played || runtimeTicks <= 0 || positionTicks <= 0) return 0f;
    return Math.max(0.02f, Math.min(1f, positionTicks / (float) runtimeTicks));
  }
}
