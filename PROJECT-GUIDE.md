# 随影（MediaPocket）项目说明 —— 给接手的 AI / 开发者

> 0.1.254（code 255）：海报影院精修（方向 A）。首页海报加大、角标统一低调胶囊、去掉「影视仓/Emby」脚注；详情第一屏突出播放胶囊，次要动作缩到次行，技术轨卡与分区标题变轻。陶土/暗金主题不变。没有本环境真机截图。

> 0.1.205（code 206）：`libdetail_split_rs.so` + `libemby_recovery_rs.so` + `libmedia_match_rs.so` 打进 APK（三 ABI）；`DetailSplitRules` / `EmbyRecoveryRules` / `MediaMatchRules` 经对应 `*RsNative` 调 Rust。diff 270/270 + 912/912 + 897/897。player-switch / keyboard / media3-error 等既有 JNI 仍在。

> 0.1.204（code 205）：`libplayer_switch_rs.so` + `libkeyboard_rs.so` + `libmedia3_error_rs.so` 打进 APK（三 ABI）；`PlayerSwitchRules` / `KeyboardRules` / `Media3ErrorRules` 经对应 `*RsNative` 调 Rust。diff 209/209 + 229/229 + 131/131。emby-resume / claw-unpin / market-install 等既有 JNI 仍在。

> 0.1.203（code 204）：`libemby_resume_rs.so` + `libclaw_unpin_rs.so` + `libmarket_install_rs.so` 打进 APK（三 ABI）；`EmbyResumeRules` / `ClawUnpinRules` / `MarketInstallRules` 经对应 `*RsNative` 调 Rust。diff 224/224 + 263/263 + 219/219。decode-policy / player-chrome / playback-failure 等既有 JNI 仍在。

> 0.1.202（code 203）：`libdecode_policy_rs.so` + `libplayer_chrome_rs.so` 打进 APK（三 ABI）；`DecodePolicyRules` / `PlayerChromeRules` 经对应 `*RsNative` 调 Rust。diff 238/238 + 240/240。playback-failure / home-motion / carousel / scene / glass / playback-end / buffer / fullscreen / config-text / rules JNI 仍在。

> 0.1.201（code 202）：`libplayback_failure_rs.so` 打进 APK（三 ABI）；`PlaybackFailureRules` 经 `PlaybackFailureRsNative` 调 Rust。`playback-failure-rs` diff 293/293。home-motion / carousel / scene / glass / playback-end / buffer / fullscreen / config-text / rules JNI 仍在。

> 0.1.200（code 201）：`libhome_motion_rs.so` 打进 APK（三 ABI）；`HomeMotionRules` 经 `HomeMotionRsNative` 调 Rust。`home-motion-rs` diff 1468/1468。carousel / scene / glass / playback-end / buffer / fullscreen / config-text / rules JNI 仍在。

> 0.1.199（code 200）：`libcarousel_rs.so` 打进 APK（三 ABI）；`CarouselRules` 经 `CarouselRsNative` 调 Rust。`carousel-rs` diff 741/741。scene / glass / playback-end / buffer / fullscreen / config-text / rules JNI 仍在。

> 0.1.198（code 199）：`libscene_rs.so` 打进 APK（三 ABI）；`SceneRules` 经 `SceneRsNative` 调 Rust。`scene-rs` diff 420/420。glass / playback-end / buffer / fullscreen / config-text / rules JNI 仍在。

> 0.1.197（code 198）：`libglass_rs.so` 打进 APK（三 ABI）；`GlassRules` 经 `GlassRsNative` 调 Rust。`glass-rs` diff 311/311。playback-end / buffer / fullscreen / config-text / rules JNI 仍在。

> 0.1.196（code 197）：`libplayback_end_rs.so` 打进 APK（三 ABI）；`PlaybackEndRules` 经 `PlaybackEndRsNative` 调 Rust；`unwindDecodeSession` 仍 Java。`playback-end-rs` diff 1765/1765。buffer / fullscreen / config-text / rules JNI 仍在。

