package com.guocheng.mediapocket.cryptorsa;

import java.security.GeneralSecurityException;

/**
 * Portable CatVod Crypto {@code RsaMode.from} lookup (no Cipher / KeyFactory).
 */
public final class CryptoRsaRules {
  private CryptoRsaRules() {}

  /** JCA transformation string for CatVod RSA mode tokens. */
  public static String rsaTransformation(String mode) throws GeneralSecurityException {
    return from(mode)[0];
  }

  /** PKCS#1 / OAEP / none padding overhead in bytes for block sizing. */
  public static int rsaPaddingOverhead(String mode) throws GeneralSecurityException {
    return Integer.parseInt(from(mode)[1]);
  }

  /** Flat {@code [transformation, overhead]} for recording. */
  public static String[] rsaModeFlat(String mode) throws GeneralSecurityException {
    return from(mode);
  }

  private static String[] from(String mode) throws GeneralSecurityException {
    if (mode == null) mode = "";
    return switch (mode) {
      case "RSA/PKCS1" -> new String[] {"RSA/ECB/PKCS1Padding", "11"};
      case "RSA/None/NoPadding" -> new String[] {"RSA/ECB/NoPadding", "0"};
      case "RSA/None/OAEPPadding" -> new String[] {"RSA/ECB/OAEPWithSHA-1AndMGF1Padding", "42"};
      default -> throw new GeneralSecurityException("Unsupported RSA mode: " + mode);
    };
  }
}
