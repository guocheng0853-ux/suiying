package com.guocheng.mediapocket.authdigest;

/** AuthDigestRules for the APK via {@link rustanything.AuthdigestRsNative} (ADR-010). */
public final class AuthDigestRules {
  private AuthDigestRules() {}

  public static String digest(
      String username, String password, String method, String uri,
      String nonce, String nc, String cnonce, String qop,
      String realm, String opaque, String algorithm) {
    if (username == null || password == null || method == null || uri == null ||
        nonce == null || nc == null || cnonce == null || qop == null ||
        realm == null) {
      return null;
    }
    return rustanything.AuthdigestRsNative.call_digest(
        username, password, method, uri, nonce, nc, cnonce, qop, realm, opaque, algorithm);
  }
}
