package com.guocheng.mediapocket;

/** 音量 / 亮度指示图标，画在 24×24 盒子里。播放页和预览脚本共用同一组路径。 */
final class LevelIconGeometry {
  static final int MUTE = com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.MUTE,
      LOW = com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.LOW,
      MID = com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.MID,
      HIGH = com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.HIGH,
      SUN = com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.SUN;

  interface Sink {
    void fill(float[] xy);

    void stroke(float[] xy);

    void circle(float cx, float cy, float r);

    void line(float x1, float y1, float x2, float y2);
  }

  private LevelIconGeometry() {}

  static int volume(int percent) {
    return com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.volume(percent);
  }

  /** Sink drawing stays in Java; geometry comes from Rust {@code drawOps}. */
  static void draw(int type, Sink s) {
    float[][] ops = com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.drawOps(type);
    for (float[] op : ops) {
      int code = (int) op[0];
      if (code == com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.OP_FILL) {
        float[] xy = new float[op.length - 1];
        System.arraycopy(op, 1, xy, 0, xy.length);
        s.fill(xy);
      } else if (code == com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.OP_STROKE) {
        float[] xy = new float[op.length - 1];
        System.arraycopy(op, 1, xy, 0, xy.length);
        s.stroke(xy);
      } else if (code == com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.OP_CIRCLE) {
        s.circle(op[1], op[2], op[3]);
      } else if (code == com.guocheng.mediapocket.levelicon.LevelIconGeometryRules.OP_LINE) {
        s.line(op[1], op[2], op[3], op[4]);
      }
    }
  }
}
