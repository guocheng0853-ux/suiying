package com.guocheng.mediapocket.posterdetail;

import java.util.*;
import java.util.regex.*;

/**
 * PosterDetailRules bridgeable subset. JSONArray/JSONObject helpers stay in app.
 * episodes returns String[4]: show("1"/"0"), seriesId, seasonId, focusId.
 */
public final class PosterDetailRules {
  private PosterDetailRules() {}

  public static final int WIDE_DP = 720;
  public static final int PAGE_EPISODE = 0, PAGE_SERIES = 1, PAGE_ENRICH = 2;

  public static boolean wide(int widthDp) {
    return widthDp >= WIDE_DP;
  }

  public static int infoColumn(int widthPx, float density) {
    if (widthPx <= 0) return 0;
    float d = density <= 0 ? 1f : density;
    int widthDp = Math.round(widthPx / d);
    if (!wide(widthDp)) return widthPx;
    int cap = Math.round(560 * d), frac = Math.round(widthPx * 0.42f), floor = Math.round(280 * d);
    return Math.max(floor, Math.min(cap, frac));
  }

  public static float spacerFraction(int widthDp, int heightDp) {
    if (wide(widthDp) && heightDp >= 640) return 0.30f;
    if (wide(widthDp)) return 0.22f;
    return 0.16f;
  }

  public static int spacer(int screenPx, int headerPx, int widthPx, float density) {
    float d = density <= 0 ? 1f : density;
    int widthDp = widthPx <= 0 ? 0 : Math.round(widthPx / d),
        heightDp = screenPx <= 0 ? 0 : Math.round(screenPx / d);
    int want = Math.round(Math.max(0, screenPx) * spacerFraction(widthDp, heightDp));
    int min = Math.max(0, headerPx) + Math.round(Math.max(0, screenPx) * 0.02f);
    return Math.max(min, want);
  }

  public static int fusionSpacer(int heightPx, int headerPx, int widthPx, float density) {
    float scale = density > 0 ? density : 1f;
    boolean wideLandscape = wide(Math.round(widthPx / scale)) && widthPx > heightPx;
    float fraction = heightPx < 480 * scale ? 0.26f : wideLandscape ? 0.38f : 0.32f;
    return Math.max(Math.max(0, headerPx) + Math.round(16 * scale), Math.round(heightPx * fraction));
  }

  /** {show, seriesId, seasonId, focusId} where show is "1" or "0". */
  public static String[] episodes(String type, String id, String seriesId, String seasonId) {
    String item = id == null ? "" : id,
        series = seriesId == null ? "" : seriesId,
        season = seasonId == null ? "" : seasonId;
    if ("Series".equals(type)) return new String[] {"1", item, "", ""};
    if ("Season".equals(type))
      return new String[] {!series.isEmpty() ? "1" : "0", series, item, ""};
    if ("Episode".equals(type))
      return new String[] {!series.isEmpty() ? "1" : "0", series, season, item};
    return new String[] {"0", "", "", ""};
  }

  public static int detailPage(
      boolean openedEpisode,
      boolean seriesItemOk,
      boolean seasonsOk,
      int episodeCount,
      int focusAt) {
    if (!openedEpisode) return PAGE_SERIES;
    if (!seriesItemOk || !seasonsOk || episodeCount <= 0 || focusAt < 0) return PAGE_EPISODE;
    return PAGE_ENRICH;
  }

  public static String join(String sep, String[] parts) {
    StringBuilder b = new StringBuilder();
    if (parts == null) return "";
    for (String p : parts) {
      if (p == null) continue;
      String t = p.trim();
      if (t.isEmpty()) continue;
      if (b.length() > 0) b.append(sep);
      b.append(t);
    }
    return b.toString();
  }

