# MAP — 随影 → Rust

Goal: portable MediaPocket logic in Rust, proven by rust-anything, loaded through JNI into the existing APK.

## ADRs
See `DECISIONS.md` (ADR-001 … ADR-007).

## Out of scope
- `cinema-ui/base.apk` natives (VLC, jlibtorrent, QuickJS host)
- Android Activity / View UI hosts
- `cinema-ui/tools/*` dex patch CLIs
- Compile-only stubs

## Units

| Unit | State | Notes |
| --- | --- | --- |
| `cinema-ui/.../rules/` (via `portables/spider-component`) | done — gate 483/483 + JNI in APK (0.1.191) | pure Java in `portables/`; shadow + `.so` in cinema-ui |
| `cinema-ui/.../config/` (via `portables/config-text`) | done — gate 1515/1515 + JNI wiring (ADR-010) | shadow + `ConfigTextRsNative` + `libconfig_text_rs.so` in cinema-ui |
| fullscreen cluster (`FullscreenRules` / `VideoFullscreenRules` / `Media3ControlRules`) | diff 1644/1644 + JNI in APK (0.1.194) | shadow + `FullscreenRsNative` + `libfullscreen_rs.so` |
| `BufferRules` (via `portables/buffer`) | diff 612/612 + JNI in APK (0.1.195) | `byteAt`/`secondary`/`contiguousEndPieces` via `BufferRsNative`; `Have`/`contiguousEnd` stay Java |
| `PlaybackEndRules` (via `portables/playback-end`) | diff 1765/1765 + JNI in APK (0.1.196) | most methods via `PlaybackEndRsNative`; `unwindDecodeSession` stays Java |
| `GlassRules` (via `portables/glass`) | diff 311/311 + JNI in APK (0.1.197) | shadow + `GlassRsNative` + `libglass_rs.so` |
| `SceneRules` (via `portables/scene`) | diff 420/420 + JNI in APK (0.1.198) | shadow + `SceneRsNative` + `libscene_rs.so` |
| `CarouselRules` (via `portables/carousel`) | diff 741/741 + JNI in APK (0.1.199) | shadow + `CarouselRsNative` + `libcarousel_rs.so` |
| `HomeMotionRules` (via `portables/home-motion`) | diff 1468/1468 + JNI in APK (0.1.200) | shadow + `HomeMotionRsNative` + `libhome_motion_rs.so` |
| `PlaybackFailureRules` (via `portables/playback-failure`) | diff 293/293 + JNI in APK (0.1.201) | shadow + `PlaybackFailureRsNative` + `libplayback_failure_rs.so` |
| `DecodePolicyRules` (via `portables/decode-policy`) | diff 238/238 + JNI in APK (0.1.202) | shadow + `DecodePolicyRsNative` + `libdecode_policy_rs.so` |
| `PlayerChromeRules` (via `portables/player-chrome`) | diff 240/240 + JNI in APK (0.1.202) | shadow + `PlayerChromeRsNative` + `libplayer_chrome_rs.so` |
| `EmbyResumeRules` (via `portables/emby-resume`) | diff 224/224 + JNI in APK (0.1.203) | shadow + `EmbyResumeRsNative` + `libemby_resume_rs.so` |
| `ClawUnpinRules` (via `portables/claw-unpin`) | diff 263/263 + JNI in APK (0.1.203) | shadow + `ClawUnpinRsNative` + `libclaw_unpin_rs.so` |
| `MarketInstallRules` (via `portables/market-install`) | diff 219/219 + JNI in APK (0.1.203) | shadow + `MarketInstallRsNative` + `libmarket_install_rs.so` |
| `PlayerSwitchRules` (via `portables/player-switch`) | diff 209/209 + JNI in APK (0.1.204) | shadow + `PlayerSwitchRsNative` + `libplayer_switch_rs.so` |
| `KeyboardRules` (via `portables/keyboard`) | diff 229/229 + JNI in APK (0.1.204) | shadow + `KeyboardRsNative` + `libkeyboard_rs.so` |
| `Media3ErrorRules` (via `portables/media3-error`) | diff 131/131 + JNI in APK (0.1.204) | shadow + `Media3ErrorRsNative` + `libmedia3_error_rs.so` |
| `DetailSplitRules` (via `portables/detail-split`) | diff 270/270 + JNI in APK (0.1.205) | shadow + `DetailSplitRsNative` + `libdetail_split_rs.so` |
| `EmbyRecoveryRules` (via `portables/emby-recovery`) | diff 912/912 + JNI in APK (0.1.205) | shadow + `EmbyRecoveryRsNative` + `libemby_recovery_rs.so` |
| `MediaMatchRules` (via `portables/media-match`) | diff 897/897 + JNI in APK (0.1.205) | shadow + `MediaMatchRsNative` + `libmedia_match_rs.so` |
| `OfflineRules` (via `portables/offline`) | diff 2615/2615 + JNI in APK (0.1.206) | shadow + `OfflineRsNative` + `liboffline_rs.so` |
| `PlayerGlassRules` (via `portables/player-glass`) | diff 1448/1448 + JNI in APK (0.1.206) | shadow + `PlayerGlassRsNative` + `libplayer_glass_rs.so` |
| `AudioEffectRules` (via `portables/audio-effect`) | diff 1271/1271 + JNI in APK (0.1.206) | shadow + `AudioEffectRsNative` + `libaudio_effect_rs.so` |
| `PlayerGestureRules` (via `portables/player-gesture`) | diff 2019/2019 + JNI in APK (0.1.207) | shadow + `PlayerGestureRsNative`; tapDelta/burstDelta stay Java (overloads) |
| `PaperLayoutRules` (via `portables/paper-layout`) | diff 45/45 + JNI in APK (0.1.207) | shadow + `PaperLayoutRsNative` + `libpaper_layout_rs.so` |
| `SettingsRules` (via `portables/settings`) | diff 1029/1029 + JNI in APK (0.1.207) | shadow + `SettingsRsNative` + `libsettings_rs.so` |
| `DolbyRules` (via `portables/dolby`) | diff 1115/1115 + JNI in APK (0.1.208) | shadow + `DolbyRsNative` |
| Dolby `kind` flattened (via `portables/dolby-kind`) | diff 415/415 + JNI in APK (0.1.247) | `DolbykindRsNative`; JSON stream walk stays Java |
| `EpisodeActionsRules` (via `portables/episode-actions`) | diff 1802/1802 + JNI in APK (0.1.248) | `EpisodeactionsRsNative`; list/sort stay Java |
| OnlineSubtitle hit helpers (via `portables/online-subtitle-hit`) | diff 855/855 + JNI in APK (0.1.248) | `OnlinesubtitlehitRsNative`; JSON parse stays Java |
| `FollowRules` (via `portables/follow`) | diff 837/837 + JNI in APK (0.1.208) | shadow + `FollowRsNative`; JSON helpers stay Java; `notice` hardened |
| `UpdateRules` (via `portables/update`) | diff 736/736 + JNI in APK (0.1.208) | shadow + `UpdateRsNative`; `release` stays Java (JSONObject) |
| `MediaBadgeRules` (via `portables/media-badge`) | diff 1197/1197 + JNI in APK (0.1.209) | shadow + `MediaBadgeRsNative`; badges/episodeTitle stay Java |
| `CastRules` (via `portables/cast`) | diff 422/422 + JNI in APK (0.1.209) | shadow + `CastRsNative`; facade flattens JSONObject → url/headers |
| `SubtitleTextRules` (via `portables/subtitle-text`) | diff 519/519 + JNI in APK (0.1.209) | shadow + `SubtitleTextRsNative` |
| `AutoNextRules` (via `portables/auto-next`) | diff 176/176 + JNI in APK (0.1.210) | shadow + `AutoNextRsNative`; next/label stay Java |
| `SniffRules` (via `portables/sniff`) | diff 480/480 + JNI in APK (0.1.210) | shadow + `SniffRsNative`; parseJson/parsers stay Java; fancy-regex for lookaround |
| `TrickplayRules` (via `portables/trickplay`) | diff 318/318 + JNI in APK (0.1.210) | shadow + `TrickplayRsNative`; pick stays Java; locate div0 → ArithmeticException |
| `PlayerTouchRules` (via `portables/player-touch`) | diff 389/389 + JNI in APK (0.1.211) | shadow + `PlayerTouchRsNative`; Java NaN Math.max
| `TorrentStartupRules` (via `portables/torrent-startup`) | diff 737/737 + JNI in APK (0.1.211) | shadow + `TorrentStartupRsNative`; backups stay Java
| `PlaybackReviewRules` (via `portables/playback-review`) | diff 1465/1465 + JNI in APK (0.1.211) | shadow + `PlaybackReviewRsNative`;
| `EpisodeSourceRules` (via `portables/episode-source`) | diff 628/628 + JNI in APK (0.1.212) | shadow + `EpisodeSourceRsNative`; order stays Java |
| `ExternalPlayerRules` (via `portables/external-player`) | diff 617/617 + JNI in APK (0.1.212) | shadow + `ExternalPlayerRsNative` |
| `RetiredSourceRules` (via `portables/retired-source`) | diff 633/633 + JNI in APK (0.1.212) | shadow + `RetiredSourceRsNative`; clean/profiles stay Java |
| `ExternalPlayRules` (via `portables/external-play`) | diff 2585/2585 + JNI in APK (0.1.213) | shadow + `ExternalPlayRsNative`; stream/pairs/addProfile stay Java |
| `SourceSearchRules` (via `portables/source-search`) | diff 762/762 + JNI in APK (0.1.213) | shadow + `SourceSearchRsNative`; uses MediaMatch clean/key |
| `DanmuRules` (via `portables/danmu`) | diff 869/869 + JNI in APK (0.1.213) | shadow + `DanmuRsNative`; layout stays Java |
| `SubtitleVlcRules` (via `portables/subtitle-vlc`) | diff 671/671 + JNI in APK (0.1.214) | shadow + `SubtitleVlcRsNative`; prefs flattened to sizeIdx/look/color/bold/liftDp |
| `FusionPlaybackRules` (via `portables/fusion-playback`) | diff 1592/1592 + JNI in APK (0.1.214) | shadow + `FusionPlaybackRsNative`; routeList/alternatives/episodeChoices stay Java; sameFilm takes MediaMatch keys |
| `HomeHeroRules` (via `portables/home-hero`) | diff 1457/1457 + JNI in APK (0.1.214) | shadow + `HomeHeroRsNative`; JSON helpers stay Java; sampleAlpha/fadeMaskPositions via invoke |
| `FusionReconnectRules` (via `portables/fusion-reconnect`) | diff 1692/1692 + JNI in APK (0.1.215) | shadow + `FusionReconnectRsNative`; Route-list helpers stay Java; resumed takes mmss |
| `PosterDetailRules` (via `portables/poster-detail`) | diff 5607/5607 + JNI in APK (0.1.215) | shadow + `PosterDetailRsNative`; Card/emby/JSON helpers stay Java |
| `BottomNavRules` (via `portables/bottom-nav`) | diff 3040/3040 + JNI in APK (0.1.215) | shadow + `BottomNavRsNative`; Box/Slide stay Java; java_max_f32 for NaN |
| `OnlineSubtitleRules` (via `portables/online-subtitle`) | diff 2996/2996 + JNI in APK (0.1.216) | shadow + `OnlinesubtitleRsNative`; Hit/JSON/unwrap stay Java; ASCII `\p{Cntrl}` |
| `DanDanPlayRules` (via `portables/dandanplay`) | diff 2253/2253 + JNI in APK (0.1.216) | shadow + `DandanplayRsNative`; Hit/Cue/JSON/autoPick stay Java; comment→String[] |
| `PlayerOverlayRules` (via `portables/player-overlay`) | diff 5156/5156 + JNI in APK (0.1.216) | shadow + `PlayeroverlayRsNative`; meta/JSON stay Java; headers flattened; legacySpeed bool |
| `PlayerMotionRules` (via `portables/player-motion`) | diff 11/11 + JNI in APK (0.1.217) | shadow + `PlayermotionRsNative`; constant accessors |
| `TvPosterRules` (via `portables/tv-poster`) | diff 892/892 + JNI in APK (0.1.217) | shadow + `TvposterRsNative`; `resolve` stays Java; Picture flattened |
| `PlaybackBackendRules` (via `portables/playback-backend`) | diff 2105/2105 + JNI in APK (0.1.217) | shadow + `PlaybackbackendRsNative`; StreamInfo/SourceCard helpers stay Java |
| `OfflineQueueRules` (via `portables/offline-queue`) | diff 5683/5683 + JNI in APK (0.1.218) | shadow + `OfflinequeueRsNative`; keyOf/index/prepend/downloadSource/rememberLine/plan(List) stay Java |
| `HomeRules` (via `portables/home`) | diff 4053/4053 + JNI in APK (0.1.218) | shadow + `HomeRsNative`; sourceOptions/dedupeHistory/hero*/badge/runtimeMinutes/selectedEmbyServer/hideResume stay Java |
| `AggregateRules` (via `portables/aggregate`) | diff 5168/5168 + JNI in APK (0.1.218) | shadow + `AggregateRsNative`; merge/resume/pickHomeHeroes/groupCategories + Ident/Mix/EmbyKeep stay Java; int wrap for weakerLatest |
| `BackupRules` (via `portables/backup`) | diff 2527/2527 + JNI in APK (0.1.219) | shadow + `BackupRsNative`; encode/wrap/seal/crypto stay Java; UTC+8 fileName |
| Backup JSON strip/merge/sealed (via `portables/backup-json`) | diff 925/925 + JNI in APK (0.1.245) | `BackupjsonRsNative`; no org.json in portable |
| Backup summary/openError/cellArrayLen (via `portables/backup-summary`) | diff 539/539 + JNI in APK (0.1.246) | `BackupsummaryRsNative` |
| Backup encode/seal gates (via `portables/backup-encode`) | diff 442/442 + JNI in APK (0.1.247) | `BackupencodeRsNative`; cell JSON / AES stay Java |
| AutoNext next/label flattened (via `portables/auto-next-ids`) | diff 1101/1101 + JNI in APK (0.1.246) | `AutonextidsRsNative`; EpisodeActions list/label stay Java |
| `SourceCardRules` (via `portables/source-card`) | diff 2258/2258 + JNI in APK (0.1.219) | shadow + `SourcecardRsNative`; StreamInfo/JSONObject + replaceAuto stay Java |
| `StremioStreams` playable/kind (via `portables/stremio-streams`) | diff 573/573 + JNI in APK (0.1.219) | shadow + `StremiostreamsRsNative`; fetch/network stay Java |
| `SynopsisText` (via `portables/synopsis`) | diff 1127/1127 + JNI in APK (0.1.220) | shadow + `SynopsisRsNative`; `word(char)` stays Java |
| `RequestHeaders` (via `portables/request-headers`) | diff 1161/1161 + JNI in APK (0.1.220) | shadow + `RequestheadersRsNative`; URL→proto/host/port facade |
| `SpeedHold` (via `portables/speed-hold`) | diff 285/285 + JNI in APK (0.1.220) | shadow + `SpeedholdRsNative`; overloads stay Java; clampRate inlined |
| `StreamInfoRules` (via `portables/stream-info`) | diff 2173/2173 + JNI in APK (0.1.221) | `StreaminfoRsNative`; DolbyRules + JSONObject memo stay Java |
| `BifIndexRules` (via `portables/bif`) | diff 646/646 + JNI in APK (0.1.221) | `BifRsNative` |
| `HeaderRouteRules` (via `portables/header-route`) | diff 1144/1144 + JNI in APK (0.1.221) | `HeaderrouteRsNative`; ServerSocket proxy stays Java |
| `PieceDeadlinesRules` (via `portables/piece-deadlines`) | diff 693/693 + JNI in APK (0.1.222) | `PiecedeadlinesRsNative`; facade keeps LinkedHashMap |
| `HttpRangeRules` (via `portables/http-range`) | diff 1693/1693 + JNI in APK (0.1.222) | `HttprangeRsNative`; SeekCap state flattened |
| `MagnetLinksRules` (via `portables/magnet-links`) | diff 1357/1357 + JNI in APK (0.1.222) | `MagnetlinksRsNative`; Info/JSONArray stay Java |
| `LevelHudMetrics` (via `portables/level-hud`) | diff 554/554 + JNI in APK (0.1.223) | `LevelhudRsNative`; i32 wrap + Java Math.round |
| `LevelIconGeometry` (via `portables/level-icon`) | diff 24/24 + JNI in APK (0.1.223) | `LeveliconRsNative`; `volume` via JNI; Sink `draw` stays Java; `drawOps` gold in portable |
| `SubtitleCueClock` (via `portables/subtitle-cue`) | diff 1128/1128 + JNI in APK (0.1.223) | `SubtitlecueRsNative`; Cue/Delayed stay Java |
| `PlayerLayoutMetrics` (via `portables/player-layout`) | diff 1425/1425 + JNI in APK (0.1.224) | `PlayerlayoutRsNative`; Box/Overlay stay Java; measureFlat |
| `PlayerIconPaths` (via `portables/player-icon`) | diff 60/60 + JNI in APK (0.1.244) | `PlayericonRsNative`; `shapes`/`shapeTexts` drive `build`; Shape/of stay Java |
| `RangeAccelerator.span` (via `portables/range-span`) | diff 247/247 + JNI in APK (0.1.224) | `RangespanRsNative`; network I/O stays Java |
| `PlayerStatus` (via `portables/player-status`) | diff 449/449 + JNI in APK (0.1.225) | `PlayerstatusRsNative` |
| `DebugText` (via `portables/debug-text`) | diff 223/223 + JNI in APK (0.1.225) | `DebugtextRsNative`; ASCII `\b` via `(^|[^A-Za-z0-9_])` |
| `Ui` scale (via `portables/ui-scale`) | diff 470/470 + JNI in APK (0.1.225) | `UiscaleRsNative`; `onFill` stays Java (contrast) |
| `OfflineProgress` (via `portables/offline-progress`) | diff 154/154 + JNI in APK (0.1.226) | `OfflineprogressRsNative`; i64 wrap for due |
| `InstallDefaults` (via `portables/install-defaults`) | diff 844/844 + JNI in APK (0.1.226) | `InstalldefaultsRsNative`; Choice stays Java |
| `UriUtil.resolve` (via `portables/uri-util`) | diff 444/444 + JNI in APK (0.1.226) | `UriutilRsNative`; first runtime-src; UTF-16 indices |
| `PosterSample` (via `portables/poster-sample`) | diff 306/306 + JNI in APK (0.1.227) | `PostersampleRsNative`; i32 wrap for sampleSize |
| `DetailMetadata` info/useful (via `portables/detail-meta`) | diff 545/545 + JNI in APK (0.1.227) | `DetailmetaRsNative`; merge/fetch stay Java |
| `Util` text (via `portables/catvod-util`) | diff 689/689 + JNI in APK (0.1.227) | `CatvodutilRsNative`; chop=substring; Base64/IP stay Java |
| `Crypto.md5` (via `portables/crypto`) | diff 211/211 + JNI in APK (0.1.228) | `CryptoRsNative`; file/AES/RSA stay Java |
| `Auth` basic/qop/digest/header (via `portables/auth`) | diff 1280/1280 + JNI in APK (0.1.228) | `AuthRsNative`; OkHttp digest() stays Java |
| `Json` isObj/isArray (via `portables/json-check`) | diff 422/422 + JNI in APK (0.1.228) | `JsoncheckRsNative` |
| `Trans` s2t/t2s (via `portables/trans`) | diff 422/422 + JNI in APK (0.1.229) | `TransRsNative`; locale ENABLE stays Java |
| `Crypto` mode/PEM/pad (via `portables/crypto-mode`) | diff 1046/1046 + JNI in APK (0.1.229) | `CryptomodeRsNative`; Cipher/RSA stay Java |
| `ExternalSubtitleStore` paths (via `portables/subtitle-store`) | diff 1055/1055 + JNI in APK (0.1.229) | `SubtitlestoreRsNative`; I/O stays Java |
| `Auth.parseDigest` (via `portables/auth-parse`) | diff 459/459 + JNI in APK (0.1.230) | `AuthparseRsNative` |
| `Util` Base64 (via `portables/catvod-b64`) | diff 704/704 + JNI in APK (0.1.230) | `Catvodb64RsNative`; byte[] encode stays Android |
| `Asset`/IPv4 helpers (via `portables/asset-ip`) | diff 456/456 + JNI in APK (0.1.230) | `AssetipRsNative` |
| `Crypto` toHex / URL-safe b64 (via `portables/crypto-hex`) | diff 293/293 + JNI in APK (0.1.231) | `CryptohexRsNative` |
| `Crypto` RsaMode (via `portables/crypto-rsa`) | diff 644/644 + JNI in APK (0.1.231) | `CryptorsaRsNative`; Cipher stays Java; GSE via sneaky |
| `Path` wall names + Prefers Number (via `portables/path-pref`) | diff 224/224 + JNI in APK (0.1.231) | `PathprefRsNative` |
| `SubtitleAuto` labels/URLs (via `portables/subtitle-auto`) | diff 3625/3625 + JNI in APK (0.1.239) | `SubtitleautoRsNative`; +`decide`/`secondary`/`vlcPoll` |
| `SubtitleAuto.sidecarHeaders` (via `portables/sidecar-headers`) | diff 204/204 + JNI in APK (0.1.239) | `SidecarheadersRsNative` |
| `TrackSelection.contains` (via `portables/track-contains`) | diff 154/154 + JNI in APK (0.1.239) | `TrackcontainsRsNative` |
| Json Gson helpers (via `portables/json-gson`) | diff 602/602 + JNI in APK (0.1.240) | `JsongsonRsNative` |
| Path local/sort (via `portables/path-local`) | diff 489/489 + JNI in APK (0.1.240) | `PathlocalRsNative` |
| Prefers Number (via `portables/path-pref`) | diff 475/475 + JNI in APK (0.1.240) | `PathprefRsNative` |
| `Crypto.padBytes` (via `portables/crypto-mode`) | diff 1100/1100 + JNI in APK (0.1.243) | `CryptomodeRsNative` |
| Auth `digestUri`/`formatCnonce` (via `portables/auth`) | diff 1760/1760 + JNI in APK (0.1.243) | `AuthRsNative` |
| `LevelIconGeometry.drawOps` (via `portables/level-icon`) | diff 24/24 + JNI in APK (0.1.243) | `LeveliconRsNative` |
| RSA chunk math (via `portables/crypto-rsa-chunk`) | diff 396/396 + JNI in APK (0.1.243) | `CryptorsachunkRsNative` |
| Gesture `tapDeltaStep`/`burstDeltaStep` (via `portables/player-gesture`) | invoke + JNI in APK (0.1.243) | `PlayerGestureRsNative` |
| Sniff JSON helpers (via `portables/sniff-json`) | diff 1113/1113 + JNI in APK (0.1.243) | `SniffjsonRsNative` |
| Trickplay pick (via `portables/trickplay-pick`) | diff 95/95 + JNI in APK (0.1.243) | `TrickplaypickRsNative` |
| Follow JSON helpers (via `portables/follow-json`) | diff 996/996 + JNI in APK (0.1.244) | `FollowjsonRsNative`; JSONObject facade stays Java |
| MediaBadge title/chineseSub (via `portables/media-badge-title`) | diff 495/495 + JNI in APK (0.1.245) | `MediabadgetitleRsNative`; badges JSON walk stays Java |
| `SubtitlePrefs` tables (via `portables/subtitle-prefs`) | diff 2801/2801 + JNI in APK (0.1.232) | `SubtitleprefsRsNative` |
| `TrackSelection` flags (via `portables/track-flags`) | diff 881/881 + JNI in APK (0.1.232) | `TrackflagsRsNative` |
| `TrackSelection.script` (via `portables/track-flags`) | gate 2099/2099 + signed APK (0.1.233) | typed JNI on three ABIs; ASCII code boundaries; Java `Locale.ROOT` normalization |
| `TrackSelection.score` / `rank` / `mapped` (via `portables/track-flags`) | gate 3146/3146 + JNI in APK (0.1.234) | typed score/rank, array wire for title mapping; 393 application comparisons match 0.1.233 |
| `TrackSelection.pick` (via `portables/track-flags`) | diff 2319/2319 + JNI in APK (0.1.235) | `TrackflagsRsNative.invoke("pick")` |
| `PlaybackPrefs.has/matches` (via `portables/playback-match`) | diff 506/506 + JNI in APK (0.1.235) | `PlaybackmatchRsNative` |
| `TrackSelection.audioLanguage` (via `portables/track-audio`) | diff 711/711 + JNI in APK (0.1.236) | `TrackaudioRsNative`; +`observedAudio`/`resolveAudio` |
| `PlaybackPrefs` speed helpers (via `portables/playback-speed`) | diff 532/532 + JNI in APK (0.1.236) | `PlaybackspeedRsNative` |
| `TrackSelection.languages` (via `portables/track-langs`) | diff 446/446 + JNI in APK (0.1.237) | `TracklangsRsNative` |
| `SubtitleAuto.safeSecondaryHeaders` (via `portables/secondary-headers`) | diff 442/442 + JNI in APK (0.1.237) | `SecondaryheadersRsNative` |
| `PlaybackPrefs.pick/index/holdLabel` (via `portables/playback-pick`) | diff 452/452 + JNI in APK (0.1.238) | `PlaybackpickRsNative` |
| `TrackSelection.sameSource` (via `portables/stream-same`) | diff 241/241 + JNI in APK (0.1.238) | `StreamsameRsNative` |
| CatVod `Json` value rules (via `portables/json-gson`) | gate 602/602 + JNI in APK (0.1.240) | Gson adapters preserve parse/coercion errors; batch trim returns UTF-16 bounds |
| CatVod `Path.exists(File)` / `local` / `sort` (via `portables/path-local`) | gate 489/489 + JNI in APK (0.1.240) | file probes and Unicode comparator use Java; three native decisions |
| CatVod `Prefers.put(Number)` (via `portables/path-pref`) | gate 475/475 + JNI in APK (0.1.240) | `numberKind` selects float/int; Java calls Number and SharedPreferences |
| Other pure-logic leftovers | open | remaining runtime-src / helpers |
| `NetworkTrace.kind` (via `portables/content-kind`) | gate 97/97 + JNI in APK (0.1.258) | `ContentkindRsNative` + `libcontentkind_rs.so` in `runtime-native`; NetworkTrace.kind → ContentKindRules |
| Emby watchId / isEmbyId (via `portables/emby-id`) | gate 1177/1177 + JNI in APK (0.1.258) | `EmbyidRsNative` + `libembyid_rs.so` in `runtime-native`; EmbyApi helpers → EmbyIdRules |
| `LinkProbe.kind` (via `portables/link-probe`) | gate 193/193 + JNI in APK (0.1.259) | `LinkprobeRsNative` + `liblinkprobe_rs.so` in `runtime-native`; LinkProbe.kind → LinkProbeRules; playlist flag stays in HeaderRoute.Sniff |
| `OnlineSubtitle.unwrap` (via `portables/online-subtitle-unwrap`) | gate 332/332 + JNI in APK (0.1.260) | `OnlinesubtitleunwrapRsNative` + `libonlinesubtitleunwrap_rs.so` in `runtime-native`; `OnlineSubtitleRules.unwrap` → `OnlineSubtitleUnwrapRules`; ZIP pick .ass/.ssa > .srt > .vtt, first wins ties, 2 MiB cap |
| `LinkProbe.firstUri` (via `portables/link-probe-uri`) | diff 247/247 + JNI in APK (0.1.261) | `LinkprobeuriRsNative` + `liblinkprobeuri_rs.so` in `runtime-native`; `LinkProbe.firstUri` → `LinkProbeUriRules`; empty string means none, host maps empty → null |
| `LinkProbe.host` / `reason` (via `portables/link-probe-reason`) | diff 534/534 + JNI in APK (0.1.262) | `LinkprobereasonRsNative` + `liblinkprobereason_rs.so`; Throwable unwrap stays in LinkProbe; reason categories timeout/dns/ssl/connect |
| Emby text/ticks helpers (via `portables/emby-text`) | diff 2805/2805 + JNI in APK (0.1.263) | `EmbytextRsNative` + `libembytext_rs.so`; clean/enc/withKey/client*/login*/ticks/played/progress/staticUrl/subtitleExt |
| Emby URI helpers (via `portables/emby-uri`) | diff 764/764 + JNI in APK (0.1.264) | `EmbyuriRsNative` + `libembyuri_rs.so`; server/join/sameServer/withClient/keyed/imageUrl |
| Emby path/auth helpers (via `portables/emby-path`) | diff 727/727 + JNI in APK (0.1.265) | `EmbypathRsNative` + `libembypath_rs.so`; authorization/hideResume/thumbnailSet/bif/thumbnailIndex/runtimeLabel |
| Emby stream URL helpers (via `portables/emby-stream`) | diff 505/505 + JNI in APK (0.1.266) | `EmbystreamRsNative` + `libembystream_rs.so`; authenticateUrl/thumbnailImageUrl/chapterImage/directUrl |
| Emby `serverReason` (via `portables/emby-reason`) | diff 115/115 + JNI in APK (0.1.267) | `EmbyreasonRsNative` + `libembyreason_rs.so`; JSON string peek + HTML/URL/token sanitize; UTF-16 truncate |
| EmbyCue pure rules (via `portables/emby-cue`) | diff 1075/1075 + JNI in APK (0.1.268; intro table 0.1.294) | `EmbycueRsNative` + `libembycue_rs.so`; skip/intro/subtitle/path helpers + `writeIntro`/`clearIntro`/`readIntro` (binary wire, null tags); JSON/集合门面 stay Java |
| EmbyCue track match (via `portables/emby-cue-track`) | diff 493/493 + JNI in APK (0.1.269) | `EmbycuetrackRsNative` + `libembycuetrack_rs.so`; matchTrack/containsLang |
| EmbyCue home sections (via `portables/emby-cue-home`) | diff 477/477 + JNI in APK (0.1.270) | `EmbycuehomeRsNative` + `libembycuehome_rs.so`; sectionKey/homeOrder; JSON walk stays Java |
| EmbyCue lib helpers (via `portables/emby-cue-lib`) | diff 951/951 + JNI in APK (0.1.271) | `EmbycuelibRsNative` + `libembycuelib_rs.so`; hidden/toggleHidden/backupLines/retryable |
| EmbyApi labels (via `portables/emby-label`) | diff 652/652 + JNI in APK (0.1.272) | `EmbylabelRsNative` + `libembylabel_rs.so`; rating/line/libraryTypeOk/conflict |
| EmbyApi explain (via `portables/emby-explain`) | diff 498/498 + JNI in APK (0.1.273) | `EmbyexplainRsNative` + `libembyexplain_rs.so`; explain/clientNotice; Throwable unwrap stays Java |
| EmbyApi authAttempt (via `portables/emby-auth`) | diff 232/232 + JNI in APK (0.1.274) | `EmbyauthRsNative` + `libembyauth_rs.so`; flat `{client,retry,error}` |
| EmbyApi.clientOf / EmbyCue.seriesKey (via `portables/emby-series`) | diff 469/469 + JNI in APK (0.1.275) | `EmbyseriesRsNative` + `libembyseries_rs.so` |
| EmbyApi.transcodeUrl query (via `portables/emby-transcode`) | diff 278/278 + JNI in APK (0.1.275) | `EmbytranscodeRsNative` + `libembytranscode_rs.so` |
| EmbyApi.fallbackImage / addImage (via `portables/emby-image-ref`) | diff 733/733 + JNI in APK (0.1.275) | `EmbyimagerefRsNative` + `libembyimageref_rs.so` |
| EmbyCue.withoutResume (via `portables/emby-cue-next`) | diff 209/209 + JNI in APK (0.1.276) | `EmbycuenextRsNative` + `libembycuenext_rs.so` |
| EmbyCue.bases (via `portables/emby-bases`) | diff 206/206 + JNI in APK (0.1.276) | `EmbybasesRsNative` + `libembybases_rs.so` |
| EmbyCue.pickHeroes (via `portables/emby-cue-heroes`) | diff 209/209 + JNI in APK (0.1.276) | `EmbycueheroesRsNative` + `libembycueheroes_rs.so` |
| EmbyCue.spans (via `portables/emby-spans`) | diff 210/210 + JNI in APK (0.1.277) | `EmbyspansRsNative` + `libembyspans_rs.so` |
| EmbyCue.cachedLatest (via `portables/emby-cache-latest`) | diff 197/197 + JNI in APK (0.1.277) | `EmbycachelatestRsNative` + `libembycachelatest_rs.so` |
| EmbyApi.thumbnailTicks/Tags (via `portables/emby-thumb`) | diff 411/411 + JNI in APK (0.1.277) | `EmbythumbRsNative` + `libembythumb_rs.so` |
| EmbyCue.chapters (via `portables/emby-chapters`) | diff 622/622 + JNI in APK (0.1.278) | `EmbychaptersRsNative` + `libembychapters_rs.so` |
| EmbyApi.primaryTag/backdropTag (via `portables/emby-tags`) | diff 426/426 + JNI in APK (0.1.278) | `EmbytagsRsNative` + `libembytags_rs.so` |
| EmbyApi.audio label (via `portables/emby-audio-label`) | diff 239/239 + JNI in APK (0.1.278) | `EmbyaudiolabelRsNative` + `libembyaudiolabel_rs.so` |
| EmbyApi.subtitles name (via `portables/emby-subtitle-label`) | diff 216/216 + JNI in APK (0.1.279) | `EmbysubtitlelabelRsNative` + `libembysubtitlelabel_rs.so` |
| EmbyCue.versions name (via `portables/emby-version-label`) | diff 473/473 + JNI in APK (0.1.279) | `EmbyversionlabelRsNative` + `libembyversionlabel_rs.so` |
| EmbyApi.explicitStatic pieces (via `portables/emby-static-url`) | diff 906/906 + JNI in APK (0.1.279) | `EmbystaticurlRsNative` + `libembystaticurl_rs.so` |
| DlnaCastDialog.stateText (via `portables/dlna-state-text`) | diff 221/221 + JNI in APK (0.1.280) | `DlnastatetextRsNative` + `libdlnastatetext_rs.so` |
| DlnaClient.escape (via `portables/dlna-xml-escape`) | diff 216/216 + JNI in APK (0.1.280) | `DlnaxmlescapeRsNative` + `libdlnaxmlescape_rs.so` |
| PlaybackBackend.mime (via `portables/playback-mime`) | diff 223/223 + JNI in APK (0.1.280) | `PlaybackmimeRsNative` + `libplaybackmime_rs.so` |
| WhisperClient.unreachableFromCloud host class (via `portables/whisper-cloud`) | diff 249/249 + JNI in APK (0.1.283) | `WhispercloudRsNative` + `libwhispercloud_rs.so`; `URI.getHost` stays Java |
| TvPosterImages.reason (via `portables/poster-reason`) | diff 297/297 + JNI in APK (0.1.283) | `PosterreasonRsNative` + `libposterreason_rs.so` |
| CacheFiles.isBlob (via `portables/cache-blob`) | diff 221/221 + JNI in APK (0.1.283) | `CacheblobRsNative` + `libcacheblob_rs.so` |
| TvSupport.clock (via `portables/tv-clock`) | diff 23/23 + JNI in APK (0.1.284) | `TvclockRsNative` + `libtvclock_rs.so`; int ms carried as i64 in the port |
| TvSpiderDispatch.emptySearch (via `portables/spider-empty-search`) | diff 252/252 + JNI in APK (0.1.284) | `SpideremptysearchRsNative` + `libspideremptysearch_rs.so`; Java `\s`/`trim` semantics hand-coded, `"list"` regex as substring search |
| EmbyHealthCheck.httpReason / stateName (via `portables/emby-health-text`) | diff 47/47 + JNI in APK (0.1.284) | `EmbyhealthtextRsNative` + `libembyhealthtext_rs.so`; state numbers 0–4 as in EmbyHealthCheck |
| PlayerOverlay.noiseText (via `portables/player-noise`) | diff 231/231 + JNI in APK (0.1.285) | `PlayernoiseRsNative` + `libplayernoise_rs.so`; null blob still throws NPE in the shell |
| PreviewFetch.key (via `portables/preview-fetch-key`) | diff 260/260 + JNI in APK (0.1.285) | `PreviewfetchkeyRsNative` + `libpreviewfetchkey_rs.so`; null parts become "" in the shell |
| PlaybackOrientation.forVideo (via `portables/playback-orientation`) | diff 144/144 + JNI in APK (0.1.285) | `PlaybackorientationRsNative` + `libplaybackorientation_rs.so`; float `h > w*1.05f` done in f32 |
| SubtitleHttp.credential → RequestHeadersRules.credential | wiring only, no new crate (0.1.285) | same Cookie/Authorization check as `requestheaders-rs`; null still throws NPE here (callers guard) |
| DlnaClient.didl (via `portables/dlna-didl`) | diff 256/256 + JNI in APK (0.1.286) | `DlnadidlRsNative` + `libdlnadidl_rs.so`; MIME comes from `CastRules.mime` in the shell, escape order title→mime→url |
| TorrentProviders.episode (via `portables/torrent-episode`) | diff 249/249 + JNI in APK (0.1.286) | `TorrentepisodeRsNative` + `libtorrentepisode_rs.so`; `fancy-regex` for lookaround, ASCII-only `(?i)` written as `[Ss]`/`[Ee]`/`[Xx]` |
| AggregateHome.allFresh (via `portables/aggregate-fresh`) | diff 21/21 + JNI in APK (0.1.286) | `AggregatefreshRsNative` + `libaggregatefresh_rs.so`; boolean[] crosses JNI as-is |
| HomeNavBar.blend (via `portables/home-nav-blend`) | diff 211/211 + JNI in APK (0.1.287) | `HomenavblendRsNative` + `libhomenavblend_rs.so`; per-channel ARGB lerp, `t` clamped, Java `Math.round(float)` ported (NaN→0, inf/clamp) |
| SubtitleStyle.index (wired to `SubtitlePrefsRules.index`) | wiring only, no new crate (0.1.287) | Java keeps `v==null → def` guard so null never matches an empty entry |
| MagnetFiles.packLikely name check (via `portables/magnet-pack`) | diff 568/568 + JNI in APK (0.1.288) | `MagnetpackRsNative` + `libmagnetpack_rs.so`; Java `\b`/`\s`/`\d`/`.`/`(?i)` written as explicit classes (`\b` = `_` or `\p{L}\p{Nd}`, JDK 17 semantics) |
| MagnetFiles.packLikely sharedHash (via `portables/magnet-pack`) | diff 186/186 + JNI in APK (0.1.299) | same crate: `n_sharedHash`; ≥2 `vod_play_url` episodes share infoHash |
| MagnetFiles.choose (via `portables/magnet-choose`) | diff 151/151 + JNI in APK (0.1.300) | `MagnetchooseRsNative` + `libmagnetchoose_rs.so`; VIDEO + path split + episode + pick; `select`/jlibtorrent stays Java |
| FusionPlaybackRules.routeList / alternatives (via `portables/fusion-routes`) | diff 436/436 + JNI in APK (0.1.301) | `FusionroutesRsNative` + `libfusionroutes_rs.so`; rows as `String[][]` |
| FusionPlaybackRules.episodeChoices (via `portables/fusion-choices`) | diff 321/321 + JNI in APK (0.1.302) | `FusionchoicesRsNative` + `libfusionchoices_rs.so`; rows as `String[][]`; Facade builds `JSONArray` |
| FusionReconnectRules Route helpers (via `portables/fusion-rerooutes`) | diff 544/544 + JNI in APK (0.1.303) | `FusionrerooutesRsNative` + `libfusionrerooutes_rs.so`; sameDetailRoutes/refreshSameRoute/alternatives as `String[][]` |
| EmbyClient.host (via `portables/emby-host`) | diff 218/218 + JNI in APK (0.1.304) | `EmbyhostRsNative` + `libembyhost_rs.so`; URI host, empty/exception → base |
| MagnetFiles.select pure slices (via `portables/magnet-select`) | diff 413/413 + JNI in APK (0.1.304) | `MagnetselectRsNative` + `libmagnetselect_rs.so`; magnetUri/encodeTracker/messages; jlibtorrent fetch stays Java |
| BackupRules.seal / unseal cipher core (via `portables/backup-seal`) | diff 150/150 + JNI in APK (0.1.289) | `BackupsealRsNative` + `libbackupseal_rs.so`; PBKDF2-HMAC-SHA256 + AES-GCM, ciphertext‖tag; JSON, password checks and the "密码不对" wrapper stay Java; odd IV / short input on decrypt map to one `IllegalStateException` (user sees the same message); on-device check 14/14 on both devices |
| BackupWrapRules wrap/seal JSON + password checks + Base64 + fileName (via `portables/backup-wrap`) | diff 3626/3626 + JNI in APK (0.1.292) | `BackupwrapRsNative` + `libbackupwrap_rs.so`; `encode`/`wrap`/`sealJson`/`parseSealedJson`/`b64Encode`/`b64EncodeBytes`/`b64Decode`/`sealPasswordFault`/`unsealPasswordFault`/`sealIterFault`/`scrubText`/`scrubUrl`/`fileName`; `b64Decode` lenient padding/trailing bits matches Java `Base64.getDecoder()`; `scrubUrl` = userinfo strip + path segment `REDACTED` + query param filter; Facade `BackupRules` fully delegates to new shell |
| Source ingest: backupjson / catvodb64 / playbackpick / sidecarheaders / trickplaypick | sources into `rust/` (0.1.295, no APK bump) | Already shipped as `lib*_rs.so` × 3; crates were only under `C:\ra\…`; copied without `target`/`.rust-anything`/`jniLibs`; gate matrix +5 → 187 |
| CI green + missing natives: cryptocodec / authdigest / translite | `.so` × 3 in APK (0.1.297) | Gate 187/187; rsa stub matches Java `""`; translite phf_codegen 0.11 + dedupe keys |
| Inventory: JsonqueryRsNative had no `libjsonquery_rs.so` | `.so` × 3 in APK (0.1.298) | Normalized `*RsNative`↔`lib*_rs.so` = 187/187 per ABI; only real gap was jsonquery |
| MagnetFiles.choose matching (via `portables/magnet-pick`) | diff 455/455 + JNI in APK (0.1.288) | `MagnetpickRsNative` + `libmagnetpick_rs.so`; split path, VIDEO regex and episode parse (`FusionPlaybackRules.episode`) stay in Java; Rust does the number/season match and the largest-size pick, with Java `ArrayIndexOutOfBoundsException` messages for short arrays |
| EmbyPlayerUi.safe (via `portables/emby-safe`) | diff 239/239 + JNI in APK (0.1.281) | `EmbysafeRsNative` + `libembysafe_rs.so`; null → `"x"` in the shell |
| WhisperClient.trim / jobUrl / srtUrl / statusLabel (via `portables/whisper-client`) | diff 896/896 + JNI in APK (0.1.281) | `WhisperclientRsNative` + `libwhisperclient_rs.so`; null handling in the shell |
| HeaderRoute.digest (via `portables/header-route-digest`) | diff 219/219 + JNI in APK (0.1.281) | `HeaderroutedigestRsNative` + `libheaderroutedigest_rs.so`; SHA-256 via `sha2` |
| TvPosterImages.hash / CacheFiles.hash (via `portables/sha256-hex`) | diff 219/219 + JNI in APK (0.1.282) | `Sha256hexRsNative` + `libsha256hex_rs.so`; both callers share one crate |
| TorrentBoost.magnet (via `portables/torrent-boost-magnet`) | diff 251/251 + JNI in APK (0.1.282) | `TorrentboostmagnetRsNative` + `libtorrentboostmagnet_rs.so`; `enabled` flattened to a `boolean` argument |
| `cinema-ui/src/com/guocheng/mediapocket/` hosts | keep | UI / Android / network |
| `cinema-ui/runtime-src/**` | open | TVBox runtime; after Rules |
| stubs / tools / scripts | keep | Not product runtime |

