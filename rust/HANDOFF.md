# Handoff — 随影 rust-anything PR #61

**停在：** `0.1.250` / versionCode `251`（2026-12-04）  
**状态：** APK 已签名；手机 + 平板均已安装。

## 当前版本

| 项 | 值 |
|---|---|
| versionName | `0.1.250` |
| versionCode | `251` |
| 包名 | `com.guocheng.mediapocket.next` |
| APK | `C:\mp\deliverables\MediaPocket-0.1.250-hide-gesturebar-jni-arm64.apk` |
| Worktree | `C:\Users\李俊飞\Documents\ChatGPT\suiying\.worktrees\rust-anything-whole-app-26d5` |
| 打包根 | **`C:\mp\cinema-ui`** |

## 本包轮次（0.1.250）

| 改动 | 说明 |
|---|---|
| 视频幕底系统手势条 | `VideoFullscreen.hideBars` 加强全屏/透明导航栏；`GesturePlayerActivity` 改 Fullscreen 主题 |
| 此前 0.1.248–249 | episodeactions / onlinesubtitlehit JNI；字幕底框不再全宽 |

## 下一轮候选（0.1.251+）

1. Backup encode 单元格组装 / wrap / AES 仍留 Java
2. OnlineSubtitle Hit/JSON 解析、Aggregate/Home 门面 stay Java
3. runtime-src 纯逻辑 leftovers
4. 平板上确认幕底手势条已藏住
