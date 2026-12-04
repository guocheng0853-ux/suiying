package com.guocheng.mediapocket.catvodb64;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Portable CatVod Util Base64 helpers. Flags match {@code android.util.Base64}:
 * DEFAULT=0, NO_PADDING=1, NO_WRAP=2, URL_SAFE=8.
 */
public final class CatvodB64Rules {
  private CatvodB64Rules() {}

  public static final int DEFAULT = 0;
  public static final int NO_PADDING = 1;
  public static final int NO_WRAP = 2;
  public static final int URL_SAFE = 8;

  /** UTF-8 encode then Base64 (Android {@code s.getBytes()} is UTF-8). */
  public static String encode(String s, int flags) {
    if (s == null) s = "";
    return encodeBytes(s.getBytes(StandardCharsets.UTF_8), flags);
  }

  public static String encodeBytes(byte[] bytes, int flags) {
    if (bytes == null) bytes = new byte[0];
    return encoder(flags).encodeToString(bytes);
  }

  /** Decode to signed bytes as ints (JNI/record friendly). */
  public static int[] decodeInts(String s, int flags) {
    byte[] bytes = decode(s, flags);
    int[] out = new int[bytes.length];
    for (int i = 0; i < bytes.length; i++) out[i] = bytes[i];
    return out;
  }

  public static byte[] decode(String s, int flags) {
    if (s == null) s = "";
    return decoder(flags).decode(s);
  }

  private static Base64.Encoder encoder(int flags) {
    boolean url = (flags & URL_SAFE) != 0;
    boolean pad = (flags & NO_PADDING) == 0;
    boolean wrap = (flags & NO_WRAP) == 0;
    Base64.Encoder enc;
    if (url) enc = Base64.getUrlEncoder();
    else if (wrap) enc = Base64.getMimeEncoder();
    else enc = Base64.getEncoder();
    if (!pad) enc = enc.withoutPadding();
    return enc;
  }

  private static Base64.Decoder decoder(int flags) {
    boolean url = (flags & URL_SAFE) != 0;
    // URL first (same as prior Rules); else MIME when wrapping allowed.
    if (url) return Base64.getUrlDecoder();
    if ((flags & NO_WRAP) == 0) return Base64.getMimeDecoder();
    return Base64.getDecoder();
  }
}
