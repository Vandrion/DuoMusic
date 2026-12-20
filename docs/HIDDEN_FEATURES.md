# 隐藏 / 下线功能清单（fork 相对上游的 UI 收缩）

> 盘点日期：2026-09-20；**2026-11-28 全面复核订正**（cached tab 已恢复常显/应用图标临时恢复预览态/neteaseAutoSwitch 与 keep_service_alive 销账/相似歌曲字符串已启用）。本 fork 在网易源适配过程中，出于"不需要 / 未完成 / 语义已变"的原因，
> 隐藏或下线了若干上游功能入口。**区分三种处置**：
>
> - **隐藏（管线保留）**：UI 入口用常量门控或条件注释关掉，DataStore 键、ViewModel 状态、
>   底层管线全部保留编译，改一个开关/删一段注释即可恢复；
> - **下线（路由保留）**：入口从导航面移除，但 enum/独立路由仍在，深度链接或代码可直达；
> - **删除**：组件/表/字符串已物理删除，恢复需回溯 git 历史。
>
> 改动相关代码前先查本表，避免"修一个以为还在的功能"。恢复任何一项时同步更新本文档。

## 一、设置页隐藏项（管线保留）

| 功能 | 隐藏方式 | 位置 | 时间/提交 | 恢复方法 |
| --- | --- | --- | --- | --- |
| Discord 集成（设置区 + 登录路由 + Rich Presence 全链） | **已物理删除**（2026-11-29 用户清理拍板）：设置块/SettingsVM+LogInVM+SharedVM 的 Discord 状态/App.kt discord-auth 深链/DiscordLogin 两屏+Destination/DevLogInType.Discord/android+jvm 双 handler 的 RichPresence 块/expect-actual discordRepository 参数链/domain DiscordRepository+data Impl/DiscordSession 模型/DataStore discordToken+discordSession+richPresenceEnabled 三键/:kizzy :discord 两 gradle 模块目录/BuildKonfig discordClientId/11 条 strings(8 locale) 全链清除 | 原散布 20+ 文件 | 2026-09-20 隐藏 → 2026-11-29 删净 | 无需恢复；回溯 2026-11-29 前的 git 历史 |
| "备份已下载数据"开关（下载缓存并入备份 zip） | **已物理删除**（2026-11-29，用户清理拍板：UI 行/VM 状态/`backupNative` 三端 `includeDownloaded` 参数与分支/AutoBackupWorker 同链/DataStore 键 core cfc0210b 全链清除） | 原 `SettingScreen.kt` 常量区 | 2026-09-20 隐藏 → 2026-11-29 删净 | 无需恢复；备份 zip 从此恒不含下载数据（与隐藏期实际行为一致） |
| 用量统计/Telemetry（usage statistics，Full 构建默认开、About us 可关，向 maxrave 服务器发匿名事件） | **已物理删除**（2026-12-18 用户拍板"直接删除,设置开关同时移除"）：core 的 UsageStatisticsRepository/Impl/Telemetry/TelemetryTest+DI+`createLocalDataStore("usage_statistics")` 注册、主仓 USAGE_STATISTICS_KEY/usageStatistics 流+设置开关行、App/ListenTogether/LibrarySync/Wrapped/RadioBuilder/SongRecognition/DesktopApp 等 11 处 Telemetry.event/sink/devicePersona 调用点全链清除；UsageScreen 助手+测试连带删；**Sentry 崩溃上报保留**（与遥测无关） | 原散布 core domain/data+主仓 11 文件 | 2026-12-18 上游 v2.8/2.9 合并引入当日删除 | 无需恢复；上游侧回溯 1670c8cc 一带的 Telemetry.kt/UsageStatistics* |
| "导入播放列表"（从 Spotify/其它 YT 客户端迁移歌单） | **已物理删除**（2026-11-29 用户清理拍板；**2026-12-18 上游 v2.8/2.9 合并再度拒绝合入**——上游把该特性演进成"从 Spotify/Apple Music 链接导入"，ImportViewModel/DI/设置块/11 条 strings 全部拒绝合入，维持删除） | 原散布 SettingScreen/ImportViewModel/DI/strings | 2026-09-20 隐藏 → 2026-11-29 删净 → 2026-12-18 合并再拒 | 无需恢复；想要就回溯上游 dev 的 ImportRepository/ImportViewModel+设置块单独评估 |
| "离线时继续展示您的 YouTube 播放列表"（`keep_your_youtube_playlist_offline`） | `SHOW_KEEP_YOUTUBE_PLAYLIST_OFFLINE = false` | `SettingScreen.kt`（常量区，紧随导入播放列表门控） | 2026-09-20 | 常量改 `true`。DataStore 键/`setKeepYouTubePlaylistOffline`/`PlaylistRepositoryImpl` 离线回读分支全保留 |
| "主歌词提供商"设置项 | 入口删除（无门控，恢复看 TODO） | `SettingScreen.kt`（已无引用）；唯一选择处 = 播放页三点菜单，且仅 YT 歌显示（网易歌走官方专线） | 2026-09-15, 9829c5b2 | 跨源歌词供应商（QQ/酷狗…）做好后，入口放回**播放页菜单**，设置页不恢复（决策见 AGENTS.md 跨源歌词 TODO） |
| neteaseAutoSwitch（网易灰歌自动切 YT 源） | **已彻底删除**（SettingItem/VM 状态/setter 全部随 M9 三档 `neteaseUnavailableAction` 取代,2026-11-28 复核代码零引用,本行销账） | 原 `SettingScreen.kt` | 2026-09-15 隐藏 → M9 落地后语义被三档取代 → 逐步删净 | 无需恢复,M9 三档"无版权歌曲"设置项是继任 |
| "设备"分区（登录同步：扫码把登录态发到桌面端） | **已恢复显示**（`SHOW_LOGIN_SYNC_SETTINGS = true`，2026-11-29 用户定案：duomusic:// 协议线已随 v3.13.0 发布，手机侧入口上线；模拟器实证分区渲染正常） | `SettingScreen.kt`（常量区） | 2026-09-25 隐藏 → 2026-11-29 恢复 | 已终态；注意同步范围只有 YT/Spotify/Discord/Lastfm，无网易 cookie |
| 歌词罗马音弹窗长尾语言（印地/旁遮普/俄/乌/塞/保/白俄/吉尔吉斯/马其顿，共 9 项） | 弹窗选择列表精简为日/韩/中三项；副标题名单仍用全量映射 | `SettingScreen.kt` 的 `romanizationChoices` | 2026-09-25 | 列表加回对应 enum 项即可；enum/罗马音引擎/DataStore 全保留，已选长尾语言的老用户不受影响（confirm 保留未列出项） |
| 上游开屏推广弹窗 ×3（分享歌词权限请求 1/15/45 次开启、作者博客推广 5 次、kotlin-footguns 求星 6/16/26/36/46 次） | 删除（触发链恢复 fork 原版只留 review 评分弹窗；三个 Dialog 组件文件物理删除；**2026-12-18 上游 v2.8/2.9 合并把 footguns 求星弹窗+组件带回过一次，已再次剥除**——上游 Help & Feedback（HelpFeedbackSheet）是另一种形态,已采纳保留,footguns 求星不属于它） | `HomeScreen.kt` 的 `LaunchedEffect(openAppTime)`；组件原在 `ui/component/{ShareSavedLyricsDialog,BlogPromoDialog,FootgunsStarDialog}.kt` | 2026-09-25, 上游 v2.2.0 合并后；2026-12-18 v2.9 合并复检再删 | 回溯上游合并提交重取三个组件文件+触发链；字符串/`SharedViewModel.shareSavedLyrics`/FOOTGUNS_STAR_KEY 状态保留未动 |
| "Introducing SimpMusic Chart" 推广胶囊（排行榜网格底部，外链 chart.simpmusic.org） | 删除（`GridLibraryPlaylist.kt` 的 item 块 + 组件文件 `SimpMusicChart.kt` 物理删除，恢复 fork 合并前状态） | `ui/component/GridLibraryPlaylist.kt`；组件原在 `ui/component/SimpMusicChart.kt` | fork 早期删除；**2026-09-25 上游合并曾带回（当时漏登记本表，收尾清理只删了三个弹窗漏了它），9月25日二轮复检再删** | 回上游历史重取组件文件+item 块 |
| 远程配置推广体系全套（启动横幅 PromoBanner + **歌词下方推广行 LyricsPromoLine** + `PromoSelection` 工具与测试） | 删除（组件文件与 `utils/PromoSelection.kt`+jvmTest 物理删除；`SharedViewModel` 的 `cachedPromos/cachedLyricsPromos/shownPromos/markPromoShown` 函数与相关 import 剥除；`FullscreenLyricsContent`/`AppleMusicLyricsView` 两处歌词页调用钩子剥除） | 启动横幅钩子原在 `HomeScreen.kt`；歌词行钩子在 `FullscreenLyricsContent.kt`/`AppleMusicLyricsView.kt`；远程配置缓存键 `Promo.cacheKey` | 2026-10-13 首删（v2.4.0 合并后）；**2026-11-02 v2.5.0 合并上游加码（按 OS 过滤+歌词推广行）再度整体移除** | 回上游合并提交重取上述文件/函数/钩子；注意上游后续版本可能继续加码此体系，每次合并后按"Promo/LyricsPromoLine/PromoSelection"关键词复查 |

