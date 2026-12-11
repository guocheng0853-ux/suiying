package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** 选集片源门面。key/windowX/detail 走 Rust；order 仍用本包 SourceCardRules。 */
final class EpisodeSourceRules {
  private EpisodeSourceRules() {}

  static final int LIMIT = com.guocheng.mediapocket.episodesource.EpisodeSourceRules.LIMIT;

  static String key(JSONObject s) {
    return com.guocheng.mediapocket.episodesource.EpisodeSourceRules.key(s);
  }

  static int windowX(int screenW, int panelW, int edge) {
    return com.guocheng.mediapocket.episodesource.EpisodeSourceRules.windowX(screenW, panelW, edge);
  }

  static String detail(List<String> tags, String addon) {
    return com.guocheng.mediapocket.episodesource.EpisodeSourceRules.detail(tags, addon);
  }

  static int[] order(JSONArray all, String audioPref, int limit) {
    if (all == null || limit <= 0) return new int[0];
    ArrayList<int[]> keep = new ArrayList<>();
    for (int i = 0; i < all.length(); i++) {
      JSONObject s = all.optJSONObject(i);
      if (s == null || !StremioStreams.playable(s)) continue;
      int v = SourceCardRules.score(s, audioPref);
      if (!s.optString("externalUrl").isEmpty()) v = Integer.MIN_VALUE + 1;
      keep.add(new int[] {i, v});
    }
    keep.sort(
        (x, y) ->
            x[1] != y[1] ? Integer.compare(y[1], x[1]) : Integer.compare(x[0], y[0]));
    int n = Math.min(limit, keep.size());
    int[] out = new int[n];
    for (int i = 0; i < n; i++) out[i] = keep.get(i)[0];
    return out;
  }
}
