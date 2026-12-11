package com.guocheng.mediapocket.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Portable CatVod {@code Crypto.md5(String)} (UTF-8 digest → lowercase hex). */
public final class CryptoRules {
  private CryptoRules() {}

  private static final char[] HEX = "0123456789abcdef".toCharArray();

  public static String md5(String value) {
    if (value == null || value.isEmpty()) return "";
    try {
      MessageDigest d = MessageDigest.getInstance("MD5");
      return toHex(d.digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }

  private static String toHex(byte[] bytes) {
    char[] result = new char[bytes.length * 2];
    for (int index = 0; index < bytes.length; index++) {
      int value = bytes[index] & 0xff;
      result[index * 2] = HEX[value >>> 4];
      result[index * 2 + 1] = HEX[value & 0x0f];
    }
    return new String(result);
  }
}
