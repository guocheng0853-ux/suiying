package com.guocheng.mediapocket;

import java.util.List;

/** 源站搜索门面。纯逻辑在 {@link com.guocheng.mediapocket.sourcesearch.SourceSearchRules}。 */
final class SourceSearchRules {
  private SourceSearchRules() {}

  static List<String> keywords(String title) {
    return com.guocheng.mediapocket.sourcesearch.SourceSearchRules.keywords(title);
  }

  static String year(String value) {
    return com.guocheng.mediapocket.sourcesearch.SourceSearchRules.year(value);
  }

  static boolean sameFilm(String name, String release, String wanted, String wantedYear) {
    return com.guocheng.mediapocket.sourcesearch.SourceSearchRules.sameFilm(
        name, release, wanted, wantedYear);
  }
}
