package com.guocheng.mediapocket;

/**
 * Roku BIF（Binary Index Format）只读解析。公开格式：8 字节魔数、版本、帧数、时间乘数、
 * 44 字节保留，然后是帧数+1 条索引（时间戳、绝对偏移），帧体是 JPEG。
 * 服务器没生成预览时调用方拿到 null，不显示缩略图。
 * 可移植子集在 {@link com.guocheng.mediapocket.bif.BifIndexRules}。
 */
final class BifIndex {
  static final byte[] MAGIC = {
    (byte) 0x89, 'B', 'I', 'F', 0x0d, 0x0a, 0x1a, 0x0a
  };
  final long[] timeMs;
  final int[] offset;
  final byte[] file;

  private BifIndex(long[] timeMs, int[] offset, byte[] file) {
    this.timeMs = timeMs;
    this.offset = offset;
    this.file = file;
  }

  static BifIndex parse(byte[] file) {
    if (!com.guocheng.mediapocket.bif.BifIndexRules.parseOk(file)) return null;
    long[] times = com.guocheng.mediapocket.bif.BifIndexRules.parseTimes(file);
    int[] off = com.guocheng.mediapocket.bif.BifIndexRules.parseOffsets(file);
    if (times == null || off == null) return null;
    return new BifIndex(times, off, file);
  }

  int size() {
    return timeMs.length;
  }

  /** 不晚于 timeMs 的那一帧；还没到第一帧时用第一帧。 */
  int nearest(long atMs) {
    return com.guocheng.mediapocket.bif.BifIndexRules.nearest(timeMs, atMs);
  }

  byte[] jpeg(int index) {
    return com.guocheng.mediapocket.bif.BifIndexRules.jpeg(file, offset, index);
  }

  static int u32(byte[] d, int at) {
    return com.guocheng.mediapocket.bif.BifIndexRules.u32(d, at);
  }
}