> 0.1.195（code 196）：`libbuffer_rs.so` 打进 APK（三 ABI）；`BufferRules.byteAt`/`secondary` 经 `BufferRsNative` 调 Rust（只加 Native，共用 Wire/Error）；`contiguousEnd`+`Have` 仍 Java。`buffer-rs` diff 612/612。fullscreen / config-text / rules JNI 仍在。

> 0.1.194（code 195）：`libfullscreen_rs.so` 打进 APK（三 ABI）；`FullscreenRules` / `VideoFullscreenRules` / `Media3ControlRules` 经 `FullscreenRsNative` 调 Rust（只加 Native，共用 Wire/Error）。`fullscreen-rs` diff 1644/1644。config-text / rules JNI 仍在。真机安装启动通过。

> 0.1.193（code 194）：`libconfig_text_rs.so` 打进 APK（三 ABI），`ConfigTextRules` 经 `ConfigTextRsNative` 调 Rust；共用已有 `rustanything` Wire/Error，不复制第二套（ADR-010）。`rust/config-text-rs` gate 1515/1515。rules-rs JNI 仍在。真机安装启动通过。

> 0.1.192（code 193）：影视仓配置正文抽出 `ConfigTextRules` / `ConfigTextFailed`；`TvBoxConfigText` 改成门面。`rust/config-text-rs` gate 1515/1515。APK 当时仍走纯 Java（JNI 暂缓，见 ADR-009→010）。rules-rs JNI 仍在。没有真机点选。

> 0.1.191（code 192）：`librules_rs.so` 打进 APK（三 ABI），`SpiderComponentRules` 经 JNI 调 Rust；流式 `readComponent` 仍在 Java。JVM 测试加载本机 `.so`。gate 483/483，JVM 117/117。没有真机点选。

> 0.1.190（code 191）：用 rust-anything 开整应用迁移。形状是 Android 库 + JNI（见 `rust/DECISIONS.md`），不是 tools 里的 CLI。首单元是影视仓组件校验 Rules（`SpiderComponentRules`），`TvSpiderRules` 做门面；`rust/rules-rs` 上 `gate` 通过（483/483）。APK 行为与 0.1.189 对齐，尚未装入 JNI。没有签名包，没有真机点选。

> 0.1.189（code 190）：影视仓组件失败能分清下载超限 `size bytes=<已读字节数>`、空正文 `size bytes=0`、`checksum`、`md5-format` 和 `classname`。空白返回只记 `empty` / `empty bytes=<字符数>`。不放宽校验，也不给分类自动重试。诊断见 `docs/superpowers/plans/2026-11-20-tvbox-component-diagnostics.md`。没有签名包，没有真机点选。`VALIDATION.json` 仍是 0.1.187 的真机记录。

> 0.1.184（code 185）：首页导航四个图标统一成细线条，选中只加粗（1.6 → 2.1）不填实；房子去掉门洞。只改 `HomeNavIcon` 和 `BottomNavRules.iconStroke`，文字、底块、滑动、侧轨不变。没有真机验证。

> 0.1.183（code 184）：影视仓片源播到一半失败时自动重连。同一线路重新取播放地址（最多连续 2 次）并从断点续播，再换同一集的其他线路（最多 3 条），都不行才交回跨站查找 / 失败卡片；卡片的「重新连接」对影视仓线路改成重新取地址。入口在 `PlayerOverlay.status` → `FusionReconnect.tick`，规则在 `FusionReconnectRules`。没有真机验证。

> 0.1.182（code 183）：原 0.1.176 的提速搬到最新 main 上，界面和功能不变。反射查找结果缓存（`ReflectCache`），片源文字解析结果复用（`StreamInfo.parse`），正则按表达式缓存（`Rx`），调试日志改到后台线程写，海报磁盘缓存清理最多 30 秒一次；补回 Emby 单集主视觉读错字段的修复。新写反射或正则时走 `ReflectCache` / `Rx`。本机签名包，没有真机验证。

