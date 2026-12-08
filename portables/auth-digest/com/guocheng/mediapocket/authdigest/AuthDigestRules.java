package com.guocheng.mediapocket.authdigest;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/** Portable: Digest Access Authentication (RFC 7616) 计算 response 值。 */
public final class AuthDigestRules {
  private AuthDigestRules() {}

  /** 计算 response = MD5(MD5(username:realm:password):nonce:nc:cnonce:qop:MD5(method:uri)) */
  public static String digest(
      String username, String password, String method, String uri,
      String nonce, String nc, String cnonce, String qop,
      String realm, String opaque, String algorithm) {
    if (username == null || password == null || method == null || uri == null ||
        nonce == null || nc == null || cnonce == null || qop == null ||
        realm == null) {
      return null;
    }
    try {
      String ha1 = md5Hex(username + ":" + realm + ":" + password);
      String ha2 = md5Hex(method + ":" + uri);
      String response = md5Hex(ha1 + ":" + nonce + ":" + nc + ":" + cnonce + ":" + qop + ":" + ha2);
      return response;
    } catch (Exception e) {
      return null;
    }
  }

  private static String md5Hex(String s) {
    try {
      MessageDigest md = MessageDigest.getInstance("MD5");
      byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder(32);
      for (byte b : digest) sb.append(String.format("%02x", b));
      return sb.toString();
    } catch (Exception e) {
      return "";
    }
  }
}
