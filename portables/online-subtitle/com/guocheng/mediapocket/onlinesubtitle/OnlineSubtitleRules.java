package com.guocheng.mediapocket.onlinesubtitle;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** OnlineSubtitleRules bridgeable subset. JSON Hit parsers / unwrap stay in app. */
public final class OnlineSubtitleRules {
  private OnlineSubtitleRules() {}

  public static final String ASSRT = "https://api.assrt.net/v1/sub/search";
  public static final String ASSRT_DETAIL = "https://api.assrt.net/v1/sub/detail";
  public static final String OPEN = "https://api.opensubtitles.com/api/v1/subtitles";
  public static final String OPEN_DOWNLOAD = "https://api.opensubtitles.com/api/v1/downloads";
  public static final String XUNLEI = "https://api-shoulei-ssl.xunlei.com/oracle/subtitle";
  public static final String UA = "suiying/0.1.89";

  public static boolean assrtReady(String token) {
    return token != null && !token.trim().isEmpty();
  }

  public static boolean openReady(String key) {
    return key != null && !key.trim().isEmpty();
  }

  public static String missing(String assrt, String open) {
    if (assrtReady(assrt) || openReady(open)) return null;
    return "在线字幕还没有密钥。请到「我的」里填写射手 Token 或 OpenSubtitles API Key。";
  }

  public static String enc(String raw) {
    try {
      return java.net.URLEncoder.encode(raw == null ? "" : raw, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  public static String assrtSearch(String token, String query) {
    return ASSRT + "?token=" + enc(token == null ? "" : token.trim()) + "&q=" + enc(query == null ? "" : query) + "&cnt=20";
  }

  public static String assrtDetail(String token, long id) {
    return ASSRT_DETAIL + "?token=" + enc(token == null ? "" : token.trim()) + "&id=" + id;
  }

  public static String openSearch(String query) {
    return OPEN + "?query=" + enc(query == null ? "" : query) + "&languages=zh-cn,zh,en";
  }

  public static String xunleiSearch(String name) {
    return XUNLEI + "?name=" + enc(name == null ? "" : name);
  }

  public static String joinLangs(String[] a, String sep) {
    if (a == null) return "";
    StringBuilder s = new StringBuilder();
    for (int i = 0; i < a.length; i++) {
      String t = a[i];
      if (t == null || t.isEmpty()) continue;
      if (s.length() > 0) s.append(sep);
      s.append(t);
    }
    return s.toString();
  }

  public static String folder(String title) {
    String s = title == null ? "" : title.trim();
    if (s.isEmpty()) s = "未命名";
    s = s.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").replaceAll("\\s+", " ");
    if (s.length() > 80) s = s.substring(0, 80);
    return s;
  }

  public static String file(String name, byte[] content) {
    String s = name == null ? "" : name.trim();
    int slash = Math.max(s.lastIndexOf('/'), s.lastIndexOf('\\'));
    if (slash >= 0) s = s.substring(slash + 1);
    s = s.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_");
    if (s.isEmpty() || s.equals(".") || s.equals("..")) s = "subtitle";
    if (s.length() > 96) s = s.substring(s.length() - 96);
    String lower = s.toLowerCase(Locale.ROOT);
    if (lower.endsWith(".srt")
        || lower.endsWith(".ass")
        || lower.endsWith(".ssa")
        || lower.endsWith(".vtt")) return s;
    if (lower.endsWith(".zip")) s = s.substring(0, s.length() - 4);
    return s + extOf(content);
  }

  public static String extOf(byte[] b) {
    if (b == null || b.length < 8) return ".srt";
    int s = 0;
    boolean utf16 = false;
    if ((b[0] & 0xFF) == 0xEF && (b[1] & 0xFF) == 0xBB && (b[2] & 0xFF) == 0xBF) s = 3;
    else if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xFE) {
      s = 2;
      utf16 = true;
    } else if ((b[0] & 0xFF) == 0xFE && (b[1] & 0xFF) == 0xFF) {
      s = 2;
      utf16 = true;
    }
    String head;
    if (utf16) {
      StringBuilder p = new StringBuilder();
      for (int i = s; i + 1 < b.length && i < s + 16; i += 2)
        p.append((char) ((b[i] & 0xFF) | ((b[i + 1] & 0xFF) << 8)));
      head = p.toString();
    } else
      head = new String(b, s, Math.min(b.length - s, 16), StandardCharsets.UTF_8);
    String trim = head.trim();
    if (trim.startsWith("[Script Info]")) return ".ass";
    if (trim.startsWith("WEBVTT")) return ".vtt";
    return ".srt";
  }

  public static String osMessage(String raw) {
    if (raw == null || raw.isEmpty()) return "字幕接口返回错误";
    if (raw.contains("cannot consume"))
      return "OpenSubtitles 拒绝了这个 Key：通常是邮箱没验证或账号无下载权限。去 opensubtitles.com 确认邮箱、重新复制 Key 再试";
    if (raw.toLowerCase(Locale.ROOT).contains("rate limit"))
      return "触发了 OpenSubtitles 限流，免费档稍等几分钟再试";
    return raw;
  }

  public static String choice(String source, long id, long fileId) {
    return source + ":" + (fileId > 0 ? fileId : id);
  }
}
