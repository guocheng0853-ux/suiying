package com.guocheng.mediapocket.onlinesubtitleunwrap;

import java.io.IOException;

/** OnlineSubtitleUnwrapRules for the APK via {@link rustanything.OnlinesubtitleunwrapRsNative} (ADR-010). */
public final class OnlineSubtitleUnwrapRules {
  private OnlineSubtitleUnwrapRules() {}

  /** Score a ZIP entry name; 0 means skip. Null scores 0. */
  public static int entryScore(String name) {
    Object out =
        rustanything.OnlinesubtitleunwrapRsNative.invoke(
            "entryScore",
            new rustanything.RustAnythingJson.TypeRef<Integer>() {}.type(),
            name);
    return ((Number) out).intValue();
  }

  /**
   * If {@code raw} is a ZIP (PK…), return the best subtitle entry bytes; otherwise return {@code
   * raw}. A null array stays null. Rust reports {@code IOException: …}; this facade throws that
   * checked exception.
   */
  public static byte[] unwrap(byte[] raw) throws IOException {
    if (raw == null) return null;
    try {
      return (byte[])
          rustanything.OnlinesubtitleunwrapRsNative.invoke(
              "unwrap",
              new rustanything.RustAnythingJson.TypeRef<byte[]>() {}.type(),
              raw);
    } catch (RuntimeException e) {
      throw checked(e);
    }
  }

  private static IOException checked(RuntimeException e) {
    String message = e.getMessage();
    if (message != null) {
      int colon = message.indexOf(": ");
      if (colon > 0) {
        String type = message.substring(0, colon);
        String rest = message.substring(colon + 2);
        for (String prefix : new String[] {"java.io.", ""}) {
          try {
            Class<?> c = Class.forName(prefix + type);
            if (IOException.class.isAssignableFrom(c)) {
              return (IOException) c.getConstructor(String.class).newInstance(rest);
            }
          } catch (ReflectiveOperationException ignored) {
            // try the next package
          }
        }
      }
    }
    return new IOException(message == null ? "" : message);
  }
}
