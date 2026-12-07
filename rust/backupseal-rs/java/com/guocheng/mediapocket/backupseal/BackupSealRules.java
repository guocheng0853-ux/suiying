package com.guocheng.mediapocket.backupseal;

import java.security.GeneralSecurityException;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Portable cipher step of BackupRules.seal / unseal: PBKDF2-HMAC-SHA256 (256-bit key) then
 * AES/GCM/NoPadding with a 128-bit tag. encrypt returns ciphertext || tag, the layout the sealed
 * backup file stores.
 *
 * <p>Only the shapes the app produces are supported: a 12-byte IV and a positive iteration count.
 * Every failure is a RuntimeException, because the Rust bridge can only report those by class name.
 * On decrypt, a wrong password, a changed byte, a short input or an odd IV all give the same
 * "bad ciphertext or password" failure, which unseal already maps to one user message.
 */
public final class BackupSealRules {
  private static final int TAG_BYTES = 16;
  private static final String BAD = "bad ciphertext or password";

  private BackupSealRules() {}

  public static byte[] encrypt(String password, byte[] salt, byte[] iv, int iter, byte[] plain) {
    checkKdf(password, salt, iter);
    if (iv.length != 12) throw new IllegalArgumentException("iv must be 12 bytes");
    try {
      return cipher(Cipher.ENCRYPT_MODE, password, salt, iv, iter).doFinal(plain);
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("encryption failed");
    }
  }

  public static byte[] decrypt(String password, byte[] salt, byte[] iv, int iter, byte[] data) {
    checkKdf(password, salt, iter);
    if (iv.length != 12 || data.length < TAG_BYTES) throw new IllegalStateException(BAD);
    try {
      return cipher(Cipher.DECRYPT_MODE, password, salt, iv, iter).doFinal(data);
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(BAD);
    }
  }

  private static void checkKdf(String password, byte[] salt, int iter) {
    if (password == null || salt == null) throw new NullPointerException();
    if (salt.length == 0) throw new IllegalArgumentException("the salt parameter must not be empty");
    if (iter <= 0) throw new IllegalArgumentException("iteration count must be positive");
  }

  private static Cipher cipher(int mode, String password, byte[] salt, byte[] iv, int iter)
      throws GeneralSecurityException {
    SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
    byte[] key =
        f.generateSecret(new PBEKeySpec(password.toCharArray(), salt, iter, 256)).getEncoded();
    Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
    c.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
    return c;
  }
}