> 0.1.181（code 182）：平板横屏英雄图重新铺满到屏幕左缘，侧轨浮在同一张图上。0.1.180 把全宽图截到侧轨右边，左边露出另一张海报。继续观看等横滑行静止时仍从侧轨右缘开始。0.1.181 没有被远端占用。没有打签名包，没有真机点选。

> 0.1.180（code 181）：底栏评审四项。电视焦点蓝框不再套在首页导航上；选中块连点从半路改道，有 JVM 状态机；平板海报从侧轨右缘开始，标签热区保持 48dp；选中块在量到尺寸之前不画。0.1.180 没有被远端占用。没有打签名包，没有真机点选。

> 0.1.179（code 180）：首页底栏改成参考图那种等宽胶囊。选中是一块中性圆角底，切换时滑过去（约 260ms）。四项都显示图标和文字，不再展开收拢。平板横屏侧轨用同一块，改成上下滑。输入法不再和导航栏 inset 叠在一起。0.1.179 没有被远端占用。没有改播放页控制条，没有打签名包，没有真机点选。

> 0.1.178（code 179）：首页底栏。手机是底部展开胶囊（选中项实心暗金 / 日间陶土，其余只留图标）；平板横屏（最短边和当前宽度都 ≥600dp）改成左缘悬浮侧轨，首页内容左缩 112dp。旋转和分屏保持当前页。0.1.178 没有被远端分支占用。没有改播放页控制条，没有改签名配置。没有打签名包，没有真机点选。

> 0.1.177（code 178）：播放页上下滑。平板拉伸后的 Surface 不再把亮度 / 音量手势吃掉；稍斜的垂直滑动会认，第二指或取消后状态会清掉。0.1.176 / code 177 在 `claude/hot-path-caches-0176`。没有改签名配置。没有打签名包，没有真机点选。

> 0.1.175（code 176）：Emby 从单集打开详情也会拉所属剧的选集；海报铺进状态栏和导航栏，片源卡留在左侧信息列，演职名字改成浅色。0.1.174 / code 175 在 `cursor/subtitle-auto-style-b1d5`，main 尚未合入，所以本版不用 174。没有改签名配置。没有打签名包，没有真机点选。见 `docs/handoff/detail-tablet-0175.md`。

> 0.1.173（code 174）：字幕在没有手动外挂、也没有记住的选择时，开播先打开偏好语言的内嵌；关掉某一集之后这一集保持关闭。字幕设置可调字号、颜色、粗体、描边或底框、位置、第二字幕和延迟。播放页里选集可以直接选片源再起播，不必退回详情页。「更多」改成从按钮下展开的菜单，侧栏是雾面玻璃。普通下一集不会带上一次在播放页选中的片源。自动搜到的插件字幕不会关掉已经打开的内嵌。没有改签名配置。JVM 见 `cinema-ui/VALIDATION.json`。没有打本版签名包，没有真机点选。

> 0.1.169（code 170）：没手动加字幕、也没记住选择时，开播先打开偏好语言的内嵌字幕；关掉某一集之后这一集不再被强制打开。字幕设置可调字号、颜色、粗体、描边或底框、位置、第二字幕的字号和位置，以及字幕延迟。简体 / 繁体可分开偏好。VLC 与内置播放器都只能同时解一条内嵌字幕，第二字幕用外挂文本叠上去。

> 0.1.168（code 169）：详情页「跳至」和换集主视觉。Emby 按 IndexNumber，影视仓先解析选集名再按列表序号。Emby 选集瓦片补 ImageTags，并按 Thumb → Primary → SeriesPrimary → 系列海报兜底，不批量抽帧。不占用 0.1.166。JVM 101 项通过。没有签名包，没有真机点选。见 `docs/handoff/detail-effects-0168.md`。

> 0.1.167（code 168）：Emby 与影视仓详情改成同一套沉浸海报（方向 A）。跳号原因：避开 zcode 测试修补，不占用 0.1.166 / versionCode 167。JVM 101 项通过。没有签名包，没有真机点选。见 `docs/handoff/detail-poster-0167.md`。