## Open questions
- Whether QuickJS spider host ever moves, or only config/verify stays Rust

## Next
1. **Done through 0.1.304**: `embyhost-rs` 218/218 + `magnetselect-rs` 413/413 (select pure slices); Prefers/Shell stay Android/IO. See `HANDOFF.md` §2 / §8.
2. Leftovers (confirmed unportable): TVBox Prefers/Shell/net; MagnetFiles.select jlibtorrent fetch/File/JSON shell.
3. Android NDK linker under SDK `ndk/27.2.12479018/...` (`magnetpack-rs` config fixed). Host needs `LIB` = MSVC + ucrt + um.
4. Optional null `long[]` JNI: invoke with `Object.class` then convert (TypeRef<long[]> mismatches on null).
5. Java `(?i)\b` without UNICODE_CHARACTER_CLASS: use `(?i)(^|[^A-Za-z0-9_])` (avoid `(?-u)` + `\s` UTF-8 errors).
6. Keep packaging via `cinema-ui/build/build_win.py` on Windows; host builds via `C:\ra\build-host.cmd`; Android via cargo and the SDK NDK `clang.cmd` linkers (MCP android build strips `.cmd`).
7. Java `String.format("%.1f", float)` Infinity/large: use Java-style Infinity + f64 Display+".0" for |v|≥1e16.
8. Java Pattern `\p{Cntrl}` without UNICODE_CHARACTER_CLASS = ASCII controls only (`\x00-\x1F\x7F`).
9. Java int overflow on layout math: use i32 wrapping + `java_round_f32` (Infinity→MAX).
10. Do not `refresh` after replacing a full `port.rs` that adds exports — re-bridge then copy port+cases (refresh can drop new exports).

