package com.guocheng.mediapocket.sha256hex;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/** Portable TvPosterImages.hash / CacheFiles.hash: the SHA-256 of the UTF-8 text as lowercase hex. */
public final class Sha256HexRules {
  private Sha256HexRules() {}

  public static String hex(String s) {
    try {
      byte[] bytes = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
      StringBuilder out = new StringBuilder();
      for (byte b : bytes) out.append(String.format(Locale.ROOT, "%02x", b & 255));
      return out.toString();
    } catch (Exception e) {
      return Integer.toHexString(s.hashCode());
    }
  }
}