> 0.1.165（code 166）：播放页下载记下正在播的影视仓线路；过期续传不会把另一条线路拼进已有文件。批量取消会停掉还在解析的那一集。整季汇总计入事先跳过的集数和原因。错误里的地址在汉字紧贴时也只留主机名。JVM 回归已覆盖。没有打本版签名包，没有真机点选。见 `docs/handoff/download-fixes-0165.md`。

> 0.1.164（code 165）：播放页「更多」可下载当前这一集；Emby 季详情和影视仓选集可批量入队。不支持的片源置灰并写明原因，已在队列或已下完的不重复入队。`cinema-ui/VALIDATION.json` 记录 Windows 签名包已出（签名存在、APK 类校验 passed、JVM 100）。没有真机点选这些菜单。见 `docs/handoff/playback-download-0164.md`。

> 0.1.163（code164）Stremio低速开播接力候选，基于main的0.1.162。保留首选，重排备用源，已知P2P持续低于码率且有备选时提前接力；已有画面等情况不干预。原签名、99/99、七补丁/APK与Android受控用例通过，已安装OPD2401并恢复环境。用户实际试播反馈已出画面，但未做真实BT前后测速。见 `docs/handoff/stremio-startup-0163.md`。

> 0.1.162（code 163）：系统播放器解不了影院音轨时改走 VLC，不改「默认用 VLC」。自动档先硬解，黑屏仍回退软解。杜比视界 Profile 5 留在系统 / Media3。没有在 OPD2401 上重播。

> 0.1.160（code161）：平板智能满屏改为拉伸铺满。最短边 ≥ 600dp 时按窗口宽、高各自缩放，刚好铺满，允许变形，不留黑边、不裁边。手机仍用 0.1.152 的 12% 裁切 / 10% 拉伸。本版做了规则测试，没有在 OPD2401 上重播。

> 0.1.159（code160）曾把平板裁切上限放到 20%。用户不接受裁切和黑边。见 `docs/handoff/tablet-smart-fill-0159.md`。

> 0.1.149（code150）历史验收：基于main的0.1.148 / PR #31，修正ColorOS分屏中播放器强制横屏造成的错误全屏兼容边界。原签名、94/94 JVM、APK校验和16KB对齐通过，已覆盖安装OPD2401；分屏失焦、失败卡片、连续缩放、Media3分屏与播放中回全屏通过，设置与测试环境已恢复。见`docs/handoff/acceptance-0149.md`及其脱敏汇总。
> 0.1.148已修复音频兼容/VLC入口、准备提示与O1侧栏返回。真实P5严格Media3声画已由用户在0.1.147独立样本确认，不能冒充0.1.149重测；真实转码受账号关闭权限限制，仍未通过成功转码验收。早期C1–C4及边界记录保留于0.1.147交接。
> 本仓库是**公开**的：本文不含任何令牌、密码以外的秘密和服务器地址；签名文件不在仓库里（见第 5 节）。

## 协作约定

- 用户要求及时同步 GitHub：每完成并验证一批改动，就创建本地提交并推送对应分支，不只保存在本地。合并 `main` 或发布 APK 按用户指示执行。推送失败时说明原因，保留本地工作；真实账号、令牌、签名密钥及本地配置不得提交。

## 1. 这是什么

随影是用户自用的 Android 影视播放器：Stremio 插件目录、影视仓（TVBox）配置、Emby 媒体库三类片源，VLC 播放，支持选集、字幕（在线搜索 / Whisper 语音生成）、弹幕、P2P、投屏、外部播放器。实测设备包括一加 PJZ110 手机（Android 17，1440×3168）和 OPD2401 平板（Android 16，2120×3000）。

## 2. 架构：基础 APK + Java 扩展层（不是 Gradle 工程）

