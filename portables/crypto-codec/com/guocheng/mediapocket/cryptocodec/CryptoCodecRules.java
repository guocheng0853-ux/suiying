package com.guocheng.mediapocket.cryptocodec;

import java.security.MessageDigest;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.util.Base64;

/** Portable: 纯字符串加密/编码工具（对标 Crypto.java 的 String 重载）。 */
public final class CryptoCodecRules {
  private CryptoCodecRules() {}

  /** MD5 hex (lowercase) */
  public static String md5(String value) {
    if (value == null) return null;
    try {
      MessageDigest md = MessageDigest.getInstance("MD5");
      byte[] digest = md.digest(value.getBytes());
      StringBuilder sb = new StringBuilder(32);
      for (byte b : digest) sb.append(String.format("%02x", b));
      return sb.toString();
    } catch (Exception e) {
      return "";
    }
  }

  /** AES/CBC/PKCS5Padding, key=16/24/32 bytes, iv=16 bytes. mode: "encrypt"/"decrypt". input/output: Base64 when flags true. */
  public static String aes(String mode, boolean encrypt, String input, boolean inputBase64, String key, String iv, boolean outputBase64) {
    if (input == null || key == null || iv == null) return null;
    try {
      byte[] keyBytes = key.getBytes();
      byte[] ivBytes = iv.getBytes();
      SecretKeySpec skey = new SecretKeySpec(keyBytes, "AES");
      Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
      cipher.init(encrypt ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE, skey, new IvParameterSpec(ivBytes));
      byte[] in = inputBase64 ? Base64.getDecoder().decode(input) : input.getBytes();
      byte[] out = cipher.doFinal(in);
      return outputBase64 ? Base64.getEncoder().encodeToString(out) : new String(out);
    } catch (Exception e) {
      return "";
    }
  }

  /** DES/CBC/PKCS5Padding, key=8 bytes, iv=8 bytes. */
  public static String des(String mode, boolean encrypt, String input, boolean inputBase64, String key, String iv, boolean outputBase64) {
    if (input == null || key == null || iv == null) return null;
    try {
      byte[] keyBytes = key.getBytes();
      byte[] ivBytes = iv.getBytes();
      SecretKeySpec skey = new SecretKeySpec(keyBytes, "DES");
      Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
      cipher.init(encrypt ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE, skey, new IvParameterSpec(ivBytes));
      byte[] in = inputBase64 ? Base64.getDecoder().decode(input) : input.getBytes();
      byte[] out = cipher.doFinal(in);
      return outputBase64 ? Base64.getEncoder().encodeToString(out) : new String(out);
    } catch (Exception e) {
      return "";
    }
  }

  /** RSA/ECB/PKCS1Padding. mode: "encrypt"/"decrypt". publicKey=true 用公钥加密/私钥解密。 */
  public static String rsa(String mode, boolean publicKey, boolean encrypt, String input, boolean inputBase64, String key, boolean outputBase64) {
    // 简化：仅占位，实际需按 Java 语义实现（PKCS1Padding, X509/ PKCS8）
    return "";
  }
}
