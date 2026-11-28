package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.common.Config
import com.maxrave.common.LibraryChipType
import com.maxrave.common.NETEASE_MV_MEDIA_ID_PREFIX
import com.maxrave.data.repository.NeteaseRepositoryImpl
import com.maxrave.domain.data.entities.AlbumEntity
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.source.MusicSource
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.library.LibraryCollectionPreview
import com.maxrave.domain.data.model.library.LibraryOverview
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import com.maxrave.domain.data.type.ChartItem
import com.maxrave.domain.data.type.MonthlyRecapItem
import com.maxrave.domain.data.type.PlaylistType
import com.maxrave.domain.data.type.RecentlyType
import com.maxrave.domain.extension.now
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.mediaservice.handler.DownloadHandler
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.AccountRepository
import com.maxrave.domain.repository.AnalyticsRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.CommonRepository
import com.maxrave.domain.repository.CacheRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.PodcastRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.LocalResource
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.isRadioPlaylistId
import com.maxrave.simpmusic.ui.screen.home.analytics.monthFullNameResource
import com.maxrave.simpmusic.extension.neteaseWriteErrorString
import com.maxrave.simpmusic.ui.screen.library.LibraryDynamicPlaylistType
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import org.koin.core.component.inject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.added_local_playlist
import simpmusic.composeapp.generated.resources.could_not_create_playlist
import simpmusic.composeapp.generated.resources.created_playlist
import simpmusic.composeapp.generated.resources.netease_action_failed
import simpmusic.composeapp.generated.resources.unsubscribed_netease_album
import simpmusic.composeapp.generated.resources.unsubscribed_netease_playlist
import simpmusic.composeapp.generated.resources.unsubscribed_youtube_playlist
import simpmusic.composeapp.generated.resources.deleted_playlist
import simpmusic.composeapp.generated.resources.removed_download
import simpmusic.composeapp.generated.resources.wrapped_recap_month
import simpmusic.composeapp.generated.resources.wrapped_recap_month_year
import simpmusic.composeapp.generated.resources.youtube_liked_music