```
cinema-ui/base.apk          原版 0.1.20：MainActivity / PlayerActivity / GesturePlayerActivity、VLC(libVLC 3.0.22)、
                            jlibtorrent 2.0.12、QuickJS、TorrentEngine 等。它的 dex、so、assets 原样保留（verify 会逐个比对）。
cinema-ui/src/…/mediapocket  扩展层 Java（约 130 个类），与原版同包名，编译成单独的 dex 加进 APK。
cinema-ui/stubs              原版类的编译期桩（只给扩展层编译用，不进 APK）。
cinema-ui/runtime-src|libs  影视仓爬虫运行时（JS / jar 爬虫），build_fusion_runtime.py 编译。
cinema-ui/tools/Patch*.java  对原版 classes.dex 的字节码补丁（dexlib2），每个补丁自带逐条指令自检。
cinema-ui/AndroidManifest.xml 扩展层的清单（入口是 ScrapedMainActivity，播放器仍是原版 GesturePlayerActivity）。
```

扩展层怎么"改"原版：
- **继承覆盖**：ScrapedMainActivity 继承原版 MainActivity，覆盖包内可见方法（同包同类加载器，invoke-virtual 会走到覆盖版本）。
- **反射读写原版字段 / 调原版方法**：`OnlineSubtitleSearch.field(obj,"name")`、`OnlineSubtitleSearch.call(obj,"method",types,args…)`、`SourceSubtitleLoader.set(obj,"field",value)`。原版字段名用 jadx 反编译 `build/original-main.dex` 查（`build-tools/jadx/bin/jadx -d out cinema-ui/build/original-main.dex`）。
- **字节码补丁**（tools/Patch*.java）：HeaderRoute（VLC 不支持自定义请求头 → 本地代理）、TorrentBoost / PieceReads（P2P）、SubtitleSearch、PlaybackOrientation、ClawNet。改补丁前先读对应 Verify 自检。
- **播放页 UI**：PlayerChrome 在原版播放页上挂扩展控件并每拍 `poll()`；PlayerOverlay 重排顶栏 / 底栏；PlayerSidePanel 右侧面板；CinemaMenu / CinemaDialog / CinemaWait 深色菜单、对话框、等待框。

## 3. 目录

| 路径 | 内容 |
| --- | --- |
| `cinema-ui/build_ui.py` | 构建脚本（Linux）。输出 `deliverables/MediaPocket-<版本>-<名>-arm64.apk` |
| `cinema-ui/verify_apk.py` | 构建后校验：类唯一、方法 ABI、版本号、原版代码 / so / assets 未被改动 |
| `cinema-ui/tests/*Test.java` | JVM 单测（`main` 方法）。`scripts/run_tests.sh` 全跑，数量等于该目录下的 `*Test.java`，当前 115 个。通过后写入 `cinema-ui/build/jvm-tests.passed`，`verify_apk.py` 读取这个数字，不再写死次数。 |
| `cinema-ui/README.md` | 每个版本一条更新记录（新的在最上面），写清验证范围 |
| `cinema-ui/VALIDATION.json` | 构建自动生成的校验摘要 |
| `cinema-ui/assets/fusion-default.example.json` | 默认影视仓配置的**脱敏样例**；真实的 `fusion-default.json` 含用户个人令牌，只在本地，已 gitignore |
| `cloud/whisper-srt/server.py` | 用户自己服务器上的 Whisper 字幕服务（默认只监听 127.0.0.1，经 Caddy HTTPS 反代） |
| `scripts/setup_build_tools.sh` | 在 Linux 上从 GitHub 拉齐构建工具到 `build-tools/`（jadx、apktool 的 aapt2、uber-apk-signer 等） |
| `HANDOFF-NEXT-AI.md` | 上一棒的交接（含 Windows 构建链、踩过的坑） |
| `HANDOFF-CODEX-DEVICE.md` | 真机调试任务清单（在 `wip/0.1.98-device-fixes` 分支上） |

## 4. 构建与测试

