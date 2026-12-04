package com.guocheng.mediapocket.aggregate;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AggregateRules bridgeable subset — string/regex/time helpers. JSON merge/resume/hero stay in app.
 * Java Pattern \\d is ASCII [0-9]; \\s without UNICODE_CHARACTER_CLASS is [ \\t\\n\\x0B\\f\\r].
 */
public final class AggregateRules {
  private AggregateRules() {}

  public static final String EMBY = "emby", TVBOX = "tvbox", STREMIO = "stremio";
  public static final String[][] ROWS = {
    {"fresh", "最近更新", "movie"},
    {"movie", "电影", "movie"},
    {"series", "剧集", "series"},
    {"anime", "动漫", "series"},
    {"doc", "纪录片", "movie"}
  };
  public static final String[] FETCH_ROWS = {"movie", "series", "anime", "doc", "fresh"};
  public static final String[] BLOCKED = {
    "music", "books", "photos", "musicvideos", "livetv", "playlists", "audiobooks"
  };
  public static final long FRESH_MS = 6 * 60 * 60 * 1000L;

  static final Pattern WS = Pattern.compile("[ \\t\\n\\x0B\\f\\r]");
  static final Pattern CAT_FRESH = Pattern.compile(".*(每日更新|今日更新|最近更新|最新).*");
  static final Pattern CAT_ANIME =
      Pattern.compile(".*(动漫|动画|番剧|国漫|日漫|anime|animation).*", Pattern.CASE_INSENSITIVE);
  static final Pattern CAT_DOC =
      Pattern.compile(".*(纪录|记录片|documentary).*", Pattern.CASE_INSENSITIVE);
  static final Pattern CAT_SERIES =
      Pattern.compile(".*(电视剧|连续剧|剧集|国产剧|美剧|韩剧|日剧|港剧|台剧).*");
  static final Pattern CAT_MOVIE = Pattern.compile(".*(电影|影片).*");
  static final Pattern ANIME_TEXT =
      Pattern.compile("动漫|动画|番剧|国漫|日漫|anime|animation", Pattern.CASE_INSENSITIVE);
  static final Pattern DOC_TEXT =
      Pattern.compile("纪录|记录片|documentary", Pattern.CASE_INSENSITIVE);
  static final Pattern SEASON_CN = Pattern.compile("第\\s*[一二三四五六七八九十0-9]+\\s*季");
  static final Pattern SEASON_EN = Pattern.compile("\\bseason\\s*[0-9]+\\b", Pattern.CASE_INSENSITIVE);
  static final Pattern YEAR_PAREN = Pattern.compile("[（(]\\s*(19|20)[0-9][0-9]\\s*[）)]");
  static final Pattern PUNCT =
      Pattern.compile("[ \\t\\n\\x0B\\f\\r\\p{Punct}·：，。！？、“”‘’《》【】（）—…]");
  static final Pattern YEAR = Pattern.compile("(19|20)[0-9][0-9]");
  static final Pattern PART_CN = Pattern.compile("第\\s*([0-9一二三四五六七八九十]+)\\s*部");
  static final Pattern PART_EN =
      Pattern.compile("\\bpart\\s*(ii|iii|iv|two|three|four|[2-9])\\b", Pattern.CASE_INSENSITIVE);
  static final Pattern ROMAN = Pattern.compile("\\b(ii|iii|iv)\\b", Pattern.CASE_INSENSITIVE);
  static final Pattern TRAIL_DIGIT = Pattern.compile("(?:^|[^0-9])([2-9])$");
  static final Pattern EPISODE_SUFFIX =
      Pattern.compile("\\s*·\\s*第\\s*[0-9一二三四五六七八九十]+\\s*[集话回].*$");
  static final Pattern STAMP =
      Pattern.compile(
          "((19|20)[0-9][0-9])-([0-9][0-9])-([0-9][0-9])(?:[T ]([0-9][0-9]):([0-9][0-9])(?::([0-9][0-9]))?)?");

  public static String source(boolean hasEmbyServer, boolean hasFusionSite) {
    if (hasEmbyServer) return EMBY;
    if (hasFusionSite) return TVBOX;
    return STREMIO;
  }

  public static String label(String source) {
    return EMBY.equals(source) ? "EMBY" : TVBOX.equals(source) ? "影视仓" : "Stremio";
  }

