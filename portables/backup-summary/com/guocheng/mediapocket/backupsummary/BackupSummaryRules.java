package com.guocheng.mediapocket.backupsummary;

/**
 * Flattened BackupRules summary / open-check helpers without org.json.
 *
 * <p>{@code cellArrayLen} accepts the backup cell {@code v} string (usually a JSON array). {@code
 * summary} builds the human-readable restore blurb from already-projected counters.
 */
public final class BackupSummaryRules {
  private BackupSummaryRules() {}

  /** Length of a JSON array string; non-arrays / bad JSON → 0. */
  public static int cellArrayLen(String cellV) {
    if (cellV == null) return 0;
    String t = cellV.trim();
    if (!t.startsWith("[")) return 0;
    try {
      return arrayLen(t);
    } catch (Exception e) {
      return 0;
    }
  }

  /**
   * Empty string means the backup header looks fine; otherwise a Chinese error message matching the
   * app facade.
   */
  public static String openError(String app, boolean hasPrefs, int format, int maxFormat) {
    if (!"suiying".equals(app) || !hasPrefs) return "这不是随影的备份文件";
    if (format > maxFormat) return "备份来自更新的版本，请先升级随影";
    return "";
  }

  public static String summary(
      String version, int keys, int favorites, int history, int embyServers, boolean secrets) {
    StringBuilder b = new StringBuilder();
    b.append("版本 ")
        .append(version == null || version.isEmpty() ? "?" : version)
        .append(" · ")
        .append(keys)
        .append(" 项设置");
    if (embyServers > 0) b.append(" · Emby 服务器 ").append(embyServers).append(" 台");
    if (favorites > 0) b.append(" · 收藏 ").append(favorites);
    if (history > 0) b.append(" · 观看记录 ").append(history);
    b.append(secrets ? " · 含账号与令牌" : " · 不含账号与令牌（恢复后需重新登录 Emby）");
    return b.toString();
  }

  /** Minimal JSON array length (top-level only). */
  private static int arrayLen(String s) {
    int i = 0, n = s.length();
    if (i >= n || s.charAt(i) != '[') throw new IllegalArgumentException();
    i++;
    while (i < n && Character.isWhitespace(s.charAt(i))) i++;
    if (i < n && s.charAt(i) == ']') return 0;
    int count = 0;
    while (i < n) {
      i = skipValue(s, i);
      count++;
      while (i < n && Character.isWhitespace(s.charAt(i))) i++;
      if (i >= n) throw new IllegalArgumentException();
      char c = s.charAt(i++);
      if (c == ']') return count;
      if (c != ',') throw new IllegalArgumentException();
      while (i < n && Character.isWhitespace(s.charAt(i))) i++;
    }
    throw new IllegalArgumentException();
  }

  private static int skipValue(String s, int i) {
    while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
    if (i >= s.length()) throw new IllegalArgumentException();
    char c = s.charAt(i);
    if (c == '"') {
      i++;
      while (i < s.length()) {
        char x = s.charAt(i++);
        if (x == '\\') {
          if (i >= s.length()) throw new IllegalArgumentException();
          i++;
        } else if (x == '"') return i;
      }
      throw new IllegalArgumentException();
    }
    if (c == '{') return skipBalanced(s, i, '{', '}');
    if (c == '[') return skipBalanced(s, i, '[', ']');
    if (c == 't') return expect(s, i, "true");
    if (c == 'f') return expect(s, i, "false");
    if (c == 'n') return expect(s, i, "null");
    // number
    int start = i;
    if (s.charAt(i) == '-') i++;
    while (i < s.length() && (Character.isDigit(s.charAt(i)) || ".eE+-".indexOf(s.charAt(i)) >= 0))
      i++;
    if (i == start || (s.charAt(start) == '-' && i == start + 1)) throw new IllegalArgumentException();
    return i;
  }

  private static int skipBalanced(String s, int i, char open, char close) {
    int depth = 0;
    boolean inStr = false;
    for (; i < s.length(); i++) {
      char c = s.charAt(i);
      if (inStr) {
        if (c == '\\') {
          i++;
          continue;
        }
        if (c == '"') inStr = false;
        continue;
      }
      if (c == '"') {
        inStr = true;
        continue;
      }
      if (c == open) depth++;
      else if (c == close) {
        depth--;
        if (depth == 0) return i + 1;
      }
    }
    throw new IllegalArgumentException();
  }

  private static int expect(String s, int i, String lit) {
    if (!s.startsWith(lit, i)) throw new IllegalArgumentException();
    return i + lit.length();
  }
}
