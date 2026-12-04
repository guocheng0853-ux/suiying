package com.guocheng.mediapocket.streaminfo;

/** StreamInfoRules for the APK via {@link rustanything.StreaminfoRsNative} (ADR-010). */
public final class StreamInfoRules {
  private StreamInfoRules() {}

  public static final int SEEDS_4K = 60,
      SEEDS_1080 = 12,
      SEEDS_720 = 4,
      UNKNOWN_SEEDS = 8,
      DIRECT_BONUS = 3000,
      NO_SEEDS_PENALTY = 400_000;
  public static final long HEAVY_BYTES = 25_000_000_000L;

  public static boolean has(String u, String re) {
    return rustanything.StreaminfoRsNative.call_has(u, re);
  }

  public static boolean dvToken(String raw, boolean mentionsDv) {
    if (raw == null || raw.isEmpty()) return false;
    return rustanything.StreaminfoRsNative.call_dvToken(raw, mentionsDv);
  }

  public static String classifyHdr(String raw, boolean mentionsDv) {
    return rustanything.StreaminfoRsNative.call_classifyHdr(raw == null ? "" : raw, mentionsDv);
  }

  public static int dvProfile(String raw, boolean mentionsDv, int profileIn) {
    return rustanything.StreaminfoRsNative.call_dvProfile(
        raw == null ? "" : raw, mentionsDv, profileIn);
  }

  public static String[] fromTextFields(
      String t, String release, boolean mentionsDv, int profileIn) {
    return rustanything.StreaminfoRsNative.call_fromTextFields(
        t == null ? "" : t, release == null ? "" : release, mentionsDv, profileIn);
  }

  public static String resolution(int height) {
    return rustanything.StreaminfoRsNative.call_resolution(height);
  }

  public static int minutes(String runtime) {
    if (runtime == null) return 0;
    return rustanything.StreaminfoRsNative.call_minutes(runtime);
  }

  public static String size(long b) {
    return rustanything.StreaminfoRsNative.call_size(b);
  }

  public static int effectiveCap(int seeds, boolean heavy) {
    return rustanything.StreaminfoRsNative.call_effectiveCap(seeds, heavy);
  }

  public static int p2pScore(int height, String hdr, int seeds, long bytes) {
    return rustanything.StreaminfoRsNative.call_p2pScore(
        height, hdr == null ? "" : hdr, seeds, bytes);
  }

  public static int score(
      boolean playable, boolean p2p, int height, String hdr, int seeds, long bytes) {
    return rustanything.StreaminfoRsNative.call_score(
        playable, p2p, height, hdr == null ? "" : hdr, seeds, bytes);
  }

  public static boolean matches(
      int height,
      String hdr,
      String fps,
      boolean p2p,
      String quality,
      String hdrFilter,
      String fpsFilter,
      String kind) {
    return rustanything.StreaminfoRsNative.call_matches(
        height,
        hdr == null ? "" : hdr,
        fps == null ? "" : fps,
        p2p,
        quality,
        hdrFilter,
        fpsFilter,
        kind);
  }
}
