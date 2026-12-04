package com.guocheng.mediapocket.episodesource;

import java.util.List;
import org.json.JSONObject;

/** EpisodeSourceRules for the APK via {@link rustanything.EpisodeSourceRsNative} (ADR-010). */
public final class EpisodeSourceRules {
  private EpisodeSourceRules() {}

  public static final int LIMIT = 40;

  public static String key(JSONObject s) {
    if (s == null) return "";
    return rustanything.EpisodeSourceRsNative.call_key(
        s.optString("infoHash"),
        s.optInt("fileIdx", -1),
        s.optString("url"),
        s.optString("externalUrl"));
  }

  public static int windowX(int screenW, int panelW, int edge) {
    return rustanything.EpisodeSourceRsNative.call_windowX(screenW, panelW, edge);
  }

  public static String detail(List<String> tags, String addon) {
    String[] arr = tags == null ? new String[0] : tags.toArray(new String[0]);
    return rustanything.EpisodeSourceRsNative.call_detail(arr, addon);
  }
}