  public static boolean animeText(String s) {
    return s != null && ANIME_TEXT.matcher(s).find();
  }

  public static boolean docText(String s) {
    return s != null && DOC_TEXT.matcher(s).find();
  }

  public static boolean blockedLibrary(String type, String name) {
    String t = type == null ? "" : type.toLowerCase(Locale.ROOT);
    for (String b : BLOCKED) if (b.equals(t)) return true;
    return false;
  }

  public static String rowForCategory(String name) {
    String n = name == null ? "" : WS.matcher(name).replaceAll("");
    if (CAT_ANIME.matcher(n).matches()) return "anime";
    if (CAT_DOC.matcher(n).matches()) return "doc";
    boolean series = CAT_SERIES.matcher(n).matches(), movie = CAT_MOVIE.matcher(n).matches();
    if (series && !movie) return "series";
    if (movie) return "movie";
    if (series) return "series";
    if (CAT_FRESH.matcher(n).matches()) return "fresh";
    return "";
  }

  public static String rowForEmby(
      String cardType, String genresBlob, String libraryName, String collectionType) {
    if (blockedLibrary(collectionType, libraryName)) return "";
    String blob = (collectionType == null ? "" : collectionType) + " " + (libraryName == null ? "" : libraryName);
    if (animeText(blob)) return "anime";
    if (docText(blob)) return "doc";
    if (animeText(genresBlob)) return "anime";
    if (docText(genresBlob)) return "doc";
    if (cardType == null) return "";
    return "series".equals(cardType) ? "series" : "movie";
  }

  public static String key(String name) {
    if (name == null) return "";
    String s = name.toLowerCase(Locale.ROOT);
    s = SEASON_CN.matcher(s).replaceAll("");
    s = SEASON_EN.matcher(s).replaceAll("");
    s = YEAR_PAREN.matcher(s).replaceAll("");
    return PUNCT.matcher(s).replaceAll("");
  }

  public static String stripSequel(String name) {
    String s = fold(name);
    s = PART_CN.matcher(s).replaceAll(" ");
    s =
        s.replace("上部", " ")
            .replace("下部", " ")
            .replace("续集", " ")
            .replace("续篇", " ")
            .replace("续作", " ")
            .replace("前传", " ")
            .replace("后传", " ");
    s = PART_EN.matcher(s).replaceAll(" ");
    s = ROMAN.matcher(s).replaceAll(" ");
    s = s.replaceAll("(?<![0-9])[2-9](?![0-9])\\s*$", " ");
    return s;
  }

  public static String sequelTag(String name) {
    String s = fold(name).toLowerCase(Locale.ROOT);
    s = SEASON_CN.matcher(s).replaceAll(" ");
    s = SEASON_EN.matcher(s).replaceAll(" ");
    Matcher part = PART_CN.matcher(s);
    if (part.find()) return "n" + cnNum(part.group(1));
    if (s.contains("上部")) return "up";
    if (s.contains("下部")) return "down";
    if (s.contains("续集") || s.contains("续篇") || s.contains("续作")) return "seq";
    if (s.contains("前传")) return "pre";
    if (s.contains("后传")) return "post";
    Matcher en = PART_EN.matcher(s);
    if (en.find()) return "n" + enNum(en.group(1));
    Matcher rom = ROMAN.matcher(s);
    if (rom.find()) return "n" + enNum(rom.group(1));
    String compact = PUNCT.matcher(s).replaceAll("");
    Matcher trail = TRAIL_DIGIT.matcher(compact);
    if (trail.find()) return "n" + trail.group(1);
    return "";
  }

  public static String fold(String name) {
    if (name == null) return "";
    StringBuilder b = new StringBuilder(name.length());
    for (int i = 0; i < name.length(); i++) {
      char c = name.charAt(i);
      if (c >= '０' && c <= '９') c = (char) ('0' + (c - '０'));
      b.append(c);
    }
    return b.toString().replace("Ⅱ", " II ").replace("Ⅲ", " III ").replace("Ⅳ", " IV ");
  }

