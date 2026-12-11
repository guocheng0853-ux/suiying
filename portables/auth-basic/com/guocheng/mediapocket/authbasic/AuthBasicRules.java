package com.guocheng.mediapocket.authbasic;

import java.util.Base64;

/** Portable: Basic Auth header encoding (RFC 7617). */
public final class AuthBasicRules {
  private AuthBasicRules() {}

  /** "Basic " + base64(user:pass) */
  public static String basic(String userInfo) {
    if (userInfo == null) return null;
    return "Basic " + Base64.getEncoder().encodeToString(userInfo.getBytes());
  }
}
