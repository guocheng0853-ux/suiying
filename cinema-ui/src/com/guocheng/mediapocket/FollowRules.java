package com.guocheng.mediapocket;

import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * 收藏与追剧门面。纯逻辑在 {@link com.guocheng.mediapocket.follow.FollowRules}（rust-anything
 * 可移植单元）。
 */
final class FollowRules {
  private FollowRules() {}

  static JSONObject favoriteEntry(JSONObject meta) throws JSONException {
    return com.guocheng.mediapocket.follow.FollowRules.favoriteEntry(meta);
  }

  static boolean contains(JSONArray favorites, String id) {
    return com.guocheng.mediapocket.follow.FollowRules.contains(favorites, id);
  }

  static JSONArray toggle(JSONArray favorites, JSONObject entry) {
    return com.guocheng.mediapocket.follow.FollowRules.toggle(favorites, entry);
  }

  static boolean trackable(JSONObject f) {
    return com.guocheng.mediapocket.follow.FollowRules.trackable(f);
  }

  static int fusionCount(String playUrl) {
    return com.guocheng.mediapocket.follow.FollowRules.fusionCount(playUrl);
  }

  static String fusionLatest(String playUrl) {
    return com.guocheng.mediapocket.follow.FollowRules.fusionLatest(playUrl);
  }

  static boolean record(JSONObject state, String id, int count, String latest, long now)
      throws JSONException {
    return com.guocheng.mediapocket.follow.FollowRules.record(state, id, count, latest, now);
  }

  static boolean hasNew(JSONObject state, String id) {
    return com.guocheng.mediapocket.follow.FollowRules.hasNew(state, id);
  }

  static int newCount(JSONObject state, String id) {
    return com.guocheng.mediapocket.follow.FollowRules.newCount(state, id);
  }

  static void seen(JSONObject state, String id, int count) throws JSONException {
    com.guocheng.mediapocket.follow.FollowRules.seen(state, id, count);
  }

  static String[] notice(List<String[]> updates) {
    return com.guocheng.mediapocket.follow.FollowRules.notice(updates);
  }

  static boolean due(long last, long now, int hours) {
    return com.guocheng.mediapocket.follow.FollowRules.due(last, now, hours);
  }
}
