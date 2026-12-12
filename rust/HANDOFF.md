# Handoff — 随影（MediaPocket）整体项目：Rust 迁移 · 交接给 WorkBuddy

更新：2026-12-12 · 当前停在 **`0.1.304` / versionCode `303`**（skip 收尾：`embyhost-rs` + `magnetselect-rs`；Prefers/Shell 确认不可迁；本机 `C:\ra` 短根与旧 APK 已清）
接手后先读本文，再读 `rust/DECISIONS.md`（ADR-001…010）、`rust/MAP.md`（每个单元的状态表）、`rust/GLOSSARY.md`。技能：`C:\Users\李俊飞\.codex\skills\rust-anything\SKILL.md`；MCP 命名空间 `user-rust-anything`（本机实践里 MCP 的 Android build 不稳，交叉编译一律直接 `cargo`）。

---

## 0. 先看这三件事

1. **分支已推到 GitHub，`.so` 走 Git LFS。**
   - 分支 `cursor/rust-anything-whole-app-26d5`；设备目标 **0.1.303**；PR #70 已合入 main。
   - `.gitattributes` 跟踪 `cinema-ui/runtime-native/**/*.so` → LFS；三个 ABI 各 **191** 个 `lib*_rs.so`（含 `fusionrerooutes`），与 `*RsNative.java` 对齐。
   - 本机已装 VS 2022 Build Tools + Windows SDK `um\x64`（含 `DbgHelp.Lib`）；host `cargo build` / 三 ABI 交叉编译可用。仍可用 CI 产物。
   - **不要** `git add -A`：会碰到 `signing.jks`、`fusion-default.json`（已在 `.gitignore`）。提交按组：crates/portables → cinema-ui 壳/版本 → docs → `.so`（LFS）。
2. **这个项目不是“整个 App 重写成 Rust”**：是把可移植的纯逻辑一块块搬进 Rust，用 JNI 装进现有 APK。UI、VLC、jlibtorrent、`base.apk` 都不动（ADR-001/002/007）。
3. **本地 host link 已通**（`LIB` 需含 MSVC `lib\x64` + SDK `ucrt\x64` + `um\x64`）；完整 `gate` 仍以 CI 为准更稳。

---

## 1. 目标与形态

- 目标：把 MediaPocket 里所有可移植的纯逻辑用 Rust 重写，每个单元都有 rust-anything 的录制回放证明。
- 形态：**Android 库 + JNI**。Java 侧保留一个同名同签名的薄壳（`Rules` 类），内部调 `rustanything.<Name>RsNative` → `lib<name>_rs.so`。调用方（Activity、各种 Facade）一行不用改。
- 等价标准（ADR-004）：对录制的用例逐字符一致，不放宽浮点，不自动重试；异常类型和消息也要一致。
- 不做：`base.apk` 里的原生库、Media3、Activity/View UI、`cinema-ui/tools/*` 的 dex 补丁工具、stubs。

## 2. 当前状态

| 项 | 值 |
|---|---|
| versionName / versionCode | `0.1.304` / `303` |
| 包名 | `com.guocheng.mediapocket.next` |
| 最新 APK | `C:\mp\deliverables\MediaPocket-0.1.304-arm64.apk` |
| 已安装设备 | `cf1de64e` / `11a279bc` → 0.1.304 |
| Rust crate 数 | **193**（`rust/*-rs`） |
| portables 数 | 183（`portables/*`） |
| JNI 桥 `*RsNative.java` | **193** |
| `.so` 数 | arm64-v8a / armeabi-v7a / x86_64 各 **193** |
| 分支 | `cursor/rust-anything-whole-app-26d5`（工作树：`C:\Users\李俊飞\Documents\ChatGPT\suiying\.worktrees\rust-anything-whole-app-26d5`） |

### 0.1.304 这一轮（skip 收尾）

- `embyhost-rs`：`EmbyClient.host`；host diff **218/218**。
- `magnetselect-rs`：`magnetUri` / `encodeTracker` / `metaMiss` / `noMatch` / `selected`；**413/413**；jlibtorrent fetch 仍留 Java。
- Prefers/Shell：确认整块不可迁（SharedPreferences / `Runtime.exec`）。
- 本机清理：删掉已入库的 `C:\ra\<xx>` 短根约 180 个、旧 APK（留 0.1.304）、`D:\ra-target` 旧产物；保留 `cargo-home` / `build-host.cmd`。

### 0.1.303 这一轮（Fusion reconnect routes）

- 新增 `fusionrerooutes-rs`：`sameDetailRoutes` / `refreshSameRoute` / `alternatives`；host diff **544/544**；`String[][]` 行。
- Facade `FusionReconnectRules` 委托；Gate 矩阵 +1 → 191；PR #71 已合入。

### 0.1.302 这一轮（Fusion episodeChoices）

