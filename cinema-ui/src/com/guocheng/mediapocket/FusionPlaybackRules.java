package com.guocheng.mediapocket;

import java.util.*;
import org.json.*;

/** 影视仓播放规则。可移植子集走 JNI；routeList/alternatives 走 fusionroutes-rs。 */
final class FusionPlaybackRules {
  private FusionPlaybackRules() {}

  static String episodeKey(String name) {
    return com.guocheng.mediapocket.fusionplayback.FusionPlaybackRules.episodeKey(name);
  }

  static boolean sameFilm(String candidate, String candidateYear, String wanted, String wantedYear) {
    return com.guocheng.mediapocket.fusionplayback.FusionPlaybackRules.sameFilm(
        MediaMatchRules.key(candidate),
        candidateYear == null ? "" : candidateYear,
        MediaMatchRules.key(wanted),
        wantedYear == null ? "" : wantedYear);
  }

  static final class Episode {
    final int season, number;

    Episode(int s, int n) {
      season = s;
      number = n;
    }
  }

  static int number(String text) {
    return com.guocheng.mediapocket.fusionplayback.FusionPlaybackRules.number(text);
  }

  static Episode episode(String text, String context) {
    int[] p =
        com.guocheng.mediapocket.fusionplayback.FusionPlaybackRules.episode(
            text == null ? "" : text, context == null ? "" : context);
    return new Episode(p[0], p[1]);
  }

  static boolean sameEpisode(String wanted, String candidate, String flag) {
    return com.guocheng.mediapocket.fusionplayback.FusionPlaybackRules.sameEpisode(
        wanted, candidate, flag);
  }

  static boolean differentEpisode(String wanted, String candidate, String flag) {
    return com.guocheng.mediapocket.fusionplayback.FusionPlaybackRules.differentEpisode(
        wanted, candidate, flag);
  }

  static final class Route {
    final String flag, name, value;

    Route(String f, String n, String v) {
      flag = f;
      name = n;
      value = v;
    }
  }

  static List<Route> routeList(
      String flagText,
      String groupText,
      String wanted,
      boolean episodic,
      boolean confirmedOnly,
      String title) {
    return toRoutes(
        com.guocheng.mediapocket.fusionroutes.FusionRoutesRules.routeList(
            flagText, groupText, wanted, episodic, confirmedOnly, title));
  }

  static List<Route> alternatives(
      String flags, String groups, String selectedName, String selectedValue) {
    return toRoutes(
        com.guocheng.mediapocket.fusionroutes.FusionRoutesRules.alternatives(
            flags, groups, selectedName, selectedValue));
  }

  private static List<Route> toRoutes(String[][] rows) {
    ArrayList<Route> out = new ArrayList<>();
    if (rows == null) return out;
    for (String[] row : rows) {
      if (row == null || row.length < 3) continue;
      out.add(new Route(row[0], row[1], row[2]));
    }
    return out;
  }

  /** 影视仓详情里的全部剧集。同一集只留第一条线路。 */
  static JSONArray episodeChoices(
      String flagText, String groupText, String playingId, String playingName) {
    JSONArray out = new JSONArray();
    HashSet<String> seen = new HashSet<>();
    if (flagText == null) flagText = "";
    if (groupText == null) groupText = "";
    String[] flags = flagText.split("\\$\\$\\$", -1), groups = groupText.split("\\$\\$\\$", -1);
    String playing = playingName == null ? "" : episodeKey(playingName);
    try {
      for (int g = 0; g < groups.length; g++)
        for (String encoded : groups[g].split("#")) {
          String[] ep = encoded.split("\\$", 2);
          if (ep.length < 2 || ep[1].isEmpty()) continue;
          String flag = g < flags.length ? flags[g] : "线路 " + (g + 1);
          String key = episodeKey(ep[0]);
          if (key.isEmpty() || !seen.add(key)) continue;
          Episode parsed = episode(ep[0], flag);
          String id = "tv:" + key;
          if (!playing.isEmpty() && playing.equals(key) && playingId != null && !playingId.isEmpty())
            id = playingId;
          JSONObject row =
              new JSONObject()
                  .put("id", id)
                  .put("title", ep[0])
                  .put("fusion.flag", flag)
                  .put("fusion.value", ep[1])
                  .put("fusion.name", ep[0]);
          if (parsed.season >= 0) row.put("season", parsed.season);
          if (parsed.number > 0) row.put("episode", parsed.number);
          out.put(row);
          if (out.length() >= 3000) return out;
        }
    } catch (JSONException ignored) {
    }
    return out;
  }
}
