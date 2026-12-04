package com.guocheng.mediapocket.marketinstall;

import java.net.URI;

/** Portable for rust-anything. */
public final class MarketInstallRules {
  private MarketInstallRules() {}

  public static String manifest(String value) {
    if (value == null) return null;
    try {
      String url = value.replaceFirst("(?i)^stremio://", "https://");
      URI u = URI.create(url);
      String scheme = u.getScheme();
      return ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))
              && u.getHost() != null
              && u.getRawUserInfo() == null
              && u.getRawQuery() == null
              && u.getPath() != null
              && u.getPath().endsWith("/manifest.json")
          ? url
          : null;
    } catch (Exception e) {
      return null;
    }
  }
}
