package com.guocheng.mediapocket.playbackreview;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PlaybackReviewRules bridgeable subset. version(JSONObject) stays in app.
 * series takes flattened explicit media-type string.
 */
public final class PlaybackReviewRules {
  private PlaybackReviewRules() {}

  private static final Pattern QUALITY =
      Pattern.compile("(?i)(2160p|1080p|720p|480p|4K)");
  private static final Pattern BUFFER =
      Pattern.compile("(?:缓冲|buffer)[^0-9]{0,8}([0-9]{1,3})%", Pattern.CASE_INSENSITIVE);

  public static boolean series(String explicit) {
    String e = explicit == null ? "" : explicit;
    return "series".equalsIgnoreCase(e)
        || "Episode".equalsIgnoreCase(e)
        || "Season".equalsIgnoreCase(e);
  }

  public static String listTitle(boolean series) {
    return series ? "选集" : "版本";
  }

  public static String count(boolean series, int n) {
    return "共 " + n + (series ? " 集" : " 个版本");
  }

  /** Flattened version from title/name/resolution/quality blob parts. */
  public static String version(String title, String name, String resolution, String quality) {
    String t = title == null || title.isEmpty() ? (name == null ? "" : name) : title;
    String blob =
        t
            + " "
            + (resolution == null ? "" : resolution)
            + " "
            + (quality == null ? "" : quality);
    Matcher m = QUALITY.matcher(blob);
    String q = m.find() ? m.group(1).toUpperCase(Locale.ROOT) : "";
    if (blob.toLowerCase(Locale.ROOT).contains("dolby vision")) q += " · Dolby Vision";
    else if (blob.toUpperCase(Locale.ROOT).contains("HDR")) q += " · HDR";
    return q.isEmpty() ? (t.isEmpty() ? "版本" : t) : q.replaceAll("^ · ", "");
  }

  public static boolean failure(boolean rendered, boolean terminal, String raw, boolean premature) {
    if (terminal && premature) return true;
    String s = raw == null ? "" : raw.toLowerCase(Locale.ROOT);
    return terminal
        && (!rendered
            || s.contains("失败")
            || s.contains("超时")
            || s.contains("无法")
            || s.contains("error"));
  }

  public static boolean feedbackVisible(
      boolean covered, boolean failure, boolean rendered, boolean terminal, String raw) {
    return !covered
        && (failure || (!rendered && !terminal && raw != null && !raw.trim().isEmpty()));
  }

  public static String failureMessage(String raw) {
    String s = raw == null ? "" : raw;
    if (s.contains("解码") || s.contains("格式")) return "这个视频暂时无法播放，可以换个片源试试";
    return "没连上这个片源，可以换一个试试";
  }

  public static String loading(String raw) {
    Matcher m = BUFFER.matcher(raw == null ? "" : raw);
    return m.find()
        ? "正在连接 · 已缓冲 " + Math.min(100, Integer.parseInt(m.group(1))) + "%"
        : "正在连接…";
  }
}