## 二、库页 chip 下线（路由保留）

**背景**：收藏体系云端化终稿（2026-09-20）把库页 chips 重组为
`[YT 歌单 / 您的网易云 / 排行榜 / Wrapped / 下载管理]`（`LibraryScreen.kt` 的 `topLevelLibraryChips`；
2026-09-30 起 Wrapped 亦下线，现役 = 网易云 / 网易播客 / YT / 排行榜 / 下载管理），
以下 enum 从 chip 行移除，**独立路由仍在**（`LibraryScreen.kt:205-214` 可直达）：

| chip | 现状 |
| --- | --- |
| YOUR_LIBRARY（您的库聚合页） | 持久化选中落在它上面会弹回新默认（`LibraryViewModel.kt:196`），登出回落同理 |
| LOCAL_PLAYLIST（本地歌单） | **暂无 UI 入口**（用户点名下线，且明确后续可能整体移除——**不要**给本地歌单/收藏找新入口；数据仍在库中，备份是唯一带出通道） |
| FAVORITE_PLAYLIST（收藏歌曲/红心聚合） | **暂无 UI 入口**；红心本身仍可在播放页/迷你条操作，云端同步不受影响 |
| FAVORITE_PODCAST | 随"您的库"一并下线 |
| WRAPPED（年度回顾 chip 页） | 2026-09-30 用户定案隐藏：从 `topLevelLibraryChips` 移除，filter 落在该值弹回 CHART（与 YOUTUBE_MIX_FOR_YOU 同款兜底）。**管线全保留**（enum/`LibraryWrappedTab`/`getMonthlyRecaps`），恢复 = chips 列表加回 `LibraryChipType.WRAPPED` + Crossfade 换回内容分支 + 两个收集器加回（LibraryScreen 顶部有注释指引）。注意听歌分析 tab 的 Wrapped 全屏入口（AnalyticsScreen 横幅 → WrappedScreen）**不受影响** |

