package com.guocheng.mediapocket;

import java.util.LinkedHashMap;

/**
 * Preserve the earliest pending deadline across overlapping read-ahead requests.
 * A recorded deadline only suppresses later calls while it is still pending: once it has
 * expired (libtorrent may have cleared it after hash failure / seek / piece completion),
 * the next request re-arms it. Callers can also clear() a piece or reset() everything.
 * Logic in {@link com.guocheng.mediapocket.piecedeadlines.PieceDeadlinesRules}.
 */
public final class PieceDeadlines {
  private final LinkedHashMap<Integer, Long> deadlines = new LinkedHashMap<Integer, Long>();

  public synchronized boolean advance(int piece, int delay, long now) {
    int[] pieces = new int[deadlines.size()];
    long[] dues = new long[deadlines.size()];
    int i = 0;
    for (java.util.Map.Entry<Integer, Long> e : deadlines.entrySet()) {
      pieces[i] = e.getKey();
      dues[i] = e.getValue();
      i++;
    }
    long[] flat =
        com.guocheng.mediapocket.piecedeadlines.PieceDeadlinesRules.advance(
            pieces, dues, piece, delay, now);
    boolean advanced = flat[0] != 0;
    int n = (int) flat[1];
    deadlines.clear();
    for (int j = 0; j < n; j++) {
      deadlines.put((int) flat[2 + j * 2], flat[3 + j * 2]);
    }
    return advanced;
  }

  public synchronized void clear(int piece) {
    int[] pieces = new int[deadlines.size()];
    long[] dues = new long[deadlines.size()];
    int i = 0;
    for (java.util.Map.Entry<Integer, Long> e : deadlines.entrySet()) {
      pieces[i] = e.getKey();
      dues[i] = e.getValue();
      i++;
    }
    long[] flat =
        com.guocheng.mediapocket.piecedeadlines.PieceDeadlinesRules.clear(pieces, dues, piece);
    int n = (int) flat[0];
    deadlines.clear();
    for (int j = 0; j < n; j++) {
      deadlines.put((int) flat[1 + j * 2], flat[2 + j * 2]);
    }
  }

  public synchronized void reset() {
    com.guocheng.mediapocket.piecedeadlines.PieceDeadlinesRules.reset();
    deadlines.clear();
  }
}
