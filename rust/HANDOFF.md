# Handoff — 随影（MediaPocket）整体项目：Rust 迁移 · 交接给 WorkBuddy

更新：2026-12-07 · 当前停在 **`0.1.280` / versionCode `281`**
接手后先读本文，再读 `rust/DECISIONS.md`（ADR-001…010）、`rust/MAP.md`（每个单元的状态表）、`rust/GLOSSARY.md`。

---

## 0. 先看这三件事

1. **源码已分批提交到本地分支，但还没有推到 GitHub；`.so` 还没有入库。**
   - 本地 `HEAD` = 在 `e37b4f4`（"Extract LinkProbe.firstUri…"，对应 0.1.261）之上多 3 个提交，覆盖 0.1.262–0.1.280：① `portables/` + `rust/` 的 crate 源码与证据；② `cinema-ui/src/` 的壳、`*RsNative` 和 Facade 改动；③ 版本号与 `rust/*.md`。
   - `origin/cursor/rust-anything-whole-app-26d5` 仍停在 `e37b4f4`，ahead 3 / behind 0。
   - **仍未提交**：`cinema-ui/runtime-native/` 下 96 个新 `.so`（每个单元 × 3 个 ABI）。入库 / Git LFS / 不入库，待用户决定；仓库此前已经跟踪了 330 个 `.so`。
   - 构建**从来没有搬到 GitHub**：打包、编译、安装全部在本机跑，没有 CI。
   - `gh` 没登录（`gh auth login` 或设置 `GH_TOKEN`）。仓库：`https://github.com/guocheng0853-ux/suiying.git`，PR #61。
   - 推送前先定 `.so` 怎么处理；不要在没确认的情况下 `git add -A`。
2. **这个项目不是“整个 App 重写成 Rust”**：是把可移植的纯逻辑一块块搬进 Rust，用 JNI 装进现有 APK。UI、VLC、jlibtorrent、`base.apk` 都不动（ADR-001/002/007）。
3. **最近几轮没有跑完整 `gate`**，只做了 `record → host build → diff`（全部 100% 通过）。原因：`gate` 在 Cursor 沙箱里会因路径失败，而主机构建和 diff 是通的。接手后想补严格证明，可以对已落地的 crate 在本机补跑 `gate`（fmt / clippy -D warnings / cargo test）。

---

## 1. 目标与形态

- 目标：把 MediaPocket 里所有可移植的纯逻辑用 Rust 重写，每个单元都有 rust-anything 的录制回放证明。
- 形态：**Android 库 + JNI**。Java 侧保留一个同名同签名的薄壳（`Rules` 类），内部调 `rustanything.<Name>RsNative` → `lib<name>_rs.so`。调用方（Activity、各种 Facade）一行不用改。
- 等价标准（ADR-004）：对录制的用例逐字符一致，不放宽浮点，不自动重试；异常类型和消息也要一致。
- 不做：`base.apk` 里的原生库、Media3、Activity/View UI、`cinema-ui/tools/*` 的 dex 补丁工具、stubs。

## 2. 当前状态

| 项 | 值 |
|---|---|
| versionName / versionCode | `0.1.280` / `281` |
| 包名 | `com.guocheng.mediapocket.next` |
| 最新 APK | `C:\mp\deliverables\MediaPocket-0.1.280-dlna-mime-jni-arm64.apk`（另保留 0.1.278、0.1.279 作回退） |
| 已安装设备 | `11a279bc`、`cf1de64e`（都是 0.1.280） |
| Rust crate 数 | 106（`rust/*-rs`） |
| portables 数 | 155（`portables/*`） |
| JNI 桥 `*RsNative.java` | 161 |
| 每个 ABI 的 `.so` | 162（arm64-v8a、armeabi-v7a、x86_64 各一套） |
| 分支 | `cursor/rust-anything-whole-app-26d5`（工作树：`C:\Users\李俊飞\Documents\ChatGPT\suiying\.worktrees\rust-anything-whole-app-26d5`） |

### 0.1.280 这一轮（刚完成，已装机）

| 改动 | 迁到 | diff |
|---|---|---|
| `DlnaCastDialog.stateText` | `dlnastatetext-rs` | 221/221 |
| `DlnaClient.escape`（XML 转义） | `dlnaxmlescape-rs` | 216/216 |
| `PlaybackBackend.mime`（音频编码 → MIME） | `playbackmime-rs` | 223/223 |

### 0.1.274–0.1.279（都已装机）

