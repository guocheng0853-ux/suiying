package com.guocheng.mediapocket.cryptohex;

/** CryptoHexRules for the APK via {@link rustanything.CryptohexRsNative} (ADR-010). */
public final class CryptoHexRules {
  private CryptoHexRules() {}

  @SuppressWarnings("unchecked")
  public static String toHex(byte[] bytes) {
    if (bytes == null) bytes = new byte[0];
    return (String)
        rustanything.CryptohexRsNative.invoke(
            "toHex", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), bytes);
  }

  public static String normalizeUrlSafeBase64(String input) {
    if (input == null) return "";
    return rustanything.CryptohexRsNative.call_normalizeUrlSafeBase64(input);
  }
}
