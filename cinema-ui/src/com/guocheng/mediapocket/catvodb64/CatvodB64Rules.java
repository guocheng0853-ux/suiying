package com.guocheng.mediapocket.catvodb64;

/** CatvodB64Rules for the APK via {@link rustanything.Catvodb64RsNative} (ADR-010). */
public final class CatvodB64Rules {
  private CatvodB64Rules() {}

  public static final int DEFAULT = 0;
  public static final int NO_PADDING = 1;
  public static final int NO_WRAP = 2;
  public static final int URL_SAFE = 8;

  public static String encode(String s, int flags) {
    if (s == null) s = "";
    return rustanything.Catvodb64RsNative.call_encode(s, flags);
  }

  public static byte[] decode(String s, int flags) {
    if (s == null) s = "";
    int[] ints = rustanything.Catvodb64RsNative.call_decodeInts(s, flags);
    if (ints == null) return new byte[0];
    byte[] out = new byte[ints.length];
    for (int i = 0; i < ints.length; i++) out[i] = (byte) ints[i];
    return out;
  }
}
