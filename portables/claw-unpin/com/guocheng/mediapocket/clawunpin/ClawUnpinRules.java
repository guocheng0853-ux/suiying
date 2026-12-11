package com.guocheng.mediapocket.clawunpin;

import java.net.URI;

/** Portable for rust-anything. */
public final class ClawUnpinRules {
  private ClawUnpinRules() {}

  public static boolean isBundled(String base, String id) {
    if (!"com.torrentclaw.addon".equals(id)) return false;
    try {
      URI u = URI.create(base);
      String p = u.getPath().replaceAll("/+$", "");
      return "torrentclaw.com".equalsIgnoreCase(u.getHost())
          && u.getRawQuery() == null
          && (p.equals("/api/stremio") || p.equals("/api/stremio/manifest.json"));
    } catch (Exception e) {
      return false;
    }
  }
}
