package com.guocheng.mediapocket.homehero;

/** HomeHeroRules bridgeable subset. JSON helpers stay in app. */
public final class HomeHeroRules {
  private HomeHeroRules() {}

  public static final int STOPS = 9;
  public static final float FADE = .36f;

  public static int underlap(int heroHeight) {
    return 0;
  }

  public static int captionFadeEnd(int height, int captionTop) {
    return Math.max(1, Math.min(height, captionTop < 0 ? Math.round(height * .64f) : captionTop));
  }

  public static int posterWidth(int screenWidth) {
    if (screenWidth <= 0) return 0;
    return Math.round(screenWidth * .32f);
  }

  public static int posterHeight(int posterWidth) {
    return Math.round(posterWidth * 1.5f);
  }

  public static int[] blendStops(int pageColor, boolean strongScrim) {
    int rgb = pageColor & 0xffffff, clear = ink(0, rgb);
    if (strongScrim)
      return new int[] {
        clear, clear, ink(0x28, rgb), ink(0x68, rgb), ink(0xa0, rgb), ink(0x88, rgb), ink(0x40, rgb),
        clear, clear
      };
    return new int[] {
      clear, clear, clear, clear, clear, ink(0x24, rgb), ink(0x48, rgb), clear, clear
    };
  }

  public static int[] fadeMask() {
    return new int[] {0xff000000, 0xd0000000, 0x60000000, 0x00000000, 0x00000000};
  }

  public static float[] fadeMaskPositions() {
    return new float[] {0f, .40f, .70f, .90f, 1f};
  }

  public static int ink(int alpha, int rgb) {
    return (alpha << 24) | (rgb & 0xffffff);
  }

  public static int alpha(int color) {
    return (color >>> 24) & 255;
  }

  public static int channel(int color, int shift) {
    return (color >> shift) & 255;
  }

  public static int sampleAlpha(int[] colors, float[] positions, float t) {
    if (colors == null || colors.length == 0) return 0;
    float[] at = positions;
    if (at == null || at.length != colors.length) {
      at = new float[colors.length];
      for (int i = 0; i < at.length; i++) at[i] = at.length == 1 ? 0 : i / (float) (at.length - 1);
    }
    if (t <= at[0]) return alpha(colors[0]);
    if (t >= at[at.length - 1]) return alpha(colors[at.length - 1]);
    for (int i = 1; i < at.length; i++)
      if (t <= at[i]) {
        float span = at[i] - at[i - 1];
        float f = span <= 0 ? 0 : (t - at[i - 1]) / span;
        return Math.round(alpha(colors[i - 1]) * (1 - f) + alpha(colors[i]) * f);
      }
    return alpha(colors[colors.length - 1]);
  }

  public static int over(int src, int dst) {
    int sa = alpha(src);
    if (sa <= 0) return dst;
    if (sa >= 255) return 0xff000000 | (src & 0xffffff);
    int da = alpha(dst), inv = 255 - sa, outA = sa + da * inv / 255;
    if (outA <= 0) return 0;
    int r = (channel(src, 16) * sa + channel(dst, 16) * da * inv / 255) / outA;
    int g = (channel(src, 8) * sa + channel(dst, 8) * da * inv / 255) / outA;
    int b = (channel(src, 0) * sa + channel(dst, 0) * da * inv / 255) / outA;
    return (outA << 24) | (r << 16) | (g << 8) | b;
  }

  public static boolean portraitHero(boolean hasFusionSite, String poster, String bg) {
    if (poster == null) poster = "";
    if (bg == null) bg = "";
    if (!bg.isEmpty() && !poster.isEmpty() && !bg.equals(poster)) return false;
    return hasFusionSite || !poster.isEmpty();
  }

  public static String backdropOf(String bg, String poster) {
    if (bg == null) bg = "";
    if (poster == null) poster = "";
    return bg.isEmpty() ? poster : bg;
  }

  public static String posterOf(String poster, String bg) {
    if (poster == null) poster = "";
    if (bg == null) bg = "";
    return poster.isEmpty() ? bg : poster;
  }
}