- 新增 `fusionchoices-rs`：`episodeChoices`；host diff **321/321**；返回 `String[][]`（id/title/flag/value/name/season/episode），Facade 组装 `JSONArray`。
- Gate 矩阵 +1 → 190；PR #70 已合入 main。

### 0.1.301 这一轮（Fusion routes）

- 新增 `fusionroutes-rs`：`routeList` / `alternatives`；host diff **436/436**；返回 `String[][]`（flag/name/value）。
- Facade `FusionPlaybackRules` 委托；Gate 矩阵 +1 → 189；PR #69 已合入 main（`b21687b`）。

### 0.1.300 这一轮（MagnetFiles.choose）

- 新增 `magnetchoose-rs`；host diff **151/151**；PR #68 已合入 main（`dca215d`）。
- `magnetpack-rs` report：186/186，约 1.4x。

### 0.1.299 这一轮（MagnetFiles.sharedHash + 本机工具链）

- `magnetpack-rs` 新增 `sharedHash`；host diff **186/186**；PR #61 已合入 main（`c2272a2`）。
- 环境：VS 2022 Build Tools + Windows SDK `um\x64`；NDK config 修好。
- 薄候选仍 skip：`EmbyClient.host`；TVBox `Prefers`/`Shell`。

### 0.1.298 这一轮（清单核对）

- 归一化比对 `*RsNative` ↔ `lib*_rs.so`：三 ABI 集合一致；唯一真缺口 **`jsonquery`**（有壳 / 有 crate / Gate 绿，但 `runtime-native` 缺 `.so`）。已从 CI 产物补三 ABI。
- 其余「缺 `.so` / 孤儿 `.so`」均为命名风格（`audioeffect` ↔ `audio_effect`），`loadLibrary` 与文件名一致，不算缺口。
- 文档 / PR #61 正文对齐到 0.1.298。

### 0.1.297 这一轮（CI 绿 + 补 native）

- Gate `48601313316`：**187/187 success**。修：`backupjson`/`catvodb64`/`embycue`/`translite` fmt；`cryptocodec` 的 `rsa` 对齐 Java stub（恒 `""`）；`translite` phf_codegen 0.11 API + 去重键。
- 从 CI 产物同步此前缺失的 `libcryptocodec_rs.so` / `libauthdigest_rs.so` / `libtranslite_rs.so`（三 ABI）到 `cinema-ui/runtime-native` 与 `C:\mp\cinema-ui\runtime-native`。
- PR #61 标题已改到收尾口径。

### 0.1.296 这一轮（CI 卫生，不升 APK）

- `cargo fmt` 修复 `backupwrap-rs/src/port.rs`（CI Gate 的 fmt check 失败项）。
- 扫过 `cinema-ui/runtime-src`（39 个 Java）：`Util`/`UriUtil`/`Trans`/`Crypto`/`Auth`/`Json`/`Path` 等已通过 reflection/`Rules` 接到既有 crate；`Prefers`/`Shell`/`Asset`/`net/**` 依赖 Android/网络，不适合本轮。
- 纯逻辑候选仍薄：`EmbyClient.host` 收益低可跳；MagnetFiles 剩余半边依赖 JSON/`MagnetLinks`/jlibtorrent，继续留 Java；TVBox 剩余多为 IO/网络。
- `cryptocodec-rs` / `authdigest-rs` 源码 API 修好；产物同步挪到 0.1.297。

### 0.1.295 这一轮（源码入库，不升 APK）

把「`.so` 已在 APK、但 `rust/` 缺源码」的 5 个 crate 从本机短根拷进仓库（排除 `target` / `.rust-anything` / `jniLibs`）：

| crate | 来源 | 说明 |
|---|---|---|
| `backupjson-rs` | `C:\ra\b2\rust\backupjson-rs` | Backup JSON 字段过滤 |
| `catvodb64-rs` | `C:\ra\b64\rust\catvodb64-rs` | Catvod Base64；入库时去掉 `jniLibs`，`.cargo` 的失效 `R:/toolchains` 改成本机 NDK 27 |
| `playbackpick-rs` | `C:\ra\pp2\rust\playbackpick-rs` | 播放源选择 |
| `sidecarheaders-rs` | `C:\ra\sh2\rust\sidecarheaders-rs` | sidecar 请求头键值对 |
| `trickplaypick-rs` | `C:\ra\tp3\rust\trickplaypick-rs` | trickplay 瓦片索引 |

- 核对：183 个 `lib*_rs.so` 现均可在 `rust/` 找到对应 crate（hyphen / underscore 归一后 0 missing）。
- `.github/workflows/gate.yml` 矩阵补这 5 项（187）。
- **不改** Facade / 不重编 `.so` / **不升** versionName；设备仍留 0.1.294。
- 候选 §8 第 6 项：这 5 个缺口已补；若还有「只在 `C:\ra`、连 `.so` 也未进 cinema-ui」的旧实验目录，不在本轮范围。

### 0.1.290 这一轮

补齐 29 个单元缺失的 `armeabi-v7a` / `x86_64` `.so`（不是新逻辑迁移）。名单：`backup` / `bif` / `catvodutil` / `crypto` / `debugtext` / `detailmeta` / `episodeactions` / `headerroute` / `httprange` / `installdefaults` / `jsoncheck` / `levelhud` / `magnetlinks` / `offlineprogress` / `onlinesubtitlehit` / `piecedeadlines` / `playerlayout` / `playerstatus` / `postersample` / `rangespan` / `requestheaders` / `sourcecard` / `speedhold` / `streaminfo` / `stremiostreams` / `subtitlecue` / `synopsis` / `uiscale` / `uriutil`。

- 23 个源码只在 `C:\ra\<x>\rust\` 下，不在 worktree 的 `rust/`；6 个（`backup` / `requestheaders` / `sourcecard` / `speedhold` / `stremiostreams` / `synopsis`）在 worktree。
- 重建了每个单元的三个 ABI（共 87 次）。对已发布的 arm64 `.so` 做 SHA256：27/29 字节完全一致；`episodeactions` / `onlinesubtitlehit` 仅因 `CARGO_HOME` 路径嵌入不同（导出符号一致），源码可信。
- 旧 `.cargo/config.toml` 里不少指向不存在的 `R:/toolchains`；`C:\ra` 下的本地拷贝已改成 NDK 27 路径，worktree 入库的 6 个没用改文件，而是用 `CARGO_TARGET_*_LINKER` 环境变量覆盖。
- 版本号 `0.1.290` / versionCode `291`；三个 ABI 现在都是 182 个 `lib*_rs.so`。
- APK：`C:\mp\deliverables\MediaPocket-0.1.290-abi-gap-fill-arm64.apk`；`cf1de64e` 和 `11a279bc` 都已装 0.1.290（两台都是 arm64，本轮对它们的行为不变，补的是 32 位 ARM / x86）。
- 没做新单元。

### 0.1.291 这一轮

下载并整理 GitHub Actions CI 产物：173 个 crate × 3 个 ABI = 519 个 `.so` 文件，从 workflow run 48107536120 下载并按 ABI/单元名组织到 `C:/tmp/artifacts/{aarch64,armv7,x86_64}/<crate>/`。同步到打包根 `C:/mp/cinema-ui/runtime-native/{arm64-v8a,armeabi-v7a,x86_64}/`（原有 182/182/182 个 `.so`，覆盖更新）。

- 版本号升到 `0.1.291` / versionCode `292`；同步修改 `AndroidManifest.xml`、`build/build_win.py`、`build_ui.py`。
- 运行打包脚本：`uv run --no-project --python 3.12 build/build_win.py` → 产出 `MediaPocket-0.1.291-arm64.apk`，签名校验通过。
- 装机：`cf1de64e` 和 `11a279bc` 都已装 0.1.291（versionCode 292 确认）。
- 更新文档：本文件、`rust/MAP.md` 加表格行。

### 0.1.292 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `BackupWrapRules`：JSON 编码（`encode`/`wrap`/`sealJson`/`parseSealedJson`）、Base64（`b64Encode`/`b64EncodeBytes`/`b64Decode`）、口令检查（`sealPasswordFault`/`unsealPasswordFault`/`sealIterFault`）、URL 清洗（`scrubText`/`scrubUrl`/`scrubPath`/`scrubQuery`/`secretParam`/`mixedToken`/`dropSegment`）、`fileName`、工具函数（`jsonEscape`/`skip`/`includeKey`/`secretKey`/`secretField`/`sealed`） | `backupwrap-rs` | 3626/3626 |

- 这是 **Backup 的 `wrap` 与 `seal/unseal` 的 JSON/口令检查层**（候选 §8 第 4 项），复用 0.1.289 已迁移的加密核心 `backupseal-rs`。
- portable 提取自 `BackupRules.java`、`BackupEncodeRules.java`、`BackupJsonRules.java`、`BackupRules.java` 的重复逻辑，去重成 `portables/backup-wrap/.../BackupWrapRules.java`（纯 Java，无 Android/org.json/IO 依赖）。
- `b64Decode` 关键修复：Java `Base64.getDecoder()` 宽松接受缺 padding / 非规范尾字节；Rust 用 `DecodePaddingMode::Indifferent + with_decode_allow_trailing_bits(true)` 对齐。
- `scrubUrl` = `userinfo_re().replace` + `scrub_path(scrub_query(...))`，与 Java 逐字符一致（含 URL 路径段 `REDACTED`、query 敏感参数过滤、userinfo 剥离）。
- `encode`：TreeMap 排序键；`skip`/`secretKey`/`keyDirty` 三重过滤；值已为 JSON 字符串，直接拼接。
- `wrap`：`prefsJson` 空串输出空值（匹配 Java `prefsJson == null ? "{}"` 在 Rust 端的空串语义）。
- 三个 ABI（arm64-v8a / armeabi-v7a / x86_64）交叉编译通过，`.so` 同步到 `cinema-ui/runtime-native/`。
- Java 壳 `com.guocheng.mediapocket.backupwrap.BackupWrapRules` 调 `rustanything.BackupwrapRsNative`（typed + wire 混用）。
- Facade `BackupRules.java` 全面改为委托 `BackupWrapRules`（Rust-backed）；`seal/unseal` 仍用 `backupseal-rs` 做加解密核心，JSON/口令检查/B64/文件名全部走新壳。
- 版本号 `0.1.292` / versionCode `293`；`AndroidManifest.xml`、`build/build_win.py`、`build_ui.py` 同步改。
- APK 打包、签名完成：`C:\mp\deliverables\MediaPocket-0.1.292-arm64.apk`。
- 装机验证：`11a279bc` (PJZ110 手机) 和 `cf1de64e` (OPD2401 平板) 均已安装 0.1.292，versionCode 293 确认。

### 0.1.293 这一轮

| 改动 | 文件 | 说明 |
|---|---|---|
| 修复播放器上下集按钮位置与显示逻辑 | `cinema-ui/src/com/guocheng/mediapocket/PlayerOverlay.java` | - `appleBottom()`：把上一集（`mp-prev`）加入 `actions` 排序数组首位，下一集（`mp-next`）保留在倒数第二位<br>- 两按钮显示条件统一为：`isSeries && neighbor(meta, id, ±1) != null`（有邻居集才显示）<br>- `transport()`：不再强制隐藏 `mp-prev`，改为按同样条件显示<br>- 修复 `appleBottom()` 里 `series` 变量名冲突（`TextView` vs `boolean`），改用 `isSeries` |

- 版本号仍为 `0.1.292` / versionCode `293`（仅 UI 修复，不升版本）。
- APK 重新打包签名：`MediaPocket-0.1.292-arm64.apk`。
- 装机验证：`11a279bc` (PJZ110 手机) 和 `cf1de64e` (OPD2401 平板) 均已更新，播放界面上下集按钮现在在集名右侧图标排，有上一集时显示上一集图标，有下一集时显示下一集图标。

### 0.1.294 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `EmbyCue` 本地片头表：`writeIntro`（更新 series 行的 start/end，null 字段不动；空 seriesId 返回原 JSON）、`clearIntro`（删 series 行；unparseable 返回 `{}`）、`readIntro`（返回 `[start, end]`，键缺失或 unparseable 返回 `[-1, -1]`） | `embycue-rs` | 1075/1075（含旧 1058 + 新 17） |

**背景**：候选 §8 第 2 项（`EmbyCue` 本地片头表）此前被标记"要自己处理 JSON；`JSONObject.toString` 的键序是 HashMap 序，难证明"。实际 `preserve_order` feature 让 `serde_json::Map` 用 IndexMap 保持插入序，与 Java `LinkedHashMap` 行为一致；`float_roundtrip` 消除浮点精度偏差。

**关键设计决策**：

1. **null 歧义消除**：Java `Long start/end` boxed 参数经 typed JNI 传 0 与合法 0 值不可区分 → 三个方法全部改用 binary wire 格式（`w_writeIntro`/`w_clearIntro`/`w_readIntro`），用 tag 0 显式标记 null。
2. **`long[]` 返回**：`readIntro` 返回 `long[]` 必须走 binary wire（`byte[]` 出），不能用原生 `jlongArray`（crate 约定，对齐 `w_prefer`）。
3. **seriesId=null 处理**：Rust 侧 `r.opt_string()?.unwrap_or_default()` 将 null → 空字符串，与 Java `seriesId==null || isEmpty` 等价处理分支完全一致，不抛 NPE。
4. **`readIntro` 的 `has` 语义**：Java `row.has("start")` 是"键存在就取存值（可为负），键缺失才 -1"，Rust 用 `row.get("start").map_or(-1, |v| v.as_i64().unwrap_or(-1))` 精确对齐。

**改动文件**：
- `rust/embycue-rs/src/port.rs`：新增 `write_intro` / `clear_intro` / `read_intro`
- `rust/embycue-rs/src/lib.rs`：dispatch 加三分支 + `w_clearIntro`/`w_writeIntro`/`w_readIntro` JNI wire 函数
- `rust/embycue-rs/java/rustanything/EmbycueRsNative.java`：三条 native 声明 + `call_readIntro`/`call_writeIntro`/`call_clearIntro` wire 包装
- `rust/embycue-rs/java/com/guocheng/mediapocket/embycue/EmbyCueRules.java`：三方法委托 facade
- `rust/embycue-rs/.cargo/config.toml`：删除失效 `target-dir` 行
- `rust/embycue-rs/.rust-anything/targets.json`：加入 `writeIntro`/`clearIntro`/`readIntro` 三条
- `rust/embycue-rs/cases.jsonl`：新增 17 条测试用例（3 函数 × 边界场景）

- host `diff` 1075/1075；三 ABI 交叉编译产物来自 `C:\ra\ec\rust\embycue-rs\target\...\libembycue_rs.so`（含 `w_writeIntro`/`w_clearIntro`/`w_readIntro`），已同步到工作树与 `C:\mp\cinema-ui\runtime-native/`。
- **APK 接线补齐**（此前 `6b67076` 只改了 crate，Facade 仍走 Java）：`EmbyCue.java` 三方法改委托 `EmbyCueRules`；`cinema-ui` 的 `EmbyCueRules`/`EmbycueRsNative` 补 binary wire。
- 版本号 `0.1.294` / versionCode `295`；`AndroidManifest.xml`、`build/build_win.py`、`build_ui.py` 同步改。
- APK 打包、签名完成：`C:\mp\deliverables\MediaPocket-0.1.294-arm64.apk`。
- 装机验证：`11a279bc` 和 `cf1de64e` 均已安装 0.1.294（versionCode 295）。

### 0.1.289 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `BackupRules.seal` / `unseal` 的加解密核心：PBKDF2-HMAC-SHA256（256 位密钥，`KDF_ITER` 迭代）+ AES/GCM/NoPadding（128 位 tag，12 字节 IV）；输出是密文在前、tag 在后 | `backupseal-rs` | 150/150 |

- Java 壳 `com.guocheng.mediapocket.backupseal.BackupSealRules` 只做 null 检查，再 `invoke` 到 `rustanything.BackupsealRsNative`。`BackupRules` 的 JSON、口令检查（`sealPasswordFault` / `unsealPasswordFault` / `sealIterFault`）和错误包装（非 IAE 统一为"密码不对，或备份已损坏"）都留在 Java，原来的 `cipher` 方法已删除。
- 有意的偏差（portable 注释里写明）：解密时 IV 不是 12 字节（应用从不生成）或密文短于 16 字节，统一抛 `IllegalStateException("bad ciphertext or password")`，用户看到的还是"密码不对，或备份已损坏"。原来的 JDK 会尝试用非 12 字节的 IV 解密。salt 为空和 `iter ≤ 0` 保留 IAE 原消息。
- 第一次 record 时 AEAD 错误对不上：宿主的错误映射只能把 `Type: msg` 变成 RuntimeException 子类，而 `AEADBadTagException` 是受检异常。所以 portable 改成只抛 `IllegalStateException`，再 record 就是 150/150。
- 设备端检查：`app_process` 跑 `C:\mp\rscheck\src289\RsCheck289.java`（不在仓库里），两台设备都是 ALL PASS：中文、emoji 口令的 Rust 输出和设备上的 Java cipher 逐字节一致；错口令、篡改、空 salt 的消息一致；256 KB 数据加密 Rust 约 307 ms，原生 Java 约 190 ms。
- 版本号 `0.1.289` / versionCode `290`；`AndroidManifest.xml`、`build_win.py`、`build_ui.py` 同步改。
- 没做：`gate`（同上，本机工具链问题）。

### 0.1.288 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `MagnetFiles.packLikely` 的磁力名判断（`PACK` 正则：`S01` / `S01-S03` / `complete` / `season N` / `全集` / `合集` / `N-M集`；Java 的 `\b`、`\s`、`\d`、`.`、`(?i)` 都改写成显式字符类，`\b` 按 JDK 17 的 `_` 或 `isLetterOrDigit`） | `magnetpack-rs` | 568/568 |
| `MagnetFiles.packLikely` 同哈希两集（`sharedHash`） | `magnetpack-rs` | 186/186（含 packName；0.1.299） |
| `MagnetFiles.choose` 的匹配部分（集号、季号比较，多个命中取最大的；只有一个视频文件返回 -1） | `magnetpick-rs` | 455/455 |

- 留在 Java 的：`packLikely` 里"详情里两集指向同一哈希"那一半（要 JSON 和 `MagnetLinks.parse`）；`choose` 里的路径切分、`VIDEO` 后缀判断、`FusionPlaybackRules.episode` 解析（后者本身已经是 JNI）。
- `pick` 的 Java 壳只判断 null；数组长度不一致时 Rust 返回和 Java 一样的 `ArrayIndexOutOfBoundsException` 消息（record 会自己生成这类变异用例，28 条）。
- 两个 diff 过程中的坑：① `(?i)` 只写首字母的 `[Ss]` 不够，`SEASON` / `COMPLETE` 全大写没覆盖，改成逐字母的两case类后 568/568；② record 会从 `.rust-anything/record-part.jsonl` 断点续跑，改了输入后要先删这个文件再 record，否则旧用例会混进来。
- APK 已签名（`versionCode` 289），三个 ABI 的 `libmagnetpack_rs.so` 和 `libmagnetpick_rs.so` 都在包里；`cf1de64e` 和 `11a279bc` 都已装 0.1.288。
- 设备端检查：`app_process` 跑 `C:\mp\rscheck\src288\RsCheck288.java`（不在仓库里），18 项在两台设备上全部通过。
- 没做：`gate`（同上，本机工具链问题）。

### 0.1.287 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `HomeNavBar.blend`（ARGB 逐通道插值；`t` 夹到 [0,1]，NaN 穿透；`Math.round(float)` 用 NaN/inf/clamp 版本） | `homenavblend-rs` | 211/211 |
| `SubtitleStyle.index` 接到 `SubtitlePrefsRules.index`（壳里 `v==null` 仍先返回 `def`，避免 null 误匹配空串） | 无新 crate，接线 | — |

- 版本号 `0.1.287` / versionCode `288`；`build_win.py` 和 `build_ui.py` 同步改。
- APK 已签名，三个 ABI 的 `libhomenavblend_rs.so` 都在包里；`cf1de64e` 和 `11a279bc` 都已装 0.1.287。
- 设备端检查：`app_process` 跑 `C:\mp\rscheck\src287\RsCheck287.java`（不在仓库里），9 项在两台设备上全部通过（含 NaN、t 越界夹取）。
- 第一次跑时报 `dlopen failed: library "libhomenavblend_rs.so" not found`：`adb push` 的目标名被截成了 `libhomenavblend_`，补推完整文件名后通过。是推送命令的问题，不是 `.so` 本身。
- 没做：`gate`（同上，本机工具链问题）。

### 0.1.286 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `DlnaClient.didl`（DIDL-Lite 拼接和转义；MIME 仍由壳里的 `CastRules.mime` 算，顺序 title → mime → url 不变） | `dlnadidl-rs` | 256/256 |
| `TorrentProviders.episode`（剧集编号正则，`S01E02` / `1x02`；lookaround 用 `fancy-regex`，`(?i)` 只按 ASCII 处理） | `torrentepisode-rs` | 249/249 |
| `AggregateHome.allFresh`（分类是否全部拉到最新） | `aggregatefresh-rs` | 21/21 |

- APK 已签名（`versionCode` 287），`cf1de64e` 和 `11a279bc` 都已装 0.1.286。
- 设备端检查：`app_process` 跑 `C:\mp\rscheck\RsCheck286.java`（不在仓库里），17 项在两台设备上全部通过。
- null 在壳里抛 NPE（`didl` 的 title/url/mime、`episode` 的 title、`allFresh` 的数组），与原 Java 一致。
- 没做：`gate`（同上，本机工具链问题）。

### 0.1.285 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `PlayerOverlay.noiseText`（播放器状态文字要隐藏的判断，十个关键词的 `contains`） | `playernoise-rs` | 231/231 |
| `PreviewFetch.key`（BIF 缓存和锁的 id；null 在壳里转成 "") | `previewfetchkey-rs` | 260/260 |
| `PlaybackOrientation.forVideo`（竖屏 / 横屏判断，`h > w*1.05f` 按 float 算） | `playbackorientation-rs` | 144/144 |
| `SubtitleHttp.credential` 改为委托已迁移的 `RequestHeadersRules.credential`（只改接线，没建新 crate） | — | — |

- APK 已签名（`versionCode` 286），`cf1de64e` 和 `11a279bc` 都已装 0.1.285。
- 设备端检查：`app_process` 跑 `C:\mp\rscheck\RsCheck285.java`（不在仓库里），三个壳共 16 项在两台设备上全部通过，包括 `noiseText(null)` 仍抛 NPE。
- 没做：`gate`（同上，本机工具链问题）。
### 0.1.284 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `TvSupport.clock`（毫秒 → `m:ss` / `h:mm:ss`） | `tvclock-rs` | 23/23 |
| `TvSpiderDispatch.emptySearch`（站点搜索结果是否为空；`trim`、`\s`、`"list":[]` 正则都按 Java 语义手写） | `spideremptysearch-rs` | 252/252 |
| `EmbyHealthCheck.httpReason`、`stateName`（体检文案） | `embyhealthtext-rs` | 47/47 |

- APK 已签名（`versionCode` 285），`cf1de64e` 和 `11a279bc` 都已装 0.1.284。
- 设备端检查：`app_process` 跑 `C:\mp\rscheck\RsCheck284.java`（不在仓库里），三个壳的 21 项在两台设备上全部通过。
- `emptySearch` 的 null 在壳里转成 `""`，结果仍是 true，与原来一致。
- 没做：`gate`（同 0.1.282 的原因，本机工具链问题）。

### 0.1.283 这一轮

| 改动 | 迁到 | diff |
|---|---|---|
| `WhisperClient.unreachableFromCloud` 的主机分类（`URI.getHost()` 和解析异常仍留 Java） | `whispercloud-rs` | 249/249 |
| `TvPosterImages.reason`（异常类型压成 timeout/dns/ssl/other） | `posterreason-rs` | 297/297 |
| `CacheFiles.isBlob` | `cacheblob-rs` | 221/221 |

- APK 已签名。`cf1de64e` 和 `11a279bc` 都已装 0.1.283（versionCode 284）。
- `EmbyClient.host` 仍留 Java：取出 host 之后只剩「空则退回原串」，不值得单独一个 JNI。
- null host 在壳里直接返回 true，不进 Rust。

### 0.1.282（APK 已打出，两台都已装机）

| 改动 | 迁到 | diff |
|---|---|---|
| `TvPosterImages.hash`、`CacheFiles.hash`（完整 SHA-256 十六进制，逻辑相同，共用一个 crate） | `sha256hex-rs` | 219/219 |
| `TorrentBoost.magnet`（给磁力链接补公共 tracker；`enabled` 压平成 `boolean` 参数传入） | `torrentboostmagnet-rs` | 251/251 |

- 启动应用时日志里有 `libsha256hex_rs.so` 的加载记录，说明海报缓存这条路径在真机上走到了新的 Rust 实现，没有链接错误。`TorrentBoost.magnet` 只在磁力下载时调用，没有在真机上触发。
- `TorrentBoost.augment` 已从 Facade 删除，逻辑只在 Rust 里。
- **装机后的测试（2026-12-07，两台都是 0.1.282）**：
  - 设备端直接调用：用 `app_process` 加载包里的 arm64 `.so` 和 Rules 壳，对 5 个新单元各跑了几组输入（含 null、中文、emoji、空串、去重），两台各 23 项全部通过。检查程序源码在 `C:\mp\rscheck\RsCheck.java`（不在仓库里），运行方式是 `CLASSPATH=<check.jar>:<base.apk> app_process -Djava.library.path=<放 .so 的目录> /system/bin RsCheck`，运行前要用 `MSYS_NO_PATHCONV=1` 防止 Git Bash 改写设备路径。
  - 启动检查：`11a279bc` 上应用在前台、无崩溃无链接错误，启动时加载了 `libsha256hex_rs.so`。`cf1de64e` 上应用进程正常、无错误，但当时前台被另一个应用占着，没能把随影拉到前台。
  - `gate`（fmt / clippy / cargo test）在这 5 个 crate 上**没有跑成**：`rust-anything gate` 用自己的构建目录，默认落在含中文用户名的路径下，链接器打不开输出文件；把目录指到 D 盘后又缺少 mingw 运行库。这是本机工具链问题，和代码无关，与之前“近几轮没有跑 gate”的原因一致。

### 0.1.281（装到 `cf1de64e`）

| 改动 | 迁到 | diff |
|---|---|---|
| `EmbyPlayerUi.safe` | `embysafe-rs` | 239/239 |
| `WhisperClient.trim / jobUrl / srtUrl / statusLabel` | `whisperclient-rs` | 896/896 |
| `HeaderRoute.digest`（SHA-256 前 10 字节） | `headerroutedigest-rs` | 219/219 |

- 已做：portable、bridge、`port.rs`、record、主机构建、diff、三个 ABI、壳和 `*RsNative` 拷入、Facade 改成调用壳、版本号升到 `0.1.281` / `282`、同步到 `C:\mp\cinema-ui`、打包（签名校验通过，三个 `.so` × 三个 ABI 和 `*RsNative` 都在包里）、`cf1de64e` 装机并核对 versionName。
- 没做：`11a279bc` 装机（打包时这台没连电脑）。三个新单元的调用路径（播放器内预览、Whisper 字幕、带请求头的本地代理）启动时不会走到，所以真机上只确认了应用能启动、没有链接错误，没有逐个点过这些功能。
- null 的处理都留在 Java 壳里：`safe(null)` → `"x"`；`trim(null)` → `""`；`srtUrl(base, null)` 的 id 按 Java 字符串拼接得到 `"null"`；`statusLabel(null)` → `""`。
- 这轮的改动都还没有提交。

### 0.1.280（已装机）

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

已推到 `origin/cursor/rust-anything-whole-app-26d5`（`HEAD` = `1d5cdca`，含 0.1.291 文档更新）。`.so` 走 Git LFS；`signing.jks` / 令牌 / `fusion-default.json` 未入库。

可选后续（先问用户再做）：

1. ~~改 PR #61 标题/描述~~ ✅ 已更新至 0.1.291
2. ~~把约 90 个只在本机 `C:\ra\<xx>\rust\` 的 crate 源码补进仓库 `rust/`~~ 核对结果：worktree 已含 178 个 crate，仅 7 个小单元缺失（`authbasic-rs` 等），非 90 个；C:\ra 缓存目录非版本控制，不影响重现性
3. 给已落地的 crate 补 `gate`（本机 gnu toolchain 受限，CI 已全绿）；用 `rust-anything report` 出 PR 报告 / `card.svg`
4. GitHub CI 出包：要 NDK、jadx、`base.apk`、签名密钥；后两个不能进仓库。**不要自作主张。**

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
- **record 断点**：改了 `extra-inputs` 或 portable 后，先删 `<crate>/.rust-anything/record-part*.jsonl`（以及必要时 `cases.jsonl`）再 record，否则旧用例会混进来。
- **同步到 `C:\mp\cinema-ui`**：不要 `/MIR`；按 `git status -- cinema-ui` 的变更路径逐个拷，以免冲掉本地 `fusion-default.json`。
- **设备休眠后**：`adb devices` 可能出现 `unauthorized` / 手机消失；让用户点「允许 USB 调试」并重新插线后再装。

## 8. 下一步候选（从易到难）

候选已经偏薄。0.1.281–0.1.289 迁完了一大批纯逻辑；0.1.290 补齐了 ABI。下面这些还在：

1. **`EmbyClient.host(String)`**：再确认仍 skip——`URI.getHost` + 空/异常退回原串，不值得单独 JNI。
2. ~~**`EmbyCue` 本地片头表**：`readIntro` / `writeIntro` / `clearIntro`（要自己处理 JSON；`JSONObject.toString` 的键序是 HashMap 序，难证明）。~~ ✅ **0.1.294 完成**：`embycue-rs` 新增三函数，`preserve_order` + `float_roundtrip` 对齐键序，binary wire 消除 null 歧义。
3. ~~**`MagnetFiles.packLikely` 的"同哈希两集"半边**~~ ✅ **0.1.299**；~~**`choose` 整段**~~ ✅ **0.1.300**：`magnetchoose-rs`，host diff 151/151。`select`（jlibtorrent 取元数据）仍留 Java。
4. ~~**Backup 的 `wrap`**，以及 `seal/unseal` 里的 JSON 与口令检查（仍在 Java）。加解密核心已在 0.1.289 → `backupseal-rs`。~~ ✅ **0.1.292 完成**：`backupwrap-rs` + `BackupWrapRules` 壳 + Facade 全面委托。
5. ~~**`cinema-ui/runtime-src/**`（TVBox 运行时）**里的纯逻辑。**~~ ✅ **抽查 0.1.296 / 再确认 0.1.299**：utils 已接；`Prefers`→SharedPreferences、`Shell.exec`→`Runtime.exec`，继续 skip。
6. ~~**仓库外 crate 源码**：约 90 个已发布的 `lib*_rs.so` 对应 crate 只在本机 `C:\ra\<xx>\rust\`，不在 `rust/`。~~ ✅ **0.1.295**：对照 183 个已发布 `.so`，缺源码的只剩 5 个，已入库（`backupjson` / `catvodb64` / `playbackpick` / `sidecarheaders` / `trickplaypick`）；其余此前已在 `rust/`。
7. ~~**失效 `R:/toolchains` / `???` NDK 路径**~~ ✅ **0.1.299**：worktree 里仅 `magnetpack-rs/.cargo/config.toml` 仍坏，已改成本机 NDK 27；host 用 VS `LIB=msvc;ucrt;um`。

可选收尾：~~装机验证 0.1.299~~ ✅；~~合并 PR #61~~ ✅（`c2272a2` 已入 main）；`magnetpack-rs` report 已出（186/186，~1.4x）；进行中：`MagnetFiles.choose` → `magnetchoose-rs`。

## 9. 约定

- 一轮约 1–3 个单元（候选薄时可只做 1 个，或做 ABI / 源码入库这类收尾），每轮都装机验证（两台都装，看 versionName），每轮更新 `MAP.md` 与本文件。
- 不放宽 diff，不把 `cases.jsonl` 里不一致的用例删掉；真有有意的差异，写新的 ADR 和 `known-diffs.jsonl`。宿主错误映射只能还原 **RuntimeException 子类**（`Type: msg`）；受检异常（如 `AEADBadTagException`）要在 portable 里改成 RuntimeException，并写进注释。
- `byte[]` 跨 JNI 是 `Vec<i64>` 签数字节（-128..127）；部分桥只有 `invoke(name, Type, args…)`（如 `BackupsealRsNative`），没有 typed `call_*`——壳里用 `invoke` + `byte[].class` 即可，`cinema-ui` 里共用的 `RustAnythingJson` **不要**被 crate 生成的旧拷贝覆盖。
- 不提交密钥、`signing.jks`、`fusion-default.json`；不推送、不提交、不改远端，除非用户明确同意。
