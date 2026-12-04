package com.guocheng.mediapocket.bif;

/** BifIndexRules for the APK via {@link rustanything.BifRsNative} (ADR-010). */
public final class BifIndexRules {
  private BifIndexRules() {}

  public static int u32(byte[] d, int at) {
    return (Integer)
        rustanything.BifRsNative.invoke(
            "u32", new rustanything.RustAnythingJson.TypeRef<Integer>() {}.type(), d, at);
  }

  public static boolean parseOk(byte[] file) {
    return (Boolean)
        rustanything.BifRsNative.invoke(
            "parseOk", new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(), file);
  }

  public static long[] parseTimes(byte[] file) {
    Object raw = rustanything.BifRsNative.invoke("parseTimes", Object.class, file);
    if (raw == null) return null;
    return (long[]) rustanything.RustAnythingJson.convert(raw, long[].class);
  }

  public static int[] parseOffsets(byte[] file) {
    Object raw = rustanything.BifRsNative.invoke("parseOffsets", Object.class, file);
    if (raw == null) return null;
    return (int[]) rustanything.RustAnythingJson.convert(raw, int[].class);
  }

  public static int nearest(long[] timeMs, long atMs) {
    return rustanything.BifRsNative.call_nearest(timeMs, atMs);
  }

  public static byte[] jpeg(byte[] file, int[] offset, int index) {
    Object raw = rustanything.BifRsNative.invoke("jpeg", Object.class, file, offset, index);
    if (raw == null) return null;
    return (byte[]) rustanything.RustAnythingJson.convert(raw, byte[].class);
  }
}
