package com.guocheng.mediapocket.backupjson;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Backup JSON helpers without org.json: strip secret fields from embedded JSON strings, merge
 * secret fields on restore, and sealed detection.
 */
public final class BackupJsonRules {
  private BackupJsonRules() {}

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

  public static final Pattern URL_IN_TEXT = Pattern.compile("https?://[^\\s\"'<>\\\\)]+");
  public static final Pattern USERINFO =
      Pattern.compile("(?i)^(https?://)(?:[^/@\\s]+(?::[^/@\\s]*)?@)");

  public static boolean secretField(String k) {
    if (k == null) return false;
    String n = k.toLowerCase(Locale.ROOT).replace("_", "");
    for (String s : SECRET_FIELDS) if (n.equals(s.replace("_", ""))) return true;
    return false;
  }

  private static boolean secretParam(String name) {
    if (name == null) return false;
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

  private static String scrubText(String s) {
    if (s == null || s.indexOf("://") < 0) return s;
    Matcher m = URL_IN_TEXT.matcher(s);
    StringBuffer b = new StringBuffer();
    while (m.find()) m.appendReplacement(b, Matcher.quoteReplacement(scrubUrl(m.group())));
    m.appendTail(b);
    return b.toString();
  }

  private static String scrubUrl(String url) {
    return scrubPath(scrubQuery(USERINFO.matcher(url).replaceFirst("$1")));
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
    if (next != null && (next.equalsIgnoreCase("tvbox") || next.equalsIgnoreCase("manifest.json")))
      return true;
    if (prev != null
        && (prev.equalsIgnoreCase("d")
            || prev.equalsIgnoreCase("download")
            || prev.equalsIgnoreCase("dav")
            || prev.equalsIgnoreCase("token"))
        && mixedToken(seg)) return true;
    return (next == null || next.isEmpty())
        && (prev == null || prev.isEmpty())
        && mixedToken(seg);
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

  /** Value looks like JSON → drop secret fields recursively; otherwise return as-is. */
  public static String stripJson(String s) {
    if (s == null) return null;
    String t = s.trim();
    if (!(t.startsWith("{") || t.startsWith("["))) return s;
    try {
      return stringify(strip(parse(t)));
    } catch (Exception e) {
      return s;
    }
  }

  @SuppressWarnings("unchecked")
  private static Object strip(Object o) {
    if (o instanceof Map) {
      Map<String, Object> in = (Map<String, Object>) o;
      Map<String, Object> out = new LinkedHashMap<>();
      for (Map.Entry<String, Object> e : in.entrySet()) {
        if (secretField(e.getKey())) continue;
        out.put(e.getKey(), strip(e.getValue()));
      }
      return out;
    }
    if (o instanceof List) {
      List<Object> in = (List<Object>) o, out = new ArrayList<>(in.size());
      for (Object v : in) out.add(strip(v));
      return out;
    }
    if (o instanceof String) return scrubText((String) o);
    return o;
  }

  @SuppressWarnings("unchecked")
  public static String mergeSecrets(String incoming, String current) {
    if (incoming == null || current == null) return incoming;
    try {
      String a = incoming.trim(), b = current.trim();
      if (a.startsWith("[") && b.startsWith("[")) {
        List<Object> in = (List<Object>) parse(a);
        List<Object> cur = (List<Object>) parse(b);
        Map<String, Map<String, Object>> byId = new LinkedHashMap<>();
        for (Object item : cur) {
          if (!(item instanceof Map)) continue;
          Map<String, Object> o = (Map<String, Object>) item;
          Object id = o.get("id");
          if (id != null && !String.valueOf(id).isEmpty()) byId.put(String.valueOf(id), o);
        }
        List<Object> out = new ArrayList<>(in.size());
        for (Object v : in) {
          if (v instanceof Map) {
            Map<String, Object> o = (Map<String, Object>) v;
            Object id = o.get("id");
            Map<String, Object> old = id == null ? null : byId.get(String.valueOf(id));
            if (old != null) {
              for (Map.Entry<String, Object> e : old.entrySet()) {
                if (secretField(e.getKey()) && !o.containsKey(e.getKey())) o.put(e.getKey(), e.getValue());
              }
            }
          }
          out.add(v);
        }
        return stringify(out);
      }
      if (a.startsWith("{") && b.startsWith("{")) {
        Map<String, Object> in = (Map<String, Object>) parse(a);
        Map<String, Object> cur = (Map<String, Object>) parse(b);
        for (Map.Entry<String, Object> e : cur.entrySet()) {
          if (secretField(e.getKey()) && !in.containsKey(e.getKey())) in.put(e.getKey(), e.getValue());
        }
        return stringify(in);
      }
    } catch (Exception ignored) {
    }
    return incoming;
  }

  /** Backup root looks sealed. */
  @SuppressWarnings("unchecked")
  public static boolean sealed(String text) {
    if (text == null) return false;
    try {
      Object o = parse(text.trim());
      if (!(o instanceof Map)) return false;
      Object v = ((Map<String, Object>) o).get("sealed");
      return v instanceof Boolean && (Boolean) v;
    } catch (Exception e) {
      return false;
    }
  }

  /* ---- minimal JSON (org.json-compatible enough for backup payloads) ---- */

  private static Object parse(String s) {
    return new Parser(s).parseValue();
  }

  private static String stringify(Object o) {
    StringBuilder b = new StringBuilder();
    write(b, o);
    return b.toString();
  }

  @SuppressWarnings("unchecked")
  private static void write(StringBuilder b, Object o) {
    if (o == null) {
      b.append("null");
    } else if (o instanceof String) {
      writeString(b, (String) o);
    } else if (o instanceof Boolean || o instanceof Long || o instanceof Double) {
      b.append(o);
    } else if (o instanceof Integer) {
      b.append(((Integer) o).intValue());
    } else if (o instanceof Map) {
      b.append('{');
      boolean first = true;
      for (Map.Entry<String, Object> e : ((Map<String, Object>) o).entrySet()) {
        if (!first) b.append(',');
        first = false;
        writeString(b, e.getKey());
        b.append(':');
        write(b, e.getValue());
      }
      b.append('}');
    } else if (o instanceof List) {
      b.append('[');
      boolean first = true;
      for (Object v : (List<Object>) o) {
        if (!first) b.append(',');
        first = false;
        write(b, v);
      }
      b.append(']');
    } else {
      writeString(b, String.valueOf(o));
    }
  }

  private static void writeString(StringBuilder b, String s) {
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
  }

  private static final class Parser {
    final String s;
    int i;

    Parser(String s) {
      this.s = s;
    }

    Object parseValue() {
      skip();
      if (i >= s.length()) throw new IllegalArgumentException("empty");
      char c = s.charAt(i);
      if (c == '{') return parseObject();
      if (c == '[') return parseArray();
      if (c == '"') return parseString();
      if (c == 't') return parseLiteral("true", Boolean.TRUE);
      if (c == 'f') return parseLiteral("false", Boolean.FALSE);
      if (c == 'n') return parseLiteral("null", null);
      return parseNumber();
    }

    Map<String, Object> parseObject() {
      i++; // {
      Map<String, Object> out = new LinkedHashMap<>();
      skip();
      if (i < s.length() && s.charAt(i) == '}') {
        i++;
        return out;
      }
      while (true) {
        skip();
        String key = parseString();
        skip();
        if (i >= s.length() || s.charAt(i) != ':') throw new IllegalArgumentException(":");
        i++;
        out.put(key, parseValue());
        skip();
        if (i >= s.length()) throw new IllegalArgumentException("}");
        char c = s.charAt(i++);
        if (c == '}') return out;
        if (c != ',') throw new IllegalArgumentException(",");
      }
    }

    List<Object> parseArray() {
      i++; // [
      List<Object> out = new ArrayList<>();
      skip();
      if (i < s.length() && s.charAt(i) == ']') {
        i++;
        return out;
      }
      while (true) {
        out.add(parseValue());
        skip();
        if (i >= s.length()) throw new IllegalArgumentException("]");
        char c = s.charAt(i++);
        if (c == ']') return out;
        if (c != ',') throw new IllegalArgumentException(",");
      }
    }

    String parseString() {
      if (s.charAt(i) != '"') throw new IllegalArgumentException("\"");
      i++;
      StringBuilder b = new StringBuilder();
      while (i < s.length()) {
        char c = s.charAt(i++);
        if (c == '"') return b.toString();
        if (c == '\\') {
          if (i >= s.length()) throw new IllegalArgumentException("\\");
          char e = s.charAt(i++);
          switch (e) {
            case '"':
            case '\\':
            case '/':
              b.append(e);
              break;
            case 'b':
              b.append('\b');
              break;
            case 'f':
              b.append('\f');
              break;
            case 'n':
              b.append('\n');
              break;
            case 'r':
              b.append('\r');
              break;
            case 't':
              b.append('\t');
              break;
            case 'u':
              if (i + 4 > s.length()) throw new IllegalArgumentException("\\u");
              b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
              i += 4;
              break;
            default:
              throw new IllegalArgumentException("escape");
          }
        } else {
          b.append(c);
        }
      }
      throw new IllegalArgumentException("unterminated");
    }

    Object parseLiteral(String lit, Object v) {
      if (!s.startsWith(lit, i)) throw new IllegalArgumentException(lit);
      i += lit.length();
      return v;
    }

    Object parseNumber() {
      int start = i;
      if (s.charAt(i) == '-') i++;
      while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
      boolean frac = false;
      if (i < s.length() && s.charAt(i) == '.') {
        frac = true;
        i++;
        while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
      }
      if (i < s.length() && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
        frac = true;
        i++;
        if (i < s.length() && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
        while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
      }
      String n = s.substring(start, i);
      if (frac) return Double.valueOf(n);
      long v = Long.parseLong(n);
      if (v >= Integer.MIN_VALUE && v <= Integer.MAX_VALUE) return (int) v;
      return v;
    }

    void skip() {
      while (i < s.length()) {
        char c = s.charAt(i);
        if (c == ' ' || c == '\n' || c == '\r' || c == '\t') i++;
        else break;
      }
    }
  }
}
