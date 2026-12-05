package com.guocheng.mediapocket.catvodutil;

/** CatvodUtilRules for the APK via {@link rustanything.CatvodutilRsNative} (ADR-010). */
public final class CatvodUtilRules {
  private CatvodUtilRules() {}

  public static boolean containOrMatch(String text, String regex) {
    if (text == null || regex == null) return false;
    return rustanything.CatvodutilRsNative.call_containOrMatch(text, regex);
  }

  public static String chop(String text, int num) {
    if (text == null) return null;
    return rustanything.CatvodutilRsNative.call_chop(text, num);
  }

  public static byte[] hex2byte(String s) {
    if (s == null) s = "";
    // Wire returns int[]; convert to signed bytes.
    int[] ints = (int[]) rustanything.CatvodutilRsNative.invoke("hex2byte", int[].class, s);
    if (ints == null) return new byte[0];
    byte[] out = new byte[ints.length];
    for (int i = 0; i < ints.length; i++) out[i] = (byte) ints[i];
    return out;
  }
}
