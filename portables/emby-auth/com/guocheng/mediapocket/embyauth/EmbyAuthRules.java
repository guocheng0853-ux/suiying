package com.guocheng.mediapocket.embyauth;

import java.util.Locale;

/**
 * Portable EmbyApi.authAttempt (flat String[] result; no AuthAttempt / JSONObject).
 * Result: {@code {client, "0"|"1", error}} — empty error means null.
 */
public final class EmbyAuthRules {
  public static final String CLIENT = "MediaPocket";
  public static final String OFFICIAL_CLIENT = "Emby";
  public static final String CLIENT_ERROR = "EMBY_CLIENT ";

  private EmbyAuthRules() {}

  private static String clean(String v) {
    return v == null ? "" : v.replace("\"", "").replace("\r", "").replace("\n", "").replace(",", "").trim();
  }

  private static boolean clientRejected(int code, String body) {
    if (code != 403) return false;
    String text = body == null ? "" : body.trim();
    if (text.isEmpty() || text.startsWith("{") || text.startsWith("[")) return false;
    return text.contains("客户端") || text.toLowerCase(Locale.ROOT).contains("client");
  }

  private static String nextClient(String current) {
    String name = clean(current);
    if (name.isEmpty()) name = CLIENT;
    return OFFICIAL_CLIENT.equals(name) ? "" : OFFICIAL_CLIENT;
  }

  private static String[] result(String client, boolean retry, String error) {
    return new String[] {client, retry ? "1" : "0", error == null ? "" : error};
  }

  public static String[] authAttempt(String client, int code, String body, boolean alreadyRetried) {
    if (body == null) body = "";
    String name = clean(client);
    if (name.isEmpty()) name = CLIENT;
    if (code >= 200 && code < 300) return result(name, false, null);
    if (code == 401) return result(name, false, "HTTP 401");
    if (!alreadyRetried && clientRejected(code, body)) {
      String next = nextClient(name);
      if (!next.isEmpty()) return result(next, true, null);
    }
    if (clientRejected(code, body)) {
      return result(name, false, CLIENT_ERROR + body);
    }
    return result(name, false, "HTTP " + code);
  }
}