**Linux**：`sh scripts/setup_build_tools.sh`（一次）→ `python3 cinema-ui/build_ui.py`（无密钥时加 `--unsigned`，否则拒绝写出未签名的正式包）→ `python3 cinema-ui/verify_apk.py` → `sh scripts/run_tests.sh`。
流水线：ecj 编 stubs / src → D8 转 dex（min-api 26）→ dexlib2 补丁原版 dex 并自检 → aapt2 打清单 → zipalign（`-P 16`，16KB 页对齐）→ apksigner 签名 → verify。
**Windows（用户这台电脑）**：用 `cinema-ui/build/build_win.py`（2026-10-28 起随仓库维护，build_ui.py 的 Windows 适配，用 SDK 的 aapt2 / zipalign / d8 / apksigner）。Python 用 `uv.exe run --no-project python`。中文 Windows 上 JDK 默认 GBK：读写文件一律指定 UTF-8。需设 `REA_JADX_JAR` 指向 jadx-1.5.6-all.jar（补丁依赖 dexlib2）；SDK 默认走 `%LOCALAPPDATA%\Android\Sdk`，可用 `ANDROID_SDK_BT` 覆盖。改 build_ui.py 的补丁链后**必须同步 build_win.py**——`verify_apk.py` 的补丁标记断言（2026-10-28 起）会兜底拦截缺补丁的包。详见 HANDOFF-NEXT-AI.md。

**每发一个版本，四处同步**：
1. `cinema-ui/AndroidManifest.xml` 的 `versionCode`（+1）和 `versionName`
2. `build_ui.py` 的 APK 文件名和 `'ui_version'`
3. `verify_apk.py` 的 APK 路径、`match.group(2)=='<code>' and match.group(3)=='<版本>'`、`'main_version_code'`
4. `cinema-ui/README.md` 顶部加一条（做了什么、为什么、测了什么、**没在真机测什么**）

## 5. 数字签名（重要）

覆盖安装要求新 APK 和手机上已装的 APK **用同一把签名**。换签名 = 只能卸载重装 = 用户的观看记录、接口、插件、密钥全部丢失。

| 项 | 值 |
| --- | --- |
| 文件 | `signing.jks`（2.6 KB） |
| 放在哪 | **不在仓库里**（`*.jks` 已 gitignore）。构建默认读 `cinema-ui/signing.jks`，也可用环境变量 `MEDIAPOCKET_KEYSTORE` 指到别处 |
| 用户电脑上的副本 | `%USERPROFILE%\Downloads\suiying-debug\signing.jks`（2026-10-19 放入）；用户 Windows 构建链原本也有一份 |
| 别名（alias） | `mediapocket` |
| 密码 | 密钥库和密钥都是 `android`（已在 build_ui.py 里：`--ks-pass pass:android --key-pass pass:android`） |
| 证书 | `CN=MediaPocket Local Preview`，RSA 2048，SHA256withRSA，有效期到 2054-02-26 |
| 证书 SHA-256 指纹 | `87a44d822580215fff01d604b1fedb31e52d69b42eb85ffbcd8b65aea21783d1` |
| 文件本身 SHA-256 | `5bc425608bd198d671f73924142d3e002830a2bf3362e4234b74350540191890` |
| 包名 | `com.guocheng.mediapocket.next` |

核对：
```
apksigner verify --print-certs 你的.apk        # Signer #1 certificate SHA-256 digest 必须等于上面的证书指纹
keytool -list -v -keystore signing.jks -storepass android   # 别名 mediapocket，SHA256 同上
```
规矩：
- **永远不要提交**签名文件，也不要上传到任何网盘、聊天、issue 或 PR。提交前 `git status` 看一眼有没有 `.jks`。
- 不要生成新签名、不要改别名或密码。找不到签名文件时停下来问用户，不要"先用一个临时签名打包"——那样装不上，用户只能卸载。
- 建议用户自己再备份一份到私人位置（不是公开仓库）。

## 6. 功能地图（类 → 做什么）

