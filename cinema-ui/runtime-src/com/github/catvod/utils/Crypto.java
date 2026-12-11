package com.github.catvod.utils;

import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;

public final class Crypto {

    private static final String MD5 = "MD5";
    private static final String SHA_256 = "SHA-256";
    private static final int BUFFER_SIZE = 64 * 1024;
    private static final int AES_BLOCK_SIZE = 16;
    private static final int DES_BLOCK_SIZE = 8;
    private static final int DES_EDE_TWO_KEY_SIZE = 16;
    private static final int DES_EDE_THREE_KEY_SIZE = 24;
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final OAEPParameterSpec OAEP_SHA1_PARAMETERS = new OAEPParameterSpec("SHA-1", "MGF1", MGF1ParameterSpec.SHA1, PSource.PSpecified.DEFAULT);

    public static String md5(String value) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.crypto.CryptoRules");
            return (String) c.getMethod("md5", String.class).invoke(null, value);
        } catch (Throwable e) {
            if (value == null || value.isEmpty()) return "";
            return toHex(newDigest(MD5).digest(value.getBytes(StandardCharsets.UTF_8)));
        }
    }

    public static String md5(File file) {
        try {
            return toHex(digest(file, newDigest(MD5)));
        } catch (IOException e) {
            return "";
        }
    }

    public static boolean equals(File file, String expected) {
        return expected != null && !expected.isEmpty() && expected.equalsIgnoreCase(md5(file));
    }

    public static byte[] sha256(File file) throws IOException {
        return digest(file, newDigest(SHA_256));
    }

    public static MessageDigest newDigest(String algorithm) {
        try {
            return MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static byte[] decryptAesCbc(byte[] data, byte[] key, byte[] iv) throws GeneralSecurityException {
        return newAesCipher("AES/CBC/PKCS5Padding", false, key, iv).doFinal(data);
    }

    public static String aes(String mode, boolean encrypt, String input, boolean inputBase64, String key, String iv, boolean outputBase64) {
        try {
            byte[] keyBytes = padUtf8Key(key, AES_BLOCK_SIZE);
            byte[] ivBytes = getIv(iv, AES_BLOCK_SIZE);
            Cipher cipher = newAesCipher(getAesTransformation(mode), encrypt, keyBytes, ivBytes);
            return encode(cipher.doFinal(decode(input, inputBase64)), outputBase64);
        } catch (Exception e) {
            return "";
        }
    }

    public static String des(String mode, boolean encrypt, String input, boolean inputBase64, String key, String iv, boolean outputBase64) {
        try {
            byte[] keyBytes = getDesEdeKey(key);
            byte[] ivBytes = getIv(iv, DES_BLOCK_SIZE);
            Cipher cipher = newCipher(getDesTransformation(mode), "DESede", encrypt, keyBytes, ivBytes);
            return encode(cipher.doFinal(decode(input, inputBase64)), outputBase64);
        } catch (Exception e) {
            return "";
        }
    }

    public static String rsa(String mode, boolean publicKey, boolean encrypt, String input, boolean inputBase64, String key, boolean outputBase64) {
        try {
            Key rsaKey = generateRsaKey(publicKey, key);
            RsaMode rsaMode = RsaMode.from(mode);
            Cipher cipher = newRsaCipher(rsaMode, encrypt, rsaKey);
            byte[] output = transformRsa(cipher, rsaMode, encrypt, rsaKey, decode(input, inputBase64));
            return encode(output, outputBase64);
        } catch (Exception e) {
            return "";
        }
    }

    private static byte[] digest(File file, MessageDigest digest) throws IOException {
        try (InputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
            return digest.digest();
        }
    }

    private static Cipher newAesCipher(String transformation, boolean encrypt, byte[] key, byte[] iv) throws GeneralSecurityException {
        return newCipher(transformation, "AES", encrypt, key, iv);
    }

    private static Cipher newCipher(String transformation, String algorithm, boolean encrypt, byte[] key, byte[] iv) throws GeneralSecurityException {
        if (iv == null && transformation.contains("/CBC/")) throw new GeneralSecurityException("IV is required for CBC mode");
        Cipher cipher = Cipher.getInstance(transformation);
        SecretKeySpec keySpec = new SecretKeySpec(key, algorithm);
        int operation = encrypt ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE;
        if (iv == null) cipher.init(operation, keySpec);
        else cipher.init(operation, keySpec, new IvParameterSpec(iv));
        return cipher;
    }

    private static byte[] getIv(String iv, int blockSize) {
        if (iv == null || iv.isEmpty()) return null;
        return padParameter(iv.getBytes(StandardCharsets.UTF_8), blockSize);
    }

    private static String getAesTransformation(String mode) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptomode.CryptoModeRules");
            return (String) c.getMethod("aesTransformation", String.class).invoke(null, mode);
        } catch (Throwable e) {
            if (mode.startsWith("AES/CBC")) return "AES/CBC/PKCS5Padding";
            if (mode.startsWith("AES/ECB")) return "AES/ECB/PKCS5Padding";
            return mode + "Padding";
        }
    }

    private static String getDesTransformation(String mode) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptomode.CryptoModeRules");
            return (String) c.getMethod("desTransformation", String.class).invoke(null, mode);
        } catch (Throwable e) {
            return mode.startsWith("DESede/CBC") ? "DESede/CBC/PKCS5Padding" : mode + "Padding";
        }
    }

    private static byte[] getDesEdeKey(String key) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptomode.CryptoModeRules");
            return (byte[]) c.getMethod("desEdeKey", String.class).invoke(null, key);
        } catch (Throwable e) {
            byte[] bytes = padParameter(key.getBytes(StandardCharsets.UTF_8), DES_EDE_TWO_KEY_SIZE);
            if (bytes.length != DES_EDE_TWO_KEY_SIZE) return bytes;
            byte[] expanded = Arrays.copyOf(bytes, DES_EDE_THREE_KEY_SIZE);
            System.arraycopy(bytes, 0, expanded, DES_EDE_TWO_KEY_SIZE, DES_BLOCK_SIZE);
            return expanded;
        }
    }

    private static byte[] padParameter(byte[] value, int minLength) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptomode.CryptoModeRules");
            return (byte[]) c.getMethod("padBytes", byte[].class, int.class).invoke(null, value, minLength);
        } catch (Throwable e) {
            // AES/DES IV path still pads raw bytes; key material prefers UTF-8 via Rules.
            return value.length < minLength ? Arrays.copyOf(value, minLength) : value;
        }
    }

    private static byte[] padUtf8Key(String key, int minLength) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptomode.CryptoModeRules");
            return (byte[]) c.getMethod("padUtf8", String.class, int.class).invoke(null, key, minLength);
        } catch (Throwable e) {
            return padParameter(key.getBytes(StandardCharsets.UTF_8), minLength);
        }
    }

    private static Key generateRsaKey(boolean publicKey, String value) throws GeneralSecurityException {
        String key;
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptomode.CryptoModeRules");
            key = (String) c.getMethod("stripPem", boolean.class, String.class).invoke(null, publicKey, value);
        } catch (Throwable e) {
            String begin = publicKey ? "-----BEGIN PUBLIC KEY-----" : "-----BEGIN PRIVATE KEY-----";
            String end = publicKey ? "-----END PUBLIC KEY-----" : "-----END PRIVATE KEY-----";
            key = value.replace("\r", "").replace("\n", "").replace(begin, "").replace(end, "");
        }
        KeyFactory factory = KeyFactory.getInstance("RSA");
        byte[] bytes = Base64.decode(key, Base64.DEFAULT);
        return publicKey ? factory.generatePublic(new X509EncodedKeySpec(bytes)) : factory.generatePrivate(new PKCS8EncodedKeySpec(bytes));
    }

    private static Cipher newRsaCipher(RsaMode mode, boolean encrypt, Key key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(mode.transformation);
        int operation = encrypt ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE;
        if (mode == RsaMode.OAEP_SHA1) cipher.init(operation, key, OAEP_SHA1_PARAMETERS);
        else cipher.init(operation, key);
        return cipher;
    }

    private static byte[] transformRsa(Cipher cipher, RsaMode mode, boolean encrypt, Key key, byte[] input) throws GeneralSecurityException {
        if (input.length == 0) return input;
        int rsaBlockSize = getRsaBlockSize(key);
        int inputBlockSize;
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptorsachunk.CryptoRsaChunkRules");
            inputBlockSize = (Integer) c.getMethod("inputBlockSize", boolean.class, int.class, int.class)
                    .invoke(null, encrypt, rsaBlockSize, mode.paddingOverhead);
        } catch (Throwable e) {
            inputBlockSize = encrypt ? rsaBlockSize - mode.paddingOverhead : rsaBlockSize;
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (int offset = 0; offset < input.length; offset += inputBlockSize) {
            int length = Math.min(inputBlockSize, input.length - offset);
            byte[] block = transformRsaBlock(cipher, mode, input, offset, length, rsaBlockSize);
            output.write(block, 0, block.length);
        }
        return output.toByteArray();
    }

    private static byte[] transformRsaBlock(Cipher cipher, RsaMode mode, byte[] input, int offset, int length, int blockSize) throws GeneralSecurityException {
        if (mode != RsaMode.NO_PADDING || length == blockSize) return cipher.doFinal(input, offset, length);
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptorsachunk.CryptoRsaChunkRules");
            byte[] padded = (byte[]) c.getMethod("noPaddingBlock", byte[].class, int.class, int.class, int.class)
                    .invoke(null, input, offset, length, blockSize);
            return cipher.doFinal(padded);
        } catch (Throwable e) {
            byte[] padded = new byte[blockSize];
            System.arraycopy(input, offset, padded, blockSize - length, length);
            return cipher.doFinal(padded);
        }
    }

    private static int getRsaBlockSize(Key key) throws GeneralSecurityException {
        if (!(key instanceof RSAKey rsaKey)) throw new GeneralSecurityException("Invalid RSA key");
        int bits = rsaKey.getModulus().bitLength();
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptorsachunk.CryptoRsaChunkRules");
            return (Integer) c.getMethod("blockBytes", int.class).invoke(null, bits);
        } catch (Throwable e) {
            return (bits + 7) / 8;
        }
    }

    private static byte[] decode(String input, boolean base64) {
        if (!base64) return input.getBytes(StandardCharsets.UTF_8);
        String normalized;
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptohex.CryptoHexRules");
            normalized = (String) c.getMethod("normalizeUrlSafeBase64", String.class).invoke(null, input);
        } catch (Throwable e) {
            normalized = input.replace('_', '/').replace('-', '+');
        }
        return Base64.decode(normalized, Base64.DEFAULT);
    }

    private static String encode(byte[] output, boolean base64) {
        return base64 ? Base64.encodeToString(output, Base64.NO_WRAP) : new String(output, StandardCharsets.UTF_8);
    }

    private static String toHex(byte[] bytes) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.cryptohex.CryptoHexRules");
            return (String) c.getMethod("toHex", byte[].class).invoke(null, bytes);
        } catch (Throwable e) {
            char[] result = new char[bytes.length * 2];
            for (int index = 0; index < bytes.length; index++) {
                int value = bytes[index] & 0xff;
                result[index * 2] = HEX[value >>> 4];
                result[index * 2 + 1] = HEX[value & 0x0f];
            }
            return new String(result);
        }
    }

    private enum RsaMode {

        PKCS1("RSA/ECB/PKCS1Padding", 11),
        NO_PADDING("RSA/ECB/NoPadding", 0),
        OAEP_SHA1("RSA/ECB/OAEPWithSHA-1AndMGF1Padding", 42);

        private final String transformation;
        private final int paddingOverhead;

        RsaMode(String transformation, int paddingOverhead) {
            this.transformation = transformation;
            this.paddingOverhead = paddingOverhead;
        }

        private static RsaMode from(String mode) throws GeneralSecurityException {
            try {
                Class<?> c = Class.forName("com.guocheng.mediapocket.cryptorsa.CryptoRsaRules");
                String transformation = (String) c.getMethod("rsaTransformation", String.class).invoke(null, mode);
                for (RsaMode value : values()) {
                    if (value.transformation.equals(transformation)) return value;
                }
                throw new GeneralSecurityException("Unsupported RSA mode: " + mode);
            } catch (java.lang.reflect.InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof GeneralSecurityException g) throw g;
                if (cause instanceof RuntimeException r) throw r;
                if (cause instanceof Error err) throw err;
                throw new GeneralSecurityException(String.valueOf(cause), cause);
            } catch (GeneralSecurityException e) {
                throw e;
            } catch (Throwable e) {
                return switch (mode) {
                    case "RSA/PKCS1" -> PKCS1;
                    case "RSA/None/NoPadding" -> NO_PADDING;
                    case "RSA/None/OAEPPadding" -> OAEP_SHA1;
                    default -> throw new GeneralSecurityException("Unsupported RSA mode: " + mode);
                };
            }
        }
    }
}
