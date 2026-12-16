package com.guocheng.mediapocket;

import org.json.*;

/**
 * 首页海报：竖图判断、底部渐隐、影视仓文案。不依赖 View。
 * 可移植子集走 {@link com.guocheng.mediapocket.homehero.HomeHeroRules}（JNI）。
 */
final class HomeHeroRules {
  static final int STOPS = com.guocheng.mediapocket.homehero.HomeHeroRules.STOPS;
  static final float FADE = com.guocheng.mediapocket.homehero.HomeHeroRules.FADE;

  static boolean tvboxHero(JSONObject m) {
    return m != null && m.has("fusion.site");
  }

  static boolean portraitHero(JSONObject m) {
    if (m == null) return false;
    return com.guocheng.mediapocket.homehero.HomeHeroRules.portraitHero(
        tvboxHero(m), m.optString("poster", ""), m.optString("background", ""));
  }

  static String backdropOf(JSONObject m) {
    if (m == null) return "";
    if (!m.optString("fusion.landscape").isEmpty()) return m.optString("fusion.landscape");
    return com.guocheng.mediapocket.homehero.HomeHeroRules.backdropOf(
        m.optString("background", ""), m.optString("poster", ""));
  }

  static String posterOf(JSONObject m) {
    if (m == null) return "";
    return com.guocheng.mediapocket.homehero.HomeHeroRules.posterOf(
        m.optString("poster", ""), m.optString("background", ""));
  }

  static int underlap(int heroHeight) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.underlap(heroHeight);
  }

  static int captionFadeEnd(int height, int captionTop) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.captionFadeEnd(height, captionTop);
  }

  static int posterWidth(int screenWidth) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.posterWidth(screenWidth);
  }

  static int posterHeight(int posterWidth) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.posterHeight(posterWidth);
  }

  static int[] blendStops(int pageColor, boolean strongScrim) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.blendStops(pageColor, strongScrim);
  }

  static int[] fadeMask() {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.fadeMask();
  }

  static float[] fadeMaskPositions() {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.fadeMaskPositions();
  }

  static int ink(int alpha, int rgb) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.ink(alpha, rgb);
  }

  static int alpha(int color) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.alpha(color);
  }

  static int channel(int color, int shift) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.channel(color, shift);
  }

  static int sampleAlpha(int[] colors, float[] positions, float t) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.sampleAlpha(colors, positions, t);
  }

  static int over(int src, int dst) {
    return com.guocheng.mediapocket.homehero.HomeHeroRules.over(src, dst);
  }
}
