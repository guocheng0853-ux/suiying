package com.guocheng.mediapocket;

import org.json.JSONObject;

/** 播放呈现门面。纯逻辑在 {@link com.guocheng.mediapocket.playbackreview.PlaybackReviewRules}。 */
final class PlaybackReviewRules {
  private PlaybackReviewRules() {}

  static boolean series(JSONObject meta, String activityType) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.series(meta, activityType);
  }

  static String listTitle(boolean series) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.listTitle(series);
  }

  static String count(boolean series, int n) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.count(series, n);
  }

  static String version(JSONObject video) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.version(video);
  }

  static boolean failure(boolean rendered, boolean terminal, String raw) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.failure(
        rendered, terminal, raw);
  }

  static boolean failure(boolean rendered, boolean terminal, String raw, boolean premature) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.failure(
        rendered, terminal, raw, premature);
  }

  static boolean feedbackVisible(
      boolean covered, boolean failure, boolean rendered, boolean terminal, String raw) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.feedbackVisible(
        covered, failure, rendered, terminal, raw);
  }

  static String failureMessage(String raw) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.failureMessage(raw);
  }

  static String loading(String raw) {
    return com.guocheng.mediapocket.playbackreview.PlaybackReviewRules.loading(raw);
  }
}
