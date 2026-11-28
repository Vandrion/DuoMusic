package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.mediaservice.handler.DownloadHandler
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.simpmusic.extension.neteaseWriteErrorString
import simpmusic.composeapp.generated.resources.added_to_youtube_playlist
import simpmusic.composeapp.generated.resources.added_to_netease_playlist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.maxrave.domain.utils.collectResource
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import com.maxrave.simpmusic.viewModel.base.BatchDownloadRequest
import com.maxrave.simpmusic.viewModel.base.BatchDownloadSong
import com.maxrave.simpmusic.viewModel.base.demoteDownloadedContainers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.component.inject
import simpmusic.composeapp.generated.resources.synced_n_of_m
import simpmusic.composeapp.generated.resources.netease_rate_limited
import simpmusic.composeapp.generated.resources.need_login_toast
import kotlinx.coroutines.flow.first
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.added_to_playlist
import simpmusic.composeapp.generated.resources.all_songs_already_liked
import simpmusic.composeapp.generated.resources.added_to_queue
import simpmusic.composeapp.generated.resources.already_in_queue
import simpmusic.composeapp.generated.resources.delete_song_from_playlist
import simpmusic.composeapp.generated.resources.download_no_space
import simpmusic.composeapp.generated.resources.downloading
import simpmusic.composeapp.generated.resources.error
import simpmusic.composeapp.generated.resources.error_occurred
import simpmusic.composeapp.generated.resources.play_next
import simpmusic.composeapp.generated.resources.removed_download
import simpmusic.composeapp.generated.resources.removed_from_YouTube_playlist

/**
 * Runs the bulk actions offered by
 * [com.maxrave.simpmusic.ui.component.selection.SelectedSongsBottomSheet].
 *
 * Shared by every screen that offers multi-selection: the actions only ever need videoIds, so
 * they do not depend on which screen the selection was made on. The one exception is removing
 * from a local playlist, which takes the playlist id from the screen.
 */
