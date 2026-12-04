package com.guocheng.mediapocket;

import java.util.ArrayList;
import org.json.JSONObject;

/** 自动下一集门面。纯逻辑在 autonext / autonextids。 */
final class AutoNextRules {
  private AutoNextRules() {}

  static final int COUNTDOWN_MS = com.guocheng.mediapocket.autonext.AutoNextRules.COUNTDOWN_MS;
  static final int[] LEADS = com.guocheng.mediapocket.autonext.AutoNextRules.LEADS;
  static final String[] LEAD_LABELS = com.guocheng.mediapocket.autonext.AutoNextRules.LEAD_LABELS;
  static final int DEFAULT_LEAD = com.guocheng.mediapocket.autonext.AutoNextRules.DEFAULT_LEAD;

  static int lead(int saved) {
    return com.guocheng.mediapocket.autonext.AutoNextRules.lead(saved);
  }

  /** 按季/集排序后的下一项；当前集不在列表里时尝试 parent:季:集 的下一集。 */
  static String next(JSONObject meta, String current) {
    if (meta == null || current == null || current.isEmpty()) return null;
    ArrayList<JSONObject> list = EpisodeActions.list(meta);
    String[] ids = new String[list.size()];
    int[] seasons = new int[list.size()];
    int[] episodes = new int[list.size()];
    for (int i = 0; i < list.size(); i++) {
      JSONObject v = list.get(i);
      ids[i] = v.optString("id");
      seasons[i] = v.optInt("season", -1);
      episodes[i] = v.optInt("episode", -1);
    }
    String n =
        com.guocheng.mediapocket.autonextids.AutoNextIdsRules.next(ids, seasons, episodes, current);
    return n.isEmpty() ? null : n;
  }

  static String label(JSONObject meta, String id) {
    ArrayList<JSONObject> list = EpisodeActions.list(meta);
    String[] ids = new String[list.size()];
    String[] labels = new String[list.size()];
    for (int i = 0; i < list.size(); i++) {
      JSONObject v = list.get(i);
      ids[i] = v.optString("id");
      labels[i] = EpisodeActions.label(v);
    }
    return com.guocheng.mediapocket.autonextids.AutoNextIdsRules.label(ids, labels, id, "下一集");
  }

  static boolean offer(
      boolean enabled,
      boolean series,
      boolean hasNext,
      boolean cancelled,
      boolean ended,
      int posMs,
      int durMs,
      int leadMs) {
    return com.guocheng.mediapocket.autonext.AutoNextRules.offer(
        enabled, series, hasNext, cancelled, ended, posMs, durMs, leadMs);
  }

  static int secondsLeft(long elapsedMs) {
    return com.guocheng.mediapocket.autonext.AutoNextRules.secondsLeft(elapsedMs);
  }
}
