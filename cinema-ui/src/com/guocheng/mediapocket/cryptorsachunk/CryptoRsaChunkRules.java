package com.guocheng.mediapocket.cryptorsachunk;

/** CryptoRsaChunkRules for the APK via {@link rustanything.CryptorsachunkRsNative} (ADR-010). */
public final class CryptoRsaChunkRules {
  private CryptoRsaChunkRules() {}

  public static int blockBytes(int modulusBits) {
    return rustanything.CryptorsachunkRsNative.call_blockBytes(modulusBits);
  }

  public static int inputBlockSize(boolean encrypt, int blockBytes, int paddingOverhead) {
    return rustanything.CryptorsachunkRsNative.call_inputBlockSize(
        encrypt, blockBytes, paddingOverhead);
  }

  @SuppressWarnings("unchecked")
  public static byte[] noPaddingBlock(byte[] input, int offset, int length, int blockSize) {
    if (input == null) input = new byte[0];
    return (byte[])
        rustanything.CryptorsachunkRsNative.invoke(
            "noPaddingBlock",
            new rustanything.RustAnythingJson.TypeRef<byte[]>() {}.type(),
            input,
            offset,
            length,
            blockSize);
  }

  public static int chunkCount(int inputLen, int chunkSize) {
    return rustanything.CryptorsachunkRsNative.call_chunkCount(inputLen, chunkSize);
  }
}
