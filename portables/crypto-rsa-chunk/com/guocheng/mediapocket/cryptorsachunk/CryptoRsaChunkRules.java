package com.guocheng.mediapocket.cryptorsachunk;

/**
 * Portable CatVod RSA block sizing / NoPadding left-pad (no Cipher). Mirrors {@code
 * getRsaBlockSize} / encrypt chunk size / {@code transformRsaBlock} pad math.
 */
public final class CryptoRsaChunkRules {
  private CryptoRsaChunkRules() {}

  /** {@code (modulusBits + 7) / 8}. */
  public static int blockBytes(int modulusBits) {
    return (modulusBits + 7) / 8;
  }

  /** Encrypt uses {@code block - overhead}; decrypt uses full block. */
  public static int inputBlockSize(boolean encrypt, int blockBytes, int paddingOverhead) {
    return encrypt ? blockBytes - paddingOverhead : blockBytes;
  }

  /**
   * NoPadding short-block left pad: copy {@code length} bytes ending at the block tail. When {@code
   * length == blockSize} returns a copy of the slice.
   */
  public static byte[] noPaddingBlock(byte[] input, int offset, int length, int blockSize) {
    if (input == null) input = new byte[0];
    if (length == blockSize) {
      byte[] out = new byte[blockSize];
      System.arraycopy(input, offset, out, 0, length);
      return out;
    }
    byte[] padded = new byte[blockSize];
    System.arraycopy(input, offset, padded, blockSize - length, length);
    return padded;
  }

  /** How many input chunks {@code transformRsa} would walk. */
  public static int chunkCount(int inputLen, int chunkSize) {
    if (inputLen <= 0) return 0;
    if (chunkSize <= 0) return 0;
    return (inputLen + chunkSize - 1) / chunkSize;
  }
}
