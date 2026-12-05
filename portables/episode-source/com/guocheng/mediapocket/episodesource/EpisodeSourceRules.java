package com.guocheng.mediapocket.episodesource;

import java.util.Locale;

/**
 * EpisodeSourceRules bridgeable subset. order stays in app (SourceCardRules/StremioStreams).
 */
public final class EpisodeSourceRules {
  private EpisodeSourceRules() {}

  public static final int LIMIT = 40;

  /** Flattened key from infoHash/fileIdx/url/externalUrl. */
  public static String key(String infoHash, int fileIdx, String url, String externalUrl) {
    String h = infoHash == null ? "" : infoHash;
    if (!h.isEmpty()) return "bt:" + h.toLowerCase(Locale.ROOT) + ":" + fileIdx;
    String u = url == null ? "" : url;
    if (!u.isEmpty()) return "url:" + u;
    return "ext:" + (externalUrl == null ? "" : externalUrl);
  }

  public static int windowX(int screenW, int panelW, int edge) {
    if (screenW <= 0 || panelW <= 0) return edge;
    int side = edge + panelW + edge;
    return screenW - side - panelW >= edge ? side : edge;
  }

  public static String detail(String[] tags, String addon) {
    StringBuilder b = new StringBuilder();
    if (tags != null) {
      for (String t : tags) {
        if (t == null || t.isEmpty()) continue;
        if (b.length() > 0) b.append(" · ");
        b.append(t);
      }
    }
    String n = addon == null ? "" : addon.replace('\n', ' ').trim();
    if (!n.isEmpty()) {
      if (b.length() > 0) b.append(" · ");
      b.append(n);
    }
    return b.toString();
  }
}
