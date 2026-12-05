package com.guocheng.mediapocket.jsongson;

/** Pure rules over values projected by Gson. */
public final class JsonGsonRules {
  private JsonGsonRules() {}

  /** Kind 1 is an array and kind 2 is a string primitive. */
  public static boolean isEmpty(int kind, int arraySize, String text) {
    if (kind == 1) return arraySize == 0;
    if (kind == 2) return text.trim().isEmpty();
    return true;
  }

  /** Packs the leading and trailing UTF-16 units removed by String.trim. */
  public static long trimBounds(String text) {
    int start = 0, end = text.length();
    while (start < end && text.charAt(start) <= ' ') start++;
    while (end > start && text.charAt(end - 1) <= ' ') end--;
    return ((long) start << 32) | (text.length() - end);
  }

  public static long[] trimBatch(String[] values) {
    long[] result = new long[values.length];
    for (int i = 0; i < values.length; i++) result[i] = trimBounds(values[i]);
    return result;
  }

  public static int listMode(boolean present, boolean object) {
    return !present ? 0 : object ? 1 : 2;
  }

  public static int objectMode(boolean empty, boolean primitive) {
    return empty ? 0 : primitive ? 1 : 2;
  }
}
