package com.guocheng.mediapocket.sniff;

import java.util.regex.Pattern;

/** SniffRules bridgeable subset (JSON helpers stay in app). Portable for rust-anything. */
public final class SniffRules {
  private SniffRules() {}

  public static final Pattern MEDIA =
      Pattern.compile(
          "^https?://((?!https?://).){8,}?\\.(m3u8|mp4|mkv|flv|m4a|mp3|aac|webm)(\\?.*)?$|^https?://((?!https?://).)*?(video/tos|obj/tos)/.*",
          Pattern.CASE_INSENSITIVE);
  public static final Pattern NOISE =
      Pattern.compile(
          "(?i)\\.(js|css|png|jpe?g|gif|webp|ico|svg|woff2?|ttf)(\\?|$)|[?&](url|v|vid)=https?%3A|[?&](url|v)=https?://|/(ad|ads|adv|advert|guanggao)/|googlesyndication|doubleclick|cnzz|umeng|hm\\.baidu");

  public static boolean isMedia(String url) {
    return url != null && url.length() < 4096 && !NOISE.matcher(url).find() && MEDIA.matcher(url).matches();
  }

  public static String parserTarget(String parser, String page) {
    return parser + page;
  }
}
