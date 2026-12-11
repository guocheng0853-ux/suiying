package com.guocheng.mediapocket.linkprobeuri;

/**
 * Portable {@code LinkProbe.firstUri}: first non-empty, non-comment line of an m3u(8) body.
 * Returns empty string when none (host maps empty → null).
 */
public final class LinkProbeUriRules {
  private LinkProbeUriRules() {}

  public static String firstUri(String text) {
    if (text == null) return "";
    for (String line : text.split("\r?\n")) {
      String t = line.trim();
      if (!t.isEmpty() && !t.startsWith("#")) return t;
    }
    return "";
  }
}
