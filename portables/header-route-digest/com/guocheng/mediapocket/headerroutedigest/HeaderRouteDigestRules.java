package com.guocheng.mediapocket.headerroutedigest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/** Portable HeaderRoute.digest: a short stable id (first 10 SHA-256 bytes, lowercase hex) for a header set key. */
public final class HeaderRouteDigestRules {
  private HeaderRouteDigestRules() {}

  public static String digest(String s) {
    try {
      byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
      StringBuilder b = new StringBuilder();
      for (int i = 0; i < 10; i++) b.append(String.format(Locale.ROOT, "%02x", d[i]));
      return b.toString();
    } catch (Exception e) {
      return Integer.toHexString(s.hashCode());
    }
  }
}
