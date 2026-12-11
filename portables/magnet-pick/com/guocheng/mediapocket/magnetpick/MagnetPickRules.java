package com.guocheng.mediapocket.magnetpick;

/**
 * Portable MagnetFiles.choose (matching part). The caller has already split each path, decided which
 * entries are video files, and parsed each one's episode (number, season; season -1 when unknown).
 * Season is compared only when both sides know it. Several hits: largest size wins (first one on ties;
 * an entry whose size is not above the current best, including -1, is never picked). Only one video
 * file, or no hit, returns -1.
 */
public final class MagnetPickRules {
  private MagnetPickRules() {}

  public static int pick(
      boolean[] video, int[] gotNumber, int[] gotSeason, long[] sizes, int wantNumber, int wantSeason) {
    if (wantNumber <= 0) return -1;
    int videos = 0, best = -1;
    long bestSize = -1;
    for (int i = 0; i < video.length; i++) {
      if (!video[i]) continue;
      videos++;
      if (gotNumber[i] != wantNumber) continue;
      if (wantSeason >= 0 && gotSeason[i] >= 0 && wantSeason != gotSeason[i]) continue;
      long size = sizes[i];
      if (size > bestSize) {
        bestSize = size;
        best = i;
      }
    }
    return videos <= 1 ? -1 : best;
  }
}
