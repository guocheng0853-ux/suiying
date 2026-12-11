package com.guocheng.mediapocket.dlnastatetext;

/** Portable DlnaCastDialog.stateText: TV-reported AVTransport state to the sentence shown to the user. */
public final class DlnaStateTextRules {
  private DlnaStateTextRules() {}

  public static String stateText(String state) {
    switch (state) {
      case "PLAYING":
        return "电视报告：播放中";
      case "PAUSED_PLAYBACK":
        return "电视报告：已暂停";
      case "STOPPED":
        return "电视报告：已停止；若未出画面，请尝试其他片源或格式";
      case "TRANSITIONING":
        return "电视报告：正在准备播放";
      case "NO_MEDIA_PRESENT":
        return "电视报告：未载入媒体";
      default:
        return "电视返回状态：" + (state.isEmpty() ? "未知" : state);
    }
  }
}
