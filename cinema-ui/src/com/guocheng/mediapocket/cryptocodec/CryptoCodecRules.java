package com.guocheng.mediapocket.cryptocodec;

/** CryptoCodecRules for the APK via {@link rustanything.CryptocodecRsNative} (ADR-010). */
public final class CryptoCodecRules {
  private CryptoCodecRules() {}

  public static String md5(String value) {
    if (value == null) return null;
    return rustanything.CryptocodecRsNative.call_md5(value);
  }

  public static String aes(String mode, boolean encrypt, String input, boolean inputBase64, String key, String iv, boolean outputBase64) {
    if (input == null || key == null || iv == null) return null;
    return rustanything.CryptocodecRsNative.call_aes(mode, encrypt, input, inputBase64, key, iv, outputBase64);
  }

  public static String des(String mode, boolean encrypt, String input, boolean inputBase64, String key, String iv, boolean outputBase64) {
    if (input == null || key == null || iv == null) return null;
    return rustanything.CryptocodecRsNative.call_des(mode, encrypt, input, inputBase64, key, iv, outputBase64);
  }

  public static String rsa(String mode, boolean publicKey, boolean encrypt, String input, boolean inputBase64, String key, boolean outputBase64) {
    if (input == null || key == null) return null;
    return rustanything.CryptocodecRsNative.call_rsa(mode, publicKey, encrypt, input, inputBase64, key, outputBase64);
  }
}