| 区域 | 主要类 |
| --- | --- |
| 首页 / 「我的」 | ScrapedMainActivity（入口，继承原版 MainActivity）、HomeChrome、HomeRules、HomeHeroRules、HomeAtmosphere、HeroSwipe、FadeFrame、FrostedBar、SettingsLayout / SettingsRules（「我的」分组）、HomeSources |
| 详情页 | DetailChrome（Stremio）、FusionLibraryActivity（影视仓片库与详情）、EmbyLibraryActivity（Emby 片库与详情），三者同一版式 |
| 片源 | StremioStreams / StremioSourceDialog、FusionCatalog / TvBoxPlay / PlaybackSitePicker / TvSpider*（影视仓）、Emby*（EmbyApi 纯逻辑、EmbyClient 网络、EmbyPlayback 开播与回报进度、EmbyCue 片头片尾 / 章节）、MagnetLinks / MagnetFiles（磁力合集选集）、TorrentProviders / PrivateTorrentAddons（他人 PR 加的，不要动） |
| 播放页 | PlayerChrome（挂件与 poll）、PlayerOverlay（顶 / 底栏、更多菜单、失败卡片）、PlayerSidePanel（字幕 / 音轨 / 选集或版本 / 线路 / 章节）、PlayerGestures（手势）、DecoderSwitch、AutoNext、PlaybackReviewRules（电影版本 vs 剧集）、PlaybackOrientation、FullscreenMode |
| 菜单与弹窗 | CinemaMenu（独立 Dialog 窗口的深色菜单）、CinemaDialog（AlertDialog.Builder 同款写法）、CinemaWait（替代 ProgressDialog） |
| 字幕 / 弹幕 | OnlineSubtitleSearch / OnlineSubtitleController / OnlineSubtitleClient（迅雷免密钥、射手、OpenSubtitles）、SourceSubtitleLoader、WhisperClient、DanmuController / DanDanPlay*（弹弹play，需用户自己的 AppId） |
| 网络 / 加速 | HeaderRoute（本地 127.0.0.1 代理，补 VLC 缺的请求头，m3u8 改写，Range 透传）、RangeAccelerator（多线程分段）、LinkProbe / PlaybackCheck（开播前检查地址）、TorrentBoost / VerifiedPieceReader（P2P） |
| 调试 | DebugLog / DebugText（崩溃 + 运行日志，网址只留主机名）：「我的 › 故障排查 › 调试信息」 |

## 7. 必须知道的坑（都真实踩过）

1. **播放页的触摸被原版吞掉**：`GesturePlayerActivity.dispatchTouchEvent` 只把落在播放器 root 里 Button / SeekBar 上的触摸交给视图，其余当画面手势。所以播放页上的自定义控件要么是 Button，要么放进独立窗口（CinemaMenu 就是 Dialog 窗口）。挂在 `android.R.id.content` 上的普通视图会"看得见点不动"。
2. **VLC 视频面初始化会把根视图重挂到最上层**，叠加层会被压住。
3. **AppFuse / ProxyFileDescriptorCallback.onRead 必须读满请求的字节数**，短读会被当成 EOF（P2P 起播卡住的原因）。
4. **libVLC 3.0.22 不支持 `:http-header`**，需要请求头的地址都走 HeaderRoute。
5. **Emby 令牌**只放在本服务器地址的 `api_key` 参数里，不放请求头（代理跟随 302 会把请求头带到网盘 / CDN）；外部主机地址不加 `api_key`。
6. **影视仓观看记录 id 是按集算的哈希**，按片子归并用 `HomeRules.showKey / dedupeHistory`。
7. 容器 `measure` 必须在子元素全部 add 之后；JDK 在中文 Windows 上 `\b` 正则对中文失效，数字边界用环视。
8. 纯逻辑放 `*Rules` 类（不 import Android），JVM 才能测；引用了 Android 类的类在 JVM 上加载会失败。

## 8. 外部服务与用户数据

