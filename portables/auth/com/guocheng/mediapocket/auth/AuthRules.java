package com.guocheng.mediapocket.auth;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Portable CatVod Auth helpers (no OkHttp Request / UUID cnonce). {@code basic} uses JDK Base64
 * NO_WRAP (= Android {@code Base64.NO_WRAP}).
 */
public final class AuthRules {
  private AuthRules() {}

  public static String basic(String userInfo) {
    if (userInfo == null) userInfo = "";
    if (!userInfo.contains(":")) userInfo += ":";
    return "Basic "
        + Base64.getEncoder().encodeToString(userInfo.getBytes(StandardCharsets.UTF_8));
  }

  public static String selectQop(String qop) {
    if (qop == null || qop.isEmpty()) return "";
    for (String option : qop.split(",")) {
      if ("auth".equalsIgnoreCase(option.trim())) return "auth";
    }
    return "";
  }

  /**
   * CatVod {@code Auth.digestUri} without OkHttp: {@code path} plus optional {@code ?query}.
   * Pass empty {@code query} when the request has no encoded query (host maps null → "").
   */
  public static String digestUri(String path, String query) {
    if (path == null) path = "";
    if (query == null || query.isEmpty()) return path;
    return path + "?" + query;
  }

  /** CatVod {@code Auth.newCnonce} formatting: strip dashes from a UUID string. */
  public static String formatCnonce(String uuid) {
    if (uuid == null) return "";
    return uuid.replace("-", "");
  }

  public static String digestResponse(
      String ha1, String ha2, String nonce, String nc, String cnonce, String qop) {
    if (ha1 == null) ha1 = "";
    if (ha2 == null) ha2 = "";
    if (nonce == null) nonce = "";
    if (nc == null) nc = "";
    if (cnonce == null) cnonce = "";
    if (qop == null) qop = "";
    return qop.isEmpty()
        ? md5(ha1 + ":" + nonce + ":" + ha2)
        : md5(ha1 + ":" + nonce + ":" + nc + ":" + cnonce + ":" + qop + ":" + ha2);
  }

  public static String buildHeader(
      String username,
      String realm,
      String nonce,
      String uri,
      String nc,
      String cnonce,
      String qop,
      String response,
      String opaque) {
    if (username == null) username = "";
    if (realm == null) realm = "";
    if (nonce == null) nonce = "";
    if (uri == null) uri = "";
    if (nc == null) nc = "";
    if (cnonce == null) cnonce = "";
    if (qop == null) qop = "";
    if (response == null) response = "";
    List<String> fields = new ArrayList<>();
    fields.add("username=\"" + username + "\"");
    fields.add("realm=\"" + realm + "\"");
    fields.add("nonce=\"" + nonce + "\"");
    fields.add("uri=\"" + uri + "\"");
    boolean hasQop = !qop.isEmpty();
    if (hasQop) fields.add("cnonce=\"" + cnonce + "\"");
    if (hasQop) fields.add("nc=" + nc);
    if (hasQop) fields.add("qop=" + qop);
    fields.add("response=\"" + response + "\"");
    if (opaque != null) fields.add("opaque=\"" + opaque + "\"");
    return "Digest " + String.join(", ", fields);
  }

  private static String md5(String value) {
    try {
      java.security.MessageDigest d = java.security.MessageDigest.getInstance("MD5");
      byte[] bytes = d.digest(value.getBytes(StandardCharsets.UTF_8));
      char[] hex = "0123456789abcdef".toCharArray();
      char[] result = new char[bytes.length * 2];
      for (int i = 0; i < bytes.length; i++) {
        int v = bytes[i] & 0xff;
        result[i * 2] = hex[v >>> 4];
        result[i * 2 + 1] = hex[v & 0x0f];
      }
      return new String(result);
    } catch (java.security.NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
