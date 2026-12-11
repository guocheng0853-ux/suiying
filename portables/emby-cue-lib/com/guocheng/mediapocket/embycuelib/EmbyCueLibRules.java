package com.guocheng.mediapocket.embycuelib;

import java.util.ArrayList;

/**
 * Portable EmbyCue library/backup/retry helpers (no org.json / Throwable).
 * Callers unwrap Throwable and walk JSON before calling.
 */
public final class EmbyCueLibRules {
  private EmbyCueLibRules() {}

  public static boolean hidden(String[] ids, String libraryId) {
    if (ids == null || libraryId == null) return false;
    for (String id : ids) {
      if (libraryId.equals(id)) return true;
    }
    return false;
  }

  public static String[] toggleHidden(String[] hidden, String libraryId) {
    ArrayList<String> out = new ArrayList<>();
    boolean found = false;
    if (hidden != null) {
      for (String id : hidden) {
        if (id == null || id.isEmpty()) continue;
        if (id.equals(libraryId)) found = true;
        else out.add(id);
      }
    }
    if (!found && libraryId != null && !libraryId.isEmpty()) out.add(libraryId);
    return out.toArray(new String[0]);
  }

  /** Non-empty trimmed lines from a multiline backup text. */
  public static String[] backupLines(String text) {
    ArrayList<String> out = new ArrayList<>();
    if (text == null) return out.toArray(new String[0]);
    for (String line : text.split("\\r?\\n")) {
      String s = line.trim();
      if (!s.isEmpty()) out.add(s);
    }
    return out.toArray(new String[0]);
  }

  /**
   * Root exception class simple name + message after cause unwrap.
   * Matches SocketTimeout/UnknownHost/Connect/SSLException, HTTP 5xx, and Chinese play-info
   * failure phrases.
   */
  public static boolean retryable(String rootClass, String message) {
    if (rootClass == null) rootClass = "";
    if (message == null) message = "";
    if (rootClass.equals("SocketTimeoutException")
        || rootClass.equals("UnknownHostException")
        || rootClass.equals("ConnectException")
        || rootClass.equals("SSLException")
        || rootClass.equals("SSLHandshakeException")
        || rootClass.equals("SSLPeerUnverifiedException")) {
      return true;
    }
    return message.startsWith("HTTP 5")
        || message.contains("没有可播放")
        || message.contains("没有返回播放信息")
        || message.contains("没有返回可播放");
  }
}
