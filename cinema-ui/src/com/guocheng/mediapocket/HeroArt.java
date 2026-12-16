package com.guocheng.mediapocket;

import java.util.LinkedHashSet;
import org.json.JSONObject;

/** Hero-only selection. Never replace the catalog poster or its cache entry. */
final class HeroArt {
  static String[] sources(JSONObject item, JSONObject matched) {
    LinkedHashSet<String> urls = new LinkedHashSet<>();
    String poster = item.optString("poster").trim();
    String background = item.optString("background").trim();
    add(urls, item.optString("fusion.landscape"));
    if (!background.equals(poster)) add(urls, background);
    if (matched != null) {
      String scene = matched.optString("background").trim();
      if (!scene.equals(matched.optString("poster").trim())) add(urls, scene);
    }
    add(urls, poster);
    add(urls, item.optString("emby.seriesPoster"));
    return urls.toArray(new String[0]);
  }

  private static void add(LinkedHashSet<String> urls, String raw) {
    String value = raw.trim();
    if (!value.isEmpty() && !"null".equalsIgnoreCase(value)) urls.add(value);
  }

  // 取景焦点：竖版 key art 眼睛在上 1/3，越宽越偏上但设 0.30 下限，
  // 防止超宽视口把人物裁到只剩海报底部宣传字；横版剧照固定偏中上 0.38 保人物。
  static float verticalBias(float sourceAspect, float viewportAspect) {
    if (viewportAspect <= sourceAspect) return .5f; // 视口比图还宽 → 图全可见，居中
    if (sourceAspect >= 1f) return .38f;            // 横版 → 偏中上，保人物
    float spread = Math.min(1f, (viewportAspect - sourceAspect) / .9f);
    return Math.max(.30f, .5f - .38f * spread);     // 竖版 → 越宽越偏上，下限 0.30
  }
}
