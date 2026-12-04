package com.guocheng.mediapocket.cryptomode;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Portable CatVod Crypto mode / PEM / pad helpers (no Cipher). */
public final class CryptoModeRules {
  private CryptoModeRules() {}

  private static final int AES_BLOCK = 16;
  private static final int DES_BLOCK = 8;
  private static final int DES_EDE_TWO = 16;
  private static final int DES_EDE_THREE = 24;

  public static String aesTransformation(String mode) {
    if (mode == null) mode = "";
    if (mode.startsWith("AES/CBC")) return "AES/CBC/PKCS5Padding";
    if (mode.startsWith("AES/ECB")) return "AES/ECB/PKCS5Padding";
    return mode + "Padding";
  }

  public static String desTransformation(String mode) {
    if (mode == null) mode = "";
    return mode.startsWith("DESede/CBC") ? "DESede/CBC/PKCS5Padding" : mode + "Padding";
  }

  /** Strip PEM headers/newlines from an RSA key body (before Base64 decode). */
  public static String stripPem(boolean publicKey, String value) {
    if (value == null) value = "";
    String begin = publicKey ? "-----BEGIN PUBLIC KEY-----" : "-----BEGIN PRIVATE KEY-----";
    String end = publicKey ? "-----END PUBLIC KEY-----" : "-----END PRIVATE KEY-----";
    return value.replace("\r", "").replace("\n", "").replace(begin, "").replace(end, "");
  }

  /** UTF-8 bytes of {@code key}, zero-padded to {@code minLength} (AES/DES key material). */
  public static byte[] padUtf8(String key, int minLength) {
    if (key == null) key = "";
    byte[] value = key.getBytes(StandardCharsets.UTF_8);
    return padBytes(value, minLength);
  }

  /** CatVod {@code Crypto.padParameter}: zero-pad raw bytes to {@code minLength}. */
  public static byte[] padBytes(byte[] value, int minLength) {
    if (value == null) value = new byte[0];
    return value.length < minLength ? Arrays.copyOf(value, minLength) : value;
  }

  /** CatVod {@code getDesEdeKey}: pad to 16, then expand 16→24 by repeating first 8. */
  public static byte[] desEdeKey(String key) {
    if (key == null) key = "";
    byte[] bytes = padUtf8(key, DES_EDE_TWO);
    if (bytes.length != DES_EDE_TWO) return bytes;
    byte[] expanded = Arrays.copyOf(bytes, DES_EDE_THREE);
    System.arraycopy(bytes, 0, expanded, DES_EDE_TWO, DES_BLOCK);
    return expanded;
  }

  public static int aesBlock() {
    return AES_BLOCK;
  }

  public static int desBlock() {
    return DES_BLOCK;
  }
}
