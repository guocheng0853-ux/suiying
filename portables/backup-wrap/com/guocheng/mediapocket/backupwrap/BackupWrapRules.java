package com.guocheng.mediapocket.backupwrap;

import java.util.Base64;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Backup JSON encoding and seal/unseal helpers without org.json or Android.
 * Portable subset of the Java facade in cinema-ui/src/com/guocheng/mediapocket/BackupRules.java.
 * JSON is handled as strings; the portable provides JSON-safe string construction.
 */
public final class BackupWrapRules {
  private BackupWrapRules() {}

  public static final String APP = "suiying";
  public static final int FORMAT = 1;
  public static final int KDF_ITER = 210000;

  // --- JSON string helpers ---

  /** Escape a string for JSON (matching Java's JSONObject.put string escaping). */
  public static String jsonEscape(String s) {
    if (s == null) return "null";
    StringBuilder b = new StringBuilder();
    b.append('"');
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      switch (c) {
        case '"':
        case '\\':
          b.append('\\').append(c);
          break;
        case '\b':
          b.append("\\b");
          break;
        case '\f':
          b.append("\\f");
          break;
        case '\n':
          b.append("\\n");
          break;
        case '\r':
          b.append("\\r");
          break;
        case '\t':
          b.append("\\t");
          break;
        default:
          if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
          else b.append(c);
      }
    }
    b.append('"');
    return b.toString();
  }

  /** Build a JSON object from key-value pairs (keys already escaped, values JSON-encoded). */
  public static String jsonObject(String... kv) {
    if (kv.length % 2 != 0) throw new IllegalArgumentException("kv pairs");
    StringBuilder b = new StringBuilder();
    b.append('{');
    for (int i = 0; i < kv.length; i += 2) {
      if (i > 0) b.append(',');
      b.append(kv[i]).append(':').append(kv[i + 1]);
    }
    b.append('}');
    return b.toString();
  }

  /** Build a JSON array from elements (already JSON-encoded). */
  public static String jsonArray(String... elements) {
    StringBuilder b = new StringBuilder();
    b.append('[');
    for (int i = 0; i < elements.length; i++) {
      if (i > 0) b.append(',');
      b.append(elements[i]);
    }
    b.append(']');
    return b.toString();
  }

  /** JSON encode a primitive value: string (escaped), number, boolean, or null. */
  public static String jsonValue(Object v) {
    if (v == null) return "null";
    if (v instanceof String) return jsonEscape((String) v);
    if (v instanceof Number) return v.toString();
    if (v instanceof Boolean) return v.toString();
    return jsonEscape(v.toString());
  }

  /** Encode a SharedPreferences-like map into the backup cell format.
   * Input: parallel arrays of keys and JSON-string values (already encoded by caller).
   * Output: JSON object with keys sorted (TreeMap order). */
  public static String encode(String[] keys, String[] values, boolean withSecrets,
                              String[] secretKeys, String[] secretFields) {
    if (keys == null || values == null || keys.length != values.length) return "{}";
    // Sort keys (TreeMap behavior)
    String[] sortedKeys = keys.clone();
    String[] sortedValues = values.clone();
    for (int i = 0; i < sortedKeys.length - 1; i++) {
      for (int j = i + 1; j < sortedKeys.length; j++) {
        if (sortedKeys[i].compareTo(sortedKeys[j]) > 0) {
          String tk = sortedKeys[i]; sortedKeys[i] = sortedKeys[j]; sortedKeys[j] = tk;
          String tv = sortedValues[i]; sortedValues[i] = sortedValues[j]; sortedValues[j] = tv;
        }
      }
    }
    StringBuilder b = new StringBuilder();
    b.append('{');
    boolean first = true;
    for (int i = 0; i < sortedKeys.length; i++) {
      String k = sortedKeys[i];
      String v = sortedValues[i];
      if (k == null || v == null) continue;
      // skip check
      if (skip(k)) continue;
      // secretKey check
      boolean isSecretKey = false;
      if (secretKeys != null) {
        for (String sk : secretKeys) if (k.startsWith(sk)) { isSecretKey = true; break; }
      }
      // keyDirty check (scrubText changes it)
      String scrubbed = scrubText(k);
      boolean keyDirty = !k.equals(scrubbed);
      if (!includeKey(withSecrets, isSecretKey, keyDirty)) continue;
      if (!first) b.append(',');
      first = false;
      // value is already JSON string (e.g. "s":"hello" -> "\"s\":\"hello\"")
      b.append(jsonEscape(k)).append(':').append(v);
    }
    b.append('}');
    return b.toString();
  }

  /** Reuse skip from BackupRules (duplicated for portability). */
  public static boolean skip(String key) {
    if (key == null) return true;
    String[] SKIP_PREFIXES = {
      "fusion.catalog", "fusion.home:", "cinema.catalog.", "cinema.meta.",
      "home.hero", "hero.", "cinema.hero", "emby.deviceId", "update.", "followup.lastRun"
    };
    for (String p : SKIP_PREFIXES) if (key.startsWith(p)) return true;
    return false;
  }

  /** Reuse includeKey from BackupEncodeRules. */
  public static boolean includeKey(boolean withSecrets, boolean secretKey, boolean keyDirty) {
    if (withSecrets) return true;
    return !(secretKey || keyDirty);
  }

  /** Reuse secretKey from BackupRules (duplicated for portability). */
  public static boolean secretKey(String key) {
    if (key == null) return false;
    String[] SECRET_FIELDS = {
      "token", "accesstoken", "password", "passwd", "secret", "apikey", "api_key", "cookie", "authorization"
    };
    String k = key.toLowerCase(Locale.ROOT).replace("-", "").replace("_", "");
    for (String s : SECRET_FIELDS) {
      String n = s.replace("_", "");
      if (k.endsWith(n) || k.contains(n + ".")) return true;
    }
    return k.contains("token") || k.contains("password") || k.endsWith("key");
  }

  /** Reuse secretField from BackupJsonRules. */
  public static boolean secretField(String k) {
    if (k == null) return false;
    String[] SECRET_FIELDS = {
      "token", "accesstoken", "password", "passwd", "secret", "apikey", "api_key", "cookie", "authorization"
    };
    String n = k.toLowerCase(Locale.ROOT).replace("_", "");
    for (String s : SECRET_FIELDS) if (n.equals(s.replace("_", ""))) return true;
    return false;
  }

  /** Reuse scrubText from BackupRules (duplicated for portability). */
  public static String scrubText(String s) {
    if (s == null || s.indexOf("://") < 0) return s;
    Pattern URL_IN_TEXT = Pattern.compile("https?://[^\\s\"'<>\\\\)]+");
    Pattern USERINFO = Pattern.compile("(?i)^(https?://)(?:[^/@\\s]+(?::[^/@\\s]*)?@)");
    Matcher m = URL_IN_TEXT.matcher(s);
    StringBuffer b = new StringBuffer();
    while (m.find()) m.appendReplacement(b, Matcher.quoteReplacement(scrubUrl(m.group())));
    m.appendTail(b);
    return b.toString();
  }

  private static String scrubUrl(String url) {
    return scrubPath(scrubQuery(Pattern.compile("(?i)^(https?://)(?:[^/@\\s]+(?::[^/@\\s]*)?@)").matcher(url).replaceFirst("$1")));
  }

  private static String scrubQuery(String url) {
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

  private static boolean secretParam(String name) {
    String n = name.toLowerCase(Locale.ROOT).replace("_", "");
    return n.equals("token") || n.equals("apikey") || n.equals("accesstoken")
        || n.equals("authtoken") || n.equals("password") || n.equals("passwd")
        || n.equals("pwd") || n.equals("secret") || n.equals("cookie")
        || n.equals("authorization") || n.equals("key");
  }

  private static String scrubPath(String url) {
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

  private static boolean mixedToken(String seg) {
    if (seg == null || !seg.matches("[A-Za-z0-9_\\-]{12,128}")) return false;
    boolean d = false, l = false;
    for (int i = 0; i < seg.length(); i++) {
      char c = seg.charAt(i);
      if (Character.isDigit(c)) d = true;
      else if (Character.isLetter(c)) l = true;
    }
    return d && l;
  }

  private static boolean dropSegment(String seg, String prev, String next) {
    if (seg == null || !seg.matches("[A-Za-z0-9_\\-]{8,128}")) return false;
    if (next != null && (next.equalsIgnoreCase("tvbox") || next.equalsIgnoreCase("manifest.json"))) return true;
    if (prev != null && (prev.equalsIgnoreCase("d") || prev.equalsIgnoreCase("download") || prev.equalsIgnoreCase("dav") || prev.equalsIgnoreCase("token")) && mixedToken(seg)) return true;
    return (next == null || next.isEmpty()) && (prev == null || prev.isEmpty()) && mixedToken(seg);
  }

  /** Scrub URL by removing userinfo and sensitive query params/path segments. */
  public static String scrubUrl(String url) {
    if (url == null) return null;
    Pattern USERINFO = Pattern.compile("(?i)^(https?://)(?:[^/@\\s]+(?::[^/@\\s]*)?@)");
    return scrubPath(scrubQuery(USERINFO.matcher(url).replaceFirst("$1")));
  }

  // --- wrap: build the root backup JSON ---

  /** Build the root backup JSON object. */
  public static String wrap(String version, long created, boolean withSecrets, String prefsJson) {
    StringBuilder b = new StringBuilder();
    b.append('{');
    b.append(jsonEscape("app")).append(':').append(jsonEscape(APP)).append(',');
    b.append(jsonEscape("format")).append(':').append(FORMAT).append(',');
    b.append(jsonEscape("version")).append(':').append(jsonEscape(version == null ? "" : version)).append(',');
    b.append(jsonEscape("created")).append(':').append(created).append(',');
    b.append(jsonEscape("secrets")).append(':').append(withSecrets).append(',');
    b.append(jsonEscape("prefs")).append(':').append(prefsJson == null ? "{}" : prefsJson);
    b.append('}');
    return b.toString();
  }

  // --- seal/unseal JSON handling ---

  /** Check if backup text looks sealed (has "sealed":true). */
  public static boolean sealed(String text) {
    if (text == null) return false;
    try {
      // Simple check for "sealed":true
      return text.contains("\"sealed\":true");
    } catch (Exception e) {
      return false;
    }
  }

  /** Build the sealed backup JSON from encrypted data (Base64). */
  public static String sealJson(String b64Salt, String b64Iv, String b64Data, int iter) {
    StringBuilder b = new StringBuilder();
    b.append('{');
    b.append(jsonEscape("app")).append(':').append(jsonEscape(APP)).append(',');
    b.append(jsonEscape("format")).append(':').append(FORMAT).append(',');
    b.append(jsonEscape("sealed")).append(':').append("true").append(',');
    b.append(jsonEscape("iter")).append(':').append(iter).append(',');
    b.append(jsonEscape("salt")).append(':').append(jsonEscape(b64Salt)).append(',');
    b.append(jsonEscape("iv")).append(':').append(jsonEscape(b64Iv)).append(',');
    b.append(jsonEscape("data")).append(':').append(jsonEscape(b64Data));
    b.append('}');
    return b.toString();
  }

  /** Parse sealed JSON and extract Base64 fields. Returns array: [salt, iv, data, iter] or null on failure. */
  public static String[] parseSealedJson(String text) {
    if (text == null) return null;
    String[] out = new String[4];
    // Extract salt
    int i = text.indexOf("\"salt\"");
    if (i < 0) return null;
    i = text.indexOf(':', i);
    if (i < 0) return null;
    i = text.indexOf('"', i);
    if (i < 0) return null;
    int j = text.indexOf('"', i + 1);
    if (j < 0) return null;
    out[0] = text.substring(i + 1, j);
    // Extract iv
    i = text.indexOf("\"iv\"");
    if (i < 0) return null;
    i = text.indexOf(':', i);
    if (i < 0) return null;
    i = text.indexOf('"', i);
    if (i < 0) return null;
    j = text.indexOf('"', i + 1);
    if (j < 0) return null;
    out[1] = text.substring(i + 1, j);
    // Extract data
    i = text.indexOf("\"data\"");
    if (i < 0) return null;
    i = text.indexOf(':', i);
    if (i < 0) return null;
    i = text.indexOf('"', i);
    if (i < 0) return null;
    j = text.indexOf('"', i + 1);
    if (j < 0) return null;
    out[2] = text.substring(i + 1, j);
    // Extract iter
    i = text.indexOf("\"iter\"");
    if (i < 0) {
      out[3] = String.valueOf(KDF_ITER);
    } else {
      i = text.indexOf(':', i);
      if (i < 0) return null;
      while (i < text.length() && Character.isWhitespace(text.charAt(i))) i++;
      int start = i;
      while (i < text.length() && Character.isDigit(text.charAt(i))) i++;
      if (i == start) return null;
      out[3] = text.substring(start, i);
    }
    return out;
  }

  // --- password fault checks (from BackupEncodeRules) ---

  public static String sealPasswordFault(String password) {
    if (password == null || password.length() < 4) return "密码至少 4 位";
    return "";
  }

  public static String unsealPasswordFault(String password) {
    if (password == null || password.isEmpty()) return "这份备份已用密码加密，请输入密码";
    return "";
  }

  public static String sealIterFault(int iter) {
    if (iter < 1000 || iter > 2_000_000) return "备份的加密参数无效";
    return "";
  }

  // --- Base64 (matching Java Base64.getEncoder/Decoder) ---

  public static String b64Encode(String s) {
    if (s == null) return null;
    return Base64.getEncoder().encodeToString(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
  }

  public static String b64EncodeBytes(byte[] b) {
    if (b == null) return null;
    return Base64.getEncoder().encodeToString(b);
  }

  public static byte[] b64Decode(String s) {
    if (s == null) return null;
    try {
      return Base64.getDecoder().decode(s);
    } catch (Exception e) {
      return null;
    }
  }

  // --- fileName (from BackupRules) ---

  public static String fileName(String version, long now) {
    java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyyMMdd-HHmm", Locale.ROOT);
    return "随影备份-" + f.format(new java.util.Date(now)) + "-v" + (version == null ? "" : version) + ".json";
  }
}