  public static String duration(long ticks) {
    if (ticks <= 0) return "";
    long sec = ticks / 10_000_000L;
    if (sec <= 0) return "";
    long h = sec / 3600, m = (sec % 3600) / 60, s = sec % 60;
    if (h > 0) {
      String out = h + "小时";
      if (m > 0) out += m + "分";
      if (s > 0) out += s + "秒";
      return out;
    }
    if (m > 0 && s > 0) return m + "分" + s + "秒";
    if (m > 0) return m + "分钟";
    return s + "秒";
  }

  public static String day(String raw) {
    if (raw == null) return "";
    String s = raw.trim();
    if (s.length() >= 10 && s.charAt(4) == '-' && s.charAt(7) == '-')
      return s.substring(0, 10).replace('-', '/');
    return "";
  }

  public static String episodeMeta(
      int season, int episode, String name, String date, String duration) {
    String code =
        season > 0 && episode > 0
            ? "S" + season + ":E" + episode
            : (episode > 0 ? "E" + episode : "");
    String title = episodeTitle(name, episode);
    String ep = title.isEmpty() ? (episode > 0 ? "第 " + episode + " 集" : "") : title;
    return join("｜", new String[] {code, ep, date, duration});
  }

  public static String episodeTitle(String name, int episode) {
    if (name == null) return "";
    String t = name.trim();
    if (t.isEmpty()) return "";
    if (episode > 0) {
      String n = String.valueOf(episode);
      if (t.matches("第\\s*0*" + n + "\\s*集")) return "";
      if (t.matches("0*" + n)) return "";
      if (t.matches("(?i)S\\d{1,4}\\s*E0*" + n)) return "";
      if (t.matches("(?i)(?:EP|E)\\s*0*" + n)) return "";
    }
    return t;
  }

  public static int fusionEpisodeNumber(String name) {
    if (name == null) return -1;
    String s = name.trim();
    if (s.isEmpty()) return -1;
    Matcher m = Pattern.compile("(?i)S\\d{1,4}\\s*E(\\d{1,5})").matcher(s);
    if (m.find()) return positive(m.group(1));
    m = Pattern.compile("第\\s*(\\d{1,5})\\s*集").matcher(s);
    if (m.find()) return positive(m.group(1));
    m = Pattern.compile("(?i)(?:EP|E)\\s*(\\d{1,5})").matcher(s);
    if (m.find()) return positive(m.group(1));
    if (s.matches("\\d{1,5}")) return positive(s);
    m = Pattern.compile("^(\\d{1,5})\\s*[.、:：\\-].*").matcher(s);
    if (m.find()) return positive(m.group(1));
    return -1;
  }

  public static int positive(String n) {
    try {
      int v = Integer.parseInt(n);
      return v > 0 ? v : -1;
    } catch (Exception e) {
      return -1;
    }
  }

  public static int fusionJump(String[] names, int episode) {
    if (names == null || episode <= 0) return -1;
    for (int i = 0; i < names.length; i++) if (fusionEpisodeNumber(names[i]) == episode) return i;
    if (episode <= names.length) return episode - 1;
    return -1;
  }

  public static String fusionStill(String name, String playUrl, String vodPic) {
    String named = imageIn(name);
    if (!named.isEmpty()) return named;
    if (isImageUrl(playUrl)) return playUrl.trim();
    return vodPic == null ? "" : vodPic.trim();
  }

  public static boolean isImageUrl(String raw) {
    if (raw == null) return false;
    String s = raw.trim().toLowerCase(Locale.ROOT);
    int q = s.indexOf('?');
    if (q >= 0) s = s.substring(0, q);
    int h = s.indexOf('#');
    if (h >= 0) s = s.substring(0, h);
    return s.endsWith(".jpg")
        || s.endsWith(".jpeg")
        || s.endsWith(".png")
        || s.endsWith(".webp")
        || s.endsWith(".gif");
  }

  public static String imageIn(String text) {
    if (text == null || text.isEmpty()) return "";
    Matcher m =
        Pattern.compile("(?i)https?://[^\\s\"']+\\.(?:jpg|jpeg|png|webp|gif)(?:\\?[^\\s\"']*)?")
            .matcher(text);
    return m.find() ? m.group() : "";
  }

