package com.guocheng.mediapocket.embyreason;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Portable {@code EmbyApi.serverReason}: pick a message from JSON when present, strip HTML/URLs
 * /long tokens, collapse whitespace, UTF-16 truncate to 80. No org.json — top-level string keys
 * only (matches Emby error bodies).
 */
public final class EmbyReasonRules {
  private static final String[] JSON_KEYS = {
    "Message", "message", "error", "Error", "detail", "title"
  };

  private EmbyReasonRules() {}

  public static String serverReason(String body) {
    if (body == null) return "";
    String t = body.trim();
    if (t.isEmpty()) return "";
    if (t.startsWith("{")) {
      for (String k : JSON_KEYS) {
        String v = jsonString(t, k);
        if (!v.isEmpty()) {
          t = v;
          break;
        }
      }
    }
    t =
        t.replaceAll("(?s)<(script|style)[^>]*>.*?</\\1>", " ")
            .replaceAll("<[^>]+>", " ")
            .replaceAll("(?i)https?://\\S+", "[地址]")
            .replaceAll("[A-Za-z0-9_\\-]{24,}", "[已隐藏]")
            .replaceAll("\\s+", " ")
            .trim();
    if (t.startsWith("{") || t.startsWith("[")) return "";
    return t.length() > 80 ? t.substring(0, 80) + "…" : t;
  }

  /** Top-level {@code "key":"value"} with JSON string escapes; empty if missing. */
  static String jsonString(String json, String key) {
    Pattern p =
        Pattern.compile(
            "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    Matcher m = p.matcher(json);
    if (!m.find()) return "";
    return unescapeJson(m.group(1));
  }

  private static String unescapeJson(String s) {
    StringBuilder out = new StringBuilder(s.length());
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c != '\\' || i + 1 >= s.length()) {
        out.append(c);
        continue;
      }
      char n = s.charAt(++i);
      switch (n) {
        case '"':
        case '\\':
        case '/':
          out.append(n);
          break;
        case 'b':
          out.append('\b');
          break;
        case 'f':
          out.append('\f');
          break;
        case 'n':
          out.append('\n');
          break;
        case 'r':
          out.append('\r');
          break;
        case 't':
          out.append('\t');
          break;
        case 'u':
          if (i + 4 < s.length()) {
            try {
              out.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
              i += 4;
            } catch (NumberFormatException e) {
              out.append('u');
            }
          } else {
            out.append('u');
          }
          break;
        default:
          out.append(n);
          break;
      }
    }
    return out.toString();
  }
}
