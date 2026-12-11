package com.guocheng.mediapocket;

/**
 * 进度条「已缓存」段门面。纯逻辑在 {@link com.guocheng.mediapocket.buffer.BufferRules}（rust-anything 可移植单元）。
 */
final class BufferRules {
  private BufferRules() {}

  interface Have {
    boolean has(int piece);
  }

  static final int MAX_SCAN = com.guocheng.mediapocket.buffer.BufferRules.MAX_SCAN;
  static final long INTERVAL_MS = com.guocheng.mediapocket.buffer.BufferRules.INTERVAL_MS;

  static long byteAt(long posMs, long durMs, long fileSize) {
    return com.guocheng.mediapocket.buffer.BufferRules.byteAt(posMs, durMs, fileSize);
  }

  static long contiguousEnd(
      long fileOffset, long fileSize, int pieceSize, long fromByte, Have have) {
    return com.guocheng.mediapocket.buffer.BufferRules.contiguousEnd(
        fileOffset, fileSize, pieceSize, fromByte, have == null ? null : have::has);
  }

  static int secondary(long bufferedByte, long fileSize, int max, int progress) {
    return com.guocheng.mediapocket.buffer.BufferRules.secondary(
        bufferedByte, fileSize, max, progress);
  }
}
