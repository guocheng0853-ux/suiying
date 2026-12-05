package com.guocheng.mediapocket.sourcesearch;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SourceSearchRules bridgeable subset. Facade supplies MediaMatchRules.clean/key.
 */
public final class SourceSearchRules {
  private SourceSearchRules() {}

  private static final Pattern YEAR = Pattern.compile("(?:19|20)[0-9]{2}");

  /** After MediaMatchRules.clean(title).replaceAll trailing junk. */
  public static String[] keywordsFromClean(String cleanIn) {
    LinkedHashSet<String> out = new LinkedHashSet<>();
    String clean = cleanIn == null ? "" : cleanIn.replaceAll("[·丨|]+$", "").trim();
    if (!clean.isEmpty()) out.add(clean);
    String base =
        clean.replaceAll("第[0-9一二三四五六七八九十]+季", "").replaceAll("[：:丨|·].*$", "").trim();
    if (!base.isEmpty()) out.add(base);
    if (base.matches(".*[\\u4e00-\\u9fff].*") && base.contains(" ")) {
      String first = base.split("\\s+", 2)[0];
      if (first.length() >= 2) out.add(first);
    }
    ArrayList<String> list = new ArrayList<>(out);
    if (list.size() > 3) return list.subList(0, 3).toArray(new String[0]);
    return list.toArray(new String[0]);
  }

  public static String year(String value) {
    Matcher m = YEAR.matcher(value == null ? "" : value);
    return m.find() ? m.group() : "";
  }

  public static boolean sameFilm(String nameKey, String wantedKey, String release, String wantedYear) {
    String a = year(release), b = year(wantedYear);
    return nameKey.equals(wantedKey) && (a.isEmpty() || b.isEmpty() || a.equals(b));
  }
}