  public static String tileLabel(int index, String name) {
    if (index > 0) return index + ". 第 " + index + " 集";
    return name == null || name.trim().isEmpty() ? "剧集" : name.trim();
  }

  public static boolean watchedMs(int pos, int dur) {
    return dur > 0 && pos > 0 && pos * 100L >= dur * 90L;
  }

  public static float barMs(int pos, int dur) {
    if (watchedMs(pos, dur)) return 1f;
    if (pos <= 10000) return 0f;
    if (dur <= 0) return 0.15f;
    return Math.max(0.02f, Math.min(0.99f, pos / (float) dur));
  }

  public static String fileName(String name) {
    if (name == null) return "";
    String t = name.trim();
    int s = Math.max(t.lastIndexOf('/'), t.lastIndexOf('\\'));
    return (s >= 0 ? t.substring(s + 1) : t).trim();
  }

  public static String bytes(long n) {
    if (n <= 0) return "";
    if (n >= 1_000_000_000L) return String.format(Locale.ROOT, "%.1f GB", n / 1_000_000_000d);
    if (n >= 1_000_000L) return String.format(Locale.ROOT, "%.1f MB", n / 1_000_000d);
    if (n >= 1_000L) return String.format(Locale.ROOT, "%.0f KB", n / 1_000d);
    return n + " B";
  }

  public static String bitrate(long bps) {
    if (bps <= 0) return "";
    if (bps >= 1_000_000L) return String.format(Locale.ROOT, "%.1f Mbps", bps / 1_000_000d);
    if (bps >= 1_000L) return String.format(Locale.ROOT, "%.0f Kbps", bps / 1_000d);
    return bps + " bps";
  }

  public static boolean usableFusionTitle(String title) {
    String value = title == null ? "" : title.trim();
    return !value.isEmpty()
        && !Arrays.asList("影片", "电影", "剧集", "影片详情", "未知", "无", "null")
            .contains(value.toLowerCase(Locale.ROOT));
  }

  public static String fusionTitle(String detail, String summary) {
    if (usableFusionTitle(detail)) return detail.trim();
    return usableFusionTitle(summary) ? summary.trim() : "影片详情";
  }

  private static final Set<String> CREDIT_PLACEHOLDERS =
      new HashSet<>(
          Arrays.asList(
              "暂无",
              "未知",
              "未知演员",
              "未知导演",
              "未填写",
              "无",
              "null",
              "n/a",
              "美国",
              "中国",
              "中国大陆",
              "中国香港",
              "中国台湾",
              "大陆",
              "香港",
              "台湾",
              "日本",
              "韩国",
              "英国",
              "法国",
              "德国",
              "印度",
              "泰国",
              "欧美",
              "内地"));

  public static String fusionPeople(String raw, String area) {
    Set<String> regions = new HashSet<>(Arrays.asList(names(area)));
    StringJoiner people = new StringJoiner("、");
    for (String name : names(raw)) {
      if (!regions.contains(name)
          && !CREDIT_PLACEHOLDERS.contains(name.toLowerCase(Locale.ROOT))
          && name.matches(".*[\\p{L}].*")) people.add(name);
    }
    return people.toString();
  }

  public static String[] names(String raw) {
    if (raw == null) return new String[0];
    ArrayList<String> out = new ArrayList<>();
    for (String bit : raw.split("[,，、/|]")) {
      String t = bit.trim();
      if (t.isEmpty() || out.contains(t)) continue;
      out.add(t);
      if (out.size() == 20) break;
    }
    return out.toArray(new String[0]);
  }

  public static String fusionMeta(String episode, String year, String remarks) {
    return join("｜", new String[] {episode, year, remarks});
  }

  public static String trimZeros(String n) {
    int dot = n.indexOf('.');
    if (dot < 0) return n;
    int end = n.length();
    while (end > dot + 1 && n.charAt(end - 1) == '0') end--;
    if (n.charAt(end - 1) == '.') end--;
    return n.substring(0, end);
  }
}
