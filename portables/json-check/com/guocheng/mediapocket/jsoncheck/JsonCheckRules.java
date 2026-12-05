package com.guocheng.mediapocket.jsoncheck;

/**
 * Portable CatVod {@code Json.isObj} / {@code isArray} without org.json on the record
 * classpath: brace/bracket + quote-aware scan matching the common success/fail cases
 * {@code new JSONObject}/{@code new JSONArray} accept or reject.
 */
public final class JsonCheckRules {
  private JsonCheckRules() {}

  public static boolean isObj(String text) {
    return looksLike(text, '{', '}');
  }

  public static boolean isArray(String text) {
    return looksLike(text, '[', ']');
  }

  private static boolean looksLike(String text, char open, char close) {
    if (text == null || text.isEmpty()) return false;
    int n = text.length();
    int i = 0;
    while (i < n && isJsonWs(text.charAt(i))) i++;
    if (i >= n || text.charAt(i) != open) return false;
    int depth = 0;
    boolean inString = false;
    boolean escape = false;
    for (; i < n; i++) {
      char c = text.charAt(i);
      if (inString) {
        if (escape) {
          escape = false;
        } else if (c == '\\') {
          escape = true;
        } else if (c == '"') {
          inString = false;
        }
        continue;
      }
      if (c == '"') {
        inString = true;
        continue;
      }
      if (c == open) depth++;
      else if (c == close) {
        depth--;
        if (depth == 0) {
          int j = i + 1;
          while (j < n && isJsonWs(text.charAt(j))) j++;
          return j == n;
        }
        if (depth < 0) return false;
      }
    }
    return false;
  }

  private static boolean isJsonWs(char c) {
    return c == ' ' || c == '\t' || c == '\n' || c == '\r';
  }
}
