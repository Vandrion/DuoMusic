package com.maxrave.simpmusic.viewModel

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import com.maxrave.common.Config
import com.maxrave.common.NETEASE_MV_MEDIA_ID_PREFIX
import com.maxrave.common.Config.REMOVED_SONG_DATE_TIME
import com.maxrave.domain.data.entities.ArtistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.extension.now
import com.maxrave.domain.mediaservice.handler.DownloadHandler
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.repository.AnalyticsRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.REPLAY_MIX_PLAYLIST_ID
import com.maxrave.domain.utils.toArrayListTrack
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.ui.screen.home.analytics.monthFullNameResource
import com.maxrave.simpmusic.ui.screen.library.LibraryDynamicPlaylistType
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import com.maxrave.simpmusic.viewModel.base.demoteDownloadedContainers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import org.koin.core.component.inject
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.koin.core.component.inject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.cached
import simpmusic.composeapp.generated.resources.downloaded
import simpmusic.composeapp.generated.resources.playlist
import simpmusic.composeapp.generated.resources.removed_download
import simpmusic.composeapp.generated.resources.wrapped_recap_month
import simpmusic.composeapp.generated.resources.wrapped_recap_month_year
import com.maxrave.domain.data.entities.PendingDownloadEntity
import kotlinx.coroutines.flow.combine

