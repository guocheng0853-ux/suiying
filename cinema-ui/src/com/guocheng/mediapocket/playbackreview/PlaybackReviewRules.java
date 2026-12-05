package com.guocheng.mediapocket.playbackreview;

import org.json.JSONObject;

/** PlaybackReviewRules for the APK via {@link rustanything.PlaybackReviewRsNative} (ADR-010). */
public final class PlaybackReviewRules {
  private PlaybackReviewRules() {}

  public static boolean series(JSONObject meta, String activityType) {
    String explicit = meta == null ? "" : meta.optString("fusion.mediaType");
    if (explicit.isEmpty()) explicit = activityType == null ? "" : activityType;
    if (explicit.isEmpty() && meta != null) explicit = meta.optString("type");
    return rustanything.PlaybackReviewRsNative.call_series(explicit);
  }

  public static String listTitle(boolean series) {
    return rustanything.PlaybackReviewRsNative.call_listTitle(series);
  }

  public static String count(boolean series, int n) {
    return rustanything.PlaybackReviewRsNative.call_count(series, n);
  }

  public static String version(JSONObject video) {
    if (video == null) return "版本";
    return rustanything.PlaybackReviewRsNative.call_version(
        video.optString("title", video.optString("name", "")),
        video.optString("name", ""),
        video.optString("resolution"),
        video.optString("quality"));
  }

  public static boolean failure(boolean rendered, boolean terminal, String raw) {
    return failure(rendered, terminal, raw, false);
  }

  public static boolean failure(boolean rendered, boolean terminal, String raw, boolean premature) {
    return rustanything.PlaybackReviewRsNative.call_failure(rendered, terminal, raw, premature);
  }

  public static boolean feedbackVisible(
      boolean covered, boolean failure, boolean rendered, boolean terminal, String raw) {
    return rustanything.PlaybackReviewRsNative.call_feedbackVisible(
        covered, failure, rendered, terminal, raw);
  }

  public static String failureMessage(String raw) {
    return rustanything.PlaybackReviewRsNative.call_failureMessage(raw);
  }

  public static String loading(String raw) {
    return rustanything.PlaybackReviewRsNative.call_loading(raw);
  }
}