- 0.1.274 emby-auth；0.1.275 series / transcode / imageref；0.1.276 withoutResume / bases / pickHeroes；0.1.277 spans / cache-latest / thumb；0.1.278 chapters / tags / audioLabel；0.1.279 subtitleLabel / versionLabel / explicitStatic。
- 更早的单元看 `rust/MAP.md` 的表，每一行有 diff 数、版本、`*RsNative` 和 `.so` 名。

---

## 3. 目录约定

```
suiying/
├─ portables/<kebab-name>/com/guocheng/mediapocket/<pkg>/XxxRules.java   ← 纯 Java 原版（只有它能 record；不依赖 Android / org.json）
├─ rust/<pkg>-rs/                      ← Rust crate（src/port.rs 是你写的；lib.rs/wire.rs 是生成的；cases.jsonl、extra-inputs.jsonl 是证据）
├─ cinema-ui/src/com/guocheng/mediapocket/<pkg>/XxxRules.java            ← APK 里的“壳”，调 RsNative
├─ cinema-ui/src/rustanything/<Name>RsNative.java                         ← 生成的 JNI 桥（只拷这一个，Wire/Json/Error 共用，ADR-010）
├─ cinema-ui/runtime-native/{arm64-v8a,armeabi-v7a,x86_64}/lib<name>_rs.so
├─ cinema-ui/src/com/guocheng/mediapocket/*.java                          ← Facade（Emby*.java、Dlna*.java 等），调用 Rules 壳
├─ cinema-ui/AndroidManifest.xml、build/build_win.py、build_ui.py         ← 版本号和 APK 文件名
└─ rust/{DECISIONS,MAP,GLOSSARY,HANDOFF}.md
```

命名：portable 目录用 kebab（`emby-audio-label`），包名和 crate 去掉连字符（`embyaudiolabel` / `embyaudiolabel-rs`），`RsNative` 首字母大写（`EmbyaudiolabelRsNative`）。

## 4. 单元流水线（每个单元照这个走）

1. **挑单元**：找 Facade 里还没进 Rules 的纯逻辑（字符串 / 数字 / 布尔，不碰 Android、`JSONObject`、IO）。JSON 解析、`Throwable` 判断留在 Java 壳里，把它**压平成基本类型**再传给 Rust（例如 `typeIsNumber + int + string`，数组用 `String[]` / `boolean[]` / `long[]`）。
2. **写 portable**：`portables/<name>/com/guocheng/mediapocket/<pkg>/XxxRules.java`，是原代码的逐行搬运，`public static`，无外部依赖。
3. **bridge**（短根目录，避免 Windows 长路径）：
   ```
   $cli = "C:\Users\李俊飞\.workbuddy\binaries\rust-anything\rust-anything.exe"
   mkdir C:\ra\<xx>\portables, C:\ra\<xx>\rust ; robocopy portable → C:\ra\<xx>\portables\<name>
   & $cli bridge C:\ra\<xx> portables/<name>/com/guocheng/mediapocket/<pkg>/
   ```
   （`<xx>` 是 `C:\ra` 下没被占用的两位字母，先 `dir C:\ra` 确认。）
4. **写 `.cargo/config.toml`**（照 `C:\ra\eb2\rust\embyaudiolabel-rs\.cargo\config.toml` 抄）：`target-dir = "D:/ra-target/<crate>"`，以及三个 NDK 的 `*-android26-clang.cmd` linker。
5. **extra-inputs.jsonl**：每行 `{"fn":"name","args":[...]}`，补生成器碰不到的边界（空串、非 ASCII、emoji、大小写变体、超长、`int` 溢出）。
6. **写 `src/port.rs`**，然后：
   ```
   & $cli record <crate> --inputs <crate>\extra-inputs.jsonl
   C:\ra\build-host.cmd <crate>
   & $cli diff <crate>          # 必须 N/N cases match
   ```
7. **Android 三个 ABI**（直接用 `cargo`，**不要**用 MCP 的 `build --profile android`，它会丢 `.cmd`）：
   ```
   $env:CARGO_HOME='C:\ra\cargo-home'; Remove-Item Env:CARGO_TARGET_DIR -EA SilentlyContinue; $env:RUSTFLAGS=''
   cargo build --release --target aarch64-linux-android     → arm64-v8a
   cargo build --release --target armv7-linux-androideabi   → armeabi-v7a
   cargo build --release --target x86_64-linux-android      → x86_64
   # 产物 D:\ra-target\<crate>\<target>\release\lib<name>_rs.so → cinema-ui\runtime-native\<abi>\
   ```
