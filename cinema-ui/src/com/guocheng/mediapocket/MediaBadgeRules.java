package com.guocheng.mediapocket;

import java.util.List;
import org.json.JSONObject;

/**
 * 详情页规格标签门面。纯逻辑在 {@link com.guocheng.mediapocket.mediabadge.MediaBadgeRules}。
 */
final class MediaBadgeRules {
  private MediaBadgeRules() {}

  static List<String> badges(JSONObject item) {
    return com.guocheng.mediapocket.mediabadge.MediaBadgeRules.badges(item);
  }

  static String resolution(int w, int h) {
    return com.guocheng.mediapocket.mediabadge.MediaBadgeRules.resolution(w, h);
  }

  static String videoCodec(String c) {
    return com.guocheng.mediapocket.mediabadge.MediaBadgeRules.videoCodec(c);
  }

  static String channels(int n, String layout) {
    return com.guocheng.mediapocket.mediabadge.MediaBadgeRules.channels(n, layout);
  }

  static String audioCodec(String c, String profile) {
    return com.guocheng.mediapocket.mediabadge.MediaBadgeRules.audioCodec(c, profile);
  }

  static String episodeLine(long runtimeTicks, long positionTicks, boolean played) {
    return com.guocheng.mediapocket.mediabadge.MediaBadgeRules.episodeLine(
        runtimeTicks, positionTicks, played);
  }

  static float progress(long runtimeTicks, long positionTicks, boolean played) {
    return com.guocheng.mediapocket.mediabadge.MediaBadgeRules.progress(
        runtimeTicks, positionTicks, played);
  }

  static String episodeTitle(JSONObject ep) {
    return com.guocheng.mediapocket.mediabadge.MediaBadgeRules.episodeTitle(ep);
  }
}
