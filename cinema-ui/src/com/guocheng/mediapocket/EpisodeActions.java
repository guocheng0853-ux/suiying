package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import org.json.JSONArray;
import org.json.JSONObject;

/** Episode IDs remain owned by one detail; film IDs are never sent as episode stream IDs. */
final class EpisodeActions {
  private EpisodeActions() {}

  static boolean belongs(JSONObject meta, String parent, String episode) {
    JSONArray videos = meta == null ? null : meta.optJSONArray("videos");
    ArrayList<String> ids = new ArrayList<>();
    for (int i = 0; videos != null && i < videos.length(); i++) {
      JSONObject v = videos.optJSONObject(i);
      if (v != null) ids.add(v.optString("id"));
    }
    return com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.belongs(
        ids.toArray(new String[0]), parent, episode);
  }

  static ArrayList<JSONObject> list(JSONObject meta) {
    ArrayList<JSONObject> result = new ArrayList<>();
    HashSet<String> seen = new HashSet<>();
    JSONArray videos = meta.optJSONArray("videos");
    for (int i = 0; videos != null && i < Math.min(videos.length(), 3000); i++) {
      JSONObject v = videos.optJSONObject(i);
      if (v != null && !v.optString("id").isEmpty() && seen.add(v.optString("id"))) result.add(v);
    }
    result.sort(
        Comparator.comparingInt((JSONObject v) -> v.optInt("season", 0))
            .thenComparingInt(v -> v.optInt("episode", 0)));
    return result;
  }

  static int indexOf(ArrayList<JSONObject> list, String id) {
    if (list == null || id == null) return -1;
    for (int i = 0; i < list.size(); i++) if (id.equals(list.get(i).optString("id"))) return i;
    return -1;
  }

  static ArrayList<Integer> seasons(ArrayList<JSONObject> list) {
    ArrayList<Integer> out = new ArrayList<>();
    if (list == null) return out;
    for (JSONObject v : list) {
      if (v == null || !v.has("season")) continue;
      int s = v.optInt("season", 0);
      if (!out.contains(s)) out.add(s);
    }
    return out;
  }

  static boolean inSeason(JSONObject video, int season) {
    return com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.inSeason(
        video != null && video.has("season"),
        video == null ? 0 : video.optInt("season"),
        season);
  }

  /** 当前季（或「全部」）按列表顺序每 30 集一段。不足或刚好 30 集不分组。每段是 [from, to)，to 停在实际条数。 */
  static final int SEGMENT = com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.SEGMENT;

  static ArrayList<int[]> segments(int count) {
    int[] flat = com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.segmentsFlat(count);
    ArrayList<int[]> out = new ArrayList<>();
    for (int i = 0; i + 1 < flat.length; i += 2) out.add(new int[] {flat[i], flat[i + 1]});
    return out;
  }

  static String segmentLabel(int from, int to) {
    return com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.segmentLabel(from, to);
  }

  /** 过滤后列表里的下标落在哪一段。没有分段或下标无效时返回 -1。 */
  static int segmentAt(int count, int position) {
    return com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.segmentAt(count, position);
  }

  static String label(JSONObject video) {
    return com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.label(
        video.optString("title"),
        video.has("season"),
        video.has("episode"),
        video.optInt("season"),
        video.optInt("episode"),
        StremioStreams.episodeLabel(video.optString("id")));
  }

  /** 标题只是把集号又写了一遍时不再拼上去。 */
  static boolean repeatsEpisode(String title, String prefix, JSONObject video) {
    return com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.repeatsEpisode(
        title,
        prefix,
        video.optInt("episode", 0),
        video.has("season"),
        video.optInt("season"));
  }

  static String key(String type, String parent) {
    return com.guocheng.mediapocket.episodeactions.EpisodeActionsRules.key(type, parent);
  }
}