- 小雅 AList：用户自托管，地址和令牌只在本地 `fusion-default.json` 和用户手机里。**不要写进仓库、文档、日志或提交信息**。
- Whisper 字幕服务：`cloud/whisper-srt/server.py`，部署在用户自己的服务器；令牌在服务器上，不进仓库。
- 弹弹play / 射手 / OpenSubtitles 的密钥：用户在 App「我的 › 字幕与弹幕」里自己填，代码里不内置任何人的密钥。

## 9. 用户的长期要求

- 用户已要求删除 TorrentClaw 专用入口和饭太硬等后来加的预置源，**不要重新添加**；保留用户自定义接口、插件和观看记录。
- 不能把"构建通过 / 配置可读 / 目录加载成功"当成"能播放"。每次交付写清楚：哪些在真机上验证过，哪些没有。
- 每次修改后给出可**覆盖安装**的 APK（同一签名，见第 5 节）。
- 用户希望直接把事做完，不要列一堆选项让他挑。
- 不要 force push 到 main；推送前检查没有签名文件、`fusion-default.json`、令牌、服务器 IP、本机用户目录路径。

## 10. 当前状态

- 本分支基于 main `18473e9`（0.1.130 / code 131），候选 0.1.131 / code 132，界面改版覆盖首页、详情、「我的」和播放页。
- 用户已明确只维护新版 `com.guocheng.mediapocket.next`，不再继续旧包候选。旧版本真机记录仅作历史证据，不能当作新版验收。
- 暖白陶土标题随包内置 Noto Serif SC Regular，许可与来源位于 `cinema-ui/assets/fonts/`。已有外观偏好保留；新装默认暖白陶土。
- 出包与真机验证结果以本版更新记录和 `cinema-ui/VALIDATION.json` 为准。大改使用独立分支与 PR，由用户合并。

## 多个 AI 协作规则（2026-10-22 起）

Claude、Codex、Cursor 会同时在这个仓库工作，此前出现过两次版本号相撞。约定：
1. 开工前先 `git fetch` 并基于最新 `origin/main`；动手前在 README 顶部看清当前版本号。
2. 版本号只在出包时才加，出包后**立刻推送**，不要在本地攒多个版本。下一个版本号 = main 上的版本 + 1。
3. 推送前再 `git fetch` 一次；main 有了别人的新提交就先合并、重新构建测试，再推。
4. 改动较大或会持续多轮时用分支 + PR，由用户合并；小修直接进 main。
5. 每次出包都要在 cinema-ui/README.md 顶部写更新记录，并跑 `scripts/run_tests.sh` 与 `verify_apk.py`。


## 界面改进待办（2026-10-22 参考 Findroid、Fladder、Streamyfin、Wholphin 整理）

已做（0.1.122–0.1.124）：Emby 详情页规格标签、操作按钮行、演职员、剧集缩略图卡片；拖动预览（两个播放页）；继续观看合并下一集与剧照卡片；全站加载骨架和图片淡入；更多类似；字幕样式；服务器管理列表。
0.1.124 补完：Jellyfin Trickplay 预览；HDR 片源字幕调暗；「我的」页概览卡片与分隔线；搜索 / 分类骨架。以下 7 项均已完成，剩余工作是真机验证。
待做，按价值排序：
1. 拖动进度条时显示画面预览（Emby BIF / Jellyfin Trickplay；仓库已有 BifIndex）。
2. 首页「继续观看」与「下一集」可合并为一行；卡片用横版剧照而不是竖版海报（Wholphin）。
3. 影视仓详情页同样改成剧集卡片 + 骨架（目前只改了 Emby）。
4. 首页、媒体库、搜索的加载都换成骨架；图片加载完成淡入。
5. 「更多类似」推荐行（Emby /Items/{id}/Similar）。
6. 字幕样式设置（字号、描边、底色、位置），HDR 片源单独一套（Wholphin）。
7. 「我的」页按 Material 3 列表样式重做；Emby 服务器管理页去掉整行大按钮，改成列表项 + 右侧菜单。
