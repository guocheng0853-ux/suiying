package com.guocheng.mediapocket.torrentepisode;

/** TorrentEpisodeRules for the APK via {@link rustanything.TorrentepisodeRsNative} (ADR-010). */
public final class TorrentEpisodeRules {
  private TorrentEpisodeRules() {}

  public static boolean episode(String title, int season, int episode) {
    if (title == null) throw new NullPointerException();
    return rustanything.TorrentepisodeRsNative.call_episode(title, season, episode);
  }
}
