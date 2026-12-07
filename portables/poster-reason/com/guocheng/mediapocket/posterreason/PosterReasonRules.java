package com.guocheng.mediapocket.posterreason;

/**
 * Portable TvPosterImages.reason. The caller classifies the exception:
 * {@code timeout} SocketTimeoutException, {@code dns} UnknownHostException,
 * {@code ssl} SSLException, otherwise {@code other}.
 */
public final class PosterReasonRules {
  private PosterReasonRules() {}

  public static String reason(String kind, String message, String simpleName) {
    if ("timeout".equals(kind)) return "连接或读取超时";
    if ("dns".equals(kind)) return "域名解析失败";
    if ("ssl".equals(kind)) return "TLS连接失败";
    if (message != null
        && (message.matches("HTTP [0-9]{3}")
            || message.equals("返回内容不是图片")
            || message.equals("图片解码失败"))) return message;
    return simpleName == null ? "" : simpleName;
  }
}
