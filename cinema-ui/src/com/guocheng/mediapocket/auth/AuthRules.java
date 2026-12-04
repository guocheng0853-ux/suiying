package com.guocheng.mediapocket.auth;

/** AuthRules for the APK via {@link rustanything.AuthRsNative} (ADR-010). */
public final class AuthRules {
  private AuthRules() {}

  public static String basic(String userInfo) {
    if (userInfo == null) userInfo = "";
    return rustanything.AuthRsNative.call_basic(userInfo);
  }

  public static String selectQop(String qop) {
    if (qop == null) return "";
    return rustanything.AuthRsNative.call_selectQop(qop);
  }

  public static String digestUri(String path, String query) {
    if (path == null) path = "";
    if (query == null) query = "";
    return rustanything.AuthRsNative.call_digestUri(path, query);
  }

  public static String formatCnonce(String uuid) {
    if (uuid == null) uuid = "";
    return rustanything.AuthRsNative.call_formatCnonce(uuid);
  }

  public static String digestResponse(
      String ha1, String ha2, String nonce, String nc, String cnonce, String qop) {
    if (ha1 == null) ha1 = "";
    if (ha2 == null) ha2 = "";
    if (nonce == null) nonce = "";
    if (nc == null) nc = "";
    if (cnonce == null) cnonce = "";
    if (qop == null) qop = "";
    return rustanything.AuthRsNative.call_digestResponse(ha1, ha2, nonce, nc, cnonce, qop);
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
    // Java null opaque omits the field; empty string still emits. Use invoke path via a
    // dedicated empty sentinel: pass "" and strip trailing opaque="" when opaque was null.
    if (opaque == null) {
      String h =
          rustanything.AuthRsNative.call_buildHeader(
              username, realm, nonce, uri, nc, cnonce, qop, response, "");
      if (h.endsWith(", opaque=\"\"")) return h.substring(0, h.length() - ", opaque=\"\"".length());
      return h;
    }
    return rustanything.AuthRsNative.call_buildHeader(
        username, realm, nonce, uri, nc, cnonce, qop, response, opaque);
  }
}
