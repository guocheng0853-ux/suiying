package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 24×24 播放图标。线宽固定 2，画进 24dp 的盒子里就是 2dp。
 * 上一集是竖条加向左的三角，下一集是向右的三角加竖条。画面比例是四角框，不是外链箭头。
 */
final class PlayerIconPaths {
  static final float BOX = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.BOX,
      STROKE = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.STROKE;
  static final int POLY = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.POLY,
      FILL = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.FILL,
      ROUND = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.ROUND,
      FILL_ROUND = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.FILL_ROUND,
      OVAL = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.OVAL,
      FILL_OVAL = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.FILL_OVAL,
      TEXT = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.TEXT;

  static final class Shape {
    final int kind;
    final float[] p;
    final String text;

    Shape(int kind, float[] p) {
      this.kind = kind;
      this.p = p;
      this.text = null;
    }

    Shape(String text, float[] p) {
      this.kind = TEXT;
      this.p = p;
      this.text = text;
    }
  }

  private static final List<Shape>[] CACHE = new List[18];

  private PlayerIconPaths() {}

  static List<Shape> of(int type) {
    if (type > 0 && type < CACHE.length && CACHE[type] != null) return CACHE[type];
    List<Shape> built = build(type);
    if (type > 0 && type < CACHE.length) CACHE[type] = built;
    return built;
  }

  /** 三角尖朝哪边：-1 向左，1 向右，0 不是这种三角。闭合三角会把起点再写一遍，仍然只看前三个顶点。 */
  static int direction(int type) {
    return com.guocheng.mediapocket.playericon.PlayerIconPathsRules.direction(type);
  }

  /** 右上角甩出屏幕的斜箭头。画面比例图标不能长这样。 */
  static boolean externalArrow(int type) {
    return com.guocheng.mediapocket.playericon.PlayerIconPathsRules.externalArrow(type);
  }

  static boolean insideBox(int type) {
    return com.guocheng.mediapocket.playericon.PlayerIconPathsRules.insideBox(type);
  }

  /** Geometry from Rust via {@link com.guocheng.mediapocket.playericon.PlayerIconPathsRules}. */
  private static List<Shape> build(int type) {
    float[][] rows = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.shapes(type);
    String[] texts = com.guocheng.mediapocket.playericon.PlayerIconPathsRules.shapeTexts(type);
    List<Shape> s = new ArrayList<>(rows == null ? 0 : rows.length);
    if (rows == null) return Collections.unmodifiableList(s);
    for (int i = 0; i < rows.length; i++) {
      float[] row = rows[i];
      if (row == null || row.length == 0) continue;
      int kind = (int) row[0];
      float[] pts = new float[row.length - 1];
      System.arraycopy(row, 1, pts, 0, pts.length);
      if (kind == TEXT) {
        String text = texts != null && i < texts.length ? texts[i] : "";
        s.add(new Shape(text == null ? "" : text, pts));
      } else {
        s.add(new Shape(kind, pts));
      }
    }
    return Collections.unmodifiableList(s);
  }
}
