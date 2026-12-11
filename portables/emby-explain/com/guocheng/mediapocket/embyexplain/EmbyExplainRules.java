package com.guocheng.mediapocket.embyexplain;

import java.util.Locale;

/**
 * Portable EmbyApi.explain core (no Throwable). Callers unwrap causes and map exception kinds.
 * CLIENT_ERROR body uses a self-contained clientNotice copy (same rules as EmbyTextRules).
 */
public final class EmbyExplainRules {
  public static final String CLIENT_ERROR = "EMBY_CLIENT ";

  private EmbyExplainRules() {}

  /** Same sanitize/gate as EmbyTextRules.clientNotice. */
  public static String clientNotice(String raw) {
    String text = raw == null ? "" : raw.replace('\r', ' ').replace('\n', ' ').trim();
    text =
        text.replaceAll("(?i)access[_ ]?token[=:]\\S+", "")
            .replaceAll("\\b[0-9a-fA-F]{20,}\\b", "…")
            .trim();
    boolean named = text.contains("客户端") || text.toLowerCase(Locale.ROOT).contains("client");
    if (text.isEmpty()
        || !named
        || text.length() > 80
        || text.indexOf('<') >= 0
        || text.indexOf('{') >= 0) {
      return "服务器不允许这个客户端";
    }
    return text;
  }

  /**
   * @param illegalArg outer throwable is IllegalArgumentException with non-empty message
   * @param timeout SocketTimeout on root or outer
   * @param unknownHost UnknownHost on root or outer
   * @param connect ConnectException on root or outer
   * @param ssl SSLException on root or outer
   * @param message root-cause message (never null; use "")
   */
  public static String explain(
      boolean isNull,
      boolean illegalArg,
      String illegalMsg,
      boolean timeout,
      boolean unknownHost,
      boolean connect,
      boolean ssl,
      String message) {
    if (isNull) return "未知错误";
    if (illegalArg) {
      if (illegalMsg != null && !illegalMsg.isEmpty()) return illegalMsg;
    }
    if (message == null) message = "";
    if (timeout) return "连接服务器超时，请稍后重试";
    if (unknownHost) return "找不到服务器，请检查地址是否正确";
    if (connect) return "无法连接服务器，请检查地址、端口和网络";
    if (ssl) return "安全连接失败，请检查 https 证书或改用 http";
    if (message.startsWith("HTTP 401")) return "用户名或密码不正确";
    if (message.startsWith(CLIENT_ERROR)) {
      return clientNotice(message.substring(CLIENT_ERROR.length()));
    }
    if (message.startsWith("HTTP 403")) return "服务器拒绝访问，请检查账号权限";
    if (message.startsWith("HTTP 404")) return "服务器没有这个接口，请确认地址指向 Emby";
    if (message.startsWith("HTTP 409")) {
      return "服务器拒绝了这次播放（HTTP 409"
          + (message.length() > 8 ? "，服务器说：" + message.substring(9).trim() : "")
          + "）。共享服务器常限制同时播放的路数或设备数：关掉其他正在播的设备，等一两分钟再试。";
    }
    if (message.startsWith("HTTP ")) return "服务器返回错误（" + message + "）";
    if (message.contains("账号") || message.contains("地址") || message.contains("播放")) return message;
    return "无法完成请求，请检查网络后重试";
  }
}
