package com.guocheng.mediapocket.levelicon;

/**
 * Volume / brightness icon geometry in a 24×24 box. {@code drawOps} flattens the former Sink
 * callbacks into rows: opcode then payload ({@code 1=fill}, {@code 2=stroke}, {@code 3=circle},
 * {@code 4=line}).
 */
public final class LevelIconGeometryRules {
  private LevelIconGeometryRules() {}

  public static final int MUTE = 1, LOW = 2, MID = 3, HIGH = 4, SUN = 5;
  public static final int OP_FILL = 1, OP_STROKE = 2, OP_CIRCLE = 3, OP_LINE = 4;

  public static int volume(int percent) {
    if (percent <= 0) return MUTE;
    if (percent < 34) return LOW;
    if (percent < 67) return MID;
    return HIGH;
  }

  public static float[][] drawOps(int type) {
    java.util.ArrayList<float[]> out = new java.util.ArrayList<>();
    if (type == SUN) {
      out.add(new float[] {OP_CIRCLE, 12f, 12f, 3.6f});
      for (int i = 0; i < 8; i++) {
        double a = Math.PI * i / 4.0;
        float c = (float) Math.cos(a), n = (float) Math.sin(a);
        out.add(
            new float[] {
              OP_LINE, 12f + c * 6.5f, 12f + n * 6.5f, 12f + c * 9.6f, 12f + n * 9.6f
            });
      }
      return out.toArray(new float[0][]);
    }
    out.add(new float[] {OP_FILL, 3.5f, 9f, 3.5f, 15f, 8f, 15f, 13.2f, 19.2f, 13.2f, 4.8f, 8f, 9f});
    if (type == MUTE) {
      out.add(new float[] {OP_LINE, 16.2f, 8.4f, 21.4f, 15.6f});
      out.add(new float[] {OP_LINE, 21.4f, 8.4f, 16.2f, 15.6f});
      return out.toArray(new float[0][]);
    }
    out.add(new float[] {OP_STROKE, 16.2f, 10.2f, 17.8f, 12f, 16.2f, 13.8f});
    if (type == LOW) return out.toArray(new float[0][]);
    out.add(new float[] {OP_STROKE, 18.6f, 8.2f, 20.8f, 12f, 18.6f, 15.8f});
    if (type == MID) return out.toArray(new float[0][]);
    out.add(new float[] {OP_STROKE, 20.6f, 6.2f, 23.2f, 12f, 20.6f, 17.8f});
    return out.toArray(new float[0][]);
  }
}
