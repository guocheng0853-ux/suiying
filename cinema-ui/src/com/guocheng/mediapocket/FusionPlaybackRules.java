package com.guocheng.mediapocket;

import java.util.*;
import org.json.*;

/** 影视仓播放规则。可移植子集走 JNI；routeList/alternatives→fusionroutes；episodeChoices→fusionchoices。 */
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
    String[][] rows =
        com.guocheng.mediapocket.fusionchoices.FusionChoicesRules.episodeChoices(
            flagText, groupText, playingId, playingName);
    if (rows == null) return out;
    try {
      for (String[] row : rows) {
        if (row == null || row.length < 7) continue;
        JSONObject obj =
            new JSONObject()
                .put("id", row[0])
                .put("title", row[1])
                .put("fusion.flag", row[2])
                .put("fusion.value", row[3])
                .put("fusion.name", row[4]);
        if (row[5] != null && !row[5].isEmpty()) obj.put("season", Integer.parseInt(row[5]));
        if (row[6] != null && !row[6].isEmpty()) obj.put("episode", Integer.parseInt(row[6]));
        out.put(obj);
      }
    } catch (JSONException | NumberFormatException ignored) {
    }
    return out;
  }
}
