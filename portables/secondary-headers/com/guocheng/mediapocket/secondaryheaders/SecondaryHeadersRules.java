package com.guocheng.mediapocket.secondaryheaders;

import java.util.Locale;

/**
 * Portable SubtitleAuto.safeSecondaryHeaders key filter (no Map / Android).
 * Returns canonical header name for allowed keys; otherwise empty.
 */
public final class SecondaryHeadersRules {
  private SecondaryHeadersRules() {}

  /** {@code Referer} / {@code User-Agent} or {@code ""} when the key is dropped. */
  public static String canonical(String key) {
    if (key == null) return "";
    String k = key.toLowerCase(Locale.ROOT);
    if (k.equals("referer")) return "Referer";
    if (k.equals("user-agent")) return "User-Agent";
    return "";
  }

  /** Keep non-empty values whose key canonicalizes. */
  public static boolean keep(String key, String value) {
    if (value == null || value.isEmpty()) return false;
    return !canonical(key).isEmpty();
  }
}