**衍生影响（2026-09-20 定稿）**：本地歌单/收藏歌曲无入口后，**备份是这批本地数据的唯一带出通道**，
但文案**不罗列**这些无入口的条目（用户读不到对应物反而困惑）——"备份"按钮副标题最终归纳为
`backup_description`："备份全部应用数据（含设置与听歌记录）"，准确且不超出用户可见范围。

## 三、播放器 / 菜单级移除

| 功能 | 隐藏方式 | 位置 | 时间/提交 | 恢复方法 |
| --- | --- | --- | --- | --- |
| 下载管理页"已缓存"标签(完整缓存未下载列表+单首移除缓存) | **已恢复常显**:`SHOW_CACHED_TAB = true` | `LibraryCollectionScreen.kt`(常量在 `DownloadedSection` 枚举上方) | 2026-10-28, 8804bd3b 落地当日用户定"用处不大"即隐藏;2026-10-31 上午曾随 3.10.3 恢复又撤回(741cba35);**同日 13:18 f076b1ea 重做版(两行等大磁贴/播放/随机/搜索/多选移除)落地时设回 true,此后常显**——2026-11-28 订正本行 | 恢复方法已不需要(在显);要再隐藏改回 `false` 即可,数据链(`LibraryDynamicPlaylistViewModel.cachedSongs`/`loadCachedSongs`)活着 |


| 功能 | 处置 | 位置 | 说明 |
| --- | --- | --- | --- |
| 详情卡"相似歌曲"入口 | 删除（**字符串 `similar_songs` 已被 2026-09-25 独立相似歌曲页启用,不再是死键**） | 原 NowPlaying 详情卡数据行；现独立页 = `SimilarSongsScreen`(三点菜单"相似歌曲"行,仅网易歌) | 因 YTM 描述卡无此元素、破坏双源一致性（2026-09-15）；独立页 2026-09-25 落地 | 已终态:详情卡不回,独立页即正式形态 |
| "添加到歌单"弹窗的本地歌单分区 | 隐藏（`SHOW_LOCAL_PLAYLIST_SECTION = false`，`ModalBottomSheet.kt`） | 三点菜单→添加到歌单 | 2026-09-20 用户定：只留云端歌单（按歌曲来源互斥），列表顶部新增"新建歌单"行直接建云端歌单（网易=隐私歌单+塞歌，YT=建单接口原生带初始曲目，`PlaylistRepository.createYouTubePlaylistWithTracks`）。恢复改 true |
| 网易艺人页 Popular"更多"按钮 | 隐藏（browseId 置 null） | `core` NeteaseRepository songs 映射 | 4e8752c3（2026-09-17）：top-50 一次给全，本就无更多页 |
| 网易歌"加到歌单"弹窗的 YouTube 分区 | 按源隐藏 | `ModalBottomSheet.kt`（`visibleYouTubePlaylists` 对网易歌置空） | d1e076e0（2026-09-14） |
| 歌单详情页三点菜单"复制为本地歌单" | 删除（连 UI 入口/`PlaylistViewModel.saveToLocal`/`LocalPlaylistRepository.copyOnlinePlaylistToLocal`/三条 strings） | `ModalBottomSheet.kt` `PlaylistBottomSheet` | 2026-09-21 用户定：本地歌单刻意无入口，此菜单是漏网的新入口。同"本地歌单禁入"政策，恢复需回溯 git |

## 四、条件可见（gate，非隐藏）

这些是**按状态显示**的正常逻辑，列在这里防止误判为丢失：

- Mix（混合）tab：跟当前源登录态（`App.kt` `showMixForYouTab`），"YT 未登录 + 选 YT"不露出空 YT mixes 页。
- 收藏三件套（红心/加歌单/关注/退出按钮）：未登录 enabled 置灰（收藏云端化终稿 gate 清单）。
- 网易歌下导出按钮文案为"下载音频文件"（YT 歌为"下载视频文件"）、分享 URL 按源分流——**差异化文案，非隐藏**。

## 四点五、网易主页行隐藏（管线保留）

| 功能 | 隐藏方式 | 位置 | 时间/提交 | 恢复方法 |
| --- | --- | --- | --- | --- |
| 网易主页"个人推荐 MV"行（personalized/mv，服务端每日仅 2-3 条） | `Row.PERSONALIZED_MV` 枚举项+加载分支双双注释 | `NeteaseHomeViewModel.kt`（枚举区+load 分发 when） | 2026-10-28，用户定"只有 2 条数据没啥意义" | 两处注释还原（枚举项 + `getPersonalizedMvs` 分发分支）。repo 端点/Track 哨兵/MV 渲染组件全保留 |

## 五、已删除（物理移除，恢复需回溯 git）

- 收藏体系三版中间方案（单按钮+叹号 / 两端不一致角标+方向弹窗 / 云朵按钮）——组件、表、strings 删干净（终稿=收藏全面云端化，2026-09-20）。
- 同步类设置（同步债方向等）——全删，DataStore 键留无消费；toast 文案中性化。
- 云心手动按钮、YT"加入已喜欢"按钮及契约层 likeStatus 等字段——终稿删除（播放页只剩单一红心）。
- "Slowed + Reverb"一键预设——绕过播放页 speed/pitch 锁被要求移除（见 CLAUDE.md 音效节）。
- 设置项"保持服务活动状态"（`keep_service_alive`）——**死开关**：只写 DataStore、全仓无任何消费者
  （播放服务是标准 Media3 前台服务，行为不受它影响），2026-09-23 用户定案删除。
  UI 行/VM 状态/setter/五语言 strings 已删；**2026-11-28 复核:core 侧 DataStore 键亦已无残留,本项销账**。

## 维护规则

1. 新增任何"隐藏"处置，**必须**在本表登记（方式/位置/恢复方法），设置项隐藏优先用
   `SHOW_XXX = false` 常量门控（Discord / 备份已下载数据同款），并在 `SettingScreen.kt` 常量处留注释。
2. 恢复某项时，同步删除本表对应行或在"现状"里更新。
3. CLAUDE.md 的 Auto-Update Rule 照常适用；本表是其"UI 收缩"维度的明细账。

| 上游 2.7.0 自选应用图标（Liquid Glass/Old-school/Minimalism 亮暗/Pixel 五款） | `SHOW_APP_ICON_SETTINGS = false`（入口隐藏;预览网格选择器代码保留编译） | `SettingScreen.kt`（常量区+user_interface 组内行）;素材=上游 SimpMusic 品牌五款（2026-11-29 定案沿用上游,DuoMusic 重设计稿未采纳） | 2026-11-28 预览临时恢复 → 2026-11-29 入口再隐藏 | 素材齐备后改 `true` 即恢复（带预览网格）;expect/actual AppIcon 代码全保留 |

## 六、2026-12 上游 2.8/2.9 验收轮拆除 + AI 供应商清单收缩

| 功能 | 处置 | 位置 | 时间/提交 | 恢复方法 |
| --- | --- | --- | --- | --- |
| 设置行"关注同步到 YouTube"（上游 sync_follow_to_youtube） | **删除**：fork 的关注本就是云端态，无本地数据可同步；VM 三件套+init+设置行全拆 | `SettingScreen.kt` / `SettingsViewModel.kt` | 2026-12-18，主仓 7b8a7946 | 回溯 git；上游侧同名字符串/管线未合入 |
| 设置行"仅播放已下载的音乐"（上游 offline-only） | **行拆（管线休眠）**：设置行与 VM 状态删除，DataStore 键 `NetworkPrefs.OFFLINE_ONLY` 与上游的离线管线保留编译、默认关 | `SettingScreen.kt` / `SettingsViewModel.kt` | 2026-12-18，主仓 7b8a7946 | 把设置行与 VM 状态加回（管线仍在） |
| 设置行"跳过不喜欢的歌曲"（上游 skip-disliked） | **行拆（管线休眠）**：同上，管线保留默认关 | `SettingScreen.kt` / `SettingsViewModel.kt` | 2026-12-18，主仓 7b8a7946 | 把设置行与 VM 状态加回 |
| 上游"帮助与反馈"sheet（HelpFeedbackSheet）+ 头像菜单入口 | **删除**：上游社区渠道（Discord/博客等）对 fork 不适用。⚠️本表上方"开屏推广弹窗"一行里"Help & Feedback 已采纳保留"的说法自本次起作废 | `HomeScreen.kt`（头像菜单项）/ sheet 组件 | 2026-12-18，主仓 7b8a7946 | 回溯 git |
| 播放页 ⊕"加入 YouTube 已喜欢"按钮（四主题） | **删除**：fork 的单一红心已承担云端喜欢开关，⊕无独立功能价值；契约层 likeStatus/youTubeLikePending/onAddToYouTubeLiked 三字段与 `SharedViewModel.addToYouTubeLiked` 连带剥除（`setYouTubeLikeStatusFor` 保留，dislike 链路共用） | `NowPlayingScreen.kt` + `NowPlayingContent{M3Expressive,SoundCloud,Spotify}.kt` + `AppleMusicShared.kt` + `YouTubeLikedGlyph.kt`（已删） | 2026-12-18，主仓 ac2c858f | 回溯 git |
| AI 供应商选择器里的 **Anthropic** 与 **xAI (Grok)** 两项 | **隐藏（管线保留）**：从供应商选择器、名称映射、默认模型映射中移除；core `AIHost.ANTHROPIC/XAI` 枚举与上游的 responseFormat 路由保留（上游合并面）。两家在上游只带预设端点、fork 没给默认档，选了还得手填模型 | `SettingScreen.kt` AI 分组（供应商行弹窗 listSelect / keyByName / 副标题 when / `aiProviderDefaultModel` when） | 2026-12-20 用户定案"不要了"（2026-11-29 曾定为含这两家的 7 家；现行 6 家=OpenAI/Gemini/智谱/Kimi Code/DeepSeek/自定义兼容） | 四处 `when`/列表各加回两项即可；若存量设备存有 `anthropic`/`xai`，取流仍走 core 旧路，但设置页供应商名会显示"未知" |
