package com.guocheng.mediapocket.catvodutil;

/**
 * Portable slices of CatVod {@code Util}: text helpers (no Android Base64 / Wi-Fi). UTF-16 length
 * matches Java {@code String}. {@code chop} is {@code Util.substring} without overloads.
 */
public final class CatvodUtilRules {
  private CatvodUtilRules() {}

  public static boolean containOrMatch(String text, String regex) {
    try {
      if (text == null || regex == null) return false;
      return text.contains(regex) || text.matches(regex);
    } catch (Exception e) {
      return false;
    }
  }

  /** Drop the last {@code num} UTF-16 units; same as {@code Util.substring(text, num)}. */
  public static String chop(String text, int num) {
    if (text != null && text.length() > num) return text.substring(0, text.length() - num);
    return text;
  }

  public static byte[] hex2byte(String s) {
    if (s == null) s = "";
    byte[] bytes = new byte[s.length() / 2];
    for (int i = 0; i < bytes.length; i++) {
      bytes[i] = Integer.valueOf(s.substring(i * 2, i * 2 + 2), 16).byteValue();
    }
    return bytes;
  }
}
