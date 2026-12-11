package com.guocheng.mediapocket.cryptomode;

/** CryptoModeRules for the APK via {@link rustanything.CryptomodeRsNative} (ADR-010). */
public final class CryptoModeRules {
  private CryptoModeRules() {}

  public static String aesTransformation(String mode) {
    if (mode == null) mode = "";
    return rustanything.CryptomodeRsNative.call_aesTransformation(mode);
  }

  public static String desTransformation(String mode) {
    if (mode == null) mode = "";
    return rustanything.CryptomodeRsNative.call_desTransformation(mode);
  }

  public static String stripPem(boolean publicKey, String value) {
    if (value == null) value = "";
    return rustanything.CryptomodeRsNative.call_stripPem(publicKey, value);
  }

  @SuppressWarnings("unchecked")
  public static byte[] padUtf8(String key, int minLength) {
    if (key == null) key = "";
    return (byte[])
        rustanything.CryptomodeRsNative.invoke(
            "padUtf8", new rustanything.RustAnythingJson.TypeRef<byte[]>() {}.type(), key, minLength);
  }

  @SuppressWarnings("unchecked")
  public static byte[] padBytes(byte[] value, int minLength) {
    if (value == null) value = new byte[0];
    return (byte[])
        rustanything.CryptomodeRsNative.invoke(
            "padBytes",
            new rustanything.RustAnythingJson.TypeRef<byte[]>() {}.type(),
            value,
            minLength);
  }

  @SuppressWarnings("unchecked")
  public static byte[] desEdeKey(String key) {
    if (key == null) key = "";
    return (byte[])
        rustanything.CryptomodeRsNative.invoke(
            "desEdeKey", new rustanything.RustAnythingJson.TypeRef<byte[]>() {}.type(), key);
  }

  public static int aesBlock() {
    return rustanything.CryptomodeRsNative.call_aesBlock();
  }

  public static int desBlock() {
    return rustanything.CryptomodeRsNative.call_desBlock();
  }
}
