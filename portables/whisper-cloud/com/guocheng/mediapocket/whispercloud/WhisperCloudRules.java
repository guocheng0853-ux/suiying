package com.guocheng.mediapocket.whispercloud;

import java.util.Locale;

/**
 * Portable remainder of WhisperClient.unreachableFromCloud.
 * The host string is {@code java.net.URI.getHost()}; null means the URI had no host
 * (the caller already treats a thrown URI as unreachable).
 */
public final class WhisperCloudRules {
  private WhisperCloudRules() {}

  public static boolean unreachableHost(String host) {
    if (host == null) return true;
    String h = host.toLowerCase(Locale.ROOT);
    if (h.startsWith("[") && h.endsWith("]")) h = h.substring(1, h.length() - 1);
    if (h.equals("localhost")
        || h.endsWith(".local")
        || h.equals("::1")
        || h.startsWith("fe80:")
        || h.startsWith("fc")
        || h.startsWith("fd")) return true;
    String[] p = h.split("\\.");
    if (p.length != 4) return false;
    int[] n = new int[4];
    for (int i = 0; i < 4; i++) {
      if (!p[i].matches("[0-9]{1,3}")) return false;
      n[i] = Integer.parseInt(p[i]);
    }
    return n[0] == 127
        || n[0] == 10
        || n[0] == 0
        || (n[0] == 192 && n[1] == 168)
        || (n[0] == 172 && n[1] >= 16 && n[1] <= 31)
        || (n[0] == 169 && n[1] == 254)
        || (n[0] == 100 && n[1] >= 64 && n[1] <= 127);
  }
}
