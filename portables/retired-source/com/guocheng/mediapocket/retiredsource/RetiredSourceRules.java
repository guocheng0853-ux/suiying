package com.guocheng.mediapocket.retiredsource;

import java.util.Arrays;

/** RetiredSourceRules bridgeable subset. clean/profiles (JSON) stay in app. */
public final class RetiredSourceRules {
  private RetiredSourceRules() {}

  public static boolean site(String key) {
    return Arrays.asList("mp_public_ruyi", "mp_public_sony", "mp_public_360", "mp_public_ffzy")
        .contains(key);
  }

  public static boolean profile(String url) {
    return Arrays.asList(
            "https://raw.githubusercontent.com/qist/tvbox/master/fty.json",
            "http://home.jundie.top:81/top98.json",
            "https://tvbox-public.gaoops.top/")
        .contains(url);
  }

  public static boolean cacheKey(String key) {
    if (key == null) return false;
    boolean blob =
        key.startsWith("fusion.home:")
            || key.startsWith("fusion.catalog.")
            || key.startsWith("cinema.catalog.");
    if (!blob) return false;
    return key.contains("mp_public_")
        || key.contains("home.jundie.top:81/top98.json")
        || key.contains("tvbox-public.gaoops.top")
        || key.contains("raw.githubusercontent.com/qist/tvbox/master/fty.json");
  }
}
