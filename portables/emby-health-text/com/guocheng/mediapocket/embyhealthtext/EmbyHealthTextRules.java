package com.guocheng.mediapocket.embyhealthtext;

/**
 * Portable EmbyHealthCheck.httpReason and stateName.
 * States use the same numbers as EmbyHealthCheck: WAIT=0, RUNNING=1, PASS=2, FAIL=3, SKIP=4.
 */
public final class EmbyHealthTextRules {
  private EmbyHealthTextRules() {}

  static final int WAIT = 0, RUNNING = 1, PASS = 2, FAIL = 3, SKIP = 4;

  public static String httpReason(int code) {
    return "HTTP " + code
        + (code == 401 ? "：登录已失效，请重新登录"
            : code == 403 ? "：服务器拒绝访问，请检查账号权限"
            : code == 404 ? "：接口或影片不存在"
            : code == 409 ? "：服务器存在播放会话限制"
            : code >= 500 ? "：服务器暂时出错"
            : "：请求未成功");
  }

  public static String stateName(int s) {
    return s == RUNNING ? "检查中" : s == PASS ? "通过" : s == FAIL ? "未通过" : s == SKIP ? "未检查" : "等待";
  }
}
