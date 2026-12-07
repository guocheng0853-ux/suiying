package com.guocheng.mediapocket.torrentepisode;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Portable TorrentProviders.episode: does a torrent title name exactly this season and episode. */
public final class TorrentEpisodeRules {
  private TorrentEpisodeRules() {}

  public static boolean episode(String title, int season, int episode) {
    Matcher m = Pattern.compile("(?i)(?<![A-Za-z0-9])(?:S(\\d{1,2})E(\\d{1,3})|(\\d{1,2})x(\\d{1,3}))(?![A-Za-z0-9])").matcher(title);
    if (!m.find()) return false;
    int s = Integer.parseInt(m.group(1) == null ? m.group(3) : m.group(1)), e = Integer.parseInt(m.group(2) == null ? m.group(4) : m.group(2));
    String rest = title.substring(m.end());
    if (rest.matches("(?is)^(?:[ ._-]*(?:E\\d|S\\d|\\d{1,2}x\\d)|[-+]\\d).*")) return false;
    return s == season && e == episode && !m.find();
  }
}
