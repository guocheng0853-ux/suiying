package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** 种子启动策略门面。数值策略走 Rust；backups 仍用本包 SourceCardRules。 */
final class TorrentStartupRules {
  private TorrentStartupRules() {}

  static final long OBSERVE_MS = com.guocheng.mediapocket.torrentstartup.TorrentStartupRules.OBSERVE_MS;
  static final long MIN_WAIT_MS =
      com.guocheng.mediapocket.torrentstartup.TorrentStartupRules.MIN_WAIT_MS;
  static final long MAX_BUFFER = com.guocheng.mediapocket.torrentstartup.TorrentStartupRules.MAX_BUFFER;

  static long requiredRate(long fileBytes, int minutes) {
    return com.guocheng.mediapocket.torrentstartup.TorrentStartupRules.requiredRate(fileBytes, minutes);
  }

  static boolean slow(long rate, long required) {
    return com.guocheng.mediapocket.torrentstartup.TorrentStartupRules.slow(rate, required);
  }

  static boolean switchSource(
      long elapsed, int timeoutSeconds, long slowFor, long rate, long required, long verified) {
    return com.guocheng.mediapocket.torrentstartup.TorrentStartupRules.switchSource(
        elapsed, timeoutSeconds, slowFor, rate, required, verified);
  }

  static boolean direct(JSONObject s) {
    return com.guocheng.mediapocket.torrentstartup.TorrentStartupRules.direct(
        s.has("infoHash"), s.optString("url"));
  }

  static final class Ranked {
    final JSONObject stream;
    final boolean risky, direct;
    final int score;

    Ranked(JSONObject s, String audio) {
      stream = s;
      risky = SourceCardRules.vlcRisky(StreamInfo.parse(s));
      direct = TorrentStartupRules.direct(s);
      score = SourceCardRules.score(s, audio);
    }
  }

  static JSONArray backups(JSONArray all, String audio) {
    List<Ranked> items = new ArrayList<>();
    for (int n = 0; all != null && n < all.length(); n++) {
      JSONObject s = all.optJSONObject(n);
      if (s != null) items.add(new Ranked(s, audio));
    }
    items.sort(
        (a, b) -> {
          int risk = Boolean.compare(a.risky, b.risky);
          if (risk != 0) return risk;
          int d = Boolean.compare(!a.direct, !b.direct);
          if (d != 0) return d;
          return Integer.compare(b.score, a.score);
        });
    JSONArray out = new JSONArray();
    for (Ranked s : items) out.put(s.stream);
    return out;
  }
}
