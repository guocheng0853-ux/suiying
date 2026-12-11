package com.guocheng.mediapocket.magnetpack;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Portable MagnetFiles.packLikely: pack-like magnet name, or ≥2 episodes sharing one infoHash. */
public final class MagnetPackRules {
  private MagnetPackRules() {}

  static final Pattern PACK =
      Pattern.compile(
          "(?i)(\\bS\\d{1,2}\\b(?!\\s*E\\d)|\\bS\\d{1,2}(?:[-~]S?\\d{1,2})\\b|\\bcomplete\\b|\\bseason\\s*\\d+\\b(?!.*\\bE\\d)|全集|合集|全\\s*\\d+\\s*集|\\d+\\s*[-~～]\\s*\\d+\\s*集|第\\s*\\d+\\s*[-~～]\\s*\\d+\\s*集)");

  /** Hex BTIv1 in `xt=urn:btih:` (covers the detail-url cases MagnetFiles ships). */
  static final Pattern BTIH_HEX =
      Pattern.compile("(?i)(?:^|[?&])xt(?:\\.[0-9]+)?=urn:btih:([0-9a-f]{40})");

  public static boolean packName(String magnetName) {
    return PACK.matcher(magnetName).find();
  }

  /**
   * Detail half of MagnetFiles.packLikely: {@code vod_play_url} has ≥2 episodes whose magnet
   * hash equals {@code infoHash} (ignore case).
   */
  public static boolean sharedHash(String infoHash, String vodPlayUrl) {
    if (infoHash == null || infoHash.isEmpty() || vodPlayUrl == null) return false;
    int same = 0;
    for (String group : vodPlayUrl.split("\\$\\$\\$", -1)) {
      for (String item : group.split("#", -1)) {
        String[] ep = item.split("\\$", 2);
        if (ep.length < 2) continue;
        String h = btihHex(ep[1]);
        if (h != null && infoHash.equalsIgnoreCase(h) && ++same >= 2) return true;
      }
    }
    return false;
  }

  static String btihHex(String raw) {
    if (raw == null) return null;
    Matcher m = BTIH_HEX.matcher(raw.trim());
    if (!m.find()) return null;
    return m.group(1).toLowerCase(Locale.ROOT);
  }
}