## Migration notes (handy fixes found along the way)
- Host build: put `[build] target-dir = "C:/ra-target/<crate>"` + `linker = "rust-lld"` in `.cargo/config.toml`; use `C:\ra\build-host.cmd` (clears `RUSTFLAGS=-fuse-ld=lld`).
- Android build: `.cargo/config.toml` linkers point to the SDK NDK `.../clang.cmd`; build with `cargo` directly (rust-anything MCP `build --profile android` drops `.cmd` → Win32 error 193).
- Java `Pattern \d` is ASCII `[0-9]`; Rust `\d` is Unicode — port with `[0-9]`.
- Java lookaround regex → `fancy-regex` in Rust.
- `tileW*tileH==0` → Java `ArithmeticException: / by zero`; port returns that error string.
- `RustAnythingJson.convert`: check `v == null` **before** `c.isArray()` so null `String[]` answers work.
- Prefer empty `String[]` over null for JNI-returned arrays when callers can treat length 0 as none.
- Java `Math.round(float)` = `(int)floor(a+0.5f)` (half toward +∞); Rust `f32::round` is half away from 0 — use `java_round_f32`.
- Java Pattern `\s` without UNICODE_CHARACTER_CLASS is only `[ \t\n\x0B\f\r]`; do not use Rust `split_whitespace`.
- Cursor sandbox may redirect `CARGO_TARGET_DIR` away from `.cargo/config.toml` `target-dir`; copy Android `.so` from the sandbox cargo-target when packaging.
- `build_win.py` `javac` uses `@javac-args.txt` (Win32 CreateProcess path-length 206 on long worktrees).
- Empty `CARGO_TARGET_DIR=` in PowerShell is not “unset”; `Remove-Item Env:CARGO_TARGET_DIR` before Android cargo builds.
- Backup `fileName` uses Asia/Shanghai (UTC+8) to match JVM default; `i64::MIN` sentinel matches recorded Java Calendar garbage.