class LibraryDynamicPlaylistViewModel(
    private val songRepository: SongRepository,
    private val artistRepository: ArtistRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val cacheRepository: com.maxrave.domain.repository.CacheRepository,
) : BaseViewModel() {

    /** 播放器是否在播(已完成页播放按钮两态,2026-10-31 用户定) */
    val isPlaybackPlaying: StateFlow<Boolean> =
        mediaPlayerHandler.controlState
            .map { it.isPlaying }
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** 播放/暂停切换:已在播本页列表时按钮切暂停/恢复 */
    fun togglePlayPause() {
        viewModelScope.launch { mediaPlayerHandler.onPlayerEvent(PlayerEvent.PlayPause) }
    }

    // 已缓存未下载(fork 露出,2026-10-28):上游 Cached 自动歌单的数据层,挂在下载管理页
    private val _cachedSongs = MutableStateFlow<List<SongEntity>>(emptyList())
    val cachedSongs: StateFlow<List<SongEntity>> = _cachedSongs.asStateFlow()

    fun refreshCachedSongs() {
        viewModelScope.launch {
            _cachedSongs.value = loadCachedSongs(cacheRepository, songRepository)
        }
    }

    fun removeCachedSong(videoId: String) {
        viewModelScope.launch {
            cacheRepository.removeCachedSong(videoId)
            _cachedSongs.value = loadCachedSongs(cacheRepository, songRepository)
        }
    }

    /** 批量移除缓存(已缓存列表多选,2026-10-31):逐个清后一次重载,避免 N 次全量刷新 */
    fun removeCachedSongs(videoIds: Collection<String>) {
        viewModelScope.launch {
            videoIds.forEach { cacheRepository.removeCachedSong(it) }
            _cachedSongs.value = loadCachedSongs(cacheRepository, songRepository)
        }
    }

    private val downloadUtils: com.maxrave.domain.mediaservice.handler.DownloadHandler by inject()
    private val sharedViewModel: SharedViewModel by inject()
    private val playlistRepository: com.maxrave.domain.repository.PlaylistRepository by inject()
    private val albumRepository: com.maxrave.domain.repository.AlbumRepository by inject()
    private val localPlaylistRepository: com.maxrave.domain.repository.LocalPlaylistRepository by inject()
    private val neteaseRepository: com.maxrave.data.repository.NeteaseRepositoryImpl by inject()
    private val _listFavoriteSong: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val listFavoriteSong: StateFlow<List<SongEntity>> get() = _listFavoriteSong

    private val _listFollowedArtist: MutableStateFlow<List<ArtistEntity>> = MutableStateFlow(emptyList())
    val listFollowedArtist: StateFlow<List<ArtistEntity>> get() = _listFollowedArtist

    private val _listMostPlayedSong: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val listMostPlayedSong: StateFlow<List<SongEntity>> get() = _listMostPlayedSong

    private val _listDownloadedSong: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val listDownloadedSong: StateFlow<List<SongEntity>> get() = _listDownloadedSong

    /**
     * One month's top songs, filled in only once a route names the month.
     *
     * Unlike the four lists above it is not started in [init] and not observed: there is no
     * "current" month here — the screen may be showing any of the last twelve — so loading is
     * driven by [getMonthlyRecapSong].
     */
    private val _listMonthlyRecapSong: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val listMonthlyRecapSong: StateFlow<List<SongEntity>> get() = _listMonthlyRecapSong

    /**
     * The name of the month [_listMonthlyRecapSong] currently holds, resolved when it was loaded.
     *
     * Resolved there rather than where the queue is built because "Recap January" needs a format
     * argument, and the only `getString` that takes one suspends — [playAll] and [shuffle] do not.
     * Loading already runs in a coroutine, so the name comes free at the one moment it is knowable.
     */
    private var loadedRecapName: String? = null

    /**
     * Liked songs crediting one artist, filled in once a route names the artist — the same shape as
     * [_listMonthlyRecapSong], since there is no artist to observe until then.
     */
    private val _listArtistLikedSong: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val listArtistLikedSong: StateFlow<List<SongEntity>> get() = _listArtistLikedSong

    /** That artist's name for the header, or null when the artist was never stored. */
    private val _artistLikedName: MutableStateFlow<String?> = MutableStateFlow(null)
    val artistLikedName: StateFlow<String?> get() = _artistLikedName

    /**
     * Songs the player cache holds in full and that are not downloaded — what plays offline without
     * having been downloaded. Loaded on demand like the recap: the player cache is no database
     * table, so there is nothing to observe, and the screen reloads it each time it opens.
     */
    private val _listCachedSong: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val listCachedSong: StateFlow<List<SongEntity>> get() = _listCachedSong
    private var cachedSongJob: Job? = null

    /** The local Replay Mix, loaded on demand like the recap: see [loadReplayMixSongs]. */
    private val _listReplayMixSong: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val listReplayMixSong: StateFlow<List<SongEntity>> get() = _listReplayMixSong

    /** What the card at the top of Downloaded shows: downloads running, paused, failed. */
    data class DownloadStatus(
        val active: Int = 0,
        val paused: Int = 0,
        val failed: Int = 0,
    )

    private val _downloadStatus = MutableStateFlow(DownloadStatus())
    val downloadStatus: StateFlow<DownloadStatus> get() = _downloadStatus

    init {
        getFavoriteSong()
        getFollowedArtist()
        getMostPlayedSong()
        getDownloadedSong()
        observeDownloadManagement()
    }

    // ===== 下载管理页(2026-10 二期):Room 下载活动行 × DownloadManager 实时态合并 =====

    private val _downloadManagementRows = MutableStateFlow<List<DownloadManagementRow>>(emptyList())
    val downloadManagementRows: StateFlow<List<DownloadManagementRow>> get() = _downloadManagementRows

    private fun observeDownloadManagement() {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(
                songRepository.getDownloadActivitySongs(),
                downloadUtils.downloads,
                sharedViewModel.mvDownloadProgress,
            ) { songs, live, directMv ->
                songs.mapNotNull { song ->
                    val pair = live[song.videoId]
                    val isMv = song.videoId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX)
                    val directActive = isMv && directMv.containsKey(song.videoId)
                    val videoStatus =
                        if (directActive) {
                            DownloadEntryStatus.DOWNLOADING
                        } else if (isMv) {
                            // 直写任务退出后没有 Media3 队列可恢复；只认真实文件为完成。
                            if (song.downloadedVideoFilePath?.let { File(it).exists() } == true) {
                                DownloadEntryStatus.DONE
                            } else if (song.downloadState == DownloadState.STATE_DOWNLOADING) {
                                // 进程在传输中退出时，残留 Room 在途态应允许重试。
                                DownloadEntryStatus.FAILED
                            } else {
                                DownloadEntryStatus.FILE_MISSING
                            }
                        } else if (pair?.second != null || song.downloadedVideoFilePath != null) {
                            resolveDownloadEntryStatus(pair?.second, song.downloadedVideoFilePath, song.downloadState)
                        } else {
                            null
                        }
                    val audioStatus =
                        if (isMv) videoStatus ?: DownloadEntryStatus.FILE_MISSING
                        else resolveDownloadEntryStatus(pair?.first, song.downloadedFilePath, song.downloadState)
                    val videoBytes = song.downloadedVideoFilePath?.let { File(it).takeIf(File::exists)?.length() }
                    DownloadManagementRow(
                        song = song,
                        audioStatus = audioStatus,
                        audioLive = pair?.first,
                        videoStatus = videoStatus,
                        videoLive = pair?.second,
                        audioFileBytes = if (isMv) videoBytes else song.downloadedFilePath?.let { File(it).takeIf(File::exists)?.length() },
                        videoFileBytes = videoBytes,
                        directMvActive = directActive,
                        directMvProgress = directMv[song.videoId],
                    )
                }.sortedWith(
                    compareBy<DownloadManagementRow> {
                        minOf(it.audioStatus.sortRank(), it.videoStatus?.sortRank() ?: Int.MAX_VALUE)
                    }.thenComparator { a, b ->
                        (b.song.downloadedAt ?: REMOVED_SONG_DATE_TIME).compareTo(
                            a.song.downloadedAt ?: REMOVED_SONG_DATE_TIME,
                        )
                    },
                )
            }
                .flowOn(kotlinx.coroutines.Dispatchers.IO)
                .collect { _downloadManagementRows.value = it }
        }
    }

    fun pauseDownload(videoId: String) = downloadUtils.pauseDownload(videoId)

    fun resumeDownload(videoId: String) = downloadUtils.resumeDownload(videoId)

    fun retryDownload(videoId: String) {
        if (videoId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX)) {
            sharedViewModel.downloadMvFile(videoId)
            return
        }
        viewModelScope.launch { downloadUtils.retryDownload(videoId) }
    }

    fun redownload(videoId: String) {
        viewModelScope.launch {
            val song = songRepository.getSongById(videoId).firstOrNull() ?: return@launch
            demoteDownloadedContainers(
                videoId = videoId,
                playlistRepository = playlistRepository,
                albumRepository = albumRepository,
                localPlaylistRepository = localPlaylistRepository,
            )
            downloadUtils.removeDownload(videoId)
            songRepository.updateDownloadState(videoId, com.maxrave.domain.data.entities.DownloadState.STATE_PREPARING)
            downloadUtils.downloadTrack(videoId, song.title, song.thumbnails ?: "")
        }
    }

    fun redownloadVideo(videoId: String) {
        if (videoId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX)) {
            sharedViewModel.downloadMvFile(videoId)
            return
        }
        viewModelScope.launch {
            val song = songRepository.getSongById(videoId).firstOrNull() ?: return@launch
            downloadUtils.removeVideoDownload(videoId)
            downloadUtils.downloadVideo(videoId, song.title, song.thumbnails ?: "")
        }
    }

    fun deleteDownload(videoId: String) {
        if (videoId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX)) sharedViewModel.cancelMvDownload(videoId)
        viewModelScope.launch {
            demoteDownloadedContainers(
                videoId = videoId,
                playlistRepository = playlistRepository,
                albumRepository = albumRepository,
                localPlaylistRepository = localPlaylistRepository,
            )
            downloadUtils.removeDownload(videoId)
        }
    }

    fun removeFromCache(videoId: String) {
        viewModelScope.launch {
            cacheRepository.removeCachedSong(videoId)
            getCachedSong()
        }
    }

    private fun getFavoriteSong() {
        viewModelScope.launch {
            songRepository.getLikedSongs().collectLatest { likedSong ->
                _listFavoriteSong.value =
                    likedSong.sortedByDescending {
                        it.favoriteAt ?: REMOVED_SONG_DATE_TIME
                    }
                // 首帧纠偏:显示灰色来自 DB 冻结快照,老库行(M9 加列前迁移)恒 false 误灰
                refreshNeteaseAvailabilityOnce(likedSong)
            }
        }
    }

    /**
     * 本地歌曲列表的版权态纠偏(2026-10-13 用户"艺人页喜欢的歌曲全灰"):列表页灰色读的是
     * DB 行 isAvailable 冻结快照,唯一修正通道原本只有"播放后回写"——没播过的老行永远误灰。
     * 首帧落地后向 songDetail 批量拉 privileges(与歌单管线同一判定),与 DB 值不同的行走
     * updateIsAvailable 同款通道修正,Room 流自动重发刷新 UI。VM 生命周期内只做一次,静默失败。
     */
    private var availabilityRefreshed = false
    private fun refreshNeteaseAvailabilityOnce(songs: List<SongEntity>) {
        if (availabilityRefreshed || songs.isEmpty()) return
        availabilityRefreshed = true
        viewModelScope.launch {
            val neteaseSongs = songs.filter { it.videoId.toLongOrNull() != null }
            if (neteaseSongs.isEmpty()) return@launch
            val fresh =
                neteaseRepository.refreshNeteaseSongsAvailability(
                    neteaseSongs.mapNotNull { it.videoId.toLongOrNull() },
                )
            if (fresh == null) {
                // 整批失败(任一分片):不落"已刷新"标记,下次进入/下帧重试
                // (CR P2:旧实现发请求前就置位,失败后本 VM 生命周期内永不重试)
                availabilityRefreshed = false
                return@launch
            }
            neteaseSongs.forEach { song ->
                val id = song.videoId.toLongOrNull() ?: return@forEach
                fresh[id]?.takeIf { it != song.isAvailable }?.let { available ->
                    songRepository.updateIsAvailable(available, song.videoId)
                }
            }
        }
    }

    private fun getFollowedArtist() {
        viewModelScope.launch {
            artistRepository.getFollowedArtists().collectLatest { followedArtist ->
                _listFollowedArtist.value =
                    followedArtist.sortedByDescending {
                        it.followedAt ?: REMOVED_SONG_DATE_TIME
                    }
            }
        }
    }

    private fun getMostPlayedSong() {
        viewModelScope.launch {
            songRepository.getMostPlayedSongs().collectLatest { mostPlayedSong ->
                _listMostPlayedSong.value = mostPlayedSong.sortedByDescending { it.totalPlayTime }
            }
        }
    }

    private fun getDownloadedSong() {
        viewModelScope.launch {
            // 实时流(2026-10-01 用户反馈"刚下载完成的歌点击没反应"):旧 getDownloadedSongs 是
            // flow{} 单发快照,VM init 后新完成的歌永远不进列表,点击时 find 落空静默 return。
            // 完成口径=文件路径在或 state=3(旧缓存),与 resolveDownloadEntryStatus 的 DONE 对齐
            songRepository.getDownloadActivitySongs().collectLatest { songs ->
                _listDownloadedSong.value =
                    songs
                        .filter { it.downloadedFilePath != null || it.downloadState == 3 }
                        .sortedByDescending { it.downloadedAt ?: REMOVED_SONG_DATE_TIME }
            }
        }
    }

    /**
     * One calendar month's top songs, newest ranking first.
     *
     * Same two steps the Analytics screen's top-tracks list takes — the ranking from
     * [com.maxrave.domain.repository.AnalyticsRepository], then each row's `videoId` paired with
     * its stored [SongEntity] — so a recap and the Analytics list can never disagree about what
     * was played.
     *
     * The month's bounds are local wall-clock and inclusive at both ends, matching
     * `WrappedViewModel.yearRange`: the query underneath matches with `BETWEEN`, so ending at
     * midnight on the 1st of the next month would drop the last day of this one.
     */
    fun getMonthlyRecapSong(recap: LibraryDynamicPlaylistType.MonthlyRecap) {
        viewModelScope.launch {
            loadedRecapName = recapName(recap)
            val firstDay = LocalDate(recap.year, recap.month, 1)
            val lastDay = firstDay.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
            analyticsRepository
                .queryTopPlayedSongsInRange(
                    startTimestamp = firstDay.atTime(0, 0),
                    endTimestamp = lastDay.atTime(23, 59, 59),
                ).collectLatest { rows ->
                    _listMonthlyRecapSong.value =
                        rows
                            // Capped after resolving, not before: a row whose song row is gone
                            // would otherwise leave a "top 50" 49 long. The query already stops at
                            // 100, so this reaches at most that far — the same shape as
                            // `WrappedViewModel.resolveTop`.
                            .mapNotNull { songRepository.getSongById(it.videoId).lastOrNull() }
                            .take(MONTHLY_RECAP_LIMIT)
                }
        }
    }

    /**
     * Liked songs crediting [artistLiked]'s artist, ordered like [getFavoriteSong] so this list and
     * Favorites agree. Observed rather than read once: unliking a song here drops it from the list.
     */
    fun getArtistLikedSong(artistLiked: LibraryDynamicPlaylistType.ArtistLiked) {
        viewModelScope.launch {
            _artistLikedName.value = artistRepository.getArtistById(artistLiked.channelId).firstOrNull()?.name
        }
        viewModelScope.launch {
            songRepository.getLikedSongsByArtist(artistLiked.channelId).collectLatest { likedSong ->
                _listArtistLikedSong.value =
                    likedSong.sortedByDescending {
                        it.favoriteAt ?: REMOVED_SONG_DATE_TIME
                    }
                // 同 getFavoriteSong:首帧后网络 privileges 纠偏冻结快照的误灰
                refreshNeteaseAvailabilityOnce(likedSong)
            }
        }
    }

    fun getCachedSong() {
        cachedSongJob?.cancel()
        cachedSongJob =
            viewModelScope.launch {
                _listCachedSong.value = loadCachedSongs(cacheRepository, songRepository)
            }
    }

    fun getReplayMixSong() {
        viewModelScope.launch {
            _listReplayMixSong.value = loadReplayMixSongs(analyticsRepository, songRepository)
        }
    }

    /**
     * Removes the downloads behind the Downloaded list's multi-select action, the same way the
     * song menu's Download toggle does.
     *
     * The rows leave the list first: [SongRepository.getDownloadedSongs] is read once rather than
     * observed, so nothing else would take them off the screen.
     */
    fun removeDownloads(videoIds: List<String>) {
        if (videoIds.isEmpty()) return
        _listDownloadedSong.update { songs -> songs.filterNot { it.videoId in videoIds } }
        viewModelScope.launch {
            // Off the main thread: Desktop's removeDownload scans the downloads folder once per
            // song, and a selection can hold 25 of them.
            withContext(Dispatchers.IO) {
                videoIds.forEach { videoId ->
                    downloadUtils.removeDownload(videoId)
                    songRepository.updateDownloadState(videoId, DownloadState.STATE_NOT_DOWNLOADED)
                }
            }
            // One toast for the batch, as the other selection actions do.
            makeToast(getString(Res.string.removed_download))
        }
    }
    /** "Recap January", or "Recap January 2025" once the year stops being obvious. */
    private suspend fun recapName(recap: LibraryDynamicPlaylistType.MonthlyRecap): String {
        val month =
            org.jetbrains.compose.resources
                .getString(monthFullNameResource(Month(recap.month)))
        return if (recap.year == now().date.year) {
            org.jetbrains.compose.resources
                .getString(Res.string.wrapped_recap_month, month)
        } else {
            org.jetbrains.compose.resources
                .getString(Res.string.wrapped_recap_month_year, month, recap.year.toString())
        }
    }

    /**
     * What the Now Playing screen calls the queue this screen started.
     *
     * A recap cannot answer [LibraryDynamicPlaylistType.name] with its own name, so it is the one
     * case read from the name resolved at load time instead.
     */
    private fun playlistName(type: LibraryDynamicPlaylistType): String {
        val name =
            when (type) {
                is LibraryDynamicPlaylistType.MonthlyRecap -> loadedRecapName ?: getString(type.name())
                is LibraryDynamicPlaylistType.ArtistLiked ->
                    listOfNotNull(getString(type.name()), _artistLikedName.value).joinToString(" · ")
                else -> getString(type.name())
            }
        // A mix is named on its own, as YouTube's mixes are: "Replay Mix", not "Playlist Replay Mix".
        if (type == LibraryDynamicPlaylistType.ReplayMix) return name
        return "${getString(Res.string.playlist)} $name"
    }

    /** Replay Mix plays as a radio and is extended once it runs out; every other list just ends. */
    private fun queueId(type: LibraryDynamicPlaylistType): String? =
        if (type == LibraryDynamicPlaylistType.ReplayMix) REPLAY_MIX_PLAYLIST_ID else null

    fun playSong(
        videoId: String,
        type: LibraryDynamicPlaylistType,
    ) {
        val (targetList, playTrack) =
            when (type) {
                LibraryDynamicPlaylistType.Favorite -> listFavoriteSong.value to listFavoriteSong.value.find { it.videoId == videoId }
                LibraryDynamicPlaylistType.Downloaded -> listDownloadedSong.value to listDownloadedSong.value.find { it.videoId == videoId }
                LibraryDynamicPlaylistType.Cached -> listCachedSong.value to listCachedSong.value.find { it.videoId == videoId }
                LibraryDynamicPlaylistType.ReplayMix -> listReplayMixSong.value to listReplayMixSong.value.find { it.videoId == videoId }
                LibraryDynamicPlaylistType.Followed -> return
                LibraryDynamicPlaylistType.MostPlayed -> listMostPlayedSong.value to listMostPlayedSong.value.find { it.videoId == videoId }
                is LibraryDynamicPlaylistType.MonthlyRecap ->
                    listMonthlyRecapSong.value to listMonthlyRecapSong.value.find { it.videoId == videoId }
                is LibraryDynamicPlaylistType.ArtistLiked ->
                    listArtistLikedSong.value to listArtistLikedSong.value.find { it.videoId == videoId }
                else -> return
            }
        if (playTrack == null) return
        setQueueData(
            QueueData.Data(
                listTracks = targetList.toArrayListTrack(),
                firstPlayedTrack = playTrack.toTrack(),
                playlistId = queueId(type),
                playlistName = playlistName(type),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            playTrack.toTrack(),
            Config.PLAYLIST_CLICK,
            targetList.indexOf(playTrack).coerceAtLeast(0),
        )
    }

    /** 下载管理页"已完成"标签的队列名,与旧下载页(已删)的 playlistName(Downloaded) 同形 */
    private fun downloadedQueueName(): String =
        "${getString(Res.string.playlist)} ${getString(Res.string.downloaded)}"

    /**
     * 下载管理页行点击播放(旧下载页 playSong 的 Downloaded 分支转正,2026-10-07 页面删除):
     * 点播客下载项组纯播客队列,点歌曲组纯歌曲队列——两类不混排;播客队列挂
     * NETEASE_PODCAST_ 前缀哨兵,无尽钩子按播客早退
     */
    fun playDownloadedSong(videoId: String) {
        val all = listDownloadedSong.value
        val isPodcastQueue = all.find { it.videoId == videoId }?.neteaseProgramId != null
        val scoped =
            if (isPodcastQueue) {
                all.filter { it.neteaseProgramId != null }
            } else {
                all.filter { it.neteaseProgramId == null }
            }
        val playTrack = scoped.find { it.videoId == videoId } ?: return
        setQueueData(
            QueueData.Data(
                listTracks = scoped.toArrayListTrack(),
                firstPlayedTrack = playTrack.toTrack(),
                playlistId = if (isPodcastQueue) "NETEASE_PODCAST_DOWNLOADED" else null,
                playlistName = downloadedQueueName(),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            playTrack.toTrack(),
            Config.PLAYLIST_CLICK,
            scoped.indexOf(playTrack).coerceAtLeast(0),
        )
    }

    /**
     * 下载管理页"已完成"标签的整体播放/随机,按钮逻辑与旧下载页(已删)的 playAll/shuffle
     * 一致:目标列表 = listDownloadedSong(文件路径在或旧缓存 state=3),随机=快照洗牌当前曲置首
     */
    fun playAllDownloaded() {
        val targetList = listDownloadedSong.value
        val firstTrack = targetList.firstOrNull() ?: return
        setQueueData(
            QueueData.Data(
                listTracks = targetList.toArrayListTrack(),
                firstPlayedTrack = firstTrack.toTrack(),
                playlistId = null,
                playlistName = downloadedQueueName(),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            firstTrack.toTrack(),
            Config.PLAYLIST_CLICK,
            0,
        )
    }

    fun shuffleDownloaded() {
        val targetList = listDownloadedSong.value
        if (targetList.isEmpty()) return
        val shuffledList = targetList.shuffled()
        val firstTrack = shuffledList.first()
        setQueueData(
            QueueData.Data(
                listTracks = shuffledList.toArrayListTrack(),
                firstPlayedTrack = firstTrack.toTrack(),
                playlistId = null,
                playlistName = downloadedQueueName(),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            firstTrack.toTrack(),
            Config.PLAYLIST_CLICK,
            0,
        )
    }

    /** 下载管理页"已缓存"标签的队列名,与 downloadedQueueName 同形 */
    private fun cachedQueueName(): String =
        "${getString(Res.string.playlist)} ${getString(Res.string.cached)}"

    /**
     * 下载管理页"已缓存"标签的整体播放/随机(2026-10-31 用户定:对齐"已完成"标签三按钮):
     * 目标列表 = cachedSongs(播放器完整缓存,行的 DB 数据与已下载同源),队列不挂 playlistId
     * ——无尽开关开着时到尾同样由无尽钩子转电台续播,与已下载队列同语义
     */
    fun pauseAllDownloads() = downloadUtils.pauseAllActiveDownloads()

    fun resumeAllDownloads() = downloadUtils.resumeAllPausedDownloads()

    fun retryFailedDownloads() {
        downloadManagementRows.value.filter { row ->
            row.song.videoId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX) && row.videoStatus == DownloadEntryStatus.FAILED
        }.forEach { sharedViewModel.downloadMvFile(it.song.videoId) }
        viewModelScope.launch { downloadUtils.retryAllFailedDownloads() }
    }

    fun playAllCached() {
        val targetList = _cachedSongs.value
        val firstTrack = targetList.firstOrNull() ?: return
        setQueueData(
            QueueData.Data(
                listTracks = targetList.toArrayListTrack(),
                firstPlayedTrack = firstTrack.toTrack(),
                playlistId = null,
                playlistName = cachedQueueName(),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            firstTrack.toTrack(),
            Config.PLAYLIST_CLICK,
            0,
        )
    }

    fun shuffleCached() {
        val targetList = _cachedSongs.value
        if (targetList.isEmpty()) return
        val shuffledList = targetList.shuffled()
        val firstTrack = shuffledList.first()
        setQueueData(
            QueueData.Data(
                listTracks = shuffledList.toArrayListTrack(),
                firstPlayedTrack = firstTrack.toTrack(),
                playlistId = null,
                playlistName = cachedQueueName(),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            firstTrack.toTrack(),
            Config.PLAYLIST_CLICK,
            0,
        )
    }

    private fun getSongList(type: LibraryDynamicPlaylistType): List<SongEntity> =
        when (type) {
            LibraryDynamicPlaylistType.Favorite -> listFavoriteSong.value
            LibraryDynamicPlaylistType.Downloaded -> listDownloadedSong.value
            LibraryDynamicPlaylistType.Cached -> listCachedSong.value
            LibraryDynamicPlaylistType.ReplayMix -> listReplayMixSong.value
            LibraryDynamicPlaylistType.MostPlayed -> listMostPlayedSong.value
            is LibraryDynamicPlaylistType.MonthlyRecap -> listMonthlyRecapSong.value
            is LibraryDynamicPlaylistType.ArtistLiked -> listArtistLikedSong.value
            else -> emptyList()
        }

    fun playAll(type: LibraryDynamicPlaylistType) {
        val targetList = getSongList(type)
        val firstTrack = targetList.firstOrNull() ?: return
        setQueueData(
            QueueData.Data(
                listTracks = targetList.toArrayListTrack(),
                firstPlayedTrack = firstTrack.toTrack(),
                playlistId = queueId(type),
                playlistName = playlistName(type),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            firstTrack.toTrack(),
            Config.PLAYLIST_CLICK,
            0,
        )
    }

    fun shuffle(type: LibraryDynamicPlaylistType) {
        val targetList = getSongList(type)
        if (targetList.isEmpty()) return
        val shuffledList = targetList.shuffled()
        val firstTrack = shuffledList.first()
        setQueueData(
            QueueData.Data(
                listTracks = shuffledList.toArrayListTrack(),
                firstPlayedTrack = firstTrack.toTrack(),
                playlistId = queueId(type),
                playlistName = playlistName(type),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(
            firstTrack.toTrack(),
            Config.PLAYLIST_CLICK,
            0,
        )
    }

    companion object {
        /** Songs a monthly recap holds. The ranking underneath already stops at 100. */
        private const val MONTHLY_RECAP_LIMIT = 50
    }
}

/**
 * The local Replay Mix: the songs played most in the last [REPLAY_MIX_WEEK_DAYS] days, then the
 * songs of the last [REPLAY_MIX_MONTH_DAYS] days not already in it, up to [REPLAY_MIX_LIMIT]. Both
 * windows end at midnight today, so the list stays the same all day and changes once a day. Used by
 * the Replay Mix list and by the card in Library that previews it, so the two always agree.
 */
internal suspend fun loadReplayMixSongs(
    analyticsRepository: AnalyticsRepository,
    songRepository: SongRepository,
): List<SongEntity> {
    val today = now().date
    val end = today.atTime(0, 0)
    val ranked =
        listOf(REPLAY_MIX_WEEK_DAYS, REPLAY_MIX_MONTH_DAYS).flatMap { days ->
            analyticsRepository
                .queryTopPlayedSongsInRange(today.minus(days, DateTimeUnit.DAY).atTime(0, 0), end)
                .first()
        }
    val ids = ranked.map { it.videoId }.distinct()
    if (ids.isEmpty()) return emptyList()
    // Keeps the ranking order and drops songs whose row is gone.
    return songRepository.getSongsByListVideoId(ids).first().take(REPLAY_MIX_LIMIT)
}

private const val REPLAY_MIX_WEEK_DAYS = 7
private const val REPLAY_MIX_MONTH_DAYS = 30
private const val REPLAY_MIX_LIMIT = 100

/**
 * Songs the player cache holds in full and that are not downloaded, last played first — the
 * "Cached" list, and the card in Library that previews it. A cached song whose row was swept by
 * "clear listening history" has nothing to show, so it is left out.
 */
internal suspend fun loadCachedSongs(
    cacheRepository: com.maxrave.domain.repository.CacheRepository,
    songRepository: com.maxrave.domain.repository.SongRepository,
): List<SongEntity> {
    val ids = cacheRepository.getFullyCachedSongIds()
    if (ids.isEmpty()) return emptyList()
    return songRepository
        .getSongsByListVideoId(ids)
        .first()
        .filter { it.downloadState != DownloadState.STATE_DOWNLOADED }
        .sortedByDescending { it.inLibrary }
}
