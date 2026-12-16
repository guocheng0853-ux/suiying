# A1：平板横屏旋转后首页重排

日期：2026-12-12  
状态：自选执行（OPD2401 截图：横屏后 hero 黑、续看封面空；冷启动正常）  
版本：0.1.317 · 产物仅 D:\mp

## 目标

横竖屏切换后首页大图高度、全宽边距、海报横滑起点与侧轨对齐；可见封面在失败时能走已有 fallback/重试，不再长期黑块。

## 做

- `onConfigurationChanged`：首页时刷新 `hero` 高度、`updateFullWidth`、各 `HorizontalScrollView` 的 `insetPosterRow`、`homeNav.settle`
- hero 页在旋转后若仍无图：对当前可见 `ImageView` 触发一次 `TvPosterImages` 再加载（不改下载协议）
- Emby「继续观看」灰底无海报：`EmbyClient.FIELDS` 补系列/父级图字段；剧集卡优先 `emby.seriesPoster`（静态），再退单集剧照/背景
- 首页海报略放大：平板继续观看上限 300dp、货架 248dp（`HomePosterRules`）

## 不做

- 改 Fusion 接口 toast、改检索算法、升无关 UI
