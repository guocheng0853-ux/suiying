package com.guocheng.mediapocket.cryptorsa;

import java.security.GeneralSecurityException;

/** CryptoRsaRules for the APK via {@link rustanything.CryptorsaRsNative} (ADR-010). */
public final class CryptoRsaRules {
  private CryptoRsaRules() {}

  public static String rsaTransformation(String mode) throws GeneralSecurityException {
    if (mode == null) mode = "";
    return rustanything.CryptorsaRsNative.call_rsaTransformation(mode);
  }

  public static int rsaPaddingOverhead(String mode) throws GeneralSecurityException {
    if (mode == null) mode = "";
    return rustanything.CryptorsaRsNative.call_rsaPaddingOverhead(mode);
  }

  public static String[] rsaModeFlat(String mode) throws GeneralSecurityException {
    if (mode == null) mode = "";
    return rustanything.CryptorsaRsNative.call_rsaModeFlat(mode);
  }
}
