package com.guocheng.mediapocket;

/**
 * 详情页分栏门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.detailsplit.DetailSplitRules}（rust-anything 可移植单元）。
 */
final class DetailSplitRules {
  private DetailSplitRules() {}

  static int[] restore(int savedLeft, int savedRight) {
    return com.guocheng.mediapocket.detailsplit.DetailSplitRules.restore(savedLeft, savedRight);
  }

  static int leftColumn(int screen, int insetL, int insetR, int gap) {
    return com.guocheng.mediapocket.detailsplit.DetailSplitRules.leftColumn(
        screen, insetL, insetR, gap);
  }
}