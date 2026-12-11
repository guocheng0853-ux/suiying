package com.guocheng.mediapocket.buffer;

/**
 * BufferRules for the APK: {@code byteAt}/{@code secondary} via {@link rustanything.BufferRsNative};
 * {@link Have}/{@code contiguousEnd} stay in Java (callback form; ADR-010 — only BufferRsNative added).
 */
public final class BufferRules {
  private BufferRules() {}

  /** Piece presence for the torrent window; index is absolute piece id. */
  @FunctionalInterface
  public interface Have {
    boolean has(int piece);
  }

  /** 一次最多看这么多分块，避免每次刷新都调用上万次。 */
  public static final int MAX_SCAN = 4096;
  /** VLC 刷新是 250ms 一次，缓存段 1 秒算一次就够。 */
  public static final long INTERVAL_MS = 1000;

  /** 播放位置换成文件内字节位置（按平均码率）。 */
  public static long byteAt(long posMs, long durMs, long fileSize) {
    return rustanything.BufferRsNative.call_byteAt(posMs, durMs, fileSize);
  }

  /**
   * 从 fromByte 起连续已下载到的文件内字节位置；起点所在分块还没下好就返回 fromByte。
   * Kept in Java — {@link Have} is a callback (rust-anything js_only).
   */
  public static long contiguousEnd(
      long fileOffset, long fileSize, int pieceSize, long fromByte, Have have) {
    if (pieceSize <= 0 || fileSize <= 0 || have == null) return 0;
    long from = Math.max(0, Math.min(fileSize, fromByte));
    int p = (int) ((fileOffset + from) / pieceSize);
    int last = (int) ((fileOffset + fileSize - 1) / pieceSize);
    int scanned = 0;
    while (p <= last && scanned < MAX_SCAN && have.has(p)) {
      p++;
      scanned++;
    }
    if (scanned == 0) return from;
    return Math.min(fileSize, Math.max(from, (long) p * pieceSize - fileOffset));
  }

  /** Dense-array form; Rust port for recording / optional callers. */
  public static long contiguousEndPieces(
      long fileOffset, long fileSize, int pieceSize, long fromByte, boolean[] have) {
    return rustanything.BufferRsNative.call_contiguousEndPieces(
        fileOffset, fileSize, pieceSize, fromByte, have);
  }

  /** 已缓存到的字节位置换成进度条刻度（0..max）；不会小于已播放刻度。 */
  public static int secondary(long bufferedByte, long fileSize, int max, int progress) {
    return rustanything.BufferRsNative.call_secondary(bufferedByte, fileSize, max, progress);
  }
}
