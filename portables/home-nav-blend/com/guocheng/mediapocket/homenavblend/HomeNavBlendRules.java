package com.guocheng.mediapocket.homenavblend;

/** Portable HomeNavBar.blend: per-channel ARGB interpolation, t clamped to [0, 1] (NaN passes through). */
public final class HomeNavBlendRules {
  private HomeNavBlendRules() {}

  public static int blend(int from, int to, float t) {
    float u = t < 0f ? 0f : t > 1f ? 1f : t;
    int af = (from >>> 24) & 255, at = (to >>> 24) & 255, rf = (from >>> 16) & 255, rt = (to >>> 16) & 255,
        gf = (from >>> 8) & 255, gt = (to >>> 8) & 255, bf = from & 255, bt = to & 255;
    return (Math.round(af + (at - af) * u) << 24)
        | (Math.round(rf + (rt - rf) * u) << 16)
        | (Math.round(gf + (gt - gf) * u) << 8)
        | Math.round(bf + (bt - bf) * u);
  }
}