8. **接线**：
   - 把 `crate\java\rustanything\<Name>RsNative.java` 拷到 `cinema-ui/src/rustanything/`。
   - 写 `cinema-ui/src/.../<pkg>/XxxRules.java` 壳（`null → ""`，调 `call_xxx`）。
   - 把 Facade 里的原逻辑换成对壳的一行调用。
   - 把 crate 拷进工作树 `rust/<crate>`（排除 `target`、`.rust-anything`）。
9. **升版本**：`AndroidManifest.xml`（versionCode+1、versionName）、`build/build_win.py` 和 `build_ui.py`（APK 文件名 + `'ui_version'`，**两个脚本必须一起改**）。
10. **同步到打包根并打包**（打包根是 **`C:\mp\cinema-ui`**，不是工作树，两边靠拷贝同步）：
    拷：新增的 `src/.../<pkg>/`、`src/rustanything/*RsNative.java`、被改的 Facade、三个 ABI 的 `.so`、`AndroidManifest.xml`、`build/build_win.py`、`build_ui.py`。
    ```
    $env:REA_JADX_JAR='D:\AI-Data\tools\re\jadx-1.5.6\lib\jadx-1.5.6-all.jar'
    cd C:\mp\cinema-ui ; uv run --no-project --python 3.12 build\build_win.py
    ```
    不要跑 `build_ui.py`（它是 Linux 的 `:` classpath 版本，在 Windows 上会失败）。完整一轮约 4–12 分钟，**务必放后台跑**，前台会被 Shell 超时打断。
11. **装机**：`adb` 不在 PATH，用 `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`，`-s 11a279bc` / `-s cf1de64e` 各装一次 `install -r`，再 `dumpsys package com.guocheng.mediapocket.next` 看 versionName。
12. **更新文档**：本文件、`rust/MAP.md` 加表格行。

## 5. 环境

| 项 | 位置 / 值 |
|---|---|
| rust-anything CLI | `C:\Users\李俊飞\.workbuddy\binaries\rust-anything\rust-anything.exe`（MCP 版连不上，一律用 CLI） |
| 主机构建 | `C:\ra\build-host.cmd <crate目录>`（清掉 `RUSTFLAGS`，用 `rust-lld`） |
| cargo 缓存 | `CARGO_HOME=C:\ra\cargo-home`（别删） |
| cargo target | `D:/ra-target/<crate>`（不在 C 盘，C 盘空间紧） |
| NDK | `C:\Users\李俊飞\AppData\Local\Android\Sdk\ndk\27.2.12479018` |
| jadx（打包补丁用） | `D:\AI-Data\tools\re\jadx-1.5.6\lib\jadx-1.5.6-all.jar` |
| 签名 | `C:\mp\cinema-ui\signing.jks`（工作树里也有一份，`*.jks` 被 gitignore，**不要提交**） |
| 设备 | `11a279bc`、`cf1de64e` |
| 打包根 | `C:\mp\cinema-ui`（`base.apk` 也在这里；`deliverables/` 在 `C:\mp\deliverables`） |

C 盘空间：今天清理后约 14–15GB 空闲。已清理：`C:\ra\*\rust\*\target`（40 个）、`C:\mp\cinema-ui\build` 的中间产物、`C:\mp\deliverables` 里 0.1.277 及更早的 APK、`C:\mp` 根目录的截图/UI dump。**保留**：`C:\ra\cargo-home`、`C:\ra\build-host.cmd`、各 `C:\ra\<xx>` 里的源码（它们是 bridge 的暂存根，真正的源在工作树 `rust/` 和 `portables/`，可以清）、`C:\mp\cinema-ui\build\patch-tools`。`C:\ra\la`（275MB）没查过里面是什么，没动。

## 6. 提交进度与后续

源码已按 ①②③ 三批提交（见 §0）。剩下的事：

1. 决定 `cinema-ui/runtime-native/*.so` 怎么处理（入库 / LFS / 不入库）；已确认 `signing.jks`、令牌、`fusion-default.json` 都没有被带进来（后两个已被 `.gitignore` 排除，保持）。
2. `gh auth login` 后 push 到 `cursor/rust-anything-whole-app-26d5`，更新 PR #61 描述（版本范围 0.1.262–0.1.280，单元清单见 `MAP.md`）。
4. 如果想让 GitHub 也能出包：目前没有 CI，需要单独设计（要 NDK、jadx、base.apk、签名密钥，其中后两个不能进仓库）。**这是一个要和用户商量的决定，不要自作主张。**

## 7. 已踩过的坑（别再踩）

