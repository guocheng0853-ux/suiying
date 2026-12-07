package com.guocheng.mediapocket.torrentboostmagnet;

/** TorrentBoostMagnetRules for the APK via {@link rustanything.TorrentboostmagnetRsNative} (ADR-010). */
public final class TorrentBoostMagnetRules {
  private TorrentBoostMagnetRules() {}

  public static String magnet(boolean enabled, String uri) {
    return rustanything.TorrentboostmagnetRsNative.call_magnet(enabled, uri == null ? "" : uri);
  }
}
