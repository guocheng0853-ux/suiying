package com.guocheng.mediapocket.embylabel;

import java.util.Locale;

/**
 * Portable EmbyApi label helpers (rating / line / libraryTypeOk / conflict).
 * JSONObject / AggregateRules / Throwable unwrap stay in EmbyApi.
 */
public final class EmbyLabelRules {
  private EmbyLabelRules() {}

  /** {@code hasValue} means CommunityRating is present and not JSON null. */
  public static String rating(boolean hasValue, double value) {
    if (!hasValue || value <= 0) return "";
    return String.format(Locale.ROOT, "%.1f", value);
  }

  public static String line(
      String type,
      int season,
      int episode,
      String title,
      String series,
      long playbackPositionTicks) {
    if (type == null) type = "";
    if (title == null) title = "";
    if (series == null) series = "";
    if ("Episode".equals(type)) {
      String ep = season > 0 && episode > 0 ? "S" + season + "E" + episode : "";
      if (!ep.isEmpty() && !title.isEmpty()) return ep + " · " + title;
      if (!ep.isEmpty()) return ep;
      if (!series.isEmpty()) return series;
    }
    if (playbackPositionTicks > 0) return "续播";
    return "";
  }

  /**
   * CollectionType allowlist after {@code blockedLibrary} is false.
   * Empty type is allowed; anime/doc text checks stay in the facade.
   */
  public static boolean libraryTypeOk(String type) {
    if (type == null || type.isEmpty()) return true;
    return type.equals("movies")
        || type.equals("tvshows")
        || type.equals("homevideos")
        || type.equals("boxsets")
        || type.equals("folders")
        || type.equals("mixed");
  }

  public static boolean conflict(String message) {
    if (message == null) message = "";
    return message.startsWith("HTTP 409");
  }
}
