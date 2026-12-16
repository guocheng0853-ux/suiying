package com.guocheng.mediapocket;

import java.util.Arrays;
import org.json.JSONObject;

public class HeroArtTest {
  private static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    JSONObject movie = new JSONObject().put("poster", "poster").put("background", "poster");
    JSONObject match = new JSONObject().put("poster", "other").put("background", "scene");
    check(Arrays.equals(HeroArt.sources(movie, match), new String[]{"scene", "poster"}));
    check(movie.getString("poster").equals("poster"));
    movie.put("fusion.landscape", "banner").put("background", "wide").put("emby.seriesPoster", "poster");
    check(Arrays.equals(HeroArt.sources(movie, match), new String[]{"banner","wide","scene","poster"}));
    check(Arrays.equals(HeroArt.sources(movie, null), new String[]{"banner","wide","poster"}));
    check(HeroArt.sources(new JSONObject(), null).length == 0);
    check(HeroArt.verticalBias(1.78f, 2.1f) == .38f);  // 横版偏中上保人物
    check(HeroArt.verticalBias(.67f, .6f) == .5f);     // 视口更宽，图全可见居中
    float tablet = HeroArt.verticalBias(.67f, 2.1f);
    float phone = HeroArt.verticalBias(.67f, .95f);
    check(tablet >= .30f && tablet < .5f && phone >= .30f && phone < .5f);
    System.out.println("PASS: hero priority, deduplication, poster preservation and crop bias");
  }
}