class LibraryViewModel(
    private val dataStoreManager: DataStoreManager,
    private val analyticsRepository: AnalyticsRepository,
    private val songRepository: SongRepository,
    private val commonRepository: CommonRepository,
    private val playlistRepository: PlaylistRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val albumRepository: AlbumRepository,
    private val podcastRepository: PodcastRepository,
    private val neteaseRepository: NeteaseRepositoryImpl,
    private val artistRepository: ArtistRepository,
    private val accountRepository: AccountRepository,
    // 上游 2.7.0 Cached 卡预览取数(播放器缓存盘点)
    private val cacheRepository: CacheRepository,
) : BaseViewModel() {
    private val downloadUtils: DownloadHandler by inject<DownloadHandler>()
    private val mutationBus: LibraryMutationBus by inject()

    // MV 收藏事件回写用(见 init):SharedViewModel 是 Koin single,无循环依赖
    private val sharedViewModel: SharedViewModel by inject()

    private val _currentScreen: MutableStateFlow<LibraryChipType> = MutableStateFlow(LibraryChipType.YOUR_LIBRARY)
    val currentScreen: StateFlow<LibraryChipType> get() = _currentScreen.asStateFlow()

    // A chip was picked (a tap, or a deep link) before the one saved last time finished loading.
    private var screenChosen = false
    private val _recentlyAdded: MutableStateFlow<LocalResource<List<RecentlyType>>> =
        MutableStateFlow(LocalResource.Loading())
    val recentlyAdded: StateFlow<LocalResource<List<RecentlyType>>> get() = _recentlyAdded.asStateFlow()

    private val _yourLocalPlaylist: MutableStateFlow<LocalResource<List<LocalPlaylistEntity>>> =
        MutableStateFlow(LocalResource.Loading())
    val yourLocalPlaylist: StateFlow<LocalResource<List<LocalPlaylistEntity>>> get() = _yourLocalPlaylist.asStateFlow()

    private val _youTubePlaylist: MutableStateFlow<LocalResource<List<PlaylistsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val youTubePlaylist: StateFlow<LocalResource<List<PlaylistsResult>>> get() = _youTubePlaylist.asStateFlow()

    // ------------------------------------------------ "您的 YouTube Music"tab(三分区,并行独立降级,结构镜像"您的网易云")

    /** 收藏的专辑(YT 云端 FEmusic_liked_albums) */
    private val _youTubeAlbums: MutableStateFlow<LocalResource<List<AlbumsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val youTubeAlbums: StateFlow<LocalResource<List<AlbumsResult>>> get() = _youTubeAlbums.asStateFlow()

    /** 关注的歌手(本地关注表镜像,YT 关注按钮本地+云端双写;只取 YT 艺人,数字 id=网易) */
    private val _followedYTArtists: MutableStateFlow<LocalResource<List<ArtistsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val followedYTArtists: StateFlow<LocalResource<List<ArtistsResult>>> get() = _followedYTArtists.asStateFlow()

    /** 收藏的他人歌单(YT 库歌单分区,tab2) */
    private val _youTubeLikedPlaylists: MutableStateFlow<LocalResource<List<PlaylistsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val youTubeLikedPlaylists: StateFlow<LocalResource<List<PlaylistsResult>>> get() = _youTubeLikedPlaylists.asStateFlow()

    /** 系统歌单(红心歌单 Liked Music 等),置顶满行展示 */
    private val _youTubeAutoPlaylists: MutableStateFlow<LocalResource<List<PlaylistsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val youTubeAutoPlaylists: StateFlow<LocalResource<List<PlaylistsResult>>> get() = _youTubeAutoPlaylists.asStateFlow()

    /** YT tab 静默刷新指示(已有数据时的下拉/返回刷新,镜像 neteaseRefreshing 语义) */
    private val _youTubeRefreshing = MutableStateFlow(false)
    val youTubeRefreshing: StateFlow<Boolean> get() = _youTubeRefreshing.asStateFlow()

    private val _youTubeMixForYou: MutableStateFlow<LocalResource<List<PlaylistsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val youTubeMixForYou: StateFlow<LocalResource<List<PlaylistsResult>>> get() = _youTubeMixForYou.asStateFlow()

    private val _favoritePlaylist: MutableStateFlow<LocalResource<List<PlaylistType>>> =
        MutableStateFlow(LocalResource.Loading())
    val favoritePlaylist: StateFlow<LocalResource<List<PlaylistType>>> get() = _favoritePlaylist.asStateFlow()

    private val _favoritePodcasts: MutableStateFlow<LocalResource<List<PlaylistType>>> =
        MutableStateFlow(LocalResource.Loading())
    val favoritePodcasts: StateFlow<LocalResource<List<PlaylistType>>> get() = _favoritePodcasts.asStateFlow()

    private val _chartPlaylists: MutableStateFlow<LocalResource<List<ChartItem>>> =
        MutableStateFlow(LocalResource.Loading())
    val chartPlaylists: StateFlow<LocalResource<List<ChartItem>>> get() = _chartPlaylists.asStateFlow()

    private val _listCanvasSong: MutableStateFlow<LocalResource<List<SongEntity>>> =
        MutableStateFlow(LocalResource.Loading())
    val listCanvasSong: StateFlow<LocalResource<List<SongEntity>>> get() = _listCanvasSong.asStateFlow()

    /**
     * The months the Wrapped tab offers a recap for, newest first.
     *
     * A [MonthlyRecapItem] rather than the destination's own
     * [LibraryDynamicPlaylistType.MonthlyRecap]: the tab draws these through the shared
     * `GridLibraryPlaylist`, which renders only [PlaylistType]s, and a tile needs a title and a
     * cover on top of the year and month the destination carries. The destination is rebuilt from
     * the year and month when a tile is tapped.
     */
    private val _monthlyRecaps: MutableStateFlow<LocalResource<List<MonthlyRecapItem>>> =
        MutableStateFlow(LocalResource.Loading())
    val monthlyRecaps: StateFlow<LocalResource<List<MonthlyRecapItem>>> get() = _monthlyRecaps.asStateFlow()

    private val _accountThumbnail: MutableStateFlow<String?> = MutableStateFlow(null)
    val accountThumbnail: StateFlow<String?> get() = _accountThumbnail.asStateFlow()

    /** 当前音源(与 SharedViewModel 同一 DataStore 键的镜像):库页 chip 按源显隐(用户 2026-09-30) */
    private val _selectedSource = MutableStateFlow("")
    val selectedSource: StateFlow<String> get() = _selectedSource.asStateFlow()

    /** 顶栏头像=当前音源登录账号的头像:网易源=云村账号,其它(含 YT)=Google 账号;未登录空串=隐藏 */
    private val _sourceAccountThumbnail = MutableStateFlow("")
    val sourceAccountThumbnail: StateFlow<String> get() = _sourceAccountThumbnail.asStateFlow()

    /** Counts and newest artwork for the four Your library cards; null until the first read lands. */
    private val _libraryOverview: MutableStateFlow<LibraryOverview?> = MutableStateFlow(null)
    val libraryOverview: StateFlow<LibraryOverview?> get() = _libraryOverview.asStateFlow()


    /**
     * The Cached card's count and newest artwork. Kept apart from [libraryOverview] because the
     * player cache is no table to observe: the screen asks again each time it is shown.
     */
    private val _cachedPreview: MutableStateFlow<LibraryCollectionPreview?> = MutableStateFlow(null)
    val cachedPreview: StateFlow<LibraryCollectionPreview?> get() = _cachedPreview.asStateFlow()

    /** The Replay Mix card's count and top artwork, read each time the screen is shown: it changes daily. */
    private val _replayMixPreview: MutableStateFlow<LibraryCollectionPreview?> = MutableStateFlow(null)
    val replayMixPreview: StateFlow<LibraryCollectionPreview?> get() = _replayMixPreview.asStateFlow()

    // LM(赞过的音乐)/SE(稍后再听)卡的歌曲封面扇(2026-11-28 用户定案"封面用扇形的,用歌曲封面"):
    // 各取系统歌单首屏前三首的封面。null=还没拉到或失败,UI 回落歌单自带马赛克单封
    private val _ytLikedCovers: MutableStateFlow<List<String>?> = MutableStateFlow(null)
    val ytLikedCovers: StateFlow<List<String>?> get() = _ytLikedCovers.asStateFlow()

    private val _ytWatchLaterCovers: MutableStateFlow<List<String>?> = MutableStateFlow(null)
    val ytWatchLaterCovers: StateFlow<List<String>?> get() = _ytWatchLaterCovers.asStateFlow()


    @OptIn(ExperimentalCoroutinesApi::class)
    val youtubeLoggedIn = dataStoreManager.loggedIn.mapLatest { it == DataStoreManager.TRUE }

    /** 网易云登录态(MUSIC_U cookie 存在与否),门控"您的网易云"chip 与登出回落 */
    @OptIn(ExperimentalCoroutinesApi::class)
    val neteaseLoggedIn = dataStoreManager.neteaseCookie.mapLatest { it.isNotEmpty() }

    // ------------------------------------------------ "您的网易云"tab(三分区,并行独立降级)

    /** 歌单(红心歌单固定首位,repo 已按 specialType 稳定排序) */
    private val _neteasePlaylist: MutableStateFlow<LocalResource<List<PlaylistEntity>>> =
        MutableStateFlow(LocalResource.Loading())
    val neteasePlaylist: StateFlow<LocalResource<List<PlaylistEntity>>> get() = _neteasePlaylist.asStateFlow()

    /** 关注的歌手(/artist/sublist,repo 自带 10min 行缓存) */
    private val _subscribedArtists: MutableStateFlow<LocalResource<List<ArtistsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val subscribedArtists: StateFlow<LocalResource<List<ArtistsResult>>> get() = _subscribedArtists.asStateFlow()

    /** 收藏的专辑(/mine/rn/resource/list,repo 自带 10min 行缓存) */
    /** 收藏的 MV 概要(mv/sublist):count+首条封面,库页红心行下横卡用;null=尚未拉取。
     *  拉取后恒非 null(空集/失败都是 (0,null))——入口常驻,别再按 count 藏行(2026-10-08 用户反馈)。 */
    private val _subscribedMvSummary = MutableStateFlow<Pair<Int, List<String>>?>(null)
    val subscribedMvSummary: StateFlow<Pair<Int, List<String>>?> get() = _subscribedMvSummary.asStateFlow()

    private val _starredAlbums: MutableStateFlow<LocalResource<List<AlbumsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val starredAlbums: StateFlow<LocalResource<List<AlbumsResult>>> get() = _starredAlbums.asStateFlow()

    /**
     * 刷新指示器独立于分区状态:下拉刷新不清空已显示的分区(原地替换),
     * 只有首拉(无数据)才让分区进 Loading 占整页 spinner。
     */
    private val _neteaseRefreshing = MutableStateFlow(false)
    val neteaseRefreshing: StateFlow<Boolean> get() = _neteaseRefreshing.asStateFlow()

    /** 云盘入口封面=云盘第一首歌的封面(用户 2026-10-09 定案;null=空云盘/失败,入口行云朵兜底) */
    private val _cloudDiskEntry = MutableStateFlow<Pair<List<String>, Int>?>(null)
    val cloudDiskEntry: StateFlow<Pair<List<String>, Int>?> get() = _cloudDiskEntry.asStateFlow()

    /** 自建网易歌单 ID 集(creatorId==账号 uid);长按"取消收藏"只对收藏歌单露出,自建的不能误删 */
    private val _ownNeteasePlaylistIds = MutableStateFlow<Set<String>>(emptySet())
    val ownNeteasePlaylistIds: StateFlow<Set<String>> get() = _ownNeteasePlaylistIds.asStateFlow()

    /** 红心歌单 id("我喜欢的音乐",不可删除);长按入口排除 */
    private val _neteaseLikedPlaylistId = MutableStateFlow<String?>(null)
    val neteaseLikedPlaylistId: StateFlow<String?> get() = _neteaseLikedPlaylistId.asStateFlow()

    /**
     * Whether the Wrapped chip has anything behind it.
     *
     * The same setting the Analytics tab follows, read the same way — Wrapped and the recaps are
     * built entirely from `playback_event`, which local tracking is what fills.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val localTrackingEnabled = dataStoreManager.localTrackingEnabled.mapLatest { it == DataStoreManager.TRUE }

    /** 账号名缓存:建单本地插入的占位行 author 用它,保持与网络行样式一致 */
    @Volatile
    private var accountName: String = ""

    init {
        viewModelScope.launch {
            dataStoreManager.getString("AccountName").collect { name ->
                accountName = name.orEmpty()
            }
        }
        // 音源镜像 + 按源头像:chip 显隐与头像都跟着 selectedSource 走(用户 2026-09-30)
        viewModelScope.launch {
            dataStoreManager.selectedSource.collect { _selectedSource.value = it }
        }
        viewModelScope.launch {
            combine(
                dataStoreManager.selectedSource,
                dataStoreManager.neteaseAccountThumbUrl,
                dataStoreManager.getString("AccountThumbUrl"),
            ) { source, neteaseThumb, ytThumb ->
                if (source == MusicSource.NETEASE.name) neteaseThumb.trim() else (ytThumb ?: "").trim()
            }.collect { _sourceAccountThumbnail.value = it }
        }
        // 库页本地回写:子页(艺人/歌单/播放页)写操作成功后原地更新分区,不触发网络刷新
        viewModelScope.launch {
            mutationBus.mutations.collect { applyMutation(it) }
        }
        // MV 收藏变化回写(2026-10-09 CR):事件从写路径发(播放页红心/收藏 MV 页菜单,
        // 含本 VM 存活期间在别的页面发生的),返回库页时"收藏的 MV"行的数量+封面已是
        // 新值,不做返回刷新。概要还是 null(该 tab 从未拉过)不动——行未物化,首拉自取。
        viewModelScope.launch {
            sharedViewModel.likeChangeEvent.collect { ev ->
                if (ev.videoId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX) && _subscribedMvSummary.value != null) {
                    _subscribedMvSummary.value = neteaseRepository.getMvSublistSummary() ?: Pair(0, emptyList<String>())
                }
            }
        }
        viewModelScope.launch {
            val currentScreenJob =
                launch {
                    // 进库默认选第一个可见 chip(2026-09-20 定序:网易云 → YT → 排行榜)。
                    // 不再恢复持久化选中——持久化值没有其它读者,选中记忆与"点库回到
                    // 第一个分区"的需求冲突;运行中登出网易的回落由下面的 collect 兜底。
                    // 深链请求挂起时让位:simpmusic://library?tab= 的目标 chip 由库页的
                    // 消费 effect 落定——请求在导航前设置、先于本 VM 创建,同步读无竞态;
                    // 这里再写默认会与深链落定竞速,冷启动互相覆盖(初始 YOUR_LIBRARY 的
                    // 回落协程同理,见 LibraryScreen 回落 effect 的让位门)。
                    if (sharedViewModel.libraryTabRequest.value == null) {
                        setCurrentScreen(defaultLibraryChip())
                    }
                }
            val accountThumbJob =
                launch {
                    // Live-observe the key instead of a one-shot read on cookie change, so
                    // repairs to the stored value (settings account sync, re-login) reach
                    // the Library avatar immediately without an app restart.
                    dataStoreManager
                        .getString("AccountThumbUrl")
                        .distinctUntilChanged()
                        .collect { thumb -> _accountThumbnail.value = thumb?.takeIf { it.isNotEmpty() } }
                }
            val accountHealJob =
                launch {
                    // AccountThumbUrl/AccountName were once overwritten by the YT home scrape
                    // with a mood shelf's header (title fragment + artwork), and a Netease-first
                    // user never re-fetches the YT home to repair them. The Room row was written
                    // at login from the account endpoint, so when the stored NAME disagrees with
                    // it the stored pair is polluted — re-assert the row. Name-only check keeps a
                    // legitimate scrape refresh (same name, upscaled thumb URL) from ping-ponging.
                    accountRepository.getUsedGoogleAccount().firstOrNull()?.let { used ->
                        if (used.thumbnailUrl.isNotEmpty() && dataStoreManager.getString("AccountName").first() != used.name) {
                            dataStoreManager.putString("AccountName", used.name)
                            dataStoreManager.putString("AccountThumbUrl", used.thumbnailUrl)
                        }
                    }
                }
            val neteaseLogoutJob =
                launch {
                    // 运行中登出网易:停在"您的网易云"tab 时弹回,并清数据防下次登入闪旧内容
                    dataStoreManager.neteaseCookie.distinctUntilChanged().collect { cookie ->
                        if (cookie.isEmpty()) {
                            if (_currentScreen.value == LibraryChipType.NETEASE_PLAYLIST) {
                                setCurrentScreen(defaultLibraryChip())
                            }
                            _neteasePlaylist.value = LocalResource.Loading()
                            _subscribedArtists.value = LocalResource.Loading()
                            _starredAlbums.value = LocalResource.Loading()
                        }
                    }
                }
            currentScreenJob.join()
            accountThumbJob.join()
            accountHealJob.join()
            neteaseLogoutJob.join()
        }
        viewModelScope.launch {
            commonRepository.getLibraryOverview().collect { _libraryOverview.value = it }
        }
    }

    /**
     * 库页默认落点(用户 2026-09-30 定稿=chip 按源显隐后的第一个可见 chip):
     * 网易源+网易登录 → "您的网易云";YT 源(默认)+YT 登录 → YT 歌单;都不满足 → 下载管理
     * (唯一无条件可见的 chip)。源读取同样带 500ms 超时兜底(DataStore 首读竞态)。
     */
    private suspend fun defaultLibraryChip(): LibraryChipType {
        val netease = kotlinx.coroutines.withTimeoutOrNull(500) { dataStoreManager.neteaseCookie.first() } ?: ""
        val yt = kotlinx.coroutines.withTimeoutOrNull(500) { dataStoreManager.cookie.first() } ?: ""
        val source =
            kotlinx.coroutines.withTimeoutOrNull(500) { dataStoreManager.selectedSource.first() }
                ?: MusicSource.YOUTUBE_MUSIC.name
        val neteaseSide = source == MusicSource.NETEASE.name
        com.maxrave.logger.Logger.w(
            "LibraryVM",
            "defaultLibraryChip: source=$source netease=${netease.length} yt=${yt.length} -> " +
                when {
                    neteaseSide && netease.isNotEmpty() -> "NETEASE"
                    neteaseSide -> "DOWNLOADED(网易源未登录)"
                    yt.isNotEmpty() -> "YOUTUBE"
                    else -> "DOWNLOADED"
                },
        )
        return when {
            neteaseSide && netease.isNotEmpty() -> LibraryChipType.NETEASE_PLAYLIST
            !neteaseSide && yt.isNotEmpty() -> LibraryChipType.YOUTUBE_MUSIC_PLAYLIST
            else -> LibraryChipType.DOWNLOADED_PLAYLIST
        }
    }

    /** 不再以 chip 形式出现的页(持久化值命中即回落):"您的库"及其四个子页入口。 */
    private fun invisibleLibraryChips() =
        setOf(
            LibraryChipType.YOUR_LIBRARY,
            LibraryChipType.LOCAL_PLAYLIST,
            LibraryChipType.FAVORITE_PLAYLIST,
            LibraryChipType.FAVORITE_PODCAST,
        )

    fun refreshCachedPreview() {
        viewModelScope.launch {
            val songs = loadCachedSongs(cacheRepository, songRepository)
            // The same three the other cards fan out.
            _cachedPreview.value = LibraryCollectionPreview(songs.size, songs.mapNotNull { it.thumbnails }.take(3))
        }
    }

    fun refreshReplayMixPreview() {
        viewModelScope.launch {
            val songs = loadReplayMixSongs(analyticsRepository, songRepository)
            _replayMixPreview.value = LibraryCollectionPreview(songs.size, songs.mapNotNull { it.thumbnails }.take(3))
        }
    }

    /** LM/SE 封面扇并行各拉各的,失败静默(null=UI 回落马赛克单封);browse 首屏整页,取前三即止 */
    fun refreshYouTubeSystemCovers() {
        // LM:browse(服务端真值)失败回落本地 liked 镜像——低信任出口 IP 下 LM browse 会给
        // "空 shelf+尚未保存任何内容"空态(header 却写真实曲目数),镜像行是唯一可靠歌曲封面源
        viewModelScope.launch {
            _ytLikedCovers.value = ytSystemPlaylistCovers("LM") ?: ytLikedMirrorCovers()
        }
        viewModelScope.launch { _ytWatchLaterCovers.value = ytSystemPlaylistCovers("SE") }
    }

    /** YT 系统歌单首屏前三首封面;getPlaylistData 无 Loading 发射,first() 即终态 */
    private suspend fun ytSystemPlaylistCovers(systemId: String): List<String>? =
        runCatching {
            playlistRepository
                .getPlaylistData(systemId, "")
                .first()
                .data
                ?.first
                ?.tracks
                .orEmpty()
                .take(3)
                .mapNotNull { it.thumbnails?.lastOrNull()?.url }
                .takeIf { it.isNotEmpty() }
        }.getOrNull()

    /** LM 卡本地镜像回落:liked 镜像里 YT 歌(纯数字 id=网易)按最近收藏取前三封面 */
    private suspend fun ytLikedMirrorCovers(): List<String>? =
        runCatching {
            songRepository
                .getLikedSongs()
                .first()
                .filter { it.videoId.toLongOrNull() == null }
                .sortedByDescending { it.favoriteAt }
                .take(3)
                .mapNotNull { it.thumbnails }
                .takeIf { it.isNotEmpty() }
        }.getOrNull()

    fun setCurrentScreen(chipType: LibraryChipType) {
        screenChosen = true
        _currentScreen.value = chipType
        viewModelScope.launch {
            dataStoreManager.putString("library_current_screen", chipType.toStringValue())
        }
    }

    fun getRecentlyAdded() {
        viewModelScope.launch {
            commonRepository.getAllRecentData().collectLatest { data ->
                val temp: MutableList<RecentlyType> = mutableListOf()
                temp.addAll(data)
                temp
                    .find {
                        it is PlaylistEntity && it.id.isRadioPlaylistId()
                    }.let {
                        temp.remove(it)
                    }
                temp.removeIf { it is SongEntity && it.inLibrary == Config.REMOVED_SONG_DATE_TIME }
                if (dataStoreManager.loggedIn.first() == DataStoreManager.TRUE) {
                    temp.removeIf { it is PlaylistEntity && it.id == "LM" }
                    temp.add(
                        PlaylistEntity(
                            title = getString(Res.string.youtube_liked_music),
                            author = "YouTube Music",
                            id = "LM",
                            description = "PIN",
                            thumbnails = "https://www.gstatic.com/youtube/media/ytm/images/pbg/liked-songs-delhi-1200.png",
                        ),
                    )
                }
                temp.reverse()
                _recentlyAdded.value = LocalResource.Success(temp.toImmutableList())
            }
        }
    }

    /**
     * "您的 YouTube Music"tab 三分区并行拉取:YouTube 歌单(云端)/收藏的专辑(云端)/
     * 关注的歌手(YT 订阅列表真源,adopt-on 回填本地关注位)。分区独立降级,一个失败只隐藏
     * 该分区;结构与"您的网易云"tab 对称。force=绕过艺人列表的 10min 缓存。
     *
     * 首次(五路全空)整页 Loading;已有数据时**静默刷新**——原地替换不清已显示分区,
     * 仅 [youTubeRefreshing] 驱动下拉指示器(语义与"您的网易云"一致)。从子页(歌单/歌手/
     * 播放页)返回本 tab 时静默 force 重拉,移除操作/红心曲目数无需手动下拉即可回写。
     */
    fun getYouTubeLibrary(force: Boolean = false) {
        val firstLoad =
            _youTubePlaylist.value.data == null &&
                _youTubeLikedPlaylists.value.data == null &&
                _youTubeAutoPlaylists.value.data == null &&
                _youTubeAlbums.value.data == null &&
                _followedYTArtists.value.data == null
        if (firstLoad) {
            _youTubePlaylist.value = LocalResource.Loading()
            _youTubeLikedPlaylists.value = LocalResource.Loading()
            _youTubeAutoPlaylists.value = LocalResource.Loading()
            _youTubeAlbums.value = LocalResource.Loading()
            _followedYTArtists.value = LocalResource.Loading()
        } else {
            _youTubeRefreshing.value = true
        }
        viewModelScope.launch {
            coroutineScope {
                launch {
                    playlistRepository.getLibraryPlaylistSplit().collect { split ->
                        // null=拉取失败/空库:静默刷新模式下保留已显示内容,失败清空会让
                        // 歌单分区闪没(重进本 tab 必拉,失败概率被放大)
                        if (split != null) {
                            // created 进主网格(加歌单弹窗也吃它:自建才能加);LM 等系统歌单置顶;他人歌单纯展示
                            _youTubePlaylist.value = LocalResource.Success(split.created)
                            _youTubeAutoPlaylists.value = LocalResource.Success(split.auto)
                            _youTubeLikedPlaylists.value = LocalResource.Success(split.liked)
                            // 收藏对账(同网易):云端全量(auto+created+liked)没有的本地 liked 行清零
                            playlistRepository.reconcileLikedYouTubePlaylists(
                                (split.auto + split.created + split.liked).map { it.browseId }.toSet(),
                            )
                        }
                    }
                }
                launch {
                    playlistRepository.getLibraryAlbum().collect { data ->
                        if (data != null) {
                            _youTubeAlbums.value = LocalResource.Success(data)
                        }
                    }
                }
                launch {
                    artistRepository.getYouTubeLibraryArtists(force).collect { artists ->
                        if (artists != null) {
                            _followedYTArtists.value =
                                LocalResource.Success(
                                    artists
                                        .filter { it.channelId.toLongOrNull() == null }
                                        .map { entity ->
                                            ArtistsResult(
                                                artist = entity.name,
                                                browseId = entity.channelId,
                                                category = "",
                                                radioId = "",
                                                resultType = "artist",
                                                shuffleId = "",
                                                thumbnails =
                                                    listOfNotNull(
                                                        entity.thumbnails?.let {
                                                            Thumbnail(width = 560, height = 560, url = it)
                                                        },
                                                    ),
                                            )
                                        },
                                )
                        }
                    }
                }
            }
            _youTubeRefreshing.value = false
            // 只消费 YT 归属的等位事件,网易侧的留给 getNeteaseLibrary 首拉
            mutationBus.drainPending(MusicSource.YOUTUBE_MUSIC).forEach { applyMutation(it) }
        }
    }

    /**
     * "您的网易云"tab 三分区并行拉取:歌单(红心置顶)/关注的歌手/收藏的专辑。
     * 分区独立降级——一个失败只隐藏该分区,不拖垮整页;[force] 透传给带行缓存的
     * 艺人/专辑两路(下拉刷新绕过缓存),歌单无缓存每次都拉。
     */
    fun getNeteaseLibrary(force: Boolean = false) {
        val firstLoad =
            _neteasePlaylist.value.data == null &&
                _subscribedArtists.value.data == null &&
                _starredAlbums.value.data == null
        if (firstLoad) {
            _neteasePlaylist.value = LocalResource.Loading()
            _subscribedArtists.value = LocalResource.Loading()
            _starredAlbums.value = LocalResource.Loading()
        }
        _neteaseRefreshing.value = true
        viewModelScope.launch {
            coroutineScope {
                launch {
                    neteaseRepository.getLibraryPlaylists().fold(
                        onSuccess = {
                            _neteasePlaylist.value = LocalResource.Success(it)
                            _ownNeteasePlaylistIds.value = neteaseRepository.getOwnNeteasePlaylistIds()
                            _neteaseLikedPlaylistId.value = neteaseRepository.getNeteaseLikedPlaylistIdCached()
                            // 收藏对账(2026-09-22 短期方案):云端列表没有而本地还标着收藏的行清零,
                            // app 外取消收藏自动收敛;列表为空(拉取异常形状)时上面直接 return 不过这里
                            playlistRepository.reconcileLikedNeteasePlaylists(it.map { p -> p.id }.toSet())
                        },
                        onFailure = {
                            _neteasePlaylist.value = LocalResource.Error(it.message ?: "netease playlists failed")
                        },
                    )
                }
                launch {
                    neteaseRepository.getSubscribedArtists(force).fold(
                        onSuccess = {
                            _subscribedArtists.value = LocalResource.Success(it.toList())
                        },
                        onFailure = { _subscribedArtists.value = LocalResource.Error(it.message ?: "subscribed artists failed") },
                    )
                }
                launch {
                    neteaseRepository.getStarredAlbums(force).fold(
                        onSuccess = {
                            _starredAlbums.value = LocalResource.Success(it.toList())
                        },
                        onFailure = {
                            _starredAlbums.value = LocalResource.Error(it.message ?: "starred albums failed")
                        },
                    )
                }
                // 收藏的 MV 概要:入口常驻(2026-10-08 用户反馈 count=0 藏行不可发现)——
                // 空集/失败都回 (0,null),空态由列表页自己表达
                launch {
                    _subscribedMvSummary.value = neteaseRepository.getMvSublistSummary() ?: Pair(0, emptyList<String>())
                }
                // 云盘入口信息(limit=1 轻拉):第一首歌封面+曲目数;失败保持旧值
                launch {
                    runCatching { neteaseRepository.getCloudDiskEntryInfo() }
                        .onSuccess { info -> if (info != null) _cloudDiskEntry.value = info }
                }
            }
            _neteaseRefreshing.value = false
            // VM 不在期间发生的变更(冷启动直接进子页操作)补放:此刻首拉数据已就位,
            // 过滤/插入能落到真实列表上;只消费网易归属的事件,YT 侧留给 getYouTubeLibrary
            mutationBus.drainPending(MusicSource.NETEASE).forEach { applyMutation(it) }
        }
    }

    /**
     * 库页本地回写:写操作成功后原地更新对应分区(2026-09-22 定案,替代返回时网络刷新)。
     * VM 已销毁时事件丢失无妨——冷启动首拉走网络,数据本就是新的。
     */
    private fun applyMutation(mutation: LibraryMutation) {
        println("QQQ applyMutation: $mutation")
        when (mutation) {
            LibraryMutation.CloudDiskChanged -> {
                // 云盘删除/上传后第一首歌(封面)与数量都会变:像 MV 概要一样轻拉一次
                // 入口信息原地更新(仅行已物化;从未加载过则留给首拉,免白请求)
                if (_cloudDiskEntry.value != null) {
                    viewModelScope.launch {
                        runCatching { neteaseRepository.getCloudDiskEntryInfo() }
                            .onSuccess { info -> if (info != null) _cloudDiskEntry.value = info }
                    }
                }
            }

            is LibraryMutation.PlaylistRemoved -> {
                // YT 歌单 id 的 VL 前缀在两处形状可能不同(库页 tile/详情页),归一化匹配
                val removedId = mutation.playlistId.removePrefix("VL")
                (_neteasePlaylist.value as? LocalResource.Success)?.let { state ->
                    _neteasePlaylist.value =
                        LocalResource.Success(state.data.orEmpty().filterNot { it.id == mutation.playlistId })
                }
                (_youTubePlaylist.value as? LocalResource.Success)?.let { state ->
                                _youTubePlaylist.value =
                        LocalResource.Success(
                            state.data.orEmpty().filterNot { it.browseId.removePrefix("VL") == removedId },
                        )
                }
                (_youTubeLikedPlaylists.value as? LocalResource.Success)?.let { state ->
                    _youTubeLikedPlaylists.value =
                        LocalResource.Success(
                            state.data.orEmpty().filterNot { it.browseId.removePrefix("VL") == removedId },
                        )
                }
                // 创建者缓存同步剔除,防止"创建的歌单"分区判断残留
                _ownNeteasePlaylistIds.value =
                    _ownNeteasePlaylistIds.value.filterNot { it.removePrefix("VL") == removedId }.toSet()
            }

            is LibraryMutation.NeteaseHeartCountChanged -> {
                (_neteasePlaylist.value as? LocalResource.Success)?.let { state ->
                    _neteasePlaylist.value =
                        LocalResource.Success(
                            state.data.orEmpty().map { entity ->
                                if (entity.id == neteaseLikedPlaylistId.value) {
                                    entity.copy(trackCount = (entity.trackCount + mutation.delta).coerceAtLeast(0))
                                } else {
                                    entity
                                }
                            },
                        )
                }
            }

            is LibraryMutation.NeteasePlaylistInfoUpdated -> {
                // 改名/换封面:行不在(从未拉过库)时无需插入,下次首拉自然是新值
                (_neteasePlaylist.value as? LocalResource.Success)?.let { state ->
                    _neteasePlaylist.value =
                        LocalResource.Success(
                            state.data.orEmpty().map { entity ->
                                if (entity.id == mutation.playlistId) {
                                    entity.copy(
                                        title = mutation.title ?: entity.title,
                                        thumbnails = mutation.thumbnails ?: entity.thumbnails,
                                    )
                                } else {
                                    entity
                                }
                            },
                        )
                }
            }

            is LibraryMutation.YouTubePlaylistCreated -> {
                // 空库账号 split 发 null、分区停在 Loading——插入行来自权威回读,
                // 直接以单行 Success 起步,不等下一次拉取
                val current = (_youTubePlaylist.value as? LocalResource.Success)?.data.orEmpty()
                _youTubePlaylist.value =
                    LocalResource.Success(
                        insertDeduped(current, mutation.playlist) { it.browseId.removePrefix("VL") },
                    )
            }

            is LibraryMutation.NeteasePlaylistCreated -> {
                val current = (_neteasePlaylist.value as? LocalResource.Success)?.data.orEmpty()
                _neteasePlaylist.value =
                    LocalResource.Success(
                        // 网易 userPlaylists 服务端序=新建置顶,本地插入同样放最前;
                        // 红心歌单由排序兜底仍居首——插在红心行之后而非整个列表头,
                        // 否则下次拉回红心复位会造成"跳一下"
                        insertAfterHeartPlaylist(current, mutation.playlist),
                    )
                // 新建即自建,创建区判断即刻生效
                _ownNeteasePlaylistIds.value = _ownNeteasePlaylistIds.value + mutation.playlist.id
            }

            is LibraryMutation.PlaylistFavorited -> {
                if (mutation.playlist.id.toLongOrNull() != null) {
                    // 网易收藏:同一歌单分区(自建+收藏混排),服务端 userPlaylists 先自建组后
                    // 收藏组、新收藏在收藏组最前——插在自建组之后,下次拉回位置不跳
                    val current = (_neteasePlaylist.value as? LocalResource.Success)?.data.orEmpty()
                    _neteasePlaylist.value =
                        LocalResource.Success(insertAfterOwnPlaylists(current, mutation.playlist))
                } else {
                    // YT 收藏的他人歌单:详情页实体转库行形状(字段对齐 parseLibraryPlaylist
                    // 的网络行),已在任一分区(含自建——红心自己的歌单)则不重复插入
                    val exists =
                        hasPlaylistWithBrowseId(_youTubePlaylist.value, mutation.playlist.id) ||
                            hasPlaylistWithBrowseId(_youTubeLikedPlaylists.value, mutation.playlist.id)
                    if (!exists) {
                        val entity = mutation.playlist
                        val row =
                            PlaylistsResult(
                                author = entity.author ?: "",
                                browseId = entity.id,
                                category = "",
                                itemCount = "",
                                resultType = "",
                                thumbnails =
                                    entity.thumbnails.takeIf { it.isNotBlank() }
                                        ?.let { listOf(Thumbnail(height = 544, url = it, width = 544)) }
                                        ?: listOf(),
                                title = entity.title,
                            )
                        val current = (_youTubeLikedPlaylists.value as? LocalResource.Success)?.data.orEmpty()
                        _youTubeLikedPlaylists.value =
                            LocalResource.Success(insertDeduped(current, row) { it.browseId.removePrefix("VL") })
                    }
                }
            }

            is LibraryMutation.AlbumFavorited -> {
                if (mutation.album.browseId.toLongOrNull() != null) {
                    val current = (_starredAlbums.value as? LocalResource.Success)?.data.orEmpty()
                    _starredAlbums.value =
                        LocalResource.Success(insertDeduped(current, mutation.album) { it.browseId })
                } else {
                    val current = (_youTubeAlbums.value as? LocalResource.Success)?.data.orEmpty()
                    _youTubeAlbums.value =
                        LocalResource.Success(insertDeduped(current, mutation.album) { it.browseId })
                }
            }

            is LibraryMutation.ArtistUnfollowed -> {
                (_subscribedArtists.value as? LocalResource.Success)?.let { state ->
                    _subscribedArtists.value =
                        LocalResource.Success(state.data.orEmpty().filterNot { it.browseId == mutation.artistId })
                }
                (_followedYTArtists.value as? LocalResource.Success)?.let { state ->
                    _followedYTArtists.value =
                        LocalResource.Success(state.data.orEmpty().filterNot { it.browseId == mutation.artistId })
                }
            }

            is LibraryMutation.ArtistFollowed -> {
                if (mutation.artist.browseId.toLongOrNull() != null) {
                    val current = (_subscribedArtists.value as? LocalResource.Success)?.data.orEmpty()
                    _subscribedArtists.value =
                        LocalResource.Success(insertDeduped(current, mutation.artist) { it.browseId })
                } else {
                    val current = (_followedYTArtists.value as? LocalResource.Success)?.data.orEmpty()
                    _followedYTArtists.value =
                        LocalResource.Success(insertDeduped(current, mutation.artist) { it.browseId })
                }
            }

            is LibraryMutation.AlbumUnsubscribed -> {
                (_starredAlbums.value as? LocalResource.Success)?.let { state ->
                    _starredAlbums.value =
                        LocalResource.Success(state.data.orEmpty().filterNot { it.browseId == mutation.albumId })
                }
                // YT 收藏专辑同理移除(取消收藏双源共事件)
                (_youTubeAlbums.value as? LocalResource.Success)?.let { state ->
                    _youTubeAlbums.value =
                        LocalResource.Success(state.data.orEmpty().filterNot { it.browseId == mutation.albumId })
                }
            }
        }
    }

    /** 头部插入 + 按 key 去重(已存在则原位替换,防重复插入/位置抖动) */
    private fun <T> insertDeduped(
        list: List<T>,
        item: T,
        keyOf: (T) -> String,
    ): List<T> {
        val key = keyOf(item)
        val withoutExisting = list.filterNot { keyOf(it) == key }
        return listOf(item) + withoutExisting
    }

    /** 网易歌单分区插入(自建):红心歌单由服务端排序固定居首,新行插在红心行之后 */
    private fun insertAfterHeartPlaylist(
        list: List<PlaylistEntity>,
        item: PlaylistEntity,
    ): List<PlaylistEntity> {
        val withoutExisting = list.filterNot { it.id == item.id }
        val heartIndex = withoutExisting.indexOfFirst { it.id == neteaseLikedPlaylistId.value }
        return withoutExisting.toMutableList().apply { add(if (heartIndex >= 0) heartIndex + 1 else 0, item) }
    }

    /** 网易歌单分区插入(收藏):排在自建组之后(服务端 userPlaylists 先自建后收藏,
     *  新收藏居收藏组首位);列表里还没有自建行时退到头部 */
    private fun insertAfterOwnPlaylists(
        list: List<PlaylistEntity>,
        item: PlaylistEntity,
    ): List<PlaylistEntity> {
        val withoutExisting = list.filterNot { it.id == item.id }
        val lastOwnIndex = withoutExisting.indexOfLast { it.id in ownNeteasePlaylistIds.value }
        return withoutExisting.toMutableList().apply { add(if (lastOwnIndex >= 0) lastOwnIndex + 1 else 0, item) }
    }

    /** YT 分区是否已含该歌单(两侧 VL 前缀形状可能不同,归一化比较) */
    private fun hasPlaylistWithBrowseId(
        resource: LocalResource<List<PlaylistsResult>>,
        playlistId: String,
    ): Boolean {
        val id = playlistId.removePrefix("VL")
        return (resource as? LocalResource.Success)?.data.orEmpty().any { it.browseId.removePrefix("VL") == id }
    }

    /** 取消收藏网易歌单(/playlist/subscribe t=0),成功后本地移除三分区条目 */
    fun unsubscribeNeteasePlaylist(playlistId: String) {
        viewModelScope.launch {
            neteaseRepository
                .subscribeNeteasePlaylist(playlistId, subscribe = false)
                .fold(
                    onSuccess = {
                        if (it) {
                            makeToast(getString(Res.string.unsubscribed_netease_playlist))
                            applyMutation(LibraryMutation.PlaylistRemoved(playlistId))
                        } else {
                            makeToast(getString(Res.string.netease_action_failed))
                        }
                    },
                    onFailure = { makeToast(getString(neteaseWriteErrorString(it, Res.string.netease_action_failed))) },
                )
        }
    }

    /** 删除自己的网易歌单(/playlist/delete,不可逆;UI 层已强确认),成功后本地移除 */
    fun deleteNeteasePlaylist(playlistId: String) {
        viewModelScope.launch {
            neteaseRepository
                .deleteNeteasePlaylist(playlistId)
                .fold(
                    onSuccess = { ok ->
                        if (ok) {
                            makeToast(getString(Res.string.deleted_playlist))
                            applyMutation(LibraryMutation.PlaylistRemoved(playlistId))
                        } else {
                            makeToast(getString(Res.string.netease_action_failed))
                        }
                    },
                    onFailure = { makeToast(getString(neteaseWriteErrorString(it, Res.string.netease_action_failed))) },
                )
        }
    }

    /** 取消收藏网易专辑(/album/sub t=0),成功后本地移除 */
    fun unsubscribeNeteaseAlbum(albumId: String) {
        viewModelScope.launch {
            neteaseRepository
                .subscribeNeteaseAlbum(albumId, subscribe = false)
                .fold(
                    onSuccess = {
                        if (it) {
                            makeToast(getString(Res.string.unsubscribed_netease_album))
                            applyMutation(LibraryMutation.AlbumUnsubscribed(albumId))
                        } else {
                            makeToast(getString(Res.string.netease_action_failed))
                        }
                    },
                    onFailure = { makeToast(getString(neteaseWriteErrorString(it, Res.string.netease_action_failed))) },
                )
        }
    }

    /** 库页"创建的歌单"分区新建入口(网易):建隐私歌单,成功 toast+单体回读权威行本地插入;
     *  回读失败退占位行(建单已成功,不为展示再重试)。 */
    fun createNeteasePlaylistInLibrary(name: String) {
        viewModelScope.launch {
            neteaseRepository
                .createNeteasePlaylist(name)
                .fold(
                    onSuccess = { id ->
                        makeToast(getString(Res.string.created_playlist))
                        val row =
                            neteaseRepository.getNeteasePlaylistAsLibraryRow(id)
                                ?: PlaylistEntity(
                                    id = id,
                                    source = MusicSource.NETEASE.name,
                                    author = accountName,
                                    title = name,
                                    trackCount = 0,
                                )
                        applyMutation(LibraryMutation.NeteasePlaylistCreated(row))
                    },
                    onFailure = {
                        // 失败透传原因(用户实测"创建歌单失败"无细节,风控/网络一眼可辨);
                        // 405 频控给专属文案(异常 message 里的 url 不适合直接进 toast)
                        makeToast(
                            getString(neteaseWriteErrorString(it, Res.string.could_not_create_playlist)) +
                                (
                                    it.message
                                        ?.takeIf { m -> m.isNotBlank() && it !is com.maxrave.netease.NeteaseRateLimitException }
                                        ?.let { m -> ": $m" } ?: ""
                                ),
                        )
                    },
                )
        }
    }

    /** 库页"创建的歌单"分区新建入口(YT):建空歌单,成功 toast+单体回读权威行本地插入;
     *  回读失败退占位行(标题字 tile)。 */
    fun createYouTubePlaylistInLibrary(name: String) {
        viewModelScope.launch {
            val id = playlistRepository.createYouTubePlaylistWithTracks(name, emptyList())
            if (id != null) {
                makeToast(getString(Res.string.created_playlist))
                val row =
                    playlistRepository.getYouTubePlaylistAsLibraryRow(id)
                        ?: PlaylistsResult(
                            author = accountName,
                            browseId = id,
                            category = "",
                            itemCount = "",
                            resultType = "",
                            thumbnails = listOf(),
                            title = name,
                        )
                applyMutation(LibraryMutation.YouTubePlaylistCreated(row))
            } else {
                makeToast(getString(Res.string.could_not_create_playlist))
            }
        }
    }

    /** 取消收藏他人 YT 歌单(like/removelike,2026-09-22 改——playlist/delete 对收藏歌单
     *  403 无权限),成功 toast+本地移除 */
    fun unsubscribeYouTubePlaylist(playlistId: String) {
        viewModelScope.launch {
            if (playlistRepository.removeYouTubePlaylistFromLibrary(playlistId)) {
                makeToast(getString(Res.string.unsubscribed_youtube_playlist))
                applyMutation(LibraryMutation.PlaylistRemoved(playlistId))
            } else {
                makeToast(getString(Res.string.netease_action_failed))
            }
        }
    }

    /** 删除自建 YT 歌单(playlist/delete,不可逆;UI 层已强确认),成功 toast+本地移除 */
    fun deleteYouTubePlaylist(playlistId: String) {
        viewModelScope.launch {
            if (playlistRepository.deleteYouTubePlaylist(playlistId)) {
                makeToast(getString(Res.string.deleted_playlist))
                applyMutation(LibraryMutation.PlaylistRemoved(playlistId))
            } else {
                makeToast(getString(Res.string.netease_action_failed))
            }
        }
    }

    fun getYouTubeMixedForYou() {
        _youTubeMixForYou.value = LocalResource.Loading()
        viewModelScope.launch {
            playlistRepository.getMixedForYou().collect { res ->
                if (res is Resource.Error) makeToast(res.message)
                _youTubeMixForYou.value = LocalResource.Success(res.data ?: emptyList())
            }
        }
    }

    fun getYouTubeLoggedIn(): Boolean = runBlocking { dataStoreManager.loggedIn.first() } == DataStoreManager.TRUE

    fun getPlaylistFavorite() {
        viewModelScope.launch {
            albumRepository.getLikedAlbums().collect { album ->
                val temp: MutableList<PlaylistType> = mutableListOf()
                temp.addAll(album)
                playlistRepository.getLikedPlaylists().collect { playlist ->
                    temp.addAll(playlist)
                    val sortedList =
                        temp.sortedWith<PlaylistType>(
                            Comparator { p0, p1 ->
                                val timeP0: LocalDateTime? =
                                    when (p0) {
                                        is AlbumEntity -> p0.favoriteAt ?: p0.inLibrary
                                        is PlaylistEntity -> p0.favoriteAt ?: p0.inLibrary
                                        else -> null
                                    }
                                val timeP1: LocalDateTime? =
                                    when (p1) {
                                        is AlbumEntity -> p1.favoriteAt ?: p1.inLibrary
                                        is PlaylistEntity -> p1.favoriteAt ?: p1.inLibrary
                                        else -> null
                                    }
                                if (timeP0 == null || timeP1 == null) {
                                    return@Comparator if (timeP0 == null && timeP1 == null) {
                                        0
                                    } else if (timeP0 == null) {
                                        -1
                                    } else {
                                        1
                                    }
                                }
                                timeP0.compareTo(timeP1) // Sort in descending order by inLibrary time
                            },
                        )
                    _favoritePlaylist.value = LocalResource.Success(sortedList)
                }
            }
        }
    }

    fun getFavoritePodcasts() {
        viewModelScope.launch {
            podcastRepository.getFavoritePodcasts().collectLatest { podcasts ->
                val sortedList = podcasts.sortedByDescending { it.favoriteTime }
                _favoritePodcasts.value = LocalResource.Success(sortedList)
            }
        }
    }

    fun getCanvasSong() {
        _listCanvasSong.value = LocalResource.Loading()
        viewModelScope.launch {
            songRepository.getCanvasSong(max = 5).collect { data ->
                _listCanvasSong.value = LocalResource.Success(data)
            }
        }
    }

    fun getLocalPlaylist() {
        _yourLocalPlaylist.value = LocalResource.Loading()
        viewModelScope.launch {
            localPlaylistRepository.getAllLocalPlaylists().collect { values ->
//                    _listLocalPlaylist.postValue(values)
                _yourLocalPlaylist.value = LocalResource.Success(values.reversed())
            }
        }
    }

    /**
     * Which of the last twelve months the user actually listened in, and what each tile shows.
     *
     * A month with no plays is left out rather than shown empty: a "Recap March" that opens onto
     * nothing is worse than no row at all. Twelve is a cap, not a quota — a new install shows one
     * row, or none.
     *
     * The count comes first and gates everything after it: twelve `COUNT`s over an indexed
     * timestamp range are cheap, so the months with nothing in them are dropped before anything
     * asks them for a ranking. Only the survivors pay for a cover.
     *
     * Title and cover are resolved here rather than in the tile, which cannot suspend: the title
     * needs a month name out of a string resource with a format argument, and the cover needs a
     * ranking query followed by a song lookup.
     */
    fun getMonthlyRecaps() {
        _monthlyRecaps.value = LocalResource.Loading()
        viewModelScope.launch {
            val today = now().date
            val thisMonth = LocalDate(today.year, today.month, 1)
            val months =
                (0 until MONTHS_OF_RECAP)
                    .map { thisMonth.minus(it, DateTimeUnit.MONTH) }
                    .mapNotNull { firstDay ->
                        val lastDay = firstDay.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
                        val start = firstDay.atTime(0, 0)
                        val end = lastDay.atTime(23, 59, 59)
                        val plays =
                            analyticsRepository
                                .getPlaybackEventCountInRange(
                                    startTimestamp = start,
                                    endTimestamp = end,
                                ).firstOrNull() ?: 0L
                        if (plays <= 0L) return@mapNotNull null
                        MonthlyRecapItem(
                            year = firstDay.year,
                            month = firstDay.month.number,
                            title = recapTitle(firstDay.year, firstDay.month, today.year),
                        )
                    }
            _monthlyRecaps.value = LocalResource.Success(months)
        }
    }

    /**
     * "Recap January", or "Recap January 2025" once the year stops being obvious.
     *
     * The same rule and the same two format strings as the header the tile opens — see
     * [LibraryDynamicPlaylistType.title]. Fully qualified because [BaseViewModel] has a `getString`
     * of its own that takes no format argument and wraps `runBlocking`, which has no business
     * running inside a coroutine that is already suspended here.
     */
    private suspend fun recapTitle(
        year: Int,
        month: Month,
        currentYear: Int,
    ): String {
        val monthName =
            org.jetbrains.compose.resources
                .getString(monthFullNameResource(month))
        return if (year == currentYear) {
            org.jetbrains.compose.resources
                .getString(Res.string.wrapped_recap_month, monthName)
        } else {
            org.jetbrains.compose.resources
                .getString(Res.string.wrapped_recap_month_year, monthName, year.toString())
        }
    }

    fun getChartPlaylists() {
        _chartPlaylists.value = LocalResource.Loading()
        viewModelScope.launch {
            playlistRepository.getChartPlaylist().collectLatest {
                when (it) {
                    is Resource.Success -> _chartPlaylists.value = LocalResource.Success(it.data ?: emptyList())
                    is Resource.Error -> _chartPlaylists.value = LocalResource.Error(it.message ?: "Unknown error")
                }
            }
        }
    }

    fun createPlaylist(title: String) {
        viewModelScope.launch {
            val localPlaylistEntity = LocalPlaylistEntity(title = title)
            localPlaylistRepository
                .insertLocalPlaylist(
                    localPlaylistEntity,
                    getString(Res.string.added_local_playlist),
                ).lastOrNull()
                ?.let {
                    log("Created playlist with id: $it")
                }
            getLocalPlaylist()
        }
    }

    fun deleteSong(videoId: String) {
        _recentlyAdded.value = LocalResource.Loading()
        viewModelScope.launch {
            songRepository.setInLibrary(videoId, Config.REMOVED_SONG_DATE_TIME)
            songRepository.resetTotalPlayTime(videoId)
            delay(500) // Wait for the database to update
            getRecentlyAdded()
        }
    }

    companion object {
        /** How far back the Wrapped tab offers recaps, counting the current month as the first. */
        private const val MONTHS_OF_RECAP = 12
    }
}