# 工程债：versionCode 对齐

日期：2026-12-12  
状态：已上架 0.1.316 / code 316（D，序 B→C→D→A；产物仅 D:\mp）

## 目标

`versionName` 已到 0.1.315+，`versionCode` 仍卡在 306；对齐为可升级的单调码，并同步出包脚本。

## 范围

### 做
- `AndroidManifest`：`versionName` 0.1.316，`versionCode` 316（>306，可覆盖安装）
- `build_ui.py` / `build_win.py` 产物名与 evidence `ui_version`
- 出包、装机、推送

### 不做
- 改产品 UI
- 真机痛点（A，需你点名）
- 重写 `verify_apk.py` 里旧版硬编码断言

## 验收

- `aapt`/`badging`：versionCode=316、versionName=0.1.316
- 平板可覆盖安装
