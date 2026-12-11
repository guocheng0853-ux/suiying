package com.guocheng.mediapocket.homehero;

/** HomeHeroRules for the APK via {@link rustanything.HomeHeroRsNative} (ADR-010). */
public final class HomeHeroRules {
  private HomeHeroRules() {}

  public static final int STOPS = 9;
  public static final float FADE = .36f;

  public static int underlap(int heroHeight) {
    return rustanything.HomeHeroRsNative.call_underlap(heroHeight);
  }

  public static int captionFadeEnd(int height, int captionTop) {
    return rustanything.HomeHeroRsNative.call_captionFadeEnd(height, captionTop);
  }

  public static int posterWidth(int screenWidth) {
    return rustanything.HomeHeroRsNative.call_posterWidth(screenWidth);
  }

  public static int posterHeight(int posterWidth) {
    return rustanything.HomeHeroRsNative.call_posterHeight(posterWidth);
  }

  public static int[] blendStops(int pageColor, boolean strongScrim) {
    return rustanything.HomeHeroRsNative.call_blendStops(pageColor, strongScrim);
  }

  public static int[] fadeMask() {
    return rustanything.HomeHeroRsNative.call_fadeMask();
  }

  @SuppressWarnings("unchecked")
  public static float[] fadeMaskPositions() {
    Object raw = rustanything.HomeHeroRsNative.invoke("fadeMaskPositions", float[].class);
    if (raw instanceof float[]) return (float[]) raw;
    if (raw instanceof double[]) {
      double[] d = (double[]) raw;
      float[] out = new float[d.length];
      for (int i = 0; i < d.length; i++) out[i] = (float) d[i];
      return out;
    }
    if (raw instanceof java.util.List) {
      java.util.List<?> list = (java.util.List<?>) raw;
      float[] out = new float[list.size()];
      for (int i = 0; i < list.size(); i++) out[i] = ((Number) list.get(i)).floatValue();
      return out;
    }
    return new float[] {0f, .40f, .70f, .90f, 1f};
  }

  public static int ink(int alpha, int rgb) {
    return rustanything.HomeHeroRsNative.call_ink(alpha, rgb);
  }

  public static int alpha(int color) {
    return rustanything.HomeHeroRsNative.call_alpha(color);
  }

  public static int channel(int color, int shift) {
    return rustanything.HomeHeroRsNative.call_channel(color, shift);
  }

  public static int sampleAlpha(int[] colors, float[] positions, float t) {
    if (colors == null) colors = new int[0];
    if (positions == null) positions = new float[0];
    Object out =
        rustanything.HomeHeroRsNative.invoke(
            "sampleAlpha", Integer.class, colors, positions, t);
    return ((Number) out).intValue();
  }

  public static int over(int src, int dst) {
    return rustanything.HomeHeroRsNative.call_over(src, dst);
  }

  public static boolean portraitHero(boolean hasFusionSite, String poster, String bg) {
    return rustanything.HomeHeroRsNative.call_portraitHero(
        hasFusionSite, poster == null ? "" : poster, bg == null ? "" : bg);
  }

  public static String backdropOf(String bg, String poster) {
    return rustanything.HomeHeroRsNative.call_backdropOf(
        bg == null ? "" : bg, poster == null ? "" : poster);
  }

  public static String posterOf(String poster, String bg) {
    return rustanything.HomeHeroRsNative.call_posterOf(
        poster == null ? "" : poster, bg == null ? "" : bg);
  }
}