  public static int cnNum(String s) {
    if (s == null || s.isEmpty()) return 0;
    if (s.matches("[0-9]+")) return Integer.parseInt(s);
    String d = "零一二三四五六七八九";
    if (s.equals("十")) return 10;
    int ten = s.indexOf('十');
    if (ten >= 0) {
      int hi = ten == 0 ? 1 : d.indexOf(s.charAt(0));
      int lo = ten == s.length() - 1 ? 0 : d.indexOf(s.charAt(ten + 1));
      if (hi < 0 || lo < 0) return 0;
      return hi * 10 + lo;
    }
    return s.length() == 1 ? Math.max(0, d.indexOf(s.charAt(0))) : 0;
  }

  public static int enNum(String s) {
    if (s == null) return 0;
    String t = s.toLowerCase(Locale.ROOT);
    if (t.matches("[0-9]")) return Integer.parseInt(t);
    if (t.equals("ii") || t.equals("two")) return 2;
    if (t.equals("iii") || t.equals("three")) return 3;
    if (t.equals("iv") || t.equals("four")) return 4;
    return 0;
  }

  public static String resumeTitle(String cardTitle) {
    String t = cardTitle == null ? "" : cardTitle;
    String cut = EPISODE_SUFFIX.matcher(t).replaceAll("").trim();
    return cut.isEmpty() ? t : cut;
  }

  public static int yearOf(String year, String releaseInfo, String embyYear, String name) {
    for (String f : new String[] {year, releaseInfo, embyYear, name}) {
      if (f == null) continue;
      Matcher x = YEAR.matcher(f);
      if (x.find()) return Integer.parseInt(x.group());
    }
    return 0;
  }

  public static boolean sameIdent(
      String keyA, int yearA, String sequelA, String keyB, int yearB, String sequelB) {
    if (keyA == null || keyA.isEmpty() || !keyA.equals(keyB) || !nz(sequelA).equals(nz(sequelB)))
      return false;
    return yearA == 0 || yearB == 0 || Math.abs(yearA - yearB) <= 1;
  }

  public static long epoch(String s) {
    if (s == null) return 0;
    String t = s.trim();
    if (t.isEmpty()) return 0;
    try {
      if (t.matches("(19|20)[0-9][0-9]")) return utc(Integer.parseInt(t), 1, 1, 0, 0, 0);
      Matcher m = STAMP.matcher(t);
      if (!m.find()) return 0;
      return utc(
          Integer.parseInt(m.group(1)),
          Integer.parseInt(m.group(3)),
          Integer.parseInt(m.group(4)),
          m.group(5) == null ? 0 : Integer.parseInt(m.group(5)),
          m.group(6) == null ? 0 : Integer.parseInt(m.group(6)),
          m.group(7) == null ? 0 : Integer.parseInt(m.group(7)));
    } catch (Exception e) {
      return 0;
    }
  }

  public static long utc(int y, int mo, int d, int h, int mi, int se) {
    Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    c.clear();
    c.set(y, mo - 1, d, h, mi, se);
    return c.getTimeInMillis();
  }

  public static boolean almostFinished(long pos, long dur) {
    return pos > 0 && dur > 0 && pos * 10 >= dur * 9;
  }

  public static boolean landscape(String background, String poster) {
    return background != null
        && !background.isEmpty()
        && (poster == null || !background.equals(poster));
  }

  public static String heroKicker(String aggHero, String aggSource, boolean hasEmby, boolean hasFusion) {
    boolean resume = "resume".equals(aggHero);
    String src = aggSource == null || aggSource.isEmpty() ? source(hasEmby, hasFusion) : aggSource;
    return (resume ? "继续观看" : "推荐") + " · " + label(src);
  }

  public static int waitMs(long deadlineNs, long nowNs, int capMs) {
    if (deadlineNs <= 0) return capMs;
    long left = (deadlineNs - nowNs) / 1000000L;
    if (left < 1) return 0;
    return left > capMs ? capMs : (int) left;
  }

  public static boolean stale(long savedAt, long now) {
    return savedAt <= 0 || now - savedAt >= FRESH_MS;
  }

  public static boolean weakerLatest(int oldN, int newN) {
    if (oldN <= 0) return false;
    return newN == 0 || newN * 2 < oldN;
  }

  public static boolean[] embyKeep(int oldN, int newN, boolean failed) {
    if (failed) return new boolean[] {false, oldN > 0};
    boolean keep = weakerLatest(oldN, newN);
    return new boolean[] {!keep, keep};
  }

  private static String nz(String s) {
    return s == null ? "" : s;
  }
}