- **Java 语义逐条对齐**：
  - `String.toUpperCase/toLowerCase(Locale.ROOT)` 是 Unicode 映射（`ß→SS`），Rust 用 `chars().flat_map(|c| c.to_uppercase())`，**不要** `to_ascii_*`。
  - `\d`、`\s`、`\b` 在 Java 默认是 ASCII；Rust 的是 Unicode，要手写 `[0-9]` 或字符集。`\p{Cntrl}` 只是 `\x00-\x1F\x7F`。
  - Java `int` 溢出：用 `i32` 的 `wrapping_add`；`Math.round(float)` 是 `floor(a+0.5)`，Rust 的 `round` 不一样。
  - `String.format("%.1f")` 对 Infinity / 大数的处理不同；`NaN` 的 `Math.max` 也不同。
  - 除零要返回 `ArithmeticException: / by zero`。
  - 含 look-around 的正则用 `fancy-regex`。
- **JNI**：别用 JSON 串传复杂对象，压平成 `String / int / long / boolean / String[] / long[] / boolean[]`；可能为 null 的数组返回空数组；`long[]` 为 null 时用 `invoke(Object.class)` 再转。
- **不要在整份替换 `port.rs`（新增了导出）之后跑 `refresh`**：会丢新导出，要重新 bridge，再把 port 和 cases 拷过来。
- **工具链**：
  - MCP 的 Android build 会丢 `.cmd` 导致 Win32 错误 193，直接用 `cargo`。
  - NDK linker 路径含中文用户名，`config.toml` 必须用 UTF-8（不要用 ASCII 编码写）。
  - PowerShell 里空的 `CARGO_TARGET_DIR=` 不等于未设置，要 `Remove-Item Env:CARGO_TARGET_DIR`。
  - 路径拼接 `$libName.so` 会被当成属性，要写 `"${libName}.so"`。
  - Cursor 沙箱会改写 `CARGO_TARGET_DIR`，从沙箱拷 `.so` 时要找对位置。
  - C 盘曾因 target 太大 `ENOSPC`，所以 target 都放 D 盘。
- **Shell 超时**：前台命令约 30s 后会被打断，打包、cargo 交叉编译、diff 都放后台（`block_until_ms: 0`）再轮询输出文件。打包 `C:\mp\cinema-ui` 会触发 Cursor 的自动审查，需要在审批卡片上同意。
- **`build_ui.py` 与 `build_win.py` 必须一起改版本号**；只改一个，`verify_apk.py` 或文件名对不上。

## 8. 下一步候选（从易到难）

已确认是纯逻辑、尚未迁移的小函数：

1. `EmbyPlayerUi.safe(String)`：`replaceAll("[^A-Za-z0-9._-]","_")`，null → `"x"`（注意 Java 正则按码点匹配，一个 emoji 变一个 `_`，Rust 按 `chars()` 正好一致）。
2. `WhisperClient.trim / jobUrl / srtUrl / statusLabel`（去尾部 `/`、拼 URL、状态码 → 中文）。
3. `WhisperClient.unreachableFromCloud`：内网 / 本机 / 链路本地判定（`java.net.URI.getHost` 的行为要对齐，是难点）。
4. `HeaderRoute.digest`、`TvPosterImages.hash`、`CacheFiles.hash`：SHA-256 十六进制（Rust 用 `sha2`，注意前者只取前 10 字节）。
5. `EmbyClient.host(String)`：`URI.getHost` 回退（和 3 有相同难点，可以一起做）。
6. `TorrentBoost.magnet`。
7. `EmbyCue` 本地片头表读写：`readIntro` / `writeIntro` / `clearIntro`（需要自己处理 JSON，且 `JSONObject.toString` 的键序是 HashMap 序，比较时要特别小心）。
8. Backup 的 wrap / AES 部分（`BackupRules.wrap/seal/unseal/cipher`），目前只迁移了 gate / summary / strip / merge。
9. `cinema-ui/runtime-src/**`（TVBox 运行时）里的纯逻辑。**范围大，开工前先 `analyze` 并和用户确认。**

可选的收尾工作：给已落地的 crate 补 `gate`；用 `rust-anything report` 给 PR 出报告和 `card.svg`。

## 9. 约定

- 一轮约 3 个单元，每轮都装机验证（两台都装，看 versionName），每轮更新 `MAP.md` 与本文件。
- 不放宽 diff，不把 `cases.jsonl` 里不一致的用例删掉；真有有意的差异，写新的 ADR 和 `known-diffs.jsonl`。
- 不提交密钥、`signing.jks`、`fusion-default.json`；不推送、不提交、不改远端，除非用户明确同意。
