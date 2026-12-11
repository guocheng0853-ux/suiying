package com.guocheng.mediapocket.cryptohex;

/**
 * Portable CatVod Crypto hex + URL-safe Base64 normalize (no Android Base64 / MessageDigest).
 */
public final class CryptoHexRules {
  private CryptoHexRules() {}

  private static final char[] HEX = "0123456789abcdef".toCharArray();

  /** Lowercase hex of each byte ({@code & 0xff}), same as CatVod {@code Crypto.toHex}. */
  public static String toHex(byte[] bytes) {
    if (bytes == null) bytes = new byte[0];
    char[] result = new char[bytes.length * 2];
    for (int index = 0; index < bytes.length; index++) {
      int value = bytes[index] & 0xff;
      result[index * 2] = HEX[value >>> 4];
      result[index * 2 + 1] = HEX[value & 0x0f];
    }
    return new String(result);
  }

  /**
   * CatVod {@code Crypto.decode} URL-safe alphabet normalize before {@code Base64.DEFAULT}:
   * {@code _}→{@code /}, {@code -}→{@code +}.
   */
  public static String normalizeUrlSafeBase64(String input) {
    if (input == null) return "";
    return input.replace('_', '/').replace('-', '+');
  }
}
