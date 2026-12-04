package com.guocheng.mediapocket.backup;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * BackupRules bridgeable subset: skip/secret detection and URL scrubbing. JSON encode/decode, seal,
 * and crypto stay in the app facade.
 */
public final class BackupRules {
  private BackupRules() {}

  public static final String APP = "suiying";
  public static final int FORMAT = 1;
  public static final String[] SKIP_PREFIXES = {
    "fusion.catalog",
    "fusion.home:",
    "cinema.catalog.",
    "cinema.meta.",
    "home.hero",
    "hero.",
    "cinema.hero",
    "emby.deviceId",
    "update.",
    "followup.lastRun"
  };
  public static final String[] SECRET_FIELDS = {
    "token",
    "accesstoken",
    "password",
    "passwd",
    "secret",
    "apikey",
    "api_key",
    "cookie",
    "authorization"
  };
  public static final Pattern URL_IN_TEXT =
      Pattern.compile("https?://[^\\s\"'<>\\\\)]+");
  public static final Pattern USERINFO =
      Pattern.compile("(?i)^(https?://)(?:[^/@\\s]+(?::[^/@\\s]*)?@)");
  public static final int KDF_ITER = 210000;

  public static boolean skip(String key) {
    if (key == null) return true;
    for (String p : SKIP_PREFIXES) if (key.startsWith(p)) return true;
    return false;
  }

  public static boolean secretKey(String key) {
    if (key == null) return false;
    String k = key.toLowerCase(Locale.ROOT).replace("-", "").replace("_", "");
    for (String s : SECRET_FIELDS) {
      String n = s.replace("_", "");
      if (k.endsWith(n) || k.contains(n + ".")) return true;
    }
    return k.contains("token") || k.contains("password") || k.endsWith("key");
  }

  public static boolean secretField(String k) {
    String n = k.toLowerCase(Locale.ROOT).replace("_", "");
    for (String s : SECRET_FIELDS) if (n.equals(s.replace("_", ""))) return true;
    return false;
  }

  public static boolean secretParam(String name) {
    String n = name.toLowerCase(Locale.ROOT).replace("_", "");
    return n.equals("token")
        || n.equals("apikey")
        || n.equals("accesstoken")
        || n.equals("authtoken")
        || n.equals("password")
        || n.equals("passwd")
        || n.equals("pwd")
        || n.equals("secret")
        || n.equals("cookie")
        || n.equals("authorization")
        || n.equals("key");
  }

  /** Strip credentials, query tokens, and token-like path segments from URLs embedded in text. */
  public static String scrubText(String s) {
    if (s == null || s.indexOf("://") < 0) return s;
    Matcher m = URL_IN_TEXT.matcher(s);
    StringBuffer b = new StringBuffer();
    while (m.find()) m.appendReplacement(b, Matcher.quoteReplacement(scrubUrl(m.group())));
    m.appendTail(b);
    return b.toString();
  }

  public static String scrubUrl(String url) {
    return scrubPath(scrubQuery(USERINFO.matcher(url).replaceFirst("$1")));
  }

  public static String scrubQuery(String url) {
    int q = url.indexOf('?');
    if (q < 0) return url;
    int h = url.indexOf('#', q);
    String query = h < 0 ? url.substring(q + 1) : url.substring(q + 1, h);
    String hash = h < 0 ? "" : url.substring(h);
    StringBuilder kept = new StringBuilder();
    for (String p : query.split("&")) {
      if (p.isEmpty()) continue;
      int eq = p.indexOf('=');
      String name = eq < 0 ? p : p.substring(0, eq);
      if (secretParam(name)) continue;
      if (kept.length() > 0) kept.append('&');
      kept.append(p);
    }
    String base = url.substring(0, q);
    return kept.length() == 0 ? base + hash : base + "?" + kept + hash;
  }

  public static boolean mixedToken(String seg) {
    if (seg == null || !seg.matches("[A-Za-z0-9_\\-]{12,128}")) return false;
    boolean d = false, l = false;
    for (int i = 0; i < seg.length(); i++) {
      char c = seg.charAt(i);
      if (Character.isDigit(c)) d = true;
      else if (Character.isLetter(c)) l = true;
    }
    return d && l;
  }

  public static boolean dropSegment(String seg, String prev, String next) {
    if (seg == null || !seg.matches("[A-Za-z0-9_\\-]{8,128}")) return false;
    if (next != null && (next.equalsIgnoreCase("tvbox") || next.equalsIgnoreCase("manifest.json")))
      return true;
    if (prev != null
            && (prev.equalsIgnoreCase("d")
                || prev.equalsIgnoreCase("download")
                || prev.equalsIgnoreCase("dav")
                || prev.equalsIgnoreCase("token"))
            && mixedToken(seg))
      return true;
    return (next == null || next.isEmpty())
        && (prev == null || prev.isEmpty())
        && mixedToken(seg);
  }

  public static String scrubPath(String url) {
    int scheme = url.indexOf("://");
    if (scheme < 0) return url;
    int pathStart = url.indexOf('/', scheme + 3);
    if (pathStart < 0) return url;
    int query = url.indexOf('?', pathStart), hash = url.indexOf('#', pathStart), end = url.length();
    if (query >= 0) end = Math.min(end, query);
    if (hash >= 0 && hash < end) end = hash;
    String[] seg = url.substring(pathStart, end).split("/", -1);
    StringBuilder nb = new StringBuilder();
    for (int i = 0; i < seg.length; i++) {
      if (i > 0) nb.append('/');
      String next = i + 1 < seg.length ? seg[i + 1] : null, prev = i > 0 ? seg[i - 1] : null;
      nb.append(dropSegment(seg[i], prev, next) ? "REDACTED" : seg[i]);
    }
    return url.substring(0, pathStart) + nb + url.substring(end);
  }

  public static String fileName(String version, long now) {
    SimpleDateFormat f = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.ROOT);
    return "随影备份-" + f.format(new Date(now)) + "-v" + version + ".json";
  }
}