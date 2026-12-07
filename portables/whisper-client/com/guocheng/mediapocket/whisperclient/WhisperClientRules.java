package com.guocheng.mediapocket.whisperclient;

/** Portable WhisperClient helpers: base URL trimming, job / srt URLs and the status label. */
public final class WhisperClientRules {
  private WhisperClientRules() {}

  public static String trim(String base) {
    String s = base == null ? "" : base.trim();
    while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
    return s;
  }

  public static String jobUrl(String base) {
    return trim(base) + "/job";
  }

  public static String srtUrl(String base, String id) {
    return trim(base) + "/srt/" + id;
  }

  public static String statusLabel(String status) {
    if (status == null) return "";
    switch (status) {
      case "queued": return "排队中";
      case "downloading": return "云端下载视频";
      case "transcribing": return "语音识别中";
      case "done": return "完成";
      case "failed": return "失败";
    }
    return status;
  }
}
