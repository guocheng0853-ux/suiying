package com.guocheng.mediapocket.spideremptysearch;

/** Portable TvSpiderDispatch.emptySearch: true when a site search result carries no items. */
public final class SpiderEmptySearchRules {
  private SpiderEmptySearchRules() {}

  public static boolean emptySearch(String value) {
    return value == null
        || value.trim().isEmpty()
        || value.replaceAll("\\s+", "").equals("{}")
        || value.matches("(?s).*\"list\"\\s*:\\s*\\[\\s*\\].*");
  }
}
