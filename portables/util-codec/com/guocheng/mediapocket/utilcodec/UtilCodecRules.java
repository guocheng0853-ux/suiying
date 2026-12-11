package com.guocheng.mediapocket.utilcodec;

import java.util.Base64;

/** Portable: Base64 / Hex / 子串 / 正则匹配工具（纯字符串/字节，不依赖 Android）。 */
public final class UtilCodecRules {
  private UtilCodecRules() {}

  private static final Base64.Encoder ENC = Base64.getEncoder();
  private static final Base64.Decoder DEC = Base64.getDecoder();
  private static final int URL_SAFE = Base64.URL_SAFE | Base64.NO_WRAP;

  public static String base64(String s) {
    if (s == null) return null;
    return ENC.encodeToString(s.getBytes());
  }

  public static String base64UrlSafe(String s) {
    if (s == null) return null;
    return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes());
  }

  public static String base64(byte[] bytes) {
    if (bytes == null) return null;
    return ENC.encodeToString(bytes);
  }

  public static byte[] decode(String s) {
    if (s == null) return null;
    try {
      return DEC.decode(s);
    } catch (IllegalArgumentException e) {
      return new byte[0];
    }
  }

  public static byte[] decodeUrlSafe(String s) {
    if (s == null) return null;
    try {
      return Base64.getUrlDecoder().decode(s);
    } catch (IllegalArgumentException e) {
      return new byte[0];
    }
  }

  public static byte[] hex2byte(String s) {
    if (s == null || s.length() % 2 != 0) return new byte[0];
    byte[] out = new byte[s.length() / 2];
    for (int i = 0; i < out.length; i++) {
      int hi = Character.digit(s.charAt(2 * i), 16);
      int lo = Character.digit(s.charAt(2 * i + 1), 16);
      if (hi < 0 || lo < 0) return new byte[0];
      out[i] = (byte) ((hi << 4) | lo);
    }
    return out;
  }

  public static boolean containOrMatch(String text, String regex) {
    if (text == null || regex == null) return false;
    return text.contains(regex) || text.matches(regex);
  }

  public static String substring(String text) {
    if (text == null) return null;
    int i = text.indexOf("://");
    return i >= 0 ? text.substring(i + 3) : text;
  }

  public static String substring(String text, int num) {
    if (text == null) return null;
    return text.length() > num ? text.substring(0, num) : text;
  }
}
