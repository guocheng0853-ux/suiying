package com.guocheng.mediapocket.linkprobereason;

import java.net.URL;

/**
 * Portable {@code LinkProbe.host} / cause-leaf {@code LinkProbe.reason}.
 *
 * <p>{@code category} is chosen by the host after unwrapping causes: {@code timeout}, {@code dns},
 * {@code ssl}, {@code connect}, or {@code other}.
 */
public final class LinkProbeReasonRules {
  private LinkProbeReasonRules() {}

  /** Host of {@code url}, or {@code "服务器"} when the URL cannot be parsed. */
  public static String host(String url) {
    try {
      return new URL(url).getHost();
    } catch (Exception e) {
      return "服务器";
    }
  }

  /**
   * Human reason for a leaf failure. Known categories return fixed Chinese; otherwise redact URLs
   * in {@code message}, or fall back to {@code leafSimpleName} when the message is null.
   */
  public static String reason(String category, String leafSimpleName, String message) {
    if ("timeout".equals(category)) return "超时";
    if ("dns".equals(category)) return "域名解析失败";
    if ("ssl".equals(category)) return "TLS/证书错误";
    if ("connect".equals(category)) return "连接被拒绝";
    if (message == null) return leafSimpleName;
    return message.replaceAll("https?://\\S+", "[地址]");
  }
}
