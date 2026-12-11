package com.guocheng.mediapocket.embytext;

import java.net.URLEncoder;
import java.util.Locale;

/**
 * Portable EmbyApi string / tick helpers (no JSONObject, no URI server join).
 * Constants match {@code EmbyApi}.
 */
public final class EmbyTextRules {
  public static final String CLIENT = "MediaPocket";
  public static final String OFFICIAL_CLIENT = "Emby";
  public static final String CLIENT_ERROR = "EMBY_CLIENT ";
  public static final long TICKS_PER_MS = 10000L;
  public static final long PLAYED_TAIL_TICKS = 30L * 10000000L;

  private EmbyTextRules() {}

  public static String clean(String v) {
    return v == null ? "" : v.replace("\"", "").replace("\r", "").replace("\n", "").replace(",", "").trim();
  }

  public static boolean clientRejected(int code, String body) {
    if (code != 403) return false;
    String text = body == null ? "" : body.trim();
    if (text.isEmpty() || text.startsWith("{") || text.startsWith("[")) return false;
    return text.contains("客户端") || text.toLowerCase(Locale.ROOT).contains("client");
  }

  public static String nextClient(String current) {
    String name = clean(current);
    if (name.isEmpty()) name = CLIENT;
    return OFFICIAL_CLIENT.equals(name) ? "" : OFFICIAL_CLIENT;
  }

  public static String clientNotice(String raw) {
    String text = raw == null ? "" : raw.replace('\r', ' ').replace('\n', ' ').trim();
    text =
        text.replaceAll("(?i)access[_ ]?token[=:]\\S+", "")
            .replaceAll("\\b[0-9a-fA-F]{20,}\\b", "…")
            .trim();
    boolean named = text.contains("客户端") || text.toLowerCase(Locale.ROOT).contains("client");
    if (text.isEmpty() || !named || text.length() > 80 || text.indexOf('<') >= 0 || text.indexOf('{') >= 0) {
      return "服务器不允许这个客户端";
    }
    return text;
  }

  public static String loginPassword(boolean editing, String typed, String saved) {
    String pw = typed == null ? "" : typed;
    if (editing && pw.isEmpty()) return saved == null ? "" : saved;
    return pw;
  }

  public static String passwordHint(boolean editing) {
    return editing ? "密码（留空则不修改）" : "密码（没有可留空）";
  }

  public static String serverHint() {
    return "服务器地址，含 http:// 或 https://，端口可省略";
  }

  public static String enc(String s) {
    try {
      return URLEncoder.encode(s == null ? "" : s, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  public static String withKey(String url, String token) {
    if (url == null || url.isEmpty() || token == null || token.isEmpty()) return url == null ? "" : url;
    if (url.toLowerCase(Locale.ROOT).contains("api_key=")) return url;
    return url + (url.contains("?") ? "&" : "?") + "api_key=" + enc(token);
  }

  public static int roundUp100(int px) {
    if (px <= 0) return 100;
    int m = px % 100;
    return m == 0 ? px : px + (100 - m);
  }

  public static long msToTicks(long ms) {
    if (ms <= 0) return 0L;
    if (ms > Long.MAX_VALUE / TICKS_PER_MS) return Long.MAX_VALUE;
    return ms * TICKS_PER_MS;
  }

  public static long ticksToMs(long ticks) {
    if (ticks <= 0) return 0L;
    return ticks / TICKS_PER_MS;
  }

  public static boolean played(long positionTicks, long runtimeTicks) {
    if (positionTicks <= 0 || runtimeTicks <= 0) return false;
    if (runtimeTicks - positionTicks <= PLAYED_TAIL_TICKS) return true;
    return positionTicks * 100L >= runtimeTicks * 90L;
  }

  public static String progressKey(String session, boolean paused, long positionTicks) {
    return (session == null ? "" : session) + "|" + paused + "|" + Math.max(0L, positionTicks);
  }

  public static boolean sameProgress(String previous, String next) {
    return next != null && next.equals(previous);
  }

  public static boolean staticUrl(String url) {
    return url != null && url.toLowerCase(Locale.ROOT).contains("static=true");
  }

  public static String subtitleExt(String codec) {
    String c = codec == null ? "" : codec.toLowerCase(Locale.ROOT);
    if (c.contains("ass") || c.equals("ssa")) return "ass";
    if (c.contains("vtt")) return "vtt";
    return "srt";
  }
}
