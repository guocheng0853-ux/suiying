package com.guocheng.mediapocket.piecedeadlines;

/** PieceDeadlinesRules for the APK via {@link rustanything.PiecedeadlinesRsNative} (ADR-010). */
public final class PieceDeadlinesRules {
  private PieceDeadlinesRules() {}

  public static final int MAX = 4096;

  public static long dueAt(long now, int delay) {
    return rustanything.PiecedeadlinesRsNative.call_dueAt(now, delay);
  }

  public static boolean keepOld(long oldDue, long now, long due) {
    return rustanything.PiecedeadlinesRsNative.call_keepOld(oldDue, now, due);
  }

  public static long[] advance(int[] pieces, long[] dues, int piece, int delay, long now) {
    return rustanything.PiecedeadlinesRsNative.call_advance(pieces, dues, piece, delay, now);
  }

  public static long[] clear(int[] pieces, long[] dues, int piece) {
    return rustanything.PiecedeadlinesRsNative.call_clear(pieces, dues, piece);
  }

  public static long[] reset() {
    return rustanything.PiecedeadlinesRsNative.call_reset();
  }
}
