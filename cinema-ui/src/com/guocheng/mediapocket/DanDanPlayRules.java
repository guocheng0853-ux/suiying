package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 弹弹play 开放平台公开文档的签名与匹配。
 * https://doc.dandanplay.com/open/ ：X-Signature = Base64(SHA-256(AppId + 秒级时间戳 + 路径 + AppSecret))。
 */
final class DanDanPlayRules {
  static final String HOST = com.guocheng.mediapocket.dandanplay.DanDanPlayRules.HOST;
  static final String SEARCH = com.guocheng.mediapocket.dandanplay.DanDanPlayRules.SEARCH;
  static final String ANIME = com.guocheng.mediapocket.dandanplay.DanDanPlayRules.ANIME;
  static final String MATCH = com.guocheng.mediapocket.dandanplay.DanDanPlayRules.MATCH;
  static final String COMMENT = com.guocheng.mediapocket.dandanplay.DanDanPlayRules.COMMENT;
  static final String BLOCKED_APP = com.guocheng.mediapocket.dandanplay.DanDanPlayRules.BLOCKED_APP;

  private DanDanPlayRules() {}

  static boolean ready(String appId, String secret) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.ready(appId, secret);
  }

  static String reason(String appId, String secret) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.reason(appId, secret);
  }

  static String signature(String appId, long timestamp, String path, String secret) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.signature(
        appId, timestamp, path, secret);
  }

  static String pathOnly(String path) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.pathOnly(path);
  }

  static String searchQuery(String anime, int episode) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.searchQuery(anime, episode);
  }

  static String animeQuery(long animeId) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.animeQuery(animeId);
  }

  static String commentQuery(long episodeId) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.commentQuery(episodeId);
  }

  static String matchBody(String fileName, int durationSec) {
    JSONObject o = new JSONObject();
    try {
      o.put("fileName", fileName == null ? "" : fileName)
          .put("fileHash", "")
          .put("fileSize", 0)
          .put("videoDuration", Math.max(0, durationSec))
          .put("matchMode", "fileNameOnly");
    } catch (Exception ignored) {
    }
    return o.toString();
  }

  static String url(String raw) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.url(raw);
  }

  static final class Hit {
    final long episodeId, animeId;
    final String animeTitle, episodeTitle;
    final int shift;

    Hit(long episodeId, long animeId, String animeTitle, String episodeTitle, int shift) {
      this.episodeId = episodeId;
      this.animeId = animeId;
      this.animeTitle = animeTitle == null ? "" : animeTitle;
      this.episodeTitle = episodeTitle == null ? "" : episodeTitle;
      this.shift = shift;
    }

    String label() {
      String ep = episodeTitle.isEmpty() ? ("节目 " + episodeId) : episodeTitle;
      return animeTitle.isEmpty() ? ep : animeTitle + " · " + ep;
    }
  }

  static List<Hit> searchHits(JSONObject json) {
    ArrayList<Hit> out = new ArrayList<>();
    if (json == null) return out;
    JSONArray animes = json.optJSONArray("animes");
    collectAnimes(animes, out);
    return out;
  }

  static void collectAnimes(JSONArray animes, List<Hit> out) {
    if (animes == null) return;
    for (int i = 0; i < animes.length() && out.size() < 80; i++) {
      JSONObject a = animes.optJSONObject(i);
      if (a == null) continue;
      long animeId = a.optLong("animeId");
      String title = a.optString("animeTitle", a.optString("title"));
      JSONArray episodes = a.optJSONArray("episodes");
      if (episodes == null || episodes.length() == 0) {
        if (animeId > 0) out.add(new Hit(0, animeId, title, "", 0));
        continue;
      }
      for (int j = 0; j < episodes.length() && out.size() < 80; j++) {
        JSONObject e = episodes.optJSONObject(j);
        if (e == null) continue;
        long id = e.optLong("episodeId");
        if (id <= 0) continue;
        out.add(
            new Hit(
                id, animeId, title, e.optString("episodeTitle", e.optString("title")), 0));
      }
    }
  }

  static List<Hit> animeHits(JSONObject json) {
    ArrayList<Hit> out = new ArrayList<>();
    if (json == null) return out;
    JSONObject bangumi = json.optJSONObject("bangumi");
    if (bangumi == null) bangumi = json.optJSONObject("anime");
    if (bangumi == null) bangumi = json;
    JSONArray episodes = bangumi.optJSONArray("episodes");
    long animeId = bangumi.optLong("animeId");
    String title = bangumi.optString("animeTitle");
    if (episodes == null) return out;
    for (int i = 0; i < episodes.length() && out.size() < 200; i++) {
      JSONObject e = episodes.optJSONObject(i);
      if (e == null) continue;
      long id = e.optLong("episodeId");
      if (id <= 0) continue;
      out.add(new Hit(id, animeId, title, e.optString("episodeTitle"), 0));
    }
    return out;
  }

  static List<Hit> matchHits(JSONObject json) {
    ArrayList<Hit> out = new ArrayList<>();
    if (json == null || !json.optBoolean("isMatched", json.optJSONArray("matches") != null))
      return out;
    JSONArray matches = json.optJSONArray("matches");
    if (matches == null) return out;
    for (int i = 0; i < matches.length() && out.size() < 20; i++) {
      JSONObject m = matches.optJSONObject(i);
      if (m == null) continue;
      long id = m.optLong("episodeId");
      if (id <= 0) continue;
      out.add(
          new Hit(
              id,
              m.optLong("animeId"),
              m.optString("animeTitle"),
              m.optString("episodeTitle"),
              m.optInt("shift")));
    }
    return out;
  }

  static Hit autoPick(List<Hit> hits, int episode) {
    ArrayList<Hit> ready = new ArrayList<>();
    for (Hit h : hits) if (h.episodeId > 0) ready.add(h);
    if (ready.isEmpty()) return null;
    if (ready.size() == 1) return ready.get(0);
    if (episode <= 0) return null;
    Hit found = null;
    for (Hit h : ready) {
      if (!sameEpisode(h.episodeTitle, episode)) continue;
      if (found != null) return null;
      found = h;
    }
    return found;
  }

  static boolean sameEpisode(String title, int episode) {
    if (episode <= 0 || title == null) return false;
    FusionPlaybackRules.Episode parsed = FusionPlaybackRules.episode(title, "");
    if (parsed.number == episode) return true;
    return title.matches("(?s).*(?<!\\d)0*" + episode + "(?!\\d).*");
  }

  static long loneAnime(List<Hit> hits) {
    long id = 0;
    for (Hit h : hits) {
      if (h.animeId <= 0) continue;
      if (id == 0) id = h.animeId;
      else if (id != h.animeId) return 0;
    }
    return id;
  }

  static final class Cue {
    final long timeMs;
    final int mode;
    final int color;
    final String text;

    Cue(long timeMs, int mode, int color, String text) {
      this.timeMs = timeMs;
      this.mode = mode;
      this.color = color;
      this.text = text == null ? "" : text;
    }
  }

  static List<Cue> comments(JSONObject json, int shiftSec) {
    ArrayList<Cue> out = new ArrayList<>();
    if (json == null) return out;
    JSONArray list = json.optJSONArray("comments");
    if (list == null) return out;
    long shift = shiftSec * 1000L;
    for (int i = 0; i < list.length() && out.size() < 4000; i++) {
      JSONObject c = list.optJSONObject(i);
      if (c == null) continue;
      Cue cue = comment(c.optString("p"), c.optString("m"), shift);
      if (cue != null) out.add(cue);
    }
    out.sort((a, b) -> Long.compare(a.timeMs, b.timeMs));
    return out;
  }

  static Cue comment(String p, String text, long shiftMs) {
    String[] row =
        com.guocheng.mediapocket.dandanplay.DanDanPlayRules.comment(p, text, shiftMs);
    if (row == null || row.length < 5 || !"1".equals(row[0])) return null;
    try {
      return new Cue(
          Long.parseLong(row[1]), Integer.parseInt(row[2]), Integer.parseInt(row[3]), row[4]);
    } catch (Exception e) {
      return null;
    }
  }

  static String fileName(String url, String title) {
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.fileName(url, title);
  }

  static String failure(JSONObject json, int status) {
    String errorMessage = "";
    String error = "";
    boolean success = true;
    if (json != null) {
      errorMessage = json.optString("errorMessage", "");
      error = json.optString("error", "");
      success = json.optBoolean("success", true);
    }
    return com.guocheng.mediapocket.dandanplay.DanDanPlayRules.failure(
        errorMessage, error, success, status);
  }
}