class SongSelectionViewModel(
    private val songRepository: SongRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
) : BaseViewModel() {
    private val downloadUtils: DownloadHandler by inject()
    private val playlistRepository: PlaylistRepository by inject()
    private val albumRepository: AlbumRepository by inject()
    private val neteaseRepository: com.maxrave.data.repository.NeteaseRepositoryImpl by inject()
    private val dataStoreManager: com.maxrave.domain.manager.DataStoreManager by inject()

    val listLocalPlaylist: StateFlow<List<LocalPlaylistEntity>> =
        localPlaylistRepository
            .getAllLocalPlaylists()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // 云端歌单分区("添加到歌单"弹窗,2026-09-24 多选路径接云端——此前 7 个多选调用点只传
    // 本地歌单,而本地分区被政策开关(SHOW_LOCAL_PLAYLIST_SECTION)隐藏,弹窗实际是空的):
    // YT=库歌单(滤 VLLM),网易=自建。
    // null=尚未成功拉到过(弹窗加载中,别闪"未找到"空态);非 null=已有结果,刷新保留旧值
    private val _youTubePlaylists = MutableStateFlow<List<PlaylistsResult>?>(null)
    val youTubePlaylists: StateFlow<List<PlaylistsResult>?> = _youTubePlaylists.asStateFlow()

    private val _neteasePlaylists = MutableStateFlow<List<PlaylistsResult>?>(null)
    val neteasePlaylists: StateFlow<List<PlaylistsResult>?> = _neteasePlaylists.asStateFlow()

    /** 终态失败(重试耗尽):列表为 null/空时弹窗出"重试"行;有旧列表则静默保留 */
    private val _youTubePlaylistsFailed = MutableStateFlow(false)
    val youTubePlaylistsFailed: StateFlow<Boolean> = _youTubePlaylistsFailed.asStateFlow()

    private val _neteasePlaylistsFailed = MutableStateFlow(false)
    val neteasePlaylistsFailed: StateFlow<Boolean> = _neteasePlaylistsFailed.asStateFlow()

    // 单飞 job:弹窗反复打开/双入口并发时取消旧链再起新链,同一时刻每源至多一条
    // 重试链(旧实现每次调用各起一套,并发时回包乱序互相覆盖)
    private var ytPlaylistsJob: kotlinx.coroutines.Job? = null
    private var neteasePlaylistsJob: kotlinx.coroutines.Job? = null

    /**
     * 弹窗打开时拉云端歌单列表(两路独立单飞;退避重试消化冷网络首拉失败——用户
     *  2026-09-30 反馈"第一次拉取不到")。终态失败保留旧值并置 failed(旧实现
     * `?: emptyList()`/getOrDefault 会把失败折叠成空列表,既丢旧值又无重试入口);
     * 网易不可重试异常(已登出/账号失效)=清空,不耗退避。网易回包写入前按 MUSIC_U
     * 身份复核(entry 内换号窗口极小,但复核零成本,三轮 CR 补)。
     */
    fun loadCloudPlaylists() {
        ytPlaylistsJob?.cancel()
        ytPlaylistsJob =
            viewModelScope.launch {
                _youTubePlaylistsFailed.value = false
                val data =
                    com.maxrave.simpmusic.extension.retryIf(
                        tag = "AddToPlaylist",
                        retryOn = { it == null },
                    ) { playlistRepository.getLibraryPlaylist().firstOrNull() }
                if (data != null) {
                    _youTubePlaylists.value = data.filter { it.browseId != "VLLM" }
                } else {
                    _youTubePlaylistsFailed.value = true
                }
            }
        neteasePlaylistsJob?.cancel()
        neteasePlaylistsJob =
            viewModelScope.launch {
                val cookie = dataStoreManager.neteaseCookie.first()
                if (cookie.isBlank()) {
                    _neteasePlaylists.value = null
                    _neteasePlaylistsFailed.value = false
                    return@launch
                }
                val startIdentity = com.maxrave.simpmusic.extension.neteaseAccountIdentity(cookie)
                _neteasePlaylistsFailed.value = false
                val result =
                    com.maxrave.simpmusic.extension.retryIf(
                        tag = "AddToPlaylist",
                        retryOn = { it.isFailure && it.exceptionOrNull() !is com.maxrave.netease.NeteaseNotLoggedInException },
                    ) { neteaseRepository.getOwnNeteasePlaylistsResult() }
                // 身份复核:拉取期间换号(MUSIC_U 变)则丢弃——整串 cookie 因 Set-Cookie
                // 合并不稳定,不用于身份
                val identityStillCurrent =
                    com.maxrave.simpmusic.extension.neteaseAccountIdentity(
                        dataStoreManager.neteaseCookie.first(),
                    ) == startIdentity
                result
                    .onSuccess { list ->
                        if (identityStillCurrent) {
                            _neteasePlaylists.value = list
                        } else {
                            com.maxrave.logger.Logger.w(
                                "AddToPlaylist",
                                "discard stale netease playlists: identity changed during flight",
                            )
                        }
                    }.onFailure { e ->
                        if (e is com.maxrave.netease.NeteaseNotLoggedInException) {
                            _neteasePlaylists.value = null
                            _neteasePlaylistsFailed.value = false
                        } else if (identityStillCurrent) {
                            _neteasePlaylistsFailed.value = true
                        }
                    }
            }
    }

    /** 批量加到 YT 歌单(源互斥:只吃 YT 曲目,网易数字 id 会被服务端拒) */
    fun addToYouTubePlaylist(
        playlistId: String,
        videoIds: List<String>,
    ) {
        viewModelScope.launch {
            val ytIds = videoIds.filter { it.toLongOrNull() == null }
            if (ytIds.isEmpty()) {
                makeToast(getString(Res.string.error_occurred))
                return@launch
            }
            var ok = 0
            ytIds.forEach { id ->
                localPlaylistRepository
                    .addYouTubePlaylistItem(playlistId, id)
                    .collectResource(onSuccess = { ok++ }, onError = { })
            }
            makeToast(getString(if (ok > 0) Res.string.added_to_youtube_playlist else Res.string.error_occurred))
        }
    }

    /** 批量加到网易自建歌单(端点原生批量;只吃网易曲目) */
    fun addToNeteasePlaylist(
        playlistId: String,
        videoIds: List<String>,
    ) {
        viewModelScope.launch {
            val ids = videoIds.filter { it.toLongOrNull() != null }
            if (ids.isEmpty()) {
                makeToast(getString(Res.string.error_occurred))
                return@launch
            }
            neteaseRepository
                .addTracksToNeteasePlaylist(playlistId, ids)
                .fold(
                    onSuccess = { ok ->
                        makeToast(getString(if (ok) Res.string.added_to_netease_playlist else Res.string.error_occurred))
                    },
                    onFailure = {
                        makeToast(getString(neteaseWriteErrorString(it, Res.string.error_occurred)))
                    },
                )
        }
    }

    /**
     * Whether EVERY song in the last checked selection is on disk, recomputed by
     * [checkAllDownloaded] when a screen opens its selection sheet. Drives the sheet's download
     * row: all downloaded → "downloaded" (blue, removes the batch); otherwise → plain "download"
     * that only fills in what is missing.
     */
    private val _allSelectedDownloaded = MutableStateFlow(false)
    val allSelectedDownloaded: StateFlow<Boolean> = _allSelectedDownloaded.asStateFlow()

    fun checkAllDownloaded(videoIds: List<String>) {
        viewModelScope.launch {
            val songs = songsOf(videoIds)
            _allSelectedDownloaded.value =
                songs.isNotEmpty() && songs.all { it.downloadState == DownloadState.STATE_DOWNLOADED }
        }
    }

    /**
     * Each call inserts right after the current track, so playing them in order would leave the
     * queue reversed — the last one inserted ends up first. Walking the list backwards puts them
     * in the order the user saw them.
     */
    fun playNext(videoIds: List<String>) {
        viewModelScope.launch {
            val songs = songsOf(videoIds)
            if (songs.isEmpty()) {
                makeToast(getString(Res.string.error_occurred))
                return@launch
            }
            songs.asReversed().forEach { mediaPlayerHandler.playNext(it.toTrack()) }
            makeToast(getString(Res.string.play_next))
        }
    }

    fun addToQueue(videoIds: List<String>) {
        viewModelScope.launch {
            val songs = songsOf(videoIds)
            if (songs.isEmpty()) {
                makeToast(getString(Res.string.error_occurred))
                return@launch
            }
            val added =
                mediaPlayerHandler.loadMoreCatalog(
                    ArrayList(songs.map { it.toTrack() }),
                    isAddToQueue = true,
                )
            // 全部已在队列时如实相告,部分加入仍报"已添加"(2026-10-08)
            makeToast(
                getString(if (added) Res.string.added_to_queue else Res.string.already_in_queue),
            )
        }
    }

    /**
     * Batch download entry (multi-select): classify first — in-flight (queued/downloading) is
     * always skipped; file-based "downloaded" entries raise [batchDownloadRequest] for the
     * skip/overwrite dialog (2026-09-30 定稿); an all-clean selection queues immediately.
     */
    fun download(videoIds: List<String>) {
        viewModelScope.launch {
            // 防御:涉及源未登录不下载(面板已置灰;2026-09-25 用户定案)
            val neteaseLoggedIn = neteaseRepository.isLoggedIn.first()
            val ytLoggedIn = dataStoreManager.cookie.first().isNotEmpty()
            val songs = songsOf(videoIds)
            val loggedOut =
                songs.any { song ->
                    (song.videoId.toLongOrNull() != null && !neteaseLoggedIn) ||
                        (song.videoId.toLongOrNull() == null && !ytLoggedIn)
                }
            if (loggedOut) {
                makeToast(getString(Res.string.need_login_toast))
                return@launch
            }
            val notDownloaded = mutableListOf<BatchDownloadSong>()
            val downloaded = mutableListOf<BatchDownloadSong>()
            songs.forEach { song ->
                val meta =
                    BatchDownloadSong(
                        videoId = song.videoId,
                        title = song.title,
                        thumbnail = song.thumbnails ?: "",
                    )
                val inFlight =
                    song.downloadState == DownloadState.STATE_PREPARING ||
                        song.downloadState == DownloadState.STATE_DOWNLOADING ||
                        downloadUtils.isAudioQueuedOrDownloading(song.videoId)
                val fileOnDisk = song.downloadedFilePath?.let { java.io.File(it).exists() } == true
                when {
                    inFlight -> Unit
                    fileOnDisk -> downloaded += meta
                    else -> notDownloaded += meta
                }
            }
            if (notDownloaded.isEmpty() && downloaded.isEmpty()) return@launch
            if (downloaded.isEmpty()) {
                queueBatch(notDownloaded)
            } else {
                _batchDownloadRequest.value = BatchDownloadRequest(notDownloaded, downloaded)
            }
        }
    }

    private val _batchDownloadRequest = MutableStateFlow<BatchDownloadRequest?>(null)
    val batchDownloadRequest: StateFlow<BatchDownloadRequest?> = _batchDownloadRequest.asStateFlow()

    fun dismissBatchDownload() {
        _batchDownloadRequest.value = null
    }

    fun confirmBatchDownload(overwrite: Boolean) {
        val request = _batchDownloadRequest.value ?: return
        _batchDownloadRequest.value = null
        viewModelScope.launch {
            val target =
                if (overwrite) {
                    // 覆盖:先降级引用容器(state=3 的 watcher 会把删掉的歌排回队列),再删文件重下
                    request.downloaded.forEach { song ->
                        demoteDownloadedContainersOf(song.videoId)
                        downloadUtils.removeAudioDownload(song.videoId)
                    }
                    request.notDownloaded + request.downloaded
                } else {
                    request.notDownloaded
                }
            queueBatch(target)
        }
    }

    private suspend fun queueBatch(songs: List<BatchDownloadSong>) {
        var anyRejected = false
        songs.forEach { song ->
            songRepository.updateDownloadState(
                videoId = song.videoId,
                downloadState = DownloadState.STATE_PREPARING,
            )
            val queued =
                downloadUtils.downloadTrack(
                    videoId = song.videoId,
                    title = song.title,
                    thumbnail = song.thumbnail,
                )
            if (!queued) {
                // 磁盘预检拒绝:回滚占位态(CR P1-3——不回滚会永久停在"准备下载")
                songRepository.updateDownloadState(
                    videoId = song.videoId,
                    downloadState = DownloadState.STATE_NOT_DOWNLOADED,
                )
                anyRejected = true
            }
        }
        if (songs.isNotEmpty()) {
            makeToast(getString(if (anyRejected) Res.string.download_no_space else Res.string.downloading))
        }
    }

    private suspend fun demoteDownloadedContainersOf(videoId: String) =
        demoteDownloadedContainers(
            videoId = videoId,
            playlistRepository = playlistRepository,
            albumRepository = albumRepository,
            localPlaylistRepository = localPlaylistRepository,
        )

    /**
     * The removal counterpart of [download], offered by the downloaded-songs grid where every
     * selection is already on disk: drops the selected downloads and demotes the containers that
     * referenced them, so their re-download watchers do not queue the songs right back.
     */
    fun removeDownload(videoIds: List<String>) {
        viewModelScope.launch {
            val downloaded =
                songsOf(videoIds).filter { it.downloadState == DownloadState.STATE_DOWNLOADED }
            if (downloaded.isEmpty()) return@launch
            downloaded.forEach { song ->
                // Demote before deleting, same as the single-song menu: a container still
                // claiming "downloaded" would re-queue the song the moment it vanishes.
                demoteDownloadedContainers(song.videoId, playlistRepository, albumRepository, localPlaylistRepository)
                downloadUtils.removeDownload(song.videoId)
                songRepository.updateDownloadState(song.videoId, DownloadState.STATE_NOT_DOWNLOADED)
            }
            makeToast(getString(Res.string.removed_download))
        }
    }

    fun addToFavorite(videoIds: List<String>) {
        viewModelScope.launch {
            // 点赞=云端账号红心。登录门控(2026-09-24 用户定案):选中集合里任一歌
            // 所属源未登录 → 整批挡下弹统一提示(宁可不做,不部分执行——与收藏入口
            // 未登录置灰同哲学);全部源已登录才执行
            val neteaseLoggedIn = neteaseRepository.isLoggedIn.first()
            val ytLoggedIn = dataStoreManager.cookie.first().isNotEmpty()
            val songs = songsOf(videoIds)
            // 登录门控按全量选中判(含已赞的歌——它挡的是"这个源没登录",与赞没赞无关)
            val blocked =
                songs.any { song ->
                    (song.videoId.toLongOrNull() != null && !neteaseLoggedIn) ||
                        (song.videoId.toLongOrNull() == null && !ytLoggedIn)
                }
            if (blocked) {
                makeToast(getString(Res.string.need_login_toast))
                return@launch
            }
            val candidates = songs.filterNot { it.liked }
            if (candidates.isEmpty()) {
                // 全是已赞的歌:没有动作发生,但仍给一句确认(2026-09-24 用户要求)
                makeToast(getString(Res.string.all_songs_already_liked))
                return@launch
            }
            // 本地行随结果镜像,失败计入汇总
            var succeeded = 0
            var attempted = 0
            candidates
                .forEach { song ->
                    attempted++
                    val result = songRepository.setRemoteLikeStatus(song.videoId, true)
                    if (result.exceptionOrNull() is com.maxrave.netease.NeteaseRateLimitException) {
                        // 405 频控窗口内整批都会失败,别把 N 条全戳一遍(重试会续期窗口)
                        makeToast(getString(Res.string.netease_rate_limited))
                        return@launch
                    }
                    if (result.getOrDefault(false)) {
                        songRepository.setLikedLocal(song.videoId, 1)
                        succeeded++
                    }
                }
            if (attempted > 0) {
                makeToast(org.jetbrains.compose.resources.getString(Res.string.synced_n_of_m, succeeded, attempted))
            }
        }
    }

    fun addToPlaylist(
        playlistId: Long,
        videoIds: List<String>,
    ) {
        viewModelScope.launch {
            val playlist = localPlaylistRepository.getAllLocalPlaylists().firstOrNull()?.find { it.id == playlistId }
            val already = playlist?.tracks.orEmpty()
            val toAdd = songsOf(videoIds).filterNot { already.contains(it.videoId) }
            if (toAdd.isEmpty()) return@launch
            var added = 0
            toAdd.forEach { song ->
                localPlaylistRepository
                    .addTrackToLocalPlaylist(
                        id = playlistId,
                        song = song,
                        successMessage = getString(Res.string.added_to_playlist),
                        updatedYtMessage = getString(Res.string.added_to_playlist),
                        errorMessage = getString(Res.string.error),
                    ).collectResource(
                        onSuccess = { added++ },
                        onError = { },
                    )
            }
            // One toast for the batch: 25 songs would otherwise stack 25 toasts.
            makeToast(
                if (added > 0) getString(Res.string.added_to_playlist) else getString(Res.string.error),
            )
        }
    }

    /** Removes each picked row (pair id to videoId), so a song in the playlist twice loses only that copy. */
    fun removeFromLocalPlaylist(
        playlistId: Long,
        rows: List<Pair<Int, String>>,
    ) {
        viewModelScope.launch {
            val songs = songsOf(rows.map { it.second }.distinct()).associateBy { it.videoId }
            if (songs.isEmpty()) {
                makeToast(getString(Res.string.error_occurred))
                return@launch
            }
            rows.forEach { (pairId, videoId) ->
                val song = songs[videoId] ?: return@forEach
                localPlaylistRepository
                    .removeTrackFromLocalPlaylist(
                        id = playlistId,
                        song = song,
                        pairId = pairId,
                        successMessage = getString(Res.string.delete_song_from_playlist),
                        updatedYtMessage = getString(Res.string.removed_from_YouTube_playlist),
                        errorMessage = getString(Res.string.error_occurred),
                    ).collectResource(
                        onSuccess = { },
                        onError = { },
                    )
            }
            makeToast(getString(Res.string.delete_song_from_playlist))
        }
    }

    /**
     * The database returns rows in its own order, so the result is re-sorted back into the order
     * the user picked them in — which is what makes "play next" land in the expected sequence.
     */
    private suspend fun songsOf(videoIds: List<String>): List<SongEntity> =
        songRepository
            .getSongsByListVideoId(videoIds)
            .firstOrNull()
            .orEmpty()
            .sortedBy { videoIds.indexOf(it.videoId) }
}
