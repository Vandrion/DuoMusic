package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.data.io.readLocalImageBytes
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.utils.toSongEntity
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.source.MusicSource
import com.maxrave.domain.data.model.download.DownloadProgress
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.mediaservice.handler.EndlessRadioLockKind
import com.maxrave.domain.mediaservice.handler.AddToQueueBlock
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.mediaservice.handler.addToQueueBlock
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import com.maxrave.data.repository.NeteaseRepositoryImpl
import com.maxrave.netease.model.NeteaseSong
import com.maxrave.domain.utils.FilterState
import com.maxrave.domain.utils.connectArtists
import com.maxrave.domain.utils.toListName
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.expect.hapticTapFeedback
import com.maxrave.simpmusic.expect.copyToClipboard
import com.maxrave.simpmusic.expect.shareUrl
import com.maxrave.simpmusic.expect.ui.VerticalScrollBar
import com.maxrave.simpmusic.expect.ui.persistPickedImage
import com.maxrave.simpmusic.expect.ui.photoPickerResult
import com.maxrave.simpmusic.extension.displayNameRes
import com.maxrave.simpmusic.extension.greyScale
import com.maxrave.simpmusic.viewModel.LibraryMutation
import com.maxrave.simpmusic.viewModel.LibraryMutationBus
import com.maxrave.simpmusic.ui.icon.AccessAlarm
import com.maxrave.simpmusic.ui.utils.normalizedContains
import com.maxrave.simpmusic.ui.icon.ThumbDownOutline
import com.maxrave.simpmusic.ui.icon.LinkOff
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.Add
import com.maxrave.simpmusic.ui.icon.AddCircleOutline
import com.maxrave.simpmusic.ui.icon.AddPhotoAlternate
import com.maxrave.simpmusic.ui.icon.KeyboardDoubleArrowUp
import com.maxrave.simpmusic.ui.icon.Album
import com.maxrave.simpmusic.ui.icon.CheckCircle
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.ContentCopy
import com.maxrave.simpmusic.ui.icon.Delete
import com.maxrave.simpmusic.ui.icon.Done
import com.maxrave.simpmusic.ui.icon.DownloadForOffline
import com.maxrave.simpmusic.ui.icon.PlaylistRemove
import com.maxrave.simpmusic.ui.icon.DownloadForOfflineOutlined
import com.maxrave.simpmusic.ui.icon.Downloading
import com.maxrave.simpmusic.ui.icon.Movie
import com.maxrave.simpmusic.ui.icon.Edit
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.KeyboardArrowDown
import com.maxrave.simpmusic.ui.icon.KeyboardDoubleArrowDown
import com.maxrave.simpmusic.ui.icon.KeyboardDoubleArrowUp
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.Lyrics
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.MyLocation
import com.maxrave.simpmusic.ui.icon.PeopleAlt
import com.maxrave.simpmusic.ui.icon.PlayCircle
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Remove
import com.maxrave.simpmusic.ui.icon.Sensors
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.FastForward
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.Sync
import com.maxrave.simpmusic.ui.icon.SyncDisabled
import com.maxrave.simpmusic.ui.icon.Update
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.common.NETEASE_CLOUD_DISK_PLAYLIST_ID
import com.maxrave.common.NETEASE_MV_MEDIA_ID_PREFIX
import com.maxrave.simpmusic.ui.navigation.destination.list.SimilarSongsDestination
import com.maxrave.simpmusic.ui.screen.player.deriveOrderIndex
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.utils.formatCompactCount
import com.maxrave.simpmusic.ui.utils.albumShareLink
import com.maxrave.simpmusic.ui.utils.playlistShareLink
import com.maxrave.simpmusic.ui.theme.seed
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.NowPlayingBottomSheetUIEvent
import com.maxrave.simpmusic.viewModel.NowPlayingBottomSheetViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import multiplatform.network.cmptoast.ToastDuration
import multiplatform.network.cmptoast.ToastGravity
import multiplatform.network.cmptoast.showToast
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.delete_lyrics
import simpmusic.composeapp.generated.resources.delete_lyrics_confirm
import simpmusic.composeapp.generated.resources.download_disabled_live
import simpmusic.composeapp.generated.resources.search
import simpmusic.composeapp.generated.resources.netease_action_failed
import simpmusic.composeapp.generated.resources.comment_label
import simpmusic.composeapp.generated.resources.create
import simpmusic.composeapp.generated.resources.added_to_netease_playlist
import simpmusic.composeapp.generated.resources.added_to_youtube_playlist
import simpmusic.composeapp.generated.resources.create_new_playlist
import simpmusic.composeapp.generated.resources.could_not_create_playlist
import simpmusic.composeapp.generated.resources.playlist_name
import simpmusic.composeapp.generated.resources.edit_playlist_cover
import simpmusic.composeapp.generated.resources.edit_playlist_info
import simpmusic.composeapp.generated.resources.loading
import simpmusic.composeapp.generated.resources.pin_to_top
import simpmusic.composeapp.generated.resources.playlist_tags
import simpmusic.composeapp.generated.resources.playlist_tags_limit
import simpmusic.composeapp.generated.resources.remove_from_playlist
import simpmusic.composeapp.generated.resources.unsubscribe_from_library
import simpmusic.composeapp.generated.resources.netease_delete_playlist
import simpmusic.composeapp.generated.resources.cancel_download
import simpmusic.composeapp.generated.resources.cancel_download_message
import simpmusic.composeapp.generated.resources.cancel_download_title
import simpmusic.composeapp.generated.resources.cancel_download_confirm
import simpmusic.composeapp.generated.resources.download_action_redownload
import simpmusic.composeapp.generated.resources.remove_download_title
import simpmusic.composeapp.generated.resources.remove_download_message
import simpmusic.composeapp.generated.resources.add_lyrics
import simpmusic.composeapp.generated.resources.dislike_on_youtube
import simpmusic.composeapp.generated.resources.disliked
import simpmusic.composeapp.generated.resources.disliking
import simpmusic.composeapp.generated.resources.add_to_a_playlist
import simpmusic.composeapp.generated.resources.add_to_queue
import simpmusic.composeapp.generated.resources.add_to_queue_disabled_endless
import simpmusic.composeapp.generated.resources.add_to_queue_disabled_radio
import simpmusic.composeapp.generated.resources.album
import simpmusic.composeapp.generated.resources.artists
import simpmusic.composeapp.generated.resources.baseline_favorite_24
import simpmusic.composeapp.generated.resources.better_lyrics
import simpmusic.composeapp.generated.resources.bitrate
import simpmusic.composeapp.generated.resources.bpm
import simpmusic.composeapp.generated.resources.can_not_be_empty
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.back
import simpmusic.composeapp.generated.resources.cancel_download
import simpmusic.composeapp.generated.resources.cloud_match_action
import simpmusic.composeapp.generated.resources.cloud_match_confirm
import simpmusic.composeapp.generated.resources.cloud_match_search_hint
import simpmusic.composeapp.generated.resources.cloud_unlink_action
import simpmusic.composeapp.generated.resources.cloud_unlink_message
import simpmusic.composeapp.generated.resources.match_cloud_disk_song
import simpmusic.composeapp.generated.resources.no_results_found
import simpmusic.composeapp.generated.resources.unlink_cloud_disk_song
import simpmusic.composeapp.generated.resources.crop_cover
import simpmusic.composeapp.generated.resources.codec
import simpmusic.composeapp.generated.resources.comments_title
import simpmusic.composeapp.generated.resources.collapse_replies
import simpmusic.composeapp.generated.resources.end_of_list
import simpmusic.composeapp.generated.resources.copied_to_clipboard
import simpmusic.composeapp.generated.resources.n_replies
import simpmusic.composeapp.generated.resources.no_comments
import simpmusic.composeapp.generated.resources.post_comment_hint
import simpmusic.composeapp.generated.resources.post_comment_success
import simpmusic.composeapp.generated.resources.comment_waiting_to_sync
import simpmusic.composeapp.generated.resources.delete_comment_message
import simpmusic.composeapp.generated.resources.delete_comment_title
import simpmusic.composeapp.generated.resources.published_at
import simpmusic.composeapp.generated.resources.publish
import simpmusic.composeapp.generated.resources.reply_hint
import simpmusic.composeapp.generated.resources.retry
import simpmusic.composeapp.generated.resources.send
import simpmusic.composeapp.generated.resources.delete
import simpmusic.composeapp.generated.resources.delete_from_cloud_disk
import simpmusic.composeapp.generated.resources.delete_playlist
import simpmusic.composeapp.generated.resources.delete_song_from_playlist
import simpmusic.composeapp.generated.resources.description
import simpmusic.composeapp.generated.resources.download
import simpmusic.composeapp.generated.resources.download_speed
import simpmusic.composeapp.generated.resources.download_this_song_video_file_to_your_device
import simpmusic.composeapp.generated.resources.download_this_song_file_to_your_device
import simpmusic.composeapp.generated.resources.downloaded
import simpmusic.composeapp.generated.resources.delete_video_message
import simpmusic.composeapp.generated.resources.delete_video_title
import simpmusic.composeapp.generated.resources.download_mv
import simpmusic.composeapp.generated.resources.mv
import simpmusic.composeapp.generated.resources.subscribed_count
import simpmusic.composeapp.generated.resources.download_video
import simpmusic.composeapp.generated.resources.watch_mv
import simpmusic.composeapp.generated.resources.overwrite_download_message
import simpmusic.composeapp.generated.resources.overwrite_download_title
import simpmusic.composeapp.generated.resources.downloading
import simpmusic.composeapp.generated.resources.downloading_audio
import simpmusic.composeapp.generated.resources.downloading_video
import simpmusic.composeapp.generated.resources.edit_thumbnail
import simpmusic.composeapp.generated.resources.edit_title
import simpmusic.composeapp.generated.resources.endless_queue
import simpmusic.composeapp.generated.resources.endless_queue_artist_radio_locked
import simpmusic.composeapp.generated.resources.endless_queue_fm_locked
import simpmusic.composeapp.generated.resources.endless_queue_heart_radio_locked
import simpmusic.composeapp.generated.resources.endless_queue_radio_locked
import simpmusic.composeapp.generated.resources.error_occurred
import simpmusic.composeapp.generated.resources.extract_source
import simpmusic.composeapp.generated.resources.itag
import simpmusic.composeapp.generated.resources.key
import simpmusic.composeapp.generated.resources.like
import simpmusic.composeapp.generated.resources.login_required_short
import simpmusic.composeapp.generated.resources.like_and_dislike
import simpmusic.composeapp.generated.resources.liked
import simpmusic.composeapp.generated.resources.list_all_cookies_of_this_page
import simpmusic.composeapp.generated.resources.netease_dev_login_title
import simpmusic.composeapp.generated.resources.netease_url
import simpmusic.composeapp.generated.resources.lrclib
import simpmusic.composeapp.generated.resources.main_lyrics_provider
import simpmusic.composeapp.generated.resources.merging_audio_and_video
import simpmusic.composeapp.generated.resources.mime_type
import simpmusic.composeapp.generated.resources.more
import simpmusic.composeapp.generated.resources.move_down
import simpmusic.composeapp.generated.resources.move_up
import simpmusic.composeapp.generated.resources.netease
import simpmusic.composeapp.generated.resources.move_to_play_next
import simpmusic.composeapp.generated.resources.delete_from_queue
import simpmusic.composeapp.generated.resources.no_album
import simpmusic.composeapp.generated.resources.no_description
import simpmusic.composeapp.generated.resources.no_playlist_found
import simpmusic.composeapp.generated.resources.now_playing
import simpmusic.composeapp.generated.resources.now_playing_upper
import simpmusic.composeapp.generated.resources.ok
import simpmusic.composeapp.generated.resources.pitch
import simpmusic.composeapp.generated.resources.play_next
import simpmusic.composeapp.generated.resources.playback_speed
import simpmusic.composeapp.generated.resources.playback_speed_pitch
import simpmusic.composeapp.generated.resources.playback_speed_pitch_disabled
import simpmusic.composeapp.generated.resources.playlist_name_cannot_be_empty
import simpmusic.composeapp.generated.resources.plays
import simpmusic.composeapp.generated.resources.processing
import simpmusic.composeapp.generated.resources.queue
import simpmusic.composeapp.generated.resources.radio
import simpmusic.composeapp.generated.resources.save
import simpmusic.composeapp.generated.resources.save_to_local_playlist
import simpmusic.composeapp.generated.resources.saved_to_local_playlist
import simpmusic.composeapp.generated.resources.scale
import simpmusic.composeapp.generated.resources.set
import simpmusic.composeapp.generated.resources.share
import simpmusic.composeapp.generated.resources.share_url
import simpmusic.composeapp.generated.resources.simpmusic_lyrics
import simpmusic.composeapp.generated.resources.sleep_minutes
import simpmusic.composeapp.generated.resources.sleep_timer
import simpmusic.composeapp.generated.resources.sleep_timer_end_of_song
import simpmusic.composeapp.generated.resources.sleep_timer_off
import simpmusic.composeapp.generated.resources.sleep_timer_set_error
import simpmusic.composeapp.generated.resources.sleep_timer_warning
import simpmusic.composeapp.generated.resources.sort_by
import simpmusic.composeapp.generated.resources.sort_by_newest
import simpmusic.composeapp.generated.resources.sort_hot
import simpmusic.composeapp.generated.resources.sort_recommend
import simpmusic.composeapp.generated.resources.start_radio
import simpmusic.composeapp.generated.resources.similar_songs
import simpmusic.composeapp.generated.resources.sync
import simpmusic.composeapp.generated.resources.sync_first
import simpmusic.composeapp.generated.resources.synced
import simpmusic.composeapp.generated.resources.title
import simpmusic.composeapp.generated.resources.to_download_folder
import simpmusic.composeapp.generated.resources.unknown
import simpmusic.composeapp.generated.resources.update_playlist
import simpmusic.composeapp.generated.resources.warning
import simpmusic.composeapp.generated.resources.yes
import simpmusic.composeapp.generated.resources.your_netease_playlists
import simpmusic.composeapp.generated.resources.your_discord_token
import simpmusic.composeapp.generated.resources.your_playlists
import simpmusic.composeapp.generated.resources.your_sp_dc_param_of_spotify_cookie
import simpmusic.composeapp.generated.resources.your_youtube_cookie
import simpmusic.composeapp.generated.resources.your_youtube_playlists
import simpmusic.composeapp.generated.resources.youtube_transcript
import simpmusic.composeapp.generated.resources.youtube_url

// ─────────────────────────────────────────────────────────────────────────────
// Sentinel value used by SleepTimerBottomSheet to signal "end of current song"
// Handle this in NowPlayingBottomSheetViewModel / SharedViewModel:
//   if (minutes == END_OF_SONG_SENTINEL) → stop after current track finishes
// ─────────────────────────────────────────────────────────────────────────────
const val END_OF_SONG_SENTINEL = Int.MAX_VALUE

@ExperimentalMaterial3Api
@Composable
fun InfoPlayerBottomSheet(
    onDismiss: () -> Unit,
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val coroutineScope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    val windowInsets = WindowInsets.systemBars
    val scrollState = rememberScrollState()
    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )

    val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val songEntity by sharedViewModel.nowPlayingState.map { it?.songEntity }.collectAsState(null)
    val currentMediaId by sharedViewModel.nowPlayingState.map { it?.mediaItem?.mediaId }.collectAsState(null)
    val format by sharedViewModel.format.collectAsState(null)
    val extractSource by sharedViewModel.extractSource.collectAsState()
    val downloadProgress by sharedViewModel.downloadFileProgress.collectAsStateWithLifecycle()
    // 播客队列判定(统一走 QueueData.isNeteasePodcastQueue,CR-22):mainSong 的点赞数端点恒 0,点赞行不展示
    val playerHandler = koinInject<com.maxrave.domain.mediaservice.handler.MediaPlayerHandler>()
    val isPodcastQueue = playerHandler.queueData.value?.data?.isNeteasePodcastQueue == true
    val programId = playerHandler.nowPlayingState.value.track?.takeIf { it.videoId == currentMediaId }?.neteaseProgramId
        ?: songEntity?.takeIf { it.videoId == currentMediaId }?.neteaseProgramId
        ?: if (isPodcastQueue) playerHandler.queueData.value?.data?.listTracks?.firstOrNull { it.videoId == currentMediaId }?.neteaseProgramId else null
    val neteaseRepository = koinInject<NeteaseRepositoryImpl>()
    val podcastLikeCount by produceState<Long?>(null, programId) {
        value = programId?.let { neteaseRepository.getDjProgramLikeInfo(it).getOrNull()?.likedCount }
    }

    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        containerColor = rememberSurfaceDarkColors().container,
        contentColor = Color.Transparent,
        dragHandle = {},
        scrimColor = Color.Black.copy(alpha = .5f),
        sheetState = sheetState,
        // sheet=独立窗口,根点击观察器看不到——这里挂同款旁观观察器(信息面板)
        modifier = Modifier.fillMaxHeight().hapticTapFeedback(),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        shape = RectangleShape,
    ) {
        // This dialog MUST stay inside the sheet's content lambda. A Dialog is its own window
        // (Android ComponentDialog) / scene layer (skiko), so nothing in the layout tree orders
        // it — the layer attached LAST wins, and DisposableEffects attach in composition order.
        // Written as a sibling BEFORE ModalBottomSheet it lost to the sheet whenever both entered
        // composition in the same pass: reopening the sheet mid-download, or an Android config
        // change (downloadProgress lives in the ViewModel, so it survives this composable leaving).
        // Nested here, the sheet's layer necessarily exists first, so the dialog is always on top.
        if (downloadProgress != DownloadProgress.INIT) {
            BasicAlertDialog(
                onDismissRequest = { },
                modifier = Modifier.wrapContentSize(),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = rememberSurfaceDarkColors().container,
                    tonalElevation = AlertDialogDefaults.TonalElevation,
                    shadowElevation = 1.dp,
                ) {
                    Column(
                        Modifier.padding(
                            horizontal = 20.dp,
                            vertical = 20.dp,
                        ),
                    ) {
                        Text(
                            stringResource(Res.string.downloading),
                            style = typo().headlineMedium,
                        )
                        Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (!downloadProgress.isDone && !downloadProgress.isError) {
                                CircularProgressIndicator()
                                Spacer(Modifier.size(15.dp))
                            }
                            Crossfade(downloadProgress) {
                                if (it.isMerging) {
                                    Text(
                                        text = stringResource(Res.string.merging_audio_and_video),
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        style = typo().bodyMedium,
                                    )
                                } else if (it.isError) {
                                    Column {
                                        Text(
                                            text = stringResource(Res.string.error_occurred),
                                            modifier = Modifier.padding(vertical = 5.dp),
                                            style = typo().bodyMedium,
                                        )
                                        Text(
                                            text = downloadProgress.errorMessage,
                                            modifier = Modifier.padding(bottom = 5.dp),
                                            maxLines = 2,
                                            style = typo().bodyMedium,
                                        )
                                    }
                                } else if (it.isDone) {
                                    Text(
                                        text =
                                            stringResource(Res.string.downloaded) +
                                                stringResource(Res.string.to_download_folder)
                                                    .replace("\"", ""),
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        style = typo().bodyMedium,
                                    )
                                } else {
                                    Column {
                                        if (it.audioDownloadProgress != 0f) {
                                            Text(
                                                text =
                                                    stringResource(
                                                        Res.string.downloading_audio,
                                                        (downloadProgress.audioDownloadProgress * 100).toString() + "%",
                                                    ),
                                                modifier = Modifier.padding(vertical = 5.dp),
                                                style = typo().bodyMedium,
                                            )
                                        }
                                        if (it.videoDownloadProgress != 0f) {
                                            Text(
                                                text =
                                                    stringResource(
                                                        Res.string.downloading_video,
                                                        (downloadProgress.videoDownloadProgress * 100).toString() + "%",
                                                    ),
                                                modifier = Modifier.padding(vertical = 5.dp),
                                                style = typo().bodyMedium,
                                            )
                                        }
                                        if (downloadProgress.downloadSpeed != 0) {
                                            Text(
                                                text =
                                                    stringResource(
                                                        Res.string.download_speed,
                                                        downloadProgress.downloadSpeed.toString() + " kb/s",
                                                    ),
                                                modifier = Modifier.padding(vertical = 5.dp),
                                                style = typo().bodyMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Crossfade(downloadProgress) {
                            if (it.isError) {
                                Column {
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(onClick = {
                                        sharedViewModel.downloadFileDone()
                                    }) { Text(stringResource(Res.string.ok)) }
                                }
                            }
                            if (it.isDone) {
                                Column {
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(onClick = {
                                        sharedViewModel.downloadFileDone()
                                    }) { Text(stringResource(Res.string.ok)) }
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            shape = RectangleShape,
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(
                modifier =
                    Modifier
                        .verticalScroll(scrollState)
                        .padding(
                            top =
                                with(localDensity) {
                                    windowInsets.getTop(localDensity).toDp()
                                },
                        ),
            ) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    colors =
                        TopAppBarDefaults.topAppBarColors().copy(
                            containerColor = Color.Transparent,
                        ),
                    title = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = stringResource(Res.string.now_playing_upper),
                                style = typo().bodyMedium,
                                color = rememberSurfaceDarkColors().content,
                            )
                            Text(
                                text = screenDataState.nowPlayingTitle,
                                style = typo().labelMedium,
                                color = rememberSurfaceDarkColors().content,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(align = Alignment.CenterVertically)
                                        .basicMarquee(
                                            iterations = Int.MAX_VALUE,
                                            animationMode = MarqueeAnimationMode.Immediately,
                                        ).focusable(),
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                sheetState.hide()
                                onDismiss()
                            }
                        }) {
                            Icon(
                                imageVector = SimpIcons.KeyboardArrowDown,
                                contentDescription = "",
                                tint = rememberSurfaceDarkColors().content,
                            )
                        }
                    },
                    actions = {
                        Box(
                            modifier = Modifier.size(48.dp),
                        )
                    },
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.title),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = screenDataState.nowPlayingTitle,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .padding(horizontal = 10.dp)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.artists),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = screenDataState.artistName,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.album),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = songEntity?.albumName ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                // 网易歌:来源链接是 music.163.com(YT 链接对数字 ID 无效);播放量/赞踩换
                // 红心总数+评论数(热评内容从播放页详情卡进入评论列表看)。
                // 网易 MV 同走本分支:互动数据换 MV 详情(播放/赞/收藏),链接指 MV 页
                val isNeteaseMv = currentMediaId?.startsWith(NETEASE_MV_MEDIA_ID_PREFIX) == true
                val isNeteaseSong = songEntity?.videoId?.toLongOrNull() != null || isNeteaseMv
                // 标签(itag)是 YouTube 流格式编号,网易取流无此概念(占位 0),隐藏
                if (!isNeteaseSong) {
                    Text(
                        text = stringResource(Res.string.itag),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        style = typo().labelMedium,
                        color = rememberSurfaceDarkColors().content,
                    )
                    Text(
                        text = format?.itag?.toString() ?: stringResource(Res.string.unknown),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(align = Alignment.CenterVertically)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    animationMode = MarqueeAnimationMode.Immediately,
                                ).focusable()
                                .padding(horizontal = 10.dp),
                        style = typo().bodyMedium,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = stringResource(Res.string.mime_type),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.mimeType ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.codec),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.codecs ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.bitrate),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.bitrate?.toString() ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.bpm),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.bpm?.toString() ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.key),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.musicKey ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.scale),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.keyScale ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = stringResource(Res.string.extract_source),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = extractSource ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )

                val neteaseMeta = screenDataState.neteaseSongData
                val mvMeta = screenDataState.neteaseMvData
                if (isNeteaseMv && mvMeta != null) {
                    // MV 信息卡与歌曲共用字段布局；MV 没有专辑/踩数，只展示其真实字段。
                    mvMeta.artists.takeIf { it.isNotEmpty() }?.let { artists ->
                        Text(
                            text = stringResource(Res.string.artists),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = typo().labelMedium,
                            color = rememberSurfaceDarkColors().content,
                        )
                        Text(
                            text = artists.joinToString("、") { it.second },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            style = typo().bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    mvMeta.publishTimeStr?.takeIf { it.isNotBlank() }?.let { published ->
                        Text(
                            text = stringResource(Res.string.published_at, published),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = typo().labelMedium,
                            color = rememberSurfaceDarkColors().content,
                        )
                    }
                    mvMeta.playCount?.let { playCount ->
                        Text(
                            text = stringResource(Res.string.plays),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = typo().labelMedium,
                            color = rememberSurfaceDarkColors().content,
                        )
                        Text(
                            text = formatCompactCount(playCount),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            style = typo().bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    mvMeta.likeCount?.let { likeCount ->
                        Text(
                            text = stringResource(Res.string.like),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = typo().labelMedium,
                            color = rememberSurfaceDarkColors().content,
                        )
                        Text(
                            text = formatCompactCount(likeCount),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            style = typo().bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    mvMeta.subCount?.let { subCount ->
                        Text(
                            text = stringResource(Res.string.mv),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = typo().labelMedium,
                            color = rememberSurfaceDarkColors().content,
                        )
                        Text(
                            text = stringResource(Res.string.subscribed_count, formatCompactCount(subCount)),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            style = typo().bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    val mvDesc = mvMeta.description?.takeIf { it.isNotBlank() } ?: mvMeta.briefDesc?.takeIf { it.isNotBlank() }
                    if (mvDesc != null) {
                        Text(
                            text = stringResource(Res.string.description),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = typo().labelMedium,
                            color = rememberSurfaceDarkColors().content,
                        )
                        Text(
                            text = mvDesc,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            style = typo().bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else if (isNeteaseSong && neteaseMeta != null) {
                    (if (programId != null) podcastLikeCount else neteaseMeta.likeCount)?.let { likeCount ->
                        Text(
                            text = stringResource(Res.string.like),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = typo().labelMedium,
                            color = rememberSurfaceDarkColors().content,
                        )
                        Text(
                            text = formatCompactCount(likeCount),
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(align = Alignment.CenterVertically)
                                    .padding(horizontal = 10.dp),
                            style = typo().bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    val albumDesc = neteaseMeta.albumDescription
                    if (!albumDesc.isNullOrBlank()) {
                        Text(
                            text = stringResource(Res.string.description),
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = typo().labelMedium,
                            color = rememberSurfaceDarkColors().content,
                        )
                        Text(
                            text = albumDesc,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(align = Alignment.CenterVertically)
                                    .padding(horizontal = 10.dp),
                            style = typo().bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(Res.string.plays),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        style = typo().labelMedium,
                        color = rememberSurfaceDarkColors().content,
                    )
                    Text(
                        text = screenDataState.songInfoData?.viewCount?.let { formatCompactCount(it) } ?: stringResource(Res.string.unknown),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(align = Alignment.CenterVertically)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    animationMode = MarqueeAnimationMode.Immediately,
                                ).focusable()
                                .padding(horizontal = 10.dp),
                        style = typo().bodyMedium,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(Res.string.like),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        style = typo().labelMedium,
                        color = rememberSurfaceDarkColors().content,
                    )
                    Text(
                        text =
                            stringResource(
                                Res.string.like_and_dislike,
                                formatCompactCount(screenDataState.songInfoData?.like ?: 0),
                                formatCompactCount(screenDataState.songInfoData?.dislike ?: 0),
                            ),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(align = Alignment.CenterVertically)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    animationMode = MarqueeAnimationMode.Immediately,
                                ).focusable()
                                .padding(horizontal = 10.dp),
                        style = typo().bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(Res.string.description),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        style = typo().labelMedium,
                        color = rememberSurfaceDarkColors().content,
                    )
                    Text(
                        text = screenDataState.songInfoData?.description ?: stringResource(Res.string.no_description),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(align = Alignment.CenterVertically)
                                .padding(horizontal = 10.dp),
                        style = typo().bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
                val sourceUrl =
                    if (isNeteaseMv) {
                        "https://music.163.com/mv?id=${currentMediaId?.removePrefix(NETEASE_MV_MEDIA_ID_PREFIX)}"
                    } else if (isNeteaseSong) {
                        "https://music.163.com/song?id=${songEntity?.videoId}"
                    } else {
                        "https://music.youtube.com/watch?v=${songEntity?.videoId}"
                    }
                Text(
                    text =
                        stringResource(
                            if (isNeteaseSong) Res.string.netease_url else Res.string.youtube_url,
                        ),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text =
                        buildAnnotatedString {
                            withLink(
                                LinkAnnotation.Url(
                                    sourceUrl,
                                    TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline)),
                                ),
                            ) {
                                append(sourceUrl)
                            }
                        },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable(),
                    style = typo().bodyMedium,
                    textAlign = TextAlign.Center,
                )
                // "下载到设备"按钮已移除(2026-10 定稿):音频侧由三点菜单"下载"(文件式,落
                // Music/DuoMusic 带 tag)承接,视频侧由三点菜单"下载视频"(merge mp4 落
                // Movies/DuoMusic)承接;旧 downloadFile 导出管线保留在 VM 不删,回滚只需
                // 恢复此按钮。
                Spacer(modifier = Modifier.height(10.dp))

                EndOfModalBottomSheet()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class, ExperimentalCoroutinesApi::class, ExperimentalFoundationApi::class)
@Composable
fun QueueBottomSheet(
    onDismiss: () -> Unit,
    navController: NavController,
    /** Closes whatever screen hosts this sheet, before a row's sheet opens an artist or album page. */
    onNavigateToOtherScreen: () -> Unit,
    sharedViewModel: SharedViewModel = koinInject(),
    musicServiceHandler: MediaPlayerHandler = koinInject<MediaPlayerHandler>(),
    dataStoreManager: DataStoreManager = koinInject(),
) {
    val coroutineScope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    val windowInsets = WindowInsets.systemBars
    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )
    val lazyListState = rememberLazyListState()
    val dragDropState =
        rememberDragDropState(lazyListState) { from, to ->
            coroutineScope.launch {
                musicServiceHandler.swap(from, to)
            }
        }
    var overscrollJob by remember { mutableStateOf<Job?>(null) }
    // The row whose ⋯ was tapped, as its queue position and the track that was there.
    var moreFor by remember { mutableStateOf<Pair<Int, Track>?>(null) }
    val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val songEntity by sharedViewModel.nowPlayingState.map { it?.songEntity }.collectAsState(null)
    val queueData by musicServiceHandler.queueData.collectAsStateWithLifecycle()
    val queue by remember {
        derivedStateOf {
            queueData?.data?.listTracks ?: emptyList()
        }
    }
    val loadMoreState by remember {
        derivedStateOf {
            queueData?.queueState ?: QueueData.StateSource.STATE_CREATED
        }
    }
    val endlessQueueEnable by dataStoreManager.endlessQueue.map { it == DataStoreManager.TRUE }.collectAsState(false)
    // 原生电台形态(YT 电台/FM/网易单曲·艺人电台,且非普通队列转换来的):语义即无尽,
    // 开关锁定为开(点击按队列类型提示"XX不能关闭无尽队列");普通歌单/专辑被无尽钩子
    // 转成电台的(radioConvertedFromQueue)不锁——那种电台身份是开关赋予的,关=裁回原队列。
    val radioLockKind = queueData?.data?.endlessRadioLockKind
    val isRadioQueue = radioLockKind != null

    // 播客队列(剧集播完即止):无尽开关整行隐藏。
    // 判定只认前缀(QueueData.isNeteasePodcastQueue,CR-22)——队列身份三键持久化后
    // 恢复路径同样带前缀;旧"全数字+单一 album.id"指纹与普通网易专辑整队同形,会误伤歌曲队列
    val isPodcastQueue = queueData?.data?.isNeteasePodcastQueue == true

    // Where the playing track sits in `queue` — same derivation the NowPlaying artwork pager
    // uses (deriveOrderIndex): trust the player's own index when it points at the track
    // nowPlayingState says is playing, else fall back to that track's last position in the
    // queue. Both inputs are collected state, so the header counter and the locate button
    // track song changes while the sheet is open.
    val nowPlayingVideoId = songEntity?.videoId
    val currentQueueIndex by remember(queue, nowPlayingVideoId) {
        derivedStateOf {
            deriveOrderIndex(
                queue = queue,
                nowPlayingVideoId = nowPlayingVideoId,
                playerOrderIndex = musicServiceHandler.currentOrderIndex(),
            )
        }
    }

    val shouldLoadMore =
        remember {
            derivedStateOf {
                val layoutInfo = lazyListState.layoutInfo
                // 布局未就绪/滚动中的瞬时空列表不算"到底":这里曾返回 true,快速甩动队列时
                // 空布局伪触发 loadMore,把才滑到中段的歌单队列提前转成无尽电台
                val lastVisibleItem =
                    layoutInfo.visibleItemsInfo.lastOrNull()
                        ?: return@derivedStateOf false

                lastVisibleItem.index >= layoutInfo.totalItemsCount - 3 && layoutInfo.totalItemsCount > 0
            }
        }

    // 一次到尾只拉一批(用户口径"有下拉动作时追加几首"):布尔边沿=到达尾部,触发一次;
    // 边沿若落在批次 INITIALIZING 窗口里,等就绪补射一次(pending)防丢触发。
    // 不做落批链式追加——曾按总条数边沿续射,一次下拉能连灌几十首、指示器连转多圈。
    // 两路开火共享 2s 抑制窗:同一次手势里"到尾边沿"+"手势停止兜底"只算一次。
    var lastLoadMoreAt by remember { mutableStateOf(0L) }
    // 键里带 endlessQueueEnable:开关翻转(尤其关→开)重启本协程,prevMore 归零=重新武装
    // 边沿。否则弹窗打开时(开关还是关的)近尾边沿已白白消费一次,之后布尔恒 true 不再有
    // 新边沿,而满屏小队列的"下拉"是 overscroll 不产生滚动事件——开关怎么开都不会追加。
    LaunchedEffect(shouldLoadMore, endlessQueueEnable) {
        var prevMore = false
        var pending = false
        snapshotFlow { shouldLoadMore.value to loadMoreState }
            .collect { (more, state) ->
                when {
                    more && !prevMore -> {
                        if (state == QueueData.StateSource.STATE_INITIALIZED) {
                            lastLoadMoreAt = System.currentTimeMillis()
                            musicServiceHandler.loadMore()
                        } else {
                            pending = true
                        }
                    }

                    more && pending && state == QueueData.StateSource.STATE_INITIALIZED -> {
                        pending = false
                        lastLoadMoreAt = System.currentTimeMillis()
                        musicServiceHandler.loadMore()
                    }
                }
                if (!more) pending = false
                prevMore = more
            }
    }

    // 手势兜底:批次太小(≤2 首)时追加后"近尾"布尔可能一直为 true,没有边沿可用;
    // 一次滚动手势完全停止后复核一次。drop(1) 跳过初始未滚动的发射(否则弹窗一开就
    // 多打一枪,单曲队列曾一次追加两批),抑制窗内不重复开火。
    LaunchedEffect(Unit) {
        snapshotFlow { lazyListState.isScrollInProgress }
            .distinctUntilChanged()
            .drop(1)
            .collectLatest { scrolling ->
                if (!scrolling) {
                    delay(250)
                    if (!lazyListState.isScrollInProgress &&
                        shouldLoadMore.value &&
                        loadMoreState == QueueData.StateSource.STATE_INITIALIZED &&
                        System.currentTimeMillis() - lastLoadMoreAt > 2_000
                    ) {
                        lastLoadMoreAt = System.currentTimeMillis()
                        musicServiceHandler.loadMore()
                    }
                }
            }
    }

    DisposableEffect(Unit) {
        val currentSongIndex = musicServiceHandler.currentOrderIndex().takeIf { i -> i > -1 } ?: 0
        Logger.d("QueueBottomSheet", "currentSongIndex: $currentSongIndex")
        coroutineScope.launch {
            lazyListState.requestScrollToItem(currentSongIndex)
        }
        onDispose { }
    }

    val showQueueItemBottomSheet: (Int) -> Unit = { index ->
        moreFor = queue.getOrNull(index)?.let { index to it }
    }

    // Composed before the queue's own sheet but entered later, on a tap, so it attaches on top.
    moreFor?.let { (index, track) ->
        NowPlayingBottomSheet(
            onDismiss = { moreFor = null },
            navController = navController,
            song = track.toSongEntity(),
            queuePosition =
                QueuePosition(
                    index,
                    track.videoId,
                    queue.getOrNull(index - 1)?.videoId,
                    queue.getOrNull(index + 1)?.videoId,
                ),
            // 云盘歌的队列行身份(与播放页口径一致):云盘哨兵队列 + 行挂载标记非空,
            // 或旧快照(非标记纪元)且行 id 在恢复注册表。纪元队列里无标记的行=后来
            // 插入的普通歌,按普通歌对待。只给曲库门控信号(电台/相似/分享/私人文件
            // 写入口),不给 onDeleteFromCloudDisk——队列 sheet 无页面出处证明,不可逆
            // 删除维持播放页/云盘页专属。
            isCloudDiskSong = queueRowIsCloudDisk(queueData, track),
            onNavigateToOtherScreen = onNavigateToOtherScreen,
        )
    }

    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        containerColor = rememberSurfaceDarkColors().container,
        contentColor = Color.Transparent,
        dragHandle = {},
        scrimColor = Color.Black.copy(alpha = .5f),
        sheetState = sheetState,
        // sheet=独立窗口,根点击观察器看不到——这里挂同款旁观观察器(队列面板)
        modifier = Modifier.fillMaxHeight().hapticTapFeedback(),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        shape = RectangleShape,
    ) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            shape = RectangleShape,
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(
                modifier =
                    Modifier.padding(
                        top =
                            with(localDensity) {
                                windowInsets.getTop(localDensity).toDp()
                            },
                    ),
            ) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    colors =
                        TopAppBarDefaults.topAppBarColors().copy(
                            containerColor = Color.Transparent,
                        ),
                    title = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = stringResource(Res.string.now_playing_upper),
                                style = typo().bodyMedium,
                                color = rememberSurfaceDarkColors().content,
                            )
                            Text(
                                text = screenDataState.playlistName,
                                style = typo().labelMedium,
                                color = rememberSurfaceDarkColors().content,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(align = Alignment.CenterVertically)
                                        .basicMarquee(
                                            iterations = Int.MAX_VALUE,
                                            animationMode = MarqueeAnimationMode.Immediately,
                                        ).focusable(),
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                sheetState.hide()
                                onDismiss()
                            }
                        }) {
                            Icon(
                                imageVector = SimpIcons.KeyboardArrowDown,
                                contentDescription = "",
                                tint = rememberSurfaceDarkColors().content,
                            )
                        }
                    },
                    actions = {
                        Box(
                            modifier = Modifier.size(32.dp),
                        )
                    },
                )

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(Res.string.now_playing),
                    style = typo().titleMedium,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                SongFullWidthItems(
                    songEntity = songEntity,
                    isPlaying = false,
                    onAddToQueue = null,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(start = 20.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.queue),
                            style = typo().titleMedium,
                        )
                        if (queue.isNotEmpty()) {
                            Text(
                                text = "${currentQueueIndex + 1}/${queue.size}",
                                style = typo().bodySmall,
                                modifier = Modifier.padding(start = 6.dp),
                            )
                        }
                    }
                    if (!isPodcastQueue) Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(Res.string.endless_queue),
                            style = typo().bodySmall,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        Switch(
                            checked = isRadioQueue || endlessQueueEnable,
                            onCheckedChange = { checked ->
                                if (isRadioQueue) {
                                    showToast(
                                        runBlocking {
                                            getString(
                                                when (radioLockKind) {
                                                    EndlessRadioLockKind.HEART_RADIO -> Res.string.endless_queue_heart_radio_locked
                                                    EndlessRadioLockKind.ARTIST_RADIO -> Res.string.endless_queue_artist_radio_locked
                                                    EndlessRadioLockKind.FM -> Res.string.endless_queue_fm_locked
                                                    else -> Res.string.endless_queue_radio_locked
                                                },
                                            )
                                        },
                                        ToastGravity.Bottom,
                                    )
                                } else {
                                    // 关开关=裁掉电台追加的歌、恢复原队列(对齐 YTM autoplay)
                                    if (!checked) musicServiceHandler.restoreOriginalQueueAfterEndless()
                                    coroutineScope.launch {
                                        dataStoreManager.setEndlessQueue(checked)
                                    }
                                }
                            },
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                // Box (not a bare LazyColumn) so the locate button can float over the list at
                // BottomEnd, and weight(1f) so the list receives the sheet's remaining height as
                // a BOUNDED constraint — a plain Column child gets an unbounded one, which makes
                // the lazy list size to its whole content instead of virtualizing.
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                ) {
                    // Keyed by the track, NOT by its position: a radio queue drops played
                    // tracks off the front, and a position-based key changes for every row
                    // when that happens, so the list loses its scroll anchor and jumps under
                    // the user. The occurrence number keeps the key unique when a radio
                    // repeats a song. (upstream 11f76c07; replaces our i.toString()+videoId)
                    val queueRowKeys =
                        remember(queue) {
                            val seen = HashMap<String, Int>(queue.size)
                            queue.map { track ->
                                val occurrence = seen.getOrElse(track.videoId) { 0 }
                                seen[track.videoId] = occurrence + 1
                                "${track.videoId}#$occurrence"
                            }
                        }
                    LazyColumn(
                        horizontalAlignment = Alignment.Start,
                        state = lazyListState,
                        modifier =
                            Modifier
                                .pointerInput(Unit) {
                                    detectDragGesturesAfterLongPress(
                                        onDrag = { change, offset ->
                                            Logger.d("QueueBottomSheet", "onDrag $offset")
                                            change.consume()
                                            dragDropState.onDrag(offset = offset)

                                            if (overscrollJob?.isActive == true) {
                                                return@detectDragGesturesAfterLongPress
                                            }

                                            dragDropState
                                                .checkForOverScroll()
                                                .takeIf { it != 0f }
                                                ?.let {
                                                    overscrollJob =
                                                        coroutineScope.launch {
                                                            dragDropState.state.animateScrollBy(
                                                                it * 1.3f,
                                                                tween(easing = FastOutLinearInEasing),
                                                            )
                                                        }
                                                }
                                                ?: run { overscrollJob?.cancel() }
                                        },
                                        onDragStart = { offset ->
                                            Logger.d("QueueBottomSheet", "onDragStart $offset")
                                            dragDropState.onDragStart(offset)
                                        },
                                        onDragEnd = {
                                            Logger.d("QueueBottomSheet", "onDragEnd")
                                            dragDropState.onDragInterrupted(true)
                                            overscrollJob?.cancel()
                                        },
                                        onDragCancel = {
                                            Logger.d("QueueBottomSheet", "onDragCancel")
                                            dragDropState.onDragInterrupted()
                                            overscrollJob?.cancel()
                                        },
                                    )
                                },
                    ) {
                        itemsIndexed(
                            queue,
                            key = { i, t -> queueRowKeys.getOrElse(i) { t.videoId } },
                        ) { index, track ->
                            if (index != -1) {
                                DraggableItem(
                                    dragDropState = dragDropState,
                                    index = index,
                                    modifier = Modifier,
                                ) { _ ->
                                    SongFullWidthItems(
                                        track = track,
                                        // 按 index 而非 videoId 匹配(2026-10-08):队列允许
                                        // 重复条目(如整队播放后再"添加到队列"同一首),
                                        // videoId 匹配会把所有同名行一起点亮成"播放中"
                                        isPlaying = index == currentQueueIndex,
                                        modifier =
                                            Modifier
                                                .fillMaxWidth(),
                                        onClickListener = { videoId ->
                                            if (videoId == track.videoId) {
                                                musicServiceHandler.playMediaItemInMediaSource(index)
                                            }
                                        },
                                        onMoreClickListener = {
                                            showQueueItemBottomSheet(index)
                                        },
                                        onAddToQueue = {
                                            sharedViewModel.addListToQueue(
                                                arrayListOf(track),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                        item {
                            if (loadMoreState == QueueData.StateSource.STATE_INITIALIZING) {
                                CenterLoadingBox(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .height(80.dp),
                                )
                            }
                        }
                        item {
                            // sheet 已自行处理 insets 且下方另有浮动按钮区预留,
                            // scaffold 底栏高度不该在 sheet 内再垫一次(页尾审计 2026-09-28)
                            EndOfPage(includeBottomBarPadding = false)
                        }
                    }
                    if (queue.isNotEmpty()) {
                        // Two song rows above the sheet bottom (row ≈ 50dp) so it floats over
                        // the list instead of hugging the gesture bar; translucent container so
                        // the rows it covers stay readable through it.
                        val surfaceColors = rememberSurfaceDarkColors()
                        SmallFloatingActionButton(
                            onClick = {
                                if (currentQueueIndex in queue.indices) {
                                    coroutineScope.launch {
                                        lazyListState.animateScrollToItem(currentQueueIndex)
                                    }
                                }
                            },
                            containerColor = surfaceColors.handle.copy(alpha = 0.75f),
                            contentColor = surfaceColors.content,
                            modifier =
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 16.dp, bottom = 116.dp),
                        ) {
                            Icon(
                                imageVector = SimpIcons.MyLocation,
                                contentDescription = stringResource(Res.string.now_playing),
                            )
                        }
                    }
                    VerticalScrollBar(
                        scrollState = lazyListState,
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }
        }
    }
}

/** A queue row a song sheet was opened from: its position, and the track that sat there then. */
data class QueuePosition(
    val index: Int,
    val videoId: String,
    // 打开菜单那一刻的邻居指纹:电台队列里同一首歌会出现多次,index+videoId 分不清
    // 是哪一次出现;前后行的 id 通常能。边缘行取 null,与"没有前/后行"互相匹配。
    val previousId: String? = null,
    val nextId: String? = null,
)

/**
 * 云盘歌的队列行身份(与播放页当前曲口径一致):云盘哨兵队列 + 行挂载标记非空,或
 * 旧快照(非标记纪元)且行 id 在恢复注册表。纪元队列里无标记的行=后来插入的普通歌,
 * 按普通歌对待。只承载"是云盘歌"的门控信号(电台/相似/分享/私人文件写入口);
 * 不可逆删除(onDeleteFromCloudDisk)仍属播放页/云盘页——队列菜单无页面出处证明。
 * 队列弹窗与播放页内嵌队列两个入口共用,别再各写一份口径。
 */
internal fun queueRowIsCloudDisk(
    queueData: QueueData?,
    track: Track,
): Boolean {
    val data = queueData?.data ?: return false
    if (data.playlistId != NETEASE_CLOUD_DISK_PLAYLIST_ID) return false
    return track.neteaseCloudDiskMounted != null ||
        (data.cloudDiskFlagEra != true && track.videoId in data.cloudDiskRestoredOriginalIds)
}

/**
 * The rows only a queue track has: move it up, down or to play next, or take it out of the queue.
 *
 * They act by POSITION, and a radio trims its played history off the front while the sheet can be
 * open, which moves every row. If the track is no longer at its position they do nothing rather
 * than move or delete whatever slid into its place.
 */
@Composable
private fun QueueItemActions(
    position: QueuePosition,
    onDone: () -> Unit,
    musicServiceHandler: MediaPlayerHandler = koinInject<MediaPlayerHandler>(),
) {
    val coroutineScope = rememberCoroutineScope()
    val index = position.index
    val queueSize =
        musicServiceHandler.queueData.value
            ?.data
            ?.listTracks
            ?.size ?: 0
    val current = musicServiceHandler.currentOrderIndex()
    val act: (suspend () -> Unit) -> Unit = { action ->
        // Re-checked INSIDE the coroutine, at execution time: a radio trim or a queue swap can
        // land between the tap and the launch, and the stale index would then move or delete
        // whatever slid into that slot. Checking before the launch only narrowed the window.
        coroutineScope.launch {
            val tracks = musicServiceHandler.queueData.value?.data?.listTracks
            // 邻居指纹一起核对:换队后"同位置同 id"但前后行不同=不是打开菜单时那一行
            val stillThere =
                tracks != null &&
                    tracks.getOrNull(index)?.videoId == position.videoId &&
                    tracks.getOrNull(index - 1)?.videoId == position.previousId &&
                    tracks.getOrNull(index + 1)?.videoId == position.nextId
            if (stillThere) action()
            onDone()
        }
    }
    if (index > 0) {
        ActionButton(icon = SimpIcons.KeyboardDoubleArrowUp, text = Res.string.move_up) {
            act { musicServiceHandler.moveItemUp(index) }
        }
    }
    if (index < queueSize - 1) {
        ActionButton(icon = SimpIcons.KeyboardDoubleArrowDown, text = Res.string.move_down) {
            act { musicServiceHandler.moveItemDown(index) }
        }
    }
    // Hidden on the playing track and on the one already next: there is nowhere to move them.
    if (current >= 0 && index != current && index != current + 1) {
        ActionButton(icon = SimpIcons.SkipNext, text = Res.string.move_to_play_next) {
            act { musicServiceHandler.moveItemToPlayNext(index) }
        }
    }
    ActionButton(icon = SimpIcons.Delete, text = Res.string.delete_from_queue) {
        act { musicServiceHandler.removeMediaItem(index) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NowPlayingBottomSheet(
    onDismiss: () -> Unit,
    navController: NavController,
    song: SongEntity?,
    viewModel: NowPlayingBottomSheetViewModel = koinViewModel(),
    setSleepTimerEnable: Boolean = false,
    changeMainLyricsProviderEnable: Boolean = false,
    onNavigateToOtherScreen: () -> Unit = {},
    onDelete: (() -> Unit)? = null,
    onLibraryDelete: (() -> Unit)? = null,
    // 歌单页内打开且该歌单可移除歌曲(网易自建歌单)时传入;播放页等其它场景不传不显示
    onRemoveFromPlaylist: (() -> Unit)? = null,
    // 网易自建歌单内传入:置顶该歌(轻量排序,manipulate op=update 提交新序全量)
    onPinToTop: (() -> Unit)? = null,
    // 云盘页单曲菜单传入:从云盘删除(不可逆,调用方负责确认弹窗);其它场景不传不显示。
    // 播放页的旧队列快照(升级前保存,无挂载标记)不传删除(身份未确认不可逆操作
    // 隐藏)——但当前曲仍是云盘歌,曲库门控必须照常生效,所以另有 isCloudDiskSong
    // 独立承载"是云盘歌"信号,两者不再互为代理
    onDeleteFromCloudDisk: (() -> Unit)? = null,
    // 播放页传入:当前曲确属云盘(新队列=挂载标记非空;旧快照=队列里没有任何标记,
    // 整队列按云盘歌对待;标记纪元队列里无标记的行=后来插入的普通歌,传 false)。
    // 云盘页/队列页等列表菜单不传(默认 false,列表行自身就是云盘数据源)
    isCloudDiskSong: Boolean = false,
    // 云盘歌曲信息纠正(匹配/解除关联)落定回调(true=写成功;组件内部已完成 toast
    // 与确认弹窗):云盘页用它原地刷新列表+发库页回写事件,播放页只发库页事件。
    // 两种操作服务端都会把条目 id 换掉,页面必须整页重拉(见 CloudDiskMatchDialog
    // 注释),所以回调只给"成功与否",不带可原地 patch 的信息
    onCloudDiskSongInfoChanged: ((Boolean) -> Unit)? = null,
    // 需要让宿主页面立即响应点赞状态变化时传入(例如红心歌单取消红心后剔除歌曲)
    onLikeChanged: ((Boolean) -> Unit)? = null,
    /** Set when opened from the "Cached" list: adds a row that drops the song from the player cache. */
    onRemoveFromCache: (() -> Unit)? = null,
    /** Set while the song playing has no lyrics: adds Add lyrics under Main Lyrics Provider. */
    onAddLyrics: (() -> Unit)? = null,
    /**
     * The now-playing track's YouTube dislike state, set only by the Now Playing screen (where the
     * rating is fetched) and only while signed in to YouTube; null hides the Dislike action.
     */
    youTubeDislike: YouTubeDislikeState? = null,
    /** Called with the videoId of the track this sheet shows. */
    onYouTubeDislike: (videoId: String) -> Unit = {},
    /** Set when opened from a queue row: adds that row's move and delete actions at the top. */
    /** Set when opened from a queue row: adds that row's move and delete actions at the top. */
    queuePosition: QueuePosition? = null,
    dataStoreManager: DataStoreManager = koinInject<DataStoreManager>(),
    onDeleteLyrics: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // 播客队列(节目是"剧集"):艺人/专辑/电台/相似等歌曲向条目整组隐藏。
    // 判定只认前缀(QueueData.isNeteasePodcastQueue,CR-22)——队列身份三键持久化后
    // 恢复路径同样带前缀;旧"全数字+单一 album.id"指纹与普通网易专辑整队同形,
    // 会让专辑队列的歌曲菜单条目整组消失,故弃用形状猜测
    val isPodcastQueue =
        koinInject<com.maxrave.domain.mediaservice.handler.MediaPlayerHandler>()
            .queueData.value?.data?.isNeteasePodcastQueue == true
    // 点赞/添加到歌单按源登录置灰:cloudLiked 为 null = 未登录(或云端态未知)
    val cloudLikedForGate by viewModel.cloudLiked.collectAsStateWithLifecycle()
    val programLikePending by viewModel.programLikePending.collectAsStateWithLifecycle()
    val neteaseLoggedIn by koinInject<com.maxrave.simpmusic.viewModel.SharedViewModel>()
        .neteaseLoggedIn.collectAsStateWithLifecycle()
    // 云盘歌曲信息纠正的执行/toast 走 SharedViewModel(与删除云盘曲同款)
    val cloudInfoSharedViewModel = koinInject<com.maxrave.simpmusic.viewModel.SharedViewModel>()
    // "下载视频"行的下载中态(DownloadManager 视频条目在途实时流)
    val videoDownloading by viewModel.videoDownloading.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }

    var addToAPlaylist by remember { mutableStateOf(false) }
    var artist by remember { mutableStateOf(false) }
    var mainLyricsProvider by remember { mutableStateOf(false) }
    var sleepTimer by remember { mutableStateOf(false) }
    var sleepTimerWarning by remember { mutableStateOf(false) }
    // The delete the row was tapped for, kept while its confirm is open: it names the lyrics shown then.
    var pendingDeleteLyrics by remember { mutableStateOf<(() -> Unit)?>(null) }
    var isBottomSheetVisible by rememberSaveable { mutableStateOf(false) }
    var changePlaybackSpeedPitch by remember { mutableStateOf(false) }
    var showCancelDownloadDialog by remember { mutableStateOf(false) }
    var showRemoveDownloadDialog by remember { mutableStateOf(false) }
    var showDeleteDownloadDialog by remember { mutableStateOf(false) }
    // 视频行专属:在途取消(只撤视频条目)/已下载重下(覆盖)/已落文件删除,与音频行的弹窗同文案不同事件
    var showCancelVideoDownloadDialog by remember { mutableStateOf(false) }
    var showRedownloadVideoDialog by remember { mutableStateOf(false) }
    var showDeleteVideoDialog by remember { mutableStateOf(false) }
    // 云盘歌曲信息纠正(2026-10-11):匹配=搜索曲库目标绑定;解除=清掉关联让服务端
    // 重新指纹识别。见菜单行注释
    var cloudMatchDialog by remember { mutableStateOf(false) }
    var showCloudUnlinkDialog by remember { mutableStateOf(false) }
    val crossfadeEnabled by dataStoreManager.crossfadeEnabled.collectAsState(DataStoreManager.FALSE)

    LaunchedEffect(uiState) {
        if (uiState.songUIState.videoId.isNotEmpty() && !isBottomSheetVisible) {
            isBottomSheetVisible = true
        }
    }

    LaunchedEffect(key1 = song) {
        viewModel.setSongEntity(song)
    }

    LaunchedEffect(uiState.mvPlaybackStarted) {
        if (uiState.mvPlaybackStarted) hideModalBottomSheet()
    }

    uiState.mvCandidates?.let { candidates ->
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.DismissMvCandidates) },
            title = { Text(stringResource(Res.string.watch_mv), style = typo().labelSmall) },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    candidates.forEach { candidate ->
                        TextButton(
                            onClick = { viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.PlayYouTubeMv(candidate)) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(candidate.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOfNotNull(candidate.artists?.firstOrNull()?.name, candidate.duration)
                                        .filter { it.isNotBlank() }.joinToString(" · "),
                                    style = typo().bodyMedium,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.DismissMvCandidates) }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    if (changePlaybackSpeedPitch) {
        val playbackSpeed by dataStoreManager.playbackSpeed.collectAsState(1f)
        val pitch by dataStoreManager.pitch.collectAsState(0)
        PlaybackSpeedPitchBottomSheet(
            onDismiss = { changePlaybackSpeedPitch = false },
            playbackSpeed = playbackSpeed,
            pitch = pitch,
        ) { speed, p ->
            viewModel.onUIEvent(
                NowPlayingBottomSheetUIEvent.ChangePlaybackSpeedPitch(
                    speed = speed,
                    pitch = p,
                ),
            )
        }
    }

    // 云盘歌曲匹配(搜索目标→确认→提交;居中 AlertDialog,输入法弹窗问题的通用解)
    if (cloudMatchDialog) {
        CloudDiskMatchDialog(
            videoId = uiState.songUIState.videoId,
            initialQuery = uiState.songUIState.title,
            onDismiss = { cloudMatchDialog = false },
            // 成功才收弹窗+菜单并通知调用方刷新(失败留在弹窗里可重选目标)
            onMatched = { ok ->
                cloudMatchDialog = false
                hideModalBottomSheet()
                onCloudDiskSongInfoChanged?.invoke(ok)
            },
        )
    }
    // 解除歌曲信息关联确认(与删除云盘曲同款形态)
    if (showCloudUnlinkDialog) {
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { showCloudUnlinkDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCloudUnlinkDialog = false
                        hideModalBottomSheet()
                        cloudInfoSharedViewModel.unlinkCloudDiskSong(uiState.songUIState.videoId) { ok ->
                            onCloudDiskSongInfoChanged?.invoke(ok)
                        }
                    },
                ) {
                    Text(text = stringResource(Res.string.cloud_unlink_action), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCloudUnlinkDialog = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = {
                Text(
                    text = stringResource(Res.string.unlink_cloud_disk_song),
                    style = typo().labelSmall,
                )
            },
            text = {
                Text(
                    text = stringResource(Res.string.cloud_unlink_message),
                    style = typo().bodyMedium,
                )
            },
        )
    }

    if (addToAPlaylist) {
        AddToPlaylistModalBottomSheet(
            isBottomSheetVisible = true,
            listLocalPlaylist = uiState.listLocalPlaylist,
            listYouTubePlaylist = uiState.listYouTubePlaylist,
            listNeteasePlaylist = uiState.listNeteasePlaylist,
            youTubeLoadFailed = uiState.youTubePlaylistsFailed,
            neteaseLoadFailed = uiState.neteasePlaylistsFailed,
            onRetryCloudPlaylists = {
                viewModel.resetPlaylists()
                viewModel.setSongEntity(song)
            },
            onDismiss = { addToAPlaylist = false },
            onClick = {
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToPlaylist(it.id))
            },
            onYTPlaylistClick = {
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToYouTubePlaylist(it.browseId))
            },
            onNeteasePlaylistClick = {
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToNeteasePlaylist(it.browseId))
            },
            // 首帧同步 id(与直开路径同修,beta.12):songUIState 等 LaunchedEffect 才填,
            // 拿它做分区判定首帧会把网易歌判成非网易(tab 锁错+分区隐藏)
            videoId = viewModel.targetVideoIdSync(song).ifEmpty { uiState.songUIState.videoId },
        )
    }
    if (artist) {
        ArtistModalBottomSheet(
            isBottomSheetVisible = true,
            artists = uiState.songUIState.listArtists,
            navController = navController,
            onNavigateToOtherScreen = onNavigateToOtherScreen,
            onDismiss = { artist = false },
        )
    }

    if (sleepTimer) {
        SleepTimerBottomSheet(onDismiss = { sleepTimer = false }) { minutes: Int ->
            if (setSleepTimerEnable) {
                viewModel.onUIEvent(
                    NowPlayingBottomSheetUIEvent.SetSleepTimer(
                        cancel = false,
                        minutes = minutes,
                    ),
                )
            }
        }
    }

    if (sleepTimerWarning) {
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { sleepTimerWarning = false },
            confirmButton = {
                TextButton(onClick = {
                    sleepTimerWarning = false
                    viewModel.onUIEvent(
                        NowPlayingBottomSheetUIEvent.SetSleepTimer(
                            cancel = true,
                        ),
                    )
                }) {
                    Text(text = stringResource(Res.string.yes), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { sleepTimerWarning = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = {
                Text(text = stringResource(Res.string.warning), style = typo().labelSmall)
            },
            text = {
                Text(text = stringResource(Res.string.sleep_timer_warning), style = typo().bodyMedium)
            },
        )
    }

    if (showRemoveDownloadDialog) {
        // 2026-10 文件式下载:确认后的语义从"删除"改为"覆盖重新下载"(删旧文件+重新入队;
        // 旧缓存下载的歌无文件,确认后自然落"直接文件下载"路径)
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { showRemoveDownloadDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    showRemoveDownloadDialog = false
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.Download)
                }) {
                    Text(text = stringResource(Res.string.overwrite_download_title), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDownloadDialog = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = {
                Text(text = stringResource(Res.string.overwrite_download_title), style = typo().labelSmall)
            },
            text = {
                Text(text = stringResource(Res.string.overwrite_download_message), style = typo().bodyMedium)
            },
        )
    }

    if (showDeleteDownloadDialog) {
        // 删除下载确认(独立于"重新下载?"弹窗):真删除——文件+缓存条目全清
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { showDeleteDownloadDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDownloadDialog = false
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.DeleteDownload)
                }) {
                    Text(text = stringResource(Res.string.delete), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDownloadDialog = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = { Text(text = stringResource(Res.string.remove_download_title), style = typo().labelSmall) },
            text = { Text(text = stringResource(Res.string.remove_download_message), style = typo().bodyMedium) },
        )
    }

    if (showCancelDownloadDialog) {
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { showCancelDownloadDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    showCancelDownloadDialog = false
                    // DeleteDownload 而非 Download:两者对在途态的清理代码完全相同
                    // (demote+removeDownload+落 0),但 Download 是三态事件——若用户盯着
                    // 确认框时下载恰好完成,它会落进"已下载→重新下载"分支变成覆盖重下,
                    // 与用户刚确认的"取消/删除"意图相反;DeleteDownload 恒为移除,免竞态。
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.DeleteDownload)
                }) {
                    Text(text = stringResource(Res.string.cancel_download_confirm), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDownloadDialog = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = {
                Text(text = stringResource(Res.string.cancel_download_title), style = typo().labelSmall)
            },
            text = {
                Text(text = stringResource(Res.string.cancel_download_message), style = typo().bodyMedium)
            },
        )
    }

    if (showRedownloadVideoDialog) {
        // 视频重新下载确认;网易 MV 与 YTM 视频各自走原有下载管线。
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { showRedownloadVideoDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    showRedownloadVideoDialog = false
                    viewModel.onUIEvent(
                        if (uiState.songUIState.videoId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX)) {
                            NowPlayingBottomSheetUIEvent.DownloadMv
                        } else {
                            NowPlayingBottomSheetUIEvent.DownloadVideo
                        },
                    )
                }) {
                    Text(text = stringResource(Res.string.overwrite_download_title), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRedownloadVideoDialog = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = {
                Text(text = stringResource(Res.string.overwrite_download_title), style = typo().labelSmall)
            },
            text = {
                Text(text = stringResource(Res.string.overwrite_download_message), style = typo().bodyMedium)
            },
        )
    }

    if (showCancelVideoDownloadDialog) {
        // 视频下载取消确认:只撤视频条目(CancelVideoDownload),音频任务/已落文件不动
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { showCancelVideoDownloadDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    showCancelVideoDownloadDialog = false
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.CancelVideoDownload)
                }) {
                    Text(text = stringResource(Res.string.cancel_download_confirm), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelVideoDownloadDialog = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = {
                Text(text = stringResource(Res.string.cancel_download_title), style = typo().labelSmall)
            },
            text = {
                Text(text = stringResource(Res.string.cancel_download_message), style = typo().bodyMedium)
            },
        )
    }

    if (showDeleteVideoDialog) {
        // 删除已下载视频:只删视频文件/条目,音频不受影响(视频歌本就不产音频)
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { showDeleteVideoDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteVideoDialog = false
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.DeleteVideoDownload)
                }) {
                    Text(text = stringResource(Res.string.delete), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteVideoDialog = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = { Text(text = stringResource(Res.string.delete_video_title), style = typo().labelSmall) },
            text = { Text(text = stringResource(Res.string.delete_video_message), style = typo().bodyMedium) },
        )
    }

    if (mainLyricsProvider) {
        var selected by remember {
            mutableIntStateOf(
                when (uiState.mainLyricsProvider) {
                    DataStoreManager.SIMPMUSIC -> 0
                    DataStoreManager.LRCLIB -> 1
                    DataStoreManager.YOUTUBE -> 2
                    DataStoreManager.BETTER_LYRICS -> 3
                    else -> 0
                },
            )
        }

        AlertDialog(
            onDismissRequest = { mainLyricsProvider = false },
            containerColor = rememberSurfaceDarkColors().container,
            title = {
                Text(
                    text = stringResource(Res.string.main_lyrics_provider),
                    style = typo().titleMedium,
                )
            },
            text = {
                Column {
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxWidth()
                                .clickable { selected = 0 },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == 0, onClick = { selected = 0 })
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = stringResource(Res.string.simpmusic_lyrics), style = typo().labelSmall)
                    }
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxWidth()
                                .clickable { selected = 1 },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == 1, onClick = { selected = 1 })
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = stringResource(Res.string.lrclib), style = typo().labelSmall)
                    }
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxWidth()
                                .clickable { selected = 2 },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == 2, onClick = { selected = 2 })
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = stringResource(Res.string.youtube_transcript), style = typo().labelSmall)
                    }
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxWidth()
                                .clickable { selected = 3 },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == 3, onClick = { selected = 3 })
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = stringResource(Res.string.better_lyrics), style = typo().labelSmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onUIEvent(
                            NowPlayingBottomSheetUIEvent.ChangeLyricsProvider(
                                when (selected) {
                                    0 -> DataStoreManager.SIMPMUSIC
                                    1 -> DataStoreManager.LRCLIB
                                    2 -> DataStoreManager.YOUTUBE
                                    3 -> DataStoreManager.BETTER_LYRICS
                                    else -> DataStoreManager.SIMPMUSIC
                                },
                            ),
                        )
                        mainLyricsProvider = false
                    },
                ) {
                    Text(text = stringResource(Res.string.yes), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { mainLyricsProvider = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
        )
    }

    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            // sheet=独立窗口,根点击观察器看不到——这里挂同款旁观观察器(添加到歌单/艺人/歌单面板共用形态)
            modifier = Modifier.hapticTapFeedback(),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier =
                            Modifier
                                .width(32.dp)
                                .height(4.dp),
                        colors =
                            CardDefaults.cardColors().copy(
                                containerColor = rememberSurfaceDarkColors().handle,
                            ),
                        shape = RoundedCornerShape(50),
                    ) {}
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val thumb = uiState.songUIState.thumbnails
                        AsyncImage(
                            model =
                                ImageRequest
                                    .Builder(LocalPlatformContext.current)
                                    .data(thumb)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .diskCacheKey(thumb)
                                    .crossfade(550)
                                    .build(),
                            placeholder = rememberHolderPainter(),
                            error = rememberHolderPainter(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier =
                                Modifier
                                    .align(Alignment.CenterVertically)
                                    .size(44.dp)
                                    .clip(ArtworkShape),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = uiState.songUIState.title,
                                style = typo().labelSmall,
                                // typo() bakes a colour into the style, computed from the app's own
                                // scheme — on this always-dark sheet that reads as washed out next
                                // to the ActionButton rows below, which take their colour from here.
                                color = rememberSurfaceDarkColors().content,
                                maxLines = 1,
                                modifier =
                                    Modifier
                                        .wrapContentHeight(Alignment.CenterVertically)
                                        .basicMarquee(animationMode = MarqueeAnimationMode.Immediately)
                                        .focusable(),
                            )
                            Text(
                                text =
                                    uiState.songUIState.listArtists
                                        .toListName()
                                        .connectArtists(),
                                style = typo().bodySmall,
                                color = rememberSurfaceDarkColors().subtitle,
                                maxLines = 1,
                                modifier =
                                    Modifier
                                        .wrapContentHeight(Alignment.CenterVertically)
                                        .basicMarquee(animationMode = MarqueeAnimationMode.Immediately)
                                        .focusable(),
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        thickness = 1.dp,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (queuePosition != null) {
                        QueueItemActions(position = queuePosition, onDone = hideModalBottomSheet)
                    }
                    Crossfade(targetState = onDelete != null) {
                        if (it) {
                            ActionButton(
                                icon = SimpIcons.Delete,
                                text = Res.string.delete_song_from_playlist,
                            ) {
                                hideModalBottomSheet()
                                onDelete?.invoke()
                            }
                        }
                    }
                    Crossfade(targetState = onLibraryDelete != null) {
                        if (it) {
                            ActionButton(
                                icon = SimpIcons.Delete,
                                text = Res.string.delete,
                            ) {
                                hideModalBottomSheet()
                                onLibraryDelete?.invoke()
                            }
                        }
                    }
                    Crossfade(targetState = onRemoveFromPlaylist != null) {
                        if (it) {
                            ActionButton(
                                // 减号=从歌单移除(与"从队列移除"同惯例);垃圾桶只留给"删除"
                                icon = SimpIcons.Remove,
                                text = Res.string.remove_from_playlist,
                            ) {
                                hideModalBottomSheet()
                                onRemoveFromPlaylist?.invoke()
                            }
                        }
                    }
                    Crossfade(targetState = onPinToTop != null) {
                        if (it) {
                            ActionButton(
                                icon = SimpIcons.KeyboardDoubleArrowUp,
                                text = Res.string.pin_to_top,
                            ) {
                                hideModalBottomSheet()
                                onPinToTop?.invoke()
                            }
                        }
                    }
                    // 播客节目用自身 programId 走 A_DJ_1_ 资源赞，不进歌曲红心链。
                    val isPodcastEpisode = uiState.songUIState.neteaseProgramId != null
                    val isNeteaseMvSong = uiState.songUIState.videoId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX)
                    // 云盘页单曲菜单(onDeleteFromCloudDisk 仅云盘页传入)。探针实证
                    // simpleSong 三形状:①完整库元数据;②匹配但 ar/al 只有名字 id=0
                    // (core 已剥成 null);③未匹配=ar/al 整个缺席(艺人列表为空)。
                    // ③=私人文件,连点赞/加歌单也不开放(写类语义未实测);
                    // ①②已匹配,点赞(写入往返探针实证有效)/加歌单照常。
                    // 电台/相似/看MV/分享对全部云盘歌曲隐藏(见各条目注释)。
                    // isCloudDiskSong(播放页传入)与删除回调分开:旧队列快照隐藏删除
                    // 入口(身份未确认)不代表当前曲不是云盘歌——电台/相似/看MV/分享/
                    // 点赞/加歌单的门控要照常吃"云盘歌"信号,不能跟着删除回调走
                    val isCloudDiskPage = onDeleteFromCloudDisk != null || isCloudDiskSong
                    // 私人文件判定优先吃 VM 从队列行解析的信号(显式挂载标记;标记缺席
                    // 的旧队列快照按 durationSeconds==0/原始空 artists 补判,见 VM 注释):
                    // songEntity 的艺人形状在"切歌推进到的私人文件"上已被 catalog 重建
                    // 回填"Various Artists"污染,listArtists 判据会漏;null=队列里没有
                    // 该行(列表菜单非播放行)才退 listArtists 形状(列表行 pristine)
                    val cloudPrivateResolved = uiState.songUIState.neteaseCloudDiskPrivate
                    val isCloudPrivateFile =
                        isCloudDiskPage &&
                            (
                                cloudPrivateResolved == true ||
                                    (cloudPrivateResolved == null && uiState.songUIState.listArtists.isEmpty())
                            )
                    // 播放页三点(song=null 自动指向当前曲,2026-10-10 用户定):曲库类行
                    // (艺人/专辑/电台/相似/看MV/分享)**置灰不隐藏**——云盘歌按挂载程度
                    // (完整挂载=艺人带真实 id)、播客恒灰、普通歌不变;置灰即不可点无
                    // 点击效果。列表菜单(song!=null)维持既有"无目标就隐藏"策略。
                    val fromPlayerMenu = song == null
                    val cloudFullyMounted =
                        uiState.songUIState.listArtists.any { (it.id?.toLongOrNull() ?: 0L) > 0L }
                    val libraryRowsEnabled =
                        when {
                            !isCloudDiskPage && !isPodcastQueue -> true
                            isCloudDiskPage -> cloudFullyMounted
                            else -> false
                        }
                    // 私人文件(未匹配)恒可见但置灰不可点(2026-10-10:隐藏改置灰)
                    CheckBoxActionButton(
                        // 云端态优先(登录时拉取,~几百 ms 到):本地 Room 的 liked 可能过期
                        // (YT 红心歌单里本地未赞、云端已赞,读作"状态不对");云端未到/未登录
                        // 退回本地值。checkbox 以 defaultChecked 为 key,云端晚到会重置显示
                        defaultChecked = cloudLikedForGate ?: uiState.songUIState.liked,
                        isHeartIcon = true,
                        enable = cloudLikedForGate != null && !programLikePending && !isCloudPrivateFile &&
                            (if (isNeteaseMvSong || isPodcastEpisode) neteaseLoggedIn else true),
                        optimistic = !isNeteaseMvSong && !isPodcastEpisode,
                        onChangeListener = { liked ->
                            viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.ToggleLike)
                            if (!isPodcastEpisode) onLikeChanged?.invoke(liked)
                        },
                    )
                    if (youTubeDislike != null) {
                        ActionButton(
                            icon = SimpIcons.ThumbDownOutline,
                            text =
                                when (youTubeDislike) {
                                    YouTubeDislikeState.DISLIKE -> Res.string.dislike_on_youtube
                                    YouTubeDislikeState.DISLIKING -> Res.string.disliking
                                    YouTubeDislikeState.DISLIKED -> Res.string.disliked
                                },
                            enable = youTubeDislike == YouTubeDislikeState.DISLIKE,
                        ) {
                            onYouTubeDislike(uiState.songUIState.videoId)
                        }
                    }

                    // 播客节目不提供下载(2026-10-01 用户定):"下载/删除下载"两行隐藏。
                    // 只按行自身 neteaseProgramId 判定——不能用队列哨兵:播客队列播放期间
                    // 打开普通歌曲的 sheet 会把歌曲的下载行一起误隐(实测踩坑)
                    // 视频歌=真实视频类型(OMV/UGC;ATV=纯音频曲目):mv 不需要音频下载,
                    // 整组只留"下载视频/删除视频"(2026-10-03 用户定)
                    val isRealVideoSong =
                        uiState.songUIState.videoType.isNotBlank() &&
                            uiState.songUIState.videoType != "MUSIC_VIDEO_TYPE_ATV"
                    // 网易 MV(媒体 id=NETEASE_MV_ 哨兵):非歌曲实体——下载/电台/加歌单/
                    // 歌词供应商等歌曲语义的行全部不适用,专属行见"下载 MV"
// LIVE 直播流(上游 2.4.0):已下载/下载中的直播不可删直播标记,仅未下载态锁行
                    val downloadBlockedAsLive =
                        uiState.songUIState.isLive &&
                            uiState.songUIState.downloadState == DownloadState.STATE_NOT_DOWNLOADED
                    if (!isPodcastEpisode && !isRealVideoSong && !isNeteaseMvSong) ActionButton(
                        icon =
                            when (uiState.songUIState.downloadState) {
                                DownloadState.STATE_NOT_DOWNLOADED -> SimpIcons.DownloadForOfflineOutlined
                                DownloadState.STATE_DOWNLOADING -> SimpIcons.Downloading
                                DownloadState.STATE_DOWNLOADED -> SimpIcons.DownloadForOffline
                                DownloadState.STATE_PREPARING -> SimpIcons.Downloading
                                else -> SimpIcons.DownloadForOfflineOutlined
                            },
                        // The old baseline_downloaded.xml carried #FF00A0CB baked in; the shared
                        // symbol is neutral, so the "done" state has to say the colour out loud.
                        iconColor =
                            if (uiState.songUIState.downloadState == DownloadState.STATE_DOWNLOADED) {
                                Color(0xFF00A0CB)
                            } else {
                                Color.Unspecified
                            },
                        // The row names what a tap does rather than the state: the icon already
                        // shows the state, and a label that only repeated it hid the one place a
                        // single download could be removed (#2176).
                        text =
                            // LIVE 直播流不可下载:行内文案+置灰提前告知(执行层 DownloadUtils 还有拒载兜底)
                            if (downloadBlockedAsLive) {
                                Res.string.download_disabled_live
                            } else {
                                when (uiState.songUIState.downloadState) {
                                    DownloadState.STATE_NOT_DOWNLOADED -> Res.string.download
                                    DownloadState.STATE_DOWNLOADING -> Res.string.cancel_download
                                    // 已下载=覆盖重新下载(2026-10 定案;真"移除下载"独立成行见下),
                                    // 标签与动作一致,用上游 2.6.0 带来的 redownload 文案
                                    DownloadState.STATE_DOWNLOADED -> Res.string.download_action_redownload
                                    DownloadState.STATE_PREPARING -> Res.string.cancel_download
                                    else -> Res.string.download
                                }
                            },
                        enable = !downloadBlockedAsLive,
                    ) {
                        // Removing or cancelling throws away a finished/progressing download, so
                        // both get a confirmation; only starting a download stays immediate.
                        when (uiState.songUIState.downloadState) {
                            DownloadState.STATE_PREPARING, DownloadState.STATE_DOWNLOADING -> showCancelDownloadDialog = true
                            DownloadState.STATE_DOWNLOADED -> showRemoveDownloadDialog = true
                            else -> viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.Download)
                        }
                    }
                    // 视频文件下载(2026-10 文件式,仅 YT 歌且真有视频流):merge mp4 落
                    // Music/DuoMusic[/主艺人/专辑](与音频同树,回落 Movies)。ATV=纯音频
                    // 曲目(player 响应无视频 format),下了也只能 merge 出"只有声音的
                    // mp4"——不显示入口(2026-10-01 用户反馈)。
                    // 真正的视频曲目按钮与网易 MV 共用歌曲下载的图标/文案三态:
                    // 在途=下载中(点击只撤视频条目),文件在=已下载(点击"重新下载?"覆盖),
                    // 否则=下载视频;视频态独立于音频态,Room 路径列+内存条目流双源
                    if (uiState.songUIState.videoId.toLongOrNull() == null &&
                        uiState.songUIState.videoType != "MUSIC_VIDEO_TYPE_ATV" &&
                        !isNeteaseMvSong
                    ) {
                        when {
                            videoDownloading ->
                                ActionButton(
                                    icon = SimpIcons.Downloading,
                                    text = Res.string.downloading,
                                ) {
                                    showCancelVideoDownloadDialog = true
                                }

                            uiState.songUIState.downloadedVideoFilePath
                                ?.let { java.io.File(it).exists() } == true ->
                                ActionButton(
                                    icon = if (isRealVideoSong) SimpIcons.DownloadForOffline else SimpIcons.Movie,
                                    // 同音频"已下载"行:共享 symbol 是中性色,完成态明说颜色
                                    iconColor = Color(0xFF00A0CB),
                                    text = Res.string.downloaded,
                                ) {
                                    showRedownloadVideoDialog = true
                                }

                            else ->
                                ActionButton(
                                    icon = if (isRealVideoSong) SimpIcons.DownloadForOfflineOutlined else SimpIcons.Movie,
                                    text = if (isRealVideoSong) Res.string.download else Res.string.download_video,
                                ) {
                                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.DownloadVideo)
                                }
                        }
                    }
                    // 网易 MV 走独立 mp4 下载管线,但按钮图标与歌曲下载的三态一致。
                    if (isNeteaseMvSong) {
                        val mvFileDownloaded =
                            uiState.songUIState.downloadedVideoFilePath
                                ?.let { java.io.File(it).exists() } == true
                        when {
                            uiState.mvDownloading ->
                                ActionButton(
                                    icon = SimpIcons.Downloading,
                                    text = Res.string.downloading,
                                ) { }
                            mvFileDownloaded ->
                                ActionButton(
                                    icon = SimpIcons.DownloadForOffline,
                                    iconColor = Color(0xFF00A0CB),
                                    text = Res.string.downloaded,
                                ) {
                                    showRedownloadVideoDialog = true
                                }
                            else ->
                                ActionButton(
                                    icon = SimpIcons.DownloadForOfflineOutlined,
                                    text = Res.string.download,
                                ) {
                                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.DownloadMv)
                                    hideModalBottomSheet()
                                }
                        }
                    }
                    // 删除下载(2026-10 用户反馈):独立成行——"下载"行对已下载歌是"重新
                    // 下载?"覆盖语义,真删除放这里(图标用 playlist_remove,不用垃圾桶)。
                    // 下载中/准备中也显示(用户 2026-10-01:下载中的歌也要能从三点里删,
                    // 原"下载"行的取消语义藏在状态文案里不可发现),确认走"取消下载?"弹窗
                    // (文案准确:停止并清掉未完成部分)。播客行不显示(入口随"下载"一并移除)。
                    // 播放页入口(song=null)不显示(2026-10-03 用户定:播放页三点隐藏删除
                    // 下载,删除走下载管理页);列表歌曲菜单保留。
                    // 位置在"下载视频"按钮之下(2026-10-03 用户定);视频歌=删除视频
                    // (音频不下载,在途取消在视频行,这里只管已落文件)
                    if (!isPodcastEpisode && song != null && !isNeteaseMvSong) {
                        if (isRealVideoSong) {
                            if (uiState.songUIState.downloadedVideoFilePath != null) {
                                ActionButton(
                                    icon = SimpIcons.PlaylistRemove,
                                    text = Res.string.delete_video_title,
                                ) {
                                    showDeleteVideoDialog = true
                                }
                            }
                        } else {
                            when (uiState.songUIState.downloadState) {
                                DownloadState.STATE_DOWNLOADED,
                                DownloadState.STATE_PREPARING,
                                DownloadState.STATE_DOWNLOADING,
                                -> {
                                    ActionButton(
                                        icon = SimpIcons.PlaylistRemove,
                                        text = Res.string.remove_download_title,
                                    ) {
                                        if (uiState.songUIState.downloadState == DownloadState.STATE_DOWNLOADED) {
                                            showDeleteDownloadDialog = true
                                        } else {
                                            showCancelDownloadDialog = true
                                        }
                                    }
                                }

                                else -> Unit
                            }
                        }
                    }
                    // 云盘歌曲信息纠正(2026-10-11,探针两轮实证端点行为):匹配=搜索
                    // 曲库目标绑定,成功后条目 id 换成目标库 id(①完整挂载:真实
                    // 艺人/专辑 id+歌词可用);解除=清掉关联,服务端会立刻重新指纹
                    // 识别(id 再换、回到指纹猜测的形态,不是回到裸文件)。两行只对
                    // 云盘歌出现(云盘页行/播放页当前曲);解除对未匹配私人文件(③)
                    // 没有关联可清,隐藏
                    if (isCloudDiskPage) {
                        ActionButton(
                            icon = SimpIcons.Search,
                            text = Res.string.match_cloud_disk_song,
                        ) {
                            cloudMatchDialog = true
                        }
                        if (!isCloudPrivateFile) {
                            ActionButton(
                                icon = SimpIcons.LinkOff,
                                text = Res.string.unlink_cloud_disk_song,
                            ) {
                                showCloudUnlinkDialog = true
                            }
                        }
                    }
                    // 云盘页单曲菜单的"从云盘中删除"(位置统一在下载组之下;不可逆,
                    // 调用方弹确认;垃圾桶=真删。2026-10-10 用户定:图标/文字与其它行
                    // 同尺寸同色,警示红撤销)
                    Crossfade(targetState = onDeleteFromCloudDisk != null) {
                        if (it) {
                            ActionButton(
                                icon = SimpIcons.Delete,
                                text = Res.string.delete_from_cloud_disk,
                            ) {
                                // 先等本 sheet 完全收起再触发回调(确认弹窗)——同
                                // PlaylistBottomSheet 删歌单入口:hide() 未完成就置弹窗态,
                                // 确认框会叠在收起动画上;hide 协程被打断时 onDismiss 不
                                // 执行,菜单还会"弹回"
                                coroutineScope.launch {
                                    modelBottomSheetState.hide()
                                    onDeleteFromCloudDisk?.invoke()
                                    onDismiss()
                                }
                            }
                        }
                    }
                    // 播客节目不进歌单(剧集不是歌)——隐藏(2026-09-29 用户定);
                    // 云盘私人文件置灰不可点(写类语义未实测)
                    if (!isPodcastQueue && !isNeteaseMvSong) ActionButton(
                        icon = SimpIcons.PlaylistAdd,
                        text = Res.string.add_to_a_playlist,
                        enable = cloudLikedForGate != null && !isCloudPrivateFile,
                    ) {
                        viewModel.resetPlaylists()
                        addToAPlaylist = true
                    }
                    // 播放页打开(song=null=自动指向当前播放曲)时这两行只剩"自我复制"效果:
                    // 当前曲本就在队列里,"下一首播放"=复制一份插到自己后面,"添加到队列"=
                    // 原样追加到队尾。列表页 song 恒非空,不受影响。
                    // 队列行打开(queuePosition!=null)同理:上方的移动行已覆盖这两个动作。
                    if (song != null && queuePosition == null) {
                        ActionButton(
                            icon = SimpIcons.PlayCircle,
                            text = Res.string.play_next,
                        ) {
                            viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.PlayNext)
                        }
                        val addToQueueBlock = rememberAddToQueueBlock()
                        ActionButton(
                            icon = SimpIcons.QueueMusic,
                            text = addToQueueBlock.addToQueueLabel(),
                            enable = addToQueueBlock == null,
                        ) {
                            viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToQueue)
                        }
                    }
                    // 云盘条目恒可见:非完整挂载置灰不可点(2026-10-10 用户定,列表
                    // 菜单与播放页统一呈现);播客列表态维持隐藏,播放页置灰
                    if (!isPodcastQueue || fromPlayerMenu) ActionButton(
                        icon = SimpIcons.PeopleAlt,
                        text = Res.string.artists,
                        enable = libraryRowsEnabled,
                    ) {
                        val artists = uiState.songUIState.listArtists
                        val onlyArtist = artists.singleOrNull()
                        val artistId = onlyArtist?.id
                        if (!artistId.isNullOrBlank()) {
                            onNavigateToOtherScreen()
                            navController.navigate(ArtistDestination(artistId))
                            hideModalBottomSheet()
                        } else if (artists.size > 1) {
                            artist = true
                        }
                    }
                    if (!isPodcastQueue && !isNeteaseMvSong || fromPlayerMenu) ActionButton(
                        icon = SimpIcons.Album,
                        // Three states, not two. A track can carry an album ID with no title: the
                        // row it was parsed from links an album but never spells its name out.
                        // That case still navigates, so it must not read "No album" — but the name
                        // is genuinely unknown, so fall back to the generic label rather than
                        // showing a blank row. The parser deliberately leaves the name empty
                        // instead of inventing one, because a made-up title would travel out to
                        // MediaSession and into external scrobblers.
                        text =
                            when {
                                uiState.songUIState.album == null -> Res.string.no_album
                                uiState.songUIState.album
                                    ?.name
                                    .isNullOrBlank() -> Res.string.album
                                else -> null
                            },
                        textString =
                            uiState.songUIState.album
                                ?.name
                                ?.takeIf { it.isNotBlank() },
                        enable =
                            if (isCloudDiskPage || isPodcastQueue) {
                                libraryRowsEnabled
                            } else {
                                uiState.songUIState.album != null
                            },
                    ) {
                        uiState.songUIState.album?.id?.let { id ->
                            onNavigateToOtherScreen()
                            navController.navigate(AlbumDestination(browseId = id))
                        }
                    }
                    // 云盘歌曲:非完整挂载置灰不可点(simiSong 对其 id 恒空),完整挂载
                    // (真实曲库 id)开放;列表/播放页菜单统一呈现(2026-10-10 用户定)
                    if (!isPodcastQueue && !isNeteaseMvSong || fromPlayerMenu) ActionButton(
                        icon = SimpIcons.Sensors,
                        text = Res.string.start_radio,
                        enable = libraryRowsEnabled,
                    ) {
                        viewModel.onUIEvent(
                            NowPlayingBottomSheetUIEvent.StartRadio(
                                videoId = uiState.songUIState.videoId,
                                name = "\"${uiState.songUIState.title}\" ${runBlocking { getString(Res.string.radio) }}",
                            ),
                        )
                        hideModalBottomSheet()
                    }
                    // 网易歌独有:simiSong 相似歌曲列表页;云盘非完整挂载置灰(探针实证
                    // simiSong 对其 id 恒空),完整挂载开放
                    if (uiState.songUIState.videoId.toLongOrNull() != null && (!isPodcastQueue || fromPlayerMenu)) {
                        ActionButton(
                            icon = SimpIcons.LibraryMusic,
                            text = Res.string.similar_songs,
                            enable = libraryRowsEnabled,
                        ) {
                            onNavigateToOtherScreen()
                            navController.navigate(
                                SimilarSongsDestination(
                                    songId = uiState.songUIState.videoId,
                                    songTitle = uiState.songUIState.title,
                                ),
                            )
                            hideModalBottomSheet()
                        }
                    }
                    if (uiState.songUIState.videoId.isNotBlank() &&
                        uiState.songUIState.videoId.toLongOrNull() == null &&
                        !isNeteaseMvSong && !isRealVideoSong && !isPodcastQueue
                    ) {
                        ActionButton(
                            icon = SimpIcons.Movie,
                            text = if (uiState.mvSearchLoading) Res.string.processing else Res.string.watch_mv,
                        ) {
                            if (!uiState.mvSearchLoading) {
                                viewModel.onUIEvent(
                                    NowPlayingBottomSheetUIEvent.WatchYouTubeMv(
                                        videoId = uiState.songUIState.videoId,
                                        title = uiState.songUIState.title,
                                        artist = uiState.songUIState.listArtists.firstOrNull()?.name,
                                    ),
                                )
                            }
                        }
                    }
                    // 网易歌独有:看 MV;云盘非完整挂载置灰,完整挂载开放
                    if (uiState.songUIState.videoId.toLongOrNull() != null && (!isPodcastQueue || fromPlayerMenu)) {
                        ActionButton(
                            icon = SimpIcons.Movie,
                            text = Res.string.watch_mv,
                            enable = libraryRowsEnabled,
                        ) {
                            viewModel.onUIEvent(
                                NowPlayingBottomSheetUIEvent.WatchMv(
                                    videoId = uiState.songUIState.videoId,
                                ),
                            )
                            hideModalBottomSheet()
                        }
                    }
                    // 网易歌歌词恒走 NETEASE 官方专线,供应商选择对其无效 → 入口隐藏;
                    // 仅 YT 歌可选(设置页入口已隐藏,这里是唯一选择处)
                    Crossfade(
                        targetState =
                            changeMainLyricsProviderEnable &&
                                uiState.songUIState.videoId.isNotEmpty() &&
                                uiState.songUIState.videoId.toLongOrNull() == null &&
                                !isNeteaseMvSong,
                    ) {
                        if (it) {
                            ActionButton(
                                icon = SimpIcons.Lyrics,
                                text = Res.string.main_lyrics_provider,
                            ) {
                                mainLyricsProvider = true
                            }
                        }
                    }
                    if (onAddLyrics != null) {
                        ActionButton(
                            icon = SimpIcons.Edit,
                            text = Res.string.add_lyrics,
                        ) {
                            hideModalBottomSheet()
                            onAddLyrics()
                        }
                    }
                    Crossfade(targetState = setSleepTimerEnable) {
                        val sleepTimerState = uiState.sleepTimer
                        if (it) {
                            // timeRemaining > 0 → countdown mode, -1 → end-of-song mode, 0 → off
                            val isEndOfSong = sleepTimerState.timeRemaining == -1
                            val isRunning = sleepTimerState.timeRemaining > 0 || isEndOfSong
                            Crossfade(targetState = isRunning) { running ->
                                if (running) {
                                    ActionButton(
                                        icon = SimpIcons.AccessAlarm,
                                        textString =
                                            if (isEndOfSong) {
                                                stringResource(Res.string.sleep_timer_end_of_song)
                                            } else {
                                                stringResource(Res.string.sleep_timer, sleepTimerState.timeRemaining.toString())
                                            },
                                        text = null,
                                        textColor = seed,
                                        iconColor = seed,
                                    ) {
                                        sleepTimerWarning = true
                                    }
                                } else {
                                    ActionButton(
                                        icon = SimpIcons.AccessAlarm,
                                        text = Res.string.sleep_timer_off,
                                    ) {
                                        sleepTimer = true
                                    }
                                }
                            }
                        }
                    }
                    Crossfade(targetState = setSleepTimerEnable) {
                        if (it) {
                            ActionButton(
                                icon = SimpIcons.GraphicEq,
                                text =
                                    if (crossfadeEnabled != DataStoreManager.TRUE) {
                                        Res.string.playback_speed_pitch
                                    } else {
                                        Res.string.playback_speed_pitch_disabled
                                    },
                                enable = crossfadeEnabled != DataStoreManager.TRUE,
                            ) {
                                changePlaybackSpeedPitch = true
                            }
                        }
                    }
                    // 云盘歌曲:非完整挂载置灰,完整挂载开放(恒可见)
                    run {
                        ActionButton(
                            icon = SimpIcons.Share,
                            text = Res.string.share,
                            enable = libraryRowsEnabled,
                        ) {
                            viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.Share)
                        }
                    }
                    EndOfModalBottomSheet()
                }
            }
        }
    }
}

/**
 * Why Add to queue is unavailable for the queue playing now, or null when it is not; see
 * [addToQueueBlock]. Each sheet reads it itself, so every Add to queue button follows the same rule
 * without its screen having to pass anything in.
 */
@Composable
fun rememberAddToQueueBlock(): AddToQueueBlock? {
    val handler = koinInject<MediaPlayerHandler>()
    val dataStoreManager = koinInject<DataStoreManager>()
    val queueData by handler.queueData.collectAsState()
    val endlessQueueFlow =
        remember(dataStoreManager) {
            dataStoreManager.endlessQueue.map { it == DataStoreManager.TRUE }
        }
    val endlessQueue by endlessQueueFlow.collectAsState(false)
    return queueData.addToQueueBlock(endlessQueue)
}

/** The Add to queue label, with the reason in brackets while it is blocked. */
fun AddToQueueBlock?.addToQueueLabel(): StringResource =
    when (this) {
        null -> Res.string.add_to_queue
        AddToQueueBlock.RADIO -> Res.string.add_to_queue_disabled_radio
        AddToQueueBlock.ENDLESS_QUEUE -> Res.string.add_to_queue_disabled_endless
    }

@Composable
fun ActionButton(
    icon: ImageVector,
    text: StringResource?,
    textString: String? = null,
    textColor: Color? = null,
    iconColor: Color = Color.Unspecified,
    enable: Boolean = true,
    onClick: () -> Unit,
) {
    val c = rememberSurfaceDarkColors()
    val resolvedIconColor = if (iconColor == Color.Unspecified) c.content else iconColor
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .wrapContentHeight(Alignment.CenterVertically)
                .then(
                    if (enable) Modifier.clickable { onClick.invoke() } else Modifier.greyScale(),
                ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        ) {
            Image(
                imageVector = icon,
                contentDescription = if (text != null) stringResource(text) else textString ?: "",
                modifier =
                    Modifier
                        .size(48.dp)
                        .padding(11.dp),
                colorFilter =
                    if (enable) {
                        ColorFilter.tint(resolvedIconColor)
                    } else {
                        ColorFilter.tint(c.disabled)
                    },
            )
            Text(
                text = if (text != null) stringResource(text) else textString ?: "",
                style = typo().labelSmall,
                color = if (enable) textColor ?: c.content else c.disabled,
                modifier =
                    Modifier
                        .padding(start = 10.dp)
                        .wrapContentHeight(Alignment.CenterVertically),
            )
        }
    }
}

@Composable
fun CheckBoxActionButton(
    defaultChecked: Boolean,
    isHeartIcon: Boolean,
    enable: Boolean = true,
    optimistic: Boolean = true,
    onChangeListener: (checked: Boolean) -> Unit,
) {
    // key 上 defaultChecked:菜单存活期间云端点赞态晚到(本地过期值先显示)时重置为真值;
    // 用户已手动切换后云端不会再发新值,不会被覆盖
    var stateChecked by remember(defaultChecked) { mutableStateOf(defaultChecked) }
    Box(
        modifier =
            Modifier
                .wrapContentSize(align = Alignment.Center)
                .clickable(enabled = enable) {
                    val next = !stateChecked
                    if (optimistic) stateChecked = next
                    onChangeListener(next)
                },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth(),
        ) {
            Box(Modifier.padding(10.dp)) {
                if (isHeartIcon) {
                    HeartCheckBox(
                        checked = stateChecked,
                        size = 30,
                        modifier = Modifier.alpha(if (enable) 1f else 0.38f),
                    )
                } else {
                    Crossfade(stateChecked) {
                        if (it) {
                            Icon(SimpIcons.CheckCircle, "", tint = if (enable) Color.Unspecified else Color.Gray)
                        } else {
                            Icon(SimpIcons.AddCircleOutline, "", tint = if (enable) Color.Unspecified else Color.Gray)
                        }
                    }
                }
            }
            Text(
                text =
                    if (stateChecked) {
                        stringResource(Res.string.liked)
                    } else {
                        stringResource(Res.string.like)
                    },
                style = typo().labelSmall,
                // Matches [ActionButton], which this sits directly above in every sheet that uses
                // both — without it the label alone falls back to the colour typo() carries.
                color = if (enable) rememberSurfaceDarkColors().content else Color.Gray,
                modifier =
                    Modifier
                        .padding(start = 10.dp)
                        .wrapContentHeight(Alignment.CenterVertically),
            )
        }
    }
}

@Composable
fun HeartCheckBox(
    size: Int = 24,
    checked: Boolean,
    tint: Color = rememberSurfaceDarkColors().content,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onStateChange: (() -> Unit)? = null,
) {
    val burstState = rememberHeartBurstState()
    Box(
        modifier =
            modifier
                .size(size.dp)
                // Before .clip: the burst draws outside the button bounds and the circle clip
                // would trim it to the heart's own circle.
                .heartBurst(burstState)
                .clip(CircleShape)
                .clickable(enabled = enabled) {
                    // Judged at TAP time: tapping an unchecked heart is a like. Firing from the
                    // tap — not from watching `checked` — is what keeps a track change onto an
                    // already-liked song from celebrating a like nobody gave.
                    if (!checked) burstState.fire()
                    onStateChange?.invoke()
                },
    ) {
        Crossfade(targetState = checked, modifier = Modifier.fillMaxSize()) {
            if (it) {
                Image(
                    painter = painterResource(Res.drawable.baseline_favorite_24),
                    contentDescription = "Favorite checked",
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                )
            } else {
                Image(
                    imageVector = SimpIcons.FavoriteBorder,
                    contentDescription = "Favorite unchecked",
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    colorFilter = ColorFilter.tint(tint),
                )
            }
        }
    }
}

@ExperimentalMaterial3Api
@Composable
fun PlaybackSpeedPitchBottomSheet(
    onDismiss: () -> Unit,
    playbackSpeed: Float,
    pitch: Int,
    onSet: (playbackSpeed: Float, pitch: Int) -> Unit,
) {
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Card(
                    modifier = Modifier.width(40.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = RoundedCornerShape(50),
                ) {}
                Spacer(modifier = Modifier.height(16.dp))
                // Keep the label and the three controls on separate rows. On compact screens (or
                // with larger system text) putting all five elements on one line squeezed the
                // first decrement button until its outline was visibly clipped.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = rememberSurfaceDarkColors().subtitle.copy(alpha = 0.14f),
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = SimpIcons.FastForward,
                                contentDescription = stringResource(Res.string.playback_speed),
                                modifier = Modifier.size(26.dp),
                                tint = rememberSurfaceDarkColors().content,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(Res.string.playback_speed),
                        style = typo().labelSmall,
                        color = rememberSurfaceDarkColors().content,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedIconButton(
                        modifier = Modifier.size(44.dp),
                        onClick = {
                            val newSpeed = (kotlin.math.floor((playbackSpeed - 0.1f) * 10f) / 10f).coerceIn(0.2f, 2f)
                            onSet(
                                newSpeed,
                                pitch,
                            )
                        },
                    ) {
                        Icon(
                            SimpIcons.Remove,
                            contentDescription = "Decrease speed",
                            modifier = Modifier.size(24.dp),
                            tint = rememberSurfaceDarkColors().subtitle,
                        )
                    }
                    Text(
                        text = "x${String.format("%.1f", playbackSpeed)}",
                        style = typo().titleMedium,
                        color = rememberSurfaceDarkColors().subtitle,
                        modifier = Modifier.width(88.dp),
                        textAlign = TextAlign.Center,
                    )
                    OutlinedIconButton(
                        modifier = Modifier.size(44.dp),
                        onClick = {
                            val newSpeed = (kotlin.math.floor((playbackSpeed + 0.1f) * 10f) / 10f).coerceIn(0.2f, 2f)
                            onSet(
                                newSpeed,
                                pitch,
                            )
                        },
                    ) {
                        Icon(
                            SimpIcons.Add,
                            contentDescription = "Increase speed",
                            modifier = Modifier.size(24.dp),
                            tint = rememberSurfaceDarkColors().subtitle,
                        )
                    }
                }
                // Shown on every platform. It used to be hidden on Desktop because LibVLC had no
                // independent pitch control, but that backend is long gone — mpv shifts pitch with
                // its rubberband filter. The control is still locked out while crossfade is on,
                // handled by the caller: crossfade owns mpv's filter chain and the two would fight
                // over it.
                run {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = rememberSurfaceDarkColors().subtitle.copy(alpha = 0.14f),
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = SimpIcons.GraphicEq,
                                    contentDescription = stringResource(Res.string.pitch),
                                    modifier = Modifier.size(26.dp),
                                    tint = rememberSurfaceDarkColors().content,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(Res.string.pitch),
                            style = typo().labelSmall,
                            color = rememberSurfaceDarkColors().content,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedIconButton(
                            modifier = Modifier.size(44.dp),
                            onClick = {
                                val newPitch = (pitch - 1).coerceIn(-12, 12)
                                onSet(playbackSpeed, newPitch)
                            },
                        ) {
                            Icon(
                                SimpIcons.Remove,
                                contentDescription = "Decrease pitch",
                                modifier = Modifier.size(24.dp),
                                tint = rememberSurfaceDarkColors().subtitle,
                            )
                        }
                        Text(
                            text = "$pitch",
                            style = typo().titleMedium,
                            color = rememberSurfaceDarkColors().subtitle,
                            modifier = Modifier.width(88.dp),
                            textAlign = TextAlign.Center,
                        )
                        OutlinedIconButton(
                            modifier = Modifier.size(44.dp),
                            onClick = {
                                val newPitch = (pitch + 1).coerceIn(-12, 12)
                                onSet(playbackSpeed, newPitch)
                            },
                        ) {
                            Icon(
                                SimpIcons.Add,
                                contentDescription = "Increase pitch",
                                modifier = Modifier.size(24.dp),
                                tint = rememberSurfaceDarkColors().subtitle,
                            )
                        }
                    }
                }
                EndOfModalBottomSheet()
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// REDESIGNED SleepTimerBottomSheet
// Quick presets (5, 10, 15, 30, 45 min, 1 hour) + End of Song + Custom input
// Passes END_OF_SONG_SENTINEL (Int.MAX_VALUE) for "End of Song" option.
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerBottomSheet(
    onDismiss: () -> Unit,
    onSetTimer: (minutes: Int) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // -1 = nothing selected, Int.MAX_VALUE = End of Song, else = minutes
    var selectedPreset by rememberSaveable { mutableIntStateOf(-1) }
    var showCustomInput by rememberSaveable { mutableStateOf(false) }
    var customMinutes by rememberSaveable { mutableStateOf("") }

    data class Preset(
        val label: String,
        val minutes: Int,
    )

    val presets =
        listOf(
            Preset("5 min", 5),
            Preset("10 min", 10),
            Preset("15 min", 15),
            Preset("30 min", 30),
            Preset("45 min", 45),
            Preset("1 hour", 60),
        )

    // Whether the Set button should be enabled
    val isSetEnabled =
        when {
            selectedPreset == END_OF_SONG_SENTINEL -> true
            selectedPreset > 0 && !showCustomInput -> true
            showCustomInput && (customMinutes.toIntOrNull() ?: 0) > 0 -> true
            else -> false
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Drag handle
                Card(
                    modifier = Modifier.width(40.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().disabled),
                    shape = RoundedCornerShape(50),
                ) {}

                Spacer(modifier = Modifier.height(16.dp))

                // Title row with alarm icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        imageVector = SimpIcons.AccessAlarm,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(seed),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.sleep_timer_off),
                        style = typo().titleMedium,
                        color = rememberSurfaceDarkColors().content,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Preset grid: 3 columns × 2 rows ──────────────────────
                val presetRows = presets.chunked(3)
                presetRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { preset ->
                            val isSelected = selectedPreset == preset.minutes && !showCustomInput
                            OutlinedButton(
                                onClick = {
                                    selectedPreset = preset.minutes
                                    showCustomInput = false
                                    customMinutes = ""
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors =
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) seed.copy(alpha = 0.15f) else Color.Transparent,
                                    ),
                                border =
                                    BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) seed else rememberSurfaceDarkColors().disabled,
                                    ),
                                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                            ) {
                                Text(
                                    text = preset.label,
                                    style = typo().bodySmall,
                                    color = if (isSelected) seed else rememberSurfaceDarkColors().subtitle,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // ── End of Song + Custom row ─────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // End of Song
                    val isEndSelected = selectedPreset == END_OF_SONG_SENTINEL && !showCustomInput
                    OutlinedButton(
                        onClick = {
                            selectedPreset = END_OF_SONG_SENTINEL
                            showCustomInput = false
                            customMinutes = ""
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isEndSelected) seed.copy(alpha = 0.15f) else Color.Transparent,
                            ),
                        border =
                            BorderStroke(
                                width = if (isEndSelected) 1.5.dp else 1.dp,
                                color = if (isEndSelected) seed else rememberSurfaceDarkColors().disabled,
                            ),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                    ) {
                        Text(
                            text = "End of song",
                            style = typo().bodySmall,
                            color = if (isEndSelected) seed else rememberSurfaceDarkColors().subtitle,
                            fontWeight = if (isEndSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }

                    // Custom
                    val isCustomSelected = showCustomInput
                    OutlinedButton(
                        onClick = {
                            showCustomInput = true
                            selectedPreset = -1
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isCustomSelected) seed.copy(alpha = 0.15f) else Color.Transparent,
                            ),
                        border =
                            BorderStroke(
                                width = if (isCustomSelected) 1.5.dp else 1.dp,
                                color = if (isCustomSelected) seed else rememberSurfaceDarkColors().disabled,
                            ),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                    ) {
                        Text(
                            text = "Custom",
                            style = typo().bodySmall,
                            color = if (isCustomSelected) seed else rememberSurfaceDarkColors().subtitle,
                            fontWeight = if (isCustomSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }

                // ── Custom input (animated expand) ───────────────────────
                AnimatedVisibility(visible = showCustomInput) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customMinutes,
                            onValueChange = { value ->
                                if (value.all { it.isDigit() } && value.length <= 4) {
                                    customMinutes = value
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(Res.string.sleep_minutes),
                                    style = typo().bodySmall,
                                )
                            },
                            suffix = {
                                Text(
                                    text = "min",
                                    style = typo().bodySmall,
                                    color = rememberSurfaceDarkColors().disabled,
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Set button ───────────────────────────────────────────
                Button(
                    onClick = {
                        when {
                            selectedPreset == END_OF_SONG_SENTINEL -> {
                                onSetTimer(END_OF_SONG_SENTINEL)
                                coroutineScope.launch {
                                    modelBottomSheetState.hide()
                                    onDismiss()
                                }
                            }
                            showCustomInput -> {
                                val mins = customMinutes.toIntOrNull() ?: 0
                                if (mins > 0) {
                                    onSetTimer(mins)
                                    coroutineScope.launch {
                                        modelBottomSheetState.hide()
                                        onDismiss()
                                    }
                                } else {
                                    showToast(
                                        runBlocking { getString(Res.string.sleep_timer_set_error) },
                                        ToastGravity.Bottom,
                                    )
                                }
                            }
                            selectedPreset > 0 -> {
                                onSetTimer(selectedPreset)
                                coroutineScope.launch {
                                    modelBottomSheetState.hide()
                                    onDismiss()
                                }
                            }
                            else -> {
                                showToast(
                                    runBlocking { getString(Res.string.sleep_timer_set_error) },
                                    ToastGravity.Bottom,
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = seed,
                            disabledContainerColor = seed.copy(alpha = 0.3f),
                        ),
                    enabled = isSetEnabled,
                ) {
                    Text(
                        text = stringResource(Res.string.set),
                        style = typo().labelSmall,
                        color = rememberSurfaceDarkColors().content,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                EndOfModalBottomSheet()
            }
        }
    }
}

// 三点菜单"添加到歌单"的本地歌单分区下线(2026-09-20,用户定):只留云端歌单(按歌曲来源
// 互斥)+ 列表顶部"新建歌单"直接建云端歌单并塞入这首歌。管线保留,恢复改 true。
// 登记:docs/HIDDEN_FEATURES.md
private const val SHOW_LOCAL_PLAYLIST_SECTION = false

/**
 * 云盘歌曲匹配弹窗(2026-10-11):搜索曲库目标 → 点选确认 → /cloud/user/song/match。
 * 居中 AlertDialog(M3 sheet 内 TextField 会被 IME 压住,项目定案:输入弹窗一律
 * AlertDialog)。两相呈现:搜索相(输入框+候选列表)+确认相(目标卡+说明文案)。
 * 成功后服务端把条目 id 换成目标库 id(旧 id 失效)——onMatched(true) 交调用方
 * 整页重拉;失败留在原位可重选(SharedViewModel 已 toast 原因)。
 */
@Composable
private fun CloudDiskMatchDialog(
    videoId: String,
    initialQuery: String,
    onDismiss: () -> Unit,
    onMatched: (Boolean) -> Unit,
    neteaseRepository: NeteaseRepositoryImpl = koinInject(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    var query by remember { mutableStateOf(initialQuery) }
    // null=尚未搜索(不闪"未找到"空态);失败时若已有列表保留旧列表静默
    var results by remember { mutableStateOf<List<NeteaseSong>?>(null) }
    var searching by remember { mutableStateOf(false) }
    var searchFailed by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf<NeteaseSong?>(null) }
    var matching by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun doSearch() {
        val q = query.trim()
        if (q.isEmpty() || searching) return
        searching = true
        searchFailed = false
        scope.launch {
            neteaseRepository.searchNeteaseSongsForMatch(q)
                .onSuccess { results = it }
                .onFailure { if (results == null) searchFailed = true }
            searching = false
        }
    }

    // 进入即按预填词(歌名/未匹配文件的文件名)搜一次
    LaunchedEffect(Unit) {
        if (query.isNotBlank()) doSearch()
    }

    AlertDialog(
        containerColor = rememberSurfaceDarkColors().container,
        onDismissRequest = { if (!matching) onDismiss() },
        confirmButton = {
            if (picked != null) {
                TextButton(
                    enabled = !matching,
                    onClick = {
                        val target = picked ?: return@TextButton
                        matching = true
                        sharedViewModel.matchCloudDiskSong(videoId, target.id) { ok ->
                            if (ok) {
                                onMatched(true)
                            } else {
                                matching = false
                            }
                        }
                    },
                ) {
                    Text(text = stringResource(Res.string.cloud_match_action), style = typo().labelSmall)
                }
            }
        },
        dismissButton = {
            if (picked != null) {
                TextButton(enabled = !matching, onClick = { picked = null }) {
                    Text(text = stringResource(Res.string.back), style = typo().labelSmall)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            }
        },
        title = {
            Text(text = stringResource(Res.string.match_cloud_disk_song), style = typo().labelSmall)
        },
        text = {
            val pickedSong = picked
            if (pickedSong == null) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text(text = stringResource(Res.string.cloud_match_search_hint)) },
                        singleLine = true,
                        enabled = !matching,
                        trailingIcon = {
                            IconButton(
                                onClick = { doSearch() },
                                enabled = !searching && query.isNotBlank(),
                            ) {
                                Icon(imageVector = SimpIcons.Search, contentDescription = null)
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { doSearch() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    when {
                        searching ->
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(220.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator()
                            }

                        results == null && searchFailed ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(Res.string.error_occurred),
                                    style = typo().bodyMedium,
                                )
                                TextButton(onClick = { doSearch() }) {
                                    Text(text = stringResource(Res.string.retry), style = typo().labelSmall)
                                }
                            }

                        results?.isEmpty() == true ->
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(220.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(Res.string.no_results_found),
                                    style = typo().bodyMedium,
                                )
                            }

                        else ->
                            LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                                items(
                                    items = results.orEmpty(),
                                    key = { it.id },
                                ) { song ->
                                    CloudMatchCandidateRow(song) { picked = song }
                                }
                            }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    CloudMatchCandidateRow(song = pickedSong, onClick = {})
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.cloud_match_confirm),
                        style = typo().bodyMedium,
                    )
                }
            }
        },
    )
}

/** 匹配候选行:48dp 封面 + 标题/艺人·专辑(单行截断,行高与歌单弹窗行同族) */
@Composable
private fun CloudMatchCandidateRow(
    song: NeteaseSong,
    onClick: () -> Unit,
) {
    val c = rememberSurfaceDarkColors()
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model =
                song.coverUrl?.let {
                    if (it.contains('?')) it else "$it?param=200y200"
                },
            contentDescription = null,
            modifier =
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.name,
                style = typo().titleSmall,
                color = c.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    listOfNotNull(
                        song.artists.takeIf { it.isNotEmpty() }?.joinToString(" / "),
                        song.albumName,
                    ).joinToString(" · "),
                style = typo().bodySmall,
                color = c.subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistModalBottomSheet(
    isBottomSheetVisible: Boolean,
    listLocalPlaylist: List<LocalPlaylistEntity>,
    // null=尚未拉取(多选弹窗加载中):不闪"未找到"空态;拉完空列表=真没有,才显示空态
    listYouTubePlaylist: List<PlaylistsResult>?,
    listNeteasePlaylist: List<PlaylistsResult>? = null,
    /** 终态失败(重试耗尽,VM 侧标志):所选分区无列表时出"重试"行,有旧列表静默保留 */
    youTubeLoadFailed: Boolean = false,
    neteaseLoadFailed: Boolean = false,
    /** "重试"行回调=整链重拉(两源都重拉,与弹窗打开同款入口) */
    onRetryCloudPlaylists: () -> Unit = {},
    videoId: String? = null,
    // 多选批量建单:非空优先于 videoId(单曲路径不传,行为不变)
    videoIds: List<String> = emptyList(),
    onClick: (LocalPlaylistEntity) -> Unit,
    onYTPlaylistClick: (PlaylistsResult) -> Unit,
    onNeteasePlaylistClick: (PlaylistsResult) -> Unit = {},
    onDismiss: () -> Unit,
    dataStoreManager: DataStoreManager = koinInject(),
    playlistRepository: PlaylistRepository = koinInject(),
    neteaseRepository: NeteaseRepositoryImpl = koinInject(),
    mutationBus: LibraryMutationBus = koinInject(),
) {
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = false)
    // 冷启竞态修复(2026-11-17"第一次点添加到歌单,网易列表大概率空,重点一次就好"):
    // 这两个是冷流,首次收集要等 DataStore 磁盘首读(冷启可达数百 ms)——占位值曾用
    // ""/null,未知期被当"未登录":分区 chip/spinner/列表整段不渲染=用户看到的"空";
    // DataStore 读热后(重开弹窗)首帧即有值。修=null(未知)与"确定未登录"分开:
    // 未知期显示 spinner(selectedCloudLoading),确定值到达后行为与原先一致。
    // VM 侧拉取无此问题(用 .first() 挂起等真值),纯 UI 门控竞态;YT 分区同机制同修。
    val youtubeLoggedIn by dataStoreManager.loggedIn.map<String, String?> { it }.collectAsState(null)
    val neteaseCookieKnownState by dataStoreManager.neteaseCookie.map<String, String?> { it }.collectAsState(null)
    val neteaseCookie = neteaseCookieKnownState.orEmpty()
    val neteaseCookieKnown = neteaseCookieKnownState != null
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }

    // 新建歌单弹窗:云端(网易=隐私歌单+塞歌两步;YT=建单接口原生支持初始曲目)。
    // 居中 AlertDialog(与库页 CreatePlaylistDialog 同款形态):原底部 sheet 弹窗实测
    // popup 内拿不到 IME inset(imePadding/contentWindowInsets(ime) 都抬不动),键盘
    // 直接压住输入框;居中窗口天然避开。
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var creatingPlaylist by remember { mutableStateOf(false) }
    // 选中集合的合成源判定(单曲看 videoId,批量按 id 形状聚合)与当前选中分区:
    // 提升到 sheet 外——"新建歌单"对话框(在 ModalBottomSheet 之前组合)也要读它们
    val selectionHasNetease =
        videoId?.toLongOrNull() != null || videoIds.any { it.toLongOrNull() != null }
    val selectionHasYouTube =
        (videoId != null && videoId.toLongOrNull() == null) ||
            videoIds.any { it.toLongOrNull() == null }
    // 0 = SimpMusic local(已下线,常量门控), 1 = YouTube Music account, 2 = NetEase account.
    var selectedLibrary by remember {
        mutableStateOf(
            if (selectionHasNetease && !selectionHasYouTube) 2 else if (SHOW_LOCAL_PLAYLIST_SECTION && !selectionHasNetease && !selectionHasYouTube) 0 else 1,
        )
    }
    if (showCreatePlaylistDialog) {
        var newPlaylistName by remember { mutableStateOf("") }
        val createFailedText = stringResource(Res.string.could_not_create_playlist)
        // 成功文案对齐"加到已有歌单"路径:用户意图是把歌加进歌单,歌单是新建的
        val addedToPlaylistText =
            stringResource(
                if (videoId?.toLongOrNull() != null) {
                    Res.string.added_to_netease_playlist
                } else {
                    Res.string.added_to_youtube_playlist
                },
            )
        AlertDialog(
            onDismissRequest = { if (!creatingPlaylist) showCreatePlaylistDialog = false },
            containerColor = rememberSurfaceDarkColors().container,
            titleContentColor = rememberSurfaceDarkColors().content,
            textContentColor = rememberSurfaceDarkColors().content,
            title = { Text(text = stringResource(Res.string.create_new_playlist)) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { s -> newPlaylistName = s },
                    label = { Text(text = stringResource(Res.string.playlist_name)) },
                    singleLine = true,
                    enabled = !creatingPlaylist,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !creatingPlaylist && newPlaylistName.isNotBlank(),
                    onClick = {
                        val name = newPlaylistName.trim()
                        if (name.isEmpty()) return@TextButton
                        val songs = videoIds.ifEmpty { listOfNotNull(videoId) }
                        val songId = songs.firstOrNull() ?: return@TextButton
                        // 建哪个源的歌单:单曲按歌判源;多选跟随当前选中分区(混选时 chip 上
                        // 看得见,别让"第一首的顺序"替用户决定)
                        val createAsNetease =
                            if (videoIds.isNotEmpty()) selectedLibrary == 2 else songId.toLongOrNull() != null
                        creatingPlaylist = true
                        coroutineScope.launch {
                            // 建单成功后单体回读权威行(封面/作者,与库页网络行同构)再发
                            // 库页本地回写事件——从多深的入口建单,库页都能立即出现新歌单;
                            // 回读失败退占位行(建单已成功,不为展示重试)
                            val mutation =
                                runCatching {
                                    if (createAsNetease) {
                                        neteaseRepository.createNeteasePlaylist(name).getOrNull()
                                            ?.let { id ->
                                                if (neteaseRepository.addTracksToNeteasePlaylist(id, songs.filter { it.toLongOrNull() != null }).getOrDefault(false)) {
                                                    val accountName =
                                                        dataStoreManager.getString("AccountName").first().orEmpty()
                                                    val row =
                                                        neteaseRepository.getNeteasePlaylistAsLibraryRow(id)
                                                            ?: PlaylistEntity(
                                                                id = id,
                                                                source = MusicSource.NETEASE.name,
                                                                author = accountName,
                                                                title = name,
                                                                trackCount = songs.count { it.toLongOrNull() != null },
                                                            )
                                                    LibraryMutation.NeteasePlaylistCreated(row)
                                                } else {
                                                    null
                                                }
                                            }
                                    } else {
                                        playlistRepository.createYouTubePlaylistWithTracks(name, songs.filter { it.toLongOrNull() == null })?.let { id ->
                                            val accountName =
                                                dataStoreManager.getString("AccountName").first().orEmpty()
                                            val readback = playlistRepository.getYouTubePlaylistAsLibraryRow(id)
                                            var row =
                                                readback
                                                    ?: PlaylistsResult(
                                                        author = accountName,
                                                        browseId = id,
                                                        category = "",
                                                        itemCount = "",
                                                        resultType = "",
                                                        thumbnails = listOf(),
                                                        title = name,
                                                    )
                                            // 服务端给新建歌单生成封面是异步的,建单回读常拿不到封面
                                            // (实测:回读行无缩略图,刷新后网络行带首曲封面→tile 跳变)。
                                            // 单曲建单的封面=该曲缩略图,直接补齐(通知栏兜底同款
                                            // ytimg 可推导地址;hqdefault 对任意视频恒存在)
                                            if (row.thumbnails.isEmpty()) {
                                                row =
                                                    row.copy(
                                                        thumbnails =
                                                            listOf(
                                                                Thumbnail(
                                                                    height = 544,
                                                                    url = "https://i.ytimg.com/vi/$songId/hqdefault.jpg",
                                                                    width = 544,
                                                                ),
                                                            ),
                                                    )
                                            }
                                            LibraryMutation.YouTubePlaylistCreated(row)
                                        }
                                    }
                                }.getOrNull()
                            creatingPlaylist = false
                            if (mutation != null) {
                                mutationBus.send(mutation)
                                showCreatePlaylistDialog = false
                                hideModalBottomSheet()
                                showToast(addedToPlaylistText, ToastGravity.Bottom)
                            } else {
                                showToast(createFailedText, ToastGravity.Bottom)
                            }
                        }
                    },
                ) {
                    Text(text = stringResource(Res.string.create))
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!creatingPlaylist) showCreatePlaylistDialog = false }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            },
        )
    }

    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            // sheet=独立窗口,根点击观察器看不到——这里挂同款旁观观察器(添加到歌单/艺人/歌单面板共用形态)
            modifier = Modifier.hapticTapFeedback(),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            Card(
                modifier =
                    Modifier
                        .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                        .fillMaxWidth()
                        .wrapContentHeight(),
                shape = BottomSheetDefaults.ExpandedShape,
                colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp),
                ) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = RoundedCornerShape(50),
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))

                    val chipRowState = rememberScrollState()
                    // 网易歌进不了 YT 歌单(数字 ID 发给 YT API 只能失败):只有选中含 YT 曲目才亮
                    val visibleYouTubePlaylists =
                        if (!selectionHasYouTube || youtubeLoggedIn != DataStoreManager.TRUE) {
                            emptyList()
                        } else {
                            listYouTubePlaylist ?: emptyList()
                        }
                    val visibleNeteasePlaylists =
                        if (selectionHasNetease && neteaseCookie.isNotBlank()) {
                            listNeteasePlaylist ?: emptyList()
                        } else {
                            emptyList()
                        }

                    // 歌单搜索框(上游 2.4.0 移植):只过滤当前云端分区;清空=全显。
                    var playlistQuery by rememberSaveable { mutableStateOf("") }
                    val playlistKeyword = playlistQuery.trim()
                    val shownYouTubePlaylists =
                        remember(visibleYouTubePlaylists, playlistKeyword) {
                            if (playlistKeyword.isEmpty()) {
                                visibleYouTubePlaylists
                            } else {
                                visibleYouTubePlaylists.filter { normalizedContains(it.title, playlistKeyword) }
                            }
                        }
                    val shownNeteasePlaylists =
                        remember(visibleNeteasePlaylists, playlistKeyword) {
                            if (playlistKeyword.isEmpty()) {
                                visibleNeteasePlaylists
                            } else {
                                visibleNeteasePlaylists.filter { normalizedContains(it.title, playlistKeyword) }
                            }
                        }
                    if (selectedLibrary == 1 || selectedLibrary == 2) {
                        OutlinedTextField(
                            value = playlistQuery,
                            onValueChange = { playlistQuery = it },
                            singleLine = true,
                            label = { Text(stringResource(Res.string.search)) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp),
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                    }
                    if (visibleYouTubePlaylists.isNotEmpty() || visibleNeteasePlaylists.isNotEmpty()) {
                        Row(
                            modifier =
                                Modifier
                                    .horizontalScroll(chipRowState)
                                    .padding(horizontal = 15.dp)
                                    .padding(vertical = 8.dp)
                                    .background(Color.Transparent),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (SHOW_LOCAL_PLAYLIST_SECTION) {
                                Chip(
                                    isAnimated = false,
                                    isSelected = selectedLibrary == 0,
                                    text = stringResource(Res.string.your_playlists),
                                    onClick = { selectedLibrary = 0 },
                                )
                            }
                            if (visibleYouTubePlaylists.isNotEmpty()) {
                                Chip(
                                    isAnimated = false,
                                    isSelected = selectedLibrary == 1,
                                    text = "YouTube Music",
                                    onClick = { selectedLibrary = 1 },
                                )
                            }
                            if (visibleNeteasePlaylists.isNotEmpty()) {
                                Chip(
                                    isAnimated = false,
                                    isSelected = selectedLibrary == 2,
                                    text = stringResource(Res.string.netease),
                                    onClick = { selectedLibrary = 2 },
                                )
                            }
                        }
                    }

                    // 所选云端分区的加载/失败态(2026-09-30 二轮 CR:此前加载慢、重试中、
                    // 终态失败与真空列表全长得一样,用户只看到"新建歌单+空列表"):
                    // - 本会话还没成功拉到过(list==null)且已登录 → spinner 行;
                    // - 终态失败且无列表可展示 → "出错了+重试"行;有旧列表则静默用旧值。
                    val selectedCloudLoading =
                        (
                            selectedLibrary == 1 && listYouTubePlaylist == null &&
                                (youtubeLoggedIn == DataStoreManager.TRUE || youtubeLoggedIn == null)
                        ) ||
                            (
                                selectedLibrary == 2 && listNeteasePlaylist == null &&
                                    (neteaseCookie.isNotBlank() || !neteaseCookieKnown)
                            )
                    val selectedCloudFailed =
                        (selectedLibrary == 1 && youTubeLoadFailed && visibleYouTubePlaylists.isEmpty()) ||
                            (selectedLibrary == 2 && neteaseLoadFailed && visibleNeteasePlaylists.isEmpty())
                    if (selectedCloudFailed) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.error_occurred),
                                style = typo().labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = onRetryCloudPlaylists) {
                                Text(text = stringResource(Res.string.retry))
                            }
                        }
                    } else if (selectedCloudLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(vertical = 18.dp).size(24.dp),
                            strokeWidth = 2.dp,
                        )
                    }

                    // 所选分区的云端账号已登录时,即使歌单列表为空也进入列表分支——
                    // "新建歌单"行是列表的一部分,不能被空态文案挡掉
                    val canCreateInSelectedLibrary =
                        when (selectedLibrary) {
                            1 -> youtubeLoggedIn == DataStoreManager.TRUE
                            2 -> neteaseCookie.isNotBlank()
                            else -> false
                        }
                    if (((SHOW_LOCAL_PLAYLIST_SECTION && listLocalPlaylist.isEmpty() && selectedLibrary == 0) ||
                        (listYouTubePlaylist != null && visibleYouTubePlaylists.isEmpty() && selectedLibrary == 1) ||
                        (listNeteasePlaylist != null && visibleNeteasePlaylists.isEmpty() && selectedLibrary == 2)
                    ) && !canCreateInSelectedLibrary
                    ) {
                        // !canCreate 在云端分区=该源未登录:说"登录后可用",别说"未找到歌单"
                        val loggedIn =
                            when (selectedLibrary) {
                                1 -> youtubeLoggedIn == DataStoreManager.TRUE
                                2 -> neteaseCookie.isNotBlank()
                                else -> false
                            }
                        Text(
                            text =
                                if (loggedIn) {
                                    stringResource(Res.string.no_playlist_found)
                                } else {
                                    stringResource(
                                        Res.string.login_required_short,
                                        if (selectedLibrary == 2) stringResource(Res.string.netease) else "YouTube Music",
                                    )
                                },
                            style = typo().labelSmall,
                            modifier = Modifier.padding(20.dp),
                            color = rememberSurfaceDarkColors().disabled,
                        )
                    } else {
                        Crossfade(selectedLibrary) { library ->
                            if (library == 1 || library == 2) {
                                val cloudPlaylists =
                                    if (library == 1) shownYouTubePlaylists else shownNeteasePlaylists
                                LazyColumn {
                                    // 列表顶部固定"新建歌单"行:直接建云端歌单并把这首歌塞进去
                                    item(key = "create_new_playlist") {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp)
                                                    .clickable(onClick = { showCreatePlaylistDialog = true }),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(12.dp).align(Alignment.CenterStart),
                                            ) {
                                                Image(
                                                    imageVector = SimpIcons.Add,
                                                    contentDescription = "",
                                                    colorFilter = ColorFilter.tint(rememberSurfaceDarkColors().content),
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = stringResource(Res.string.create_new_playlist),
                                                    style = typo().labelSmall,
                                                    color = rememberSurfaceDarkColors().content,
                                                )
                                            }
                                        }
                                    }
                                    items(cloudPlaylists) { playlist ->
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp)
                                                    .clickable(onClick = {
                                                        if (library == 1) {
                                                            onYTPlaylistClick(playlist)
                                                        } else {
                                                            onNeteasePlaylistClick(playlist)
                                                        }
                                                        hideModalBottomSheet()
                                                    }),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(12.dp).align(Alignment.CenterStart),
                                            ) {
                                                Image(
                                                    imageVector = SimpIcons.PlaylistAdd,
                                                    contentDescription = "",
                                                    colorFilter = ColorFilter.tint(rememberSurfaceDarkColors().content),
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = playlist.title,
                                                    style = typo().labelSmall,
                                                    color = rememberSurfaceDarkColors().content,
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (SHOW_LOCAL_PLAYLIST_SECTION) {
                                LazyColumn {
                                    items(listLocalPlaylist) { playlist ->
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp)
                                                    .clickable(
                                                        enabled = playlist.tracks?.contains(videoId) != true,
                                                        onClick = {
                                                            onClick(playlist)
                                                            hideModalBottomSheet()
                                                        },
                                                    ),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(12.dp).align(Alignment.CenterStart),
                                            ) {
                                                Crossfade(targetState = playlist.tracks?.contains(videoId) == true) {
                                                    if (it) {
                                                        Image(
                                                            imageVector = SimpIcons.Done,
                                                            contentDescription = "",
                                                            colorFilter = ColorFilter.tint(rememberSurfaceDarkColors().content),
                                                        )
                                                    } else {
                                                        Image(
                                                            imageVector = SimpIcons.PlaylistAdd,
                                                            contentDescription = "",
                                                            colorFilter = ColorFilter.tint(rememberSurfaceDarkColors().content),
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = playlist.title,
                                                    style = typo().labelSmall,
                                                    color =
                                                        if (playlist.tracks?.contains(videoId) ==
                                                            true
                                                        ) {
                                                            rememberSurfaceDarkColors().disabled
                                                        } else {
                                                            rememberSurfaceDarkColors().content
                                                        },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    EndOfModalBottomSheet()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistModalBottomSheet(
    isBottomSheetVisible: Boolean,
    artists: List<Artist>,
    navController: NavController,
    onNavigateToOtherScreen: () -> Unit,
    onDismiss: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }
    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            // sheet=独立窗口,根点击观察器看不到——这里挂同款旁观观察器(添加到歌单/艺人/歌单面板共用形态)
            modifier = Modifier.hapticTapFeedback(),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = RoundedCornerShape(50),
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    LazyColumn {
                        items(artists) { artist ->
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val id = artist.id
                                            if (!id.isNullOrBlank()) {
                                                onNavigateToOtherScreen()
                                                navController.navigate(ArtistDestination(id))
                                            }
                                        },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(20.dp).align(Alignment.CenterStart),
                                ) {
                                    Image(
                                        imageVector = SimpIcons.PeopleAlt,
                                        contentDescription = "",
                                        colorFilter = ColorFilter.tint(rememberSurfaceDarkColors().content),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = artist.name, style = typo().labelSmall)
                                }
                            }
                        }
                        item { EndOfModalBottomSheet() }
                    }
                }
            }
        }
    }
}

@Composable
@ExperimentalMaterial3Api
fun PlaylistBottomSheet(
    onDismiss: () -> Unit,
    playlistId: String,
    playlistName: String,
    isAlbum: Boolean = false,
    isYourYouTubePlaylist: Boolean = false,
    /** 分享行开关:云盘伪歌单没有可分享的落地页,隐藏(其余场景恒 true) */
    showShare: Boolean = true,
    /** 上游 2.7.0 卡片菜单"另存为本地歌单"的载荷:fork 本地歌单已下线,参数保留兼容
     *  上游调用点,函数体不消费(不复活保存行为) */
    saveAs: PlaylistEntity? = null,
    onEditTitle: (newTitle: String) -> Unit = {},
    onAddToQueue: (() -> Unit)? = null,
    // 网易收藏歌单/专辑详情页"更多"菜单露出:取消收藏(云端 subscribe t=0)。调用方负责二次确认。
    onUnsubscribe: (() -> Unit)? = null,
    // 网易自建歌单详情页"更多"菜单露出:删除歌单(/playlist/delete,不可逆)。调用方负责强确认。
    onDeletePlaylist: (() -> Unit)? = null,
    // 网易自建歌单"编辑歌单信息"(名/描述/标签):非 null 才露菜单行。
    playlistDescription: String? = null,
    playlistTags: List<String> = emptyList(),
    /** 官方标签候选分组(null=加载中,空=加载失败退化为只能取消现有标签;组名空=无组头) */
    tagGroups: List<Pair<String, List<String>>>? = null,
    onEditInfo: ((name: String, description: String, tags: List<String>) -> Unit)? = null,
    // 网易自建歌单"编辑封面"(选图→裁剪→两步上传);非 null 才露菜单行
    onEditCover: ((jpegBytes: ByteArray) -> Unit)? = null,
) {
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }
    var showEditTitle by remember { mutableStateOf(false) }
    // 网易自建歌单编辑:封面选图→裁剪(本地歌单同款管线,裁完直接喂上传回调)
    var coverAwaitingCrop by remember { mutableStateOf<ByteArray?>(null) }
    val coverPickerLauncher =
        photoPickerResult { pickedUri ->
            pickedUri?.let { uri ->
                coroutineScope.launch { coverAwaitingCrop = readLocalImageBytes(uri) }
            }
        }
    coverAwaitingCrop?.let { bytes ->
        ImageCropperDialog(
            imageBytes = bytes,
            titleText = stringResource(Res.string.edit_playlist_cover),
            confirmText = stringResource(Res.string.save),
            cancelText = stringResource(Res.string.cancel),
            onDismiss = { coverAwaitingCrop = null },
            onCropped = { cropped ->
                coverAwaitingCrop = null
                onEditCover?.invoke(cropped)
            },
        )
    }
    var showEditInfo by remember { mutableStateOf(false) }
    if (showEditInfo && onEditInfo != null) {
        EditNeteasePlaylistInfoDialog(
            initialName = playlistName,
            initialDescription = playlistDescription.orEmpty(),
            initialTags = playlistTags,
            tagGroups = tagGroups,
            onDismiss = { showEditInfo = false },
            onSave = { name, description, tags ->
                onEditInfo(name, description, tags)
                showEditInfo = false
                hideModalBottomSheet()
            },
        )
    }
    if (showEditTitle) {
        var newTitle by remember { mutableStateOf(playlistName) }
        val showEditTitleSheetState =
            rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val hideEditTitleBottomSheet: () -> Unit =
            {
                coroutineScope.launch {
                    showEditTitleSheetState.hide()
                    onDismiss()
                }
            }
        ModalBottomSheet(
            onDismissRequest = { showEditTitle = false },
            sheetState = showEditTitleSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = RoundedCornerShape(50),
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { s -> newTitle = s },
                        label = { Text(text = stringResource(Res.string.title)) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    val playlistNameError = stringResource(Res.string.playlist_name_cannot_be_empty)
                    TextButton(
                        onClick = {
                            if (newTitle.isBlank()) {
                                showToast(playlistNameError, ToastGravity.Bottom)
                            } else {
                                onEditTitle(newTitle)
                                hideEditTitleBottomSheet()
                                hideModalBottomSheet()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
                    ) {
                        Text(text = stringResource(Res.string.save))
                    }
                    EndOfModalBottomSheet()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(5.dp))
                Card(
                    modifier = Modifier.width(60.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = RoundedCornerShape(50),
                ) {}
                Spacer(modifier = Modifier.height(5.dp))
                if (onAddToQueue != null) {
                    val addToQueueBlock = rememberAddToQueueBlock()
                    ActionButton(
                        icon = SimpIcons.QueueMusic,
                        text = addToQueueBlock.addToQueueLabel(),
                        enable = addToQueueBlock == null,
                    ) {
                        onAddToQueue()
                        hideModalBottomSheet()
                    }
                }
                if (onEditInfo != null) {
                    ActionButton(icon = SimpIcons.Edit, text = Res.string.edit_playlist_info) {
                        showEditInfo = true
                    }
                }
                if (onEditCover != null) {
                    ActionButton(icon = SimpIcons.AddPhotoAlternate, text = Res.string.edit_playlist_cover) {
                        coverPickerLauncher.launch()
                    }
                }
                if (onUnsubscribe != null) {
                    ActionButton(
                        icon = SimpIcons.Delete,
                        text = Res.string.unsubscribe_from_library,
                    ) {
                        // 先等本 sheet 完全收起再触发回调(确认弹窗)——回调里置
                        // showXxxDialog=true 会立即重组,若在 hide() 完成前执行,
                        // 确认框会叠在未收起的菜单上;一旦 hide 协程被重组打断,
                        // onDismiss 永不执行,点掉确认框后菜单"重新弹回"(用户实测 bug)
                        coroutineScope.launch {
                            modelBottomSheetState.hide()
                            onUnsubscribe()
                            onDismiss()
                        }
                    }
                }
                if (onDeletePlaylist != null) {
                    ActionButton(
                        icon = SimpIcons.Delete,
                        text = Res.string.netease_delete_playlist,
                    ) {
                        // 同上:删除歌单也弹确认框,必须在 sheet 收起后再弹
                        coroutineScope.launch {
                            modelBottomSheetState.hide()
                            onDeletePlaylist()
                            onDismiss()
                        }
                    }
                }
                if (isYourYouTubePlaylist) {
                    ActionButton(icon = SimpIcons.Edit, text = Res.string.edit_title) {
                        showEditTitle = true
                    }
                }
                if (showShare) {
                    val shareTitle = stringResource(Res.string.share)
                    ActionButton(icon = SimpIcons.Share, text = Res.string.share) {
                        val url = if (isAlbum) albumShareLink(playlistId) else playlistShareLink(playlistId)
                        shareUrl(shareTitle, url)
                    }
                }
                EndOfModalBottomSheet()
            }
        }
    }
}

/**
 * 网易自建歌单"编辑歌单信息"弹窗(名/描述/标签):**居中 AlertDialog** 而非底部 sheet
 * ——M3 sheet 内 TextField 会被 IME 压住(项目定案:要输入文字的弹窗一律 AlertDialog,
 * 与库页 CreatePlaylistDialog 同形态)。标签=官方候选集 chip 多选(最多 3 个),
 * 候选未拉到/拉失败时只展示现有标签(可取消,不能加新)。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EditNeteasePlaylistInfoDialog(
    initialName: String,
    initialDescription: String,
    initialTags: List<String>,
    tagGroups: List<Pair<String, List<String>>>?,
    onDismiss: () -> Unit,
    onSave: (name: String, description: String, tags: List<String>) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }
    var selectedTags by remember { mutableStateOf(initialTags) }
    // 候选 = 分组全量目录(官方 app 选择器同源);不在目录里的存量标签单独置顶渲染,可取消
    val catalogNames = remember(tagGroups) { tagGroups?.flatMap { it.second }?.toSet() }
    val staleCurrentTags = remember(initialTags, catalogNames) {
        initialTags.filter { it !in (catalogNames ?: emptySet()) }
    }
    // 组名(服务端中文词表)与存量标签合并去重(同组重名只渲染一次)
    fun toggleTag(tag: String) {
        selectedTags =
            when {
                tag in selectedTags -> selectedTags - tag
                selectedTags.size < 3 -> selectedTags + tag
                // 已满 3 个:忽略(上限提示文案常驻)
                else -> selectedTags
            }
    }
    AlertDialog(
        containerColor = rememberSurfaceDarkColors().container,
        titleContentColor = rememberSurfaceDarkColors().content,
        textContentColor = rememberSurfaceDarkColors().content,
        title = { Text(text = stringResource(Res.string.edit_playlist_info)) },
        text = {
            Column(
                modifier =
                    Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(text = stringResource(Res.string.title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(text = stringResource(Res.string.description)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.playlist_tags),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = stringResource(Res.string.playlist_tags_limit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (tagGroups == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.loading),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    staleCurrentTags.forEach { tag ->
                        FilterChip(
                            selected = tag in selectedTags,
                            onClick = { toggleTag(tag) },
                            label = { Text(text = tag) },
                        )
                    }
                }
                tagGroups?.forEach { (group, tags) ->
                    if (tags.isEmpty()) return@forEach
                    if (group.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = group,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        tags
                            .filter { it !in staleCurrentTags }
                            .forEach { tag ->
                                FilterChip(
                                    selected = tag in selectedTags,
                                    onClick = { toggleTag(tag) },
                                    label = { Text(text = tag) },
                                )
                            }
                    }
                }
            }
        },
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onSave(name.trim(), description.trim(), selectedTags) },
            ) {
                Text(text = stringResource(Res.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalPlaylistBottomSheet(
    isBottomSheetVisible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    ytPlaylistId: String? = null,
    onEditTitle: (newTitle: String) -> Unit,
    onEditThumbnail: (newThumbnailUri: String) -> Unit,
    onAddToQueue: () -> Unit,
    onSync: () -> Unit,
    onUpdatePlaylist: () -> Unit,
    onDelete: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    var showEditTitle by remember { mutableStateOf(false) }
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }
    // The picked file is cropped before it is used. A cover slot is square, so an uncropped 16:9
    // photo would be squashed to fit — which is what it used to do.
    var imageAwaitingCrop by remember { mutableStateOf<ByteArray?>(null) }
    val resultLauncher =
        photoPickerResult { pickedUri ->
            pickedUri?.let { uri ->
                coroutineScope.launch { imageAwaitingCrop = readLocalImageBytes(uri) }
            }
        }
    imageAwaitingCrop?.let { bytes ->
        ImageCropperDialog(
            imageBytes = bytes,
            titleText = stringResource(Res.string.crop_cover),
            confirmText = stringResource(Res.string.save),
            cancelText = stringResource(Res.string.cancel),
            onDismiss = { imageAwaitingCrop = null },
            onCropped = { cropped ->
                imageAwaitingCrop = null
                coroutineScope.launch {
                    // Written into the app's own storage, NOT reused from the picker's uri: that
                    // one still points at the original uncropped file, and on Android the read
                    // permission granted for it does not outlive the process.
                    // Named after the CONTENT, not the clock. A fixed name would be overwritten
                    // in place and Coil, which caches by url, would keep showing the previous
                    // cover; a timestamp would leave a new file behind every time the user
                    // re-picked the same picture. Hashing gives a fresh name for a new image and
                    // the same name for the same one.
                    persistPickedImage(cropped, "cover_${cropped.contentHashCode().toUInt()}.jpg")
                        ?.let(onEditThumbnail)
                }
            },
        )
    }
    if (showEditTitle) {
        var newTitle by remember { mutableStateOf(title) }
        val showEditTitleSheetState =
            rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val hideEditTitleBottomSheet: () -> Unit =
            {
                coroutineScope.launch {
                    showEditTitleSheetState.hide()
                    onDismiss()
                }
            }
        ModalBottomSheet(
            onDismissRequest = { showEditTitle = false },
            sheetState = showEditTitleSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = RoundedCornerShape(50),
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { s -> newTitle = s },
                        label = { Text(text = stringResource(Res.string.title)) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    val playlistNameError = stringResource(Res.string.playlist_name_cannot_be_empty)
                    TextButton(
                        onClick = {
                            if (newTitle.isBlank()) {
                                showToast(playlistNameError, ToastGravity.Bottom)
                            } else {
                                onEditTitle(newTitle)
                                hideEditTitleBottomSheet()
                                hideModalBottomSheet()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
                    ) {
                        Text(text = stringResource(Res.string.save))
                    }
                    EndOfModalBottomSheet()
                }
            }
        }
    }
    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            // sheet=独立窗口,根点击观察器看不到——这里挂同款旁观观察器(添加到歌单/艺人/歌单面板共用形态)
            modifier = Modifier.hapticTapFeedback(),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = RoundedCornerShape(50),
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    ActionButton(icon = SimpIcons.Edit, text = Res.string.edit_title) {
                        showEditTitle = true
                    }
                    ActionButton(icon = SimpIcons.AddPhotoAlternate, text = Res.string.edit_thumbnail) {
                        resultLauncher.launch()
                    }
                    val addToQueueBlock = rememberAddToQueueBlock()
                    ActionButton(
                        icon = SimpIcons.QueueMusic,
                        text = addToQueueBlock.addToQueueLabel(),
                        enable = addToQueueBlock == null,
                    ) {
                        onAddToQueue()
                    }
                    ActionButton(
                        icon =
                            if (ytPlaylistId != null) {
                                SimpIcons.SyncDisabled
                            } else {
                                SimpIcons.Sync
                            },
                        text =
                            if (ytPlaylistId != null) {
                                Res.string.synced
                            } else {
                                Res.string.sync
                            },
                    ) {
                        onSync()
                    }
                    ActionButton(
                        icon = SimpIcons.Update,
                        text = Res.string.update_playlist,
                        enable = (ytPlaylistId != null),
                    ) {
                        onUpdatePlaylist()
                    }
                    ActionButton(icon = SimpIcons.Delete, text = Res.string.delete_playlist) {
                        onDelete()
                        hideModalBottomSheet()
                    }
                    val shareTitle = stringResource(Res.string.share_url)
                    ActionButton(
                        icon = SimpIcons.Share,
                        text = if (ytPlaylistId != null) Res.string.share else Res.string.sync_first,
                        enable = (ytPlaylistId != null),
                    ) {
                        val url = "https://music.youtube.com/playlist?list=${ytPlaylistId?.replaceFirst("VL", "")}"
                        shareUrl(shareTitle, url)
                    }
                    EndOfModalBottomSheet()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortPlaylistBottomSheet(
    selectedState: FilterState,
    onDismiss: () -> Unit,
    onSortChanged: (FilterState) -> Unit,
) {
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val filterOptions =
        remember {
            listOf(
                FilterState.CustomOrder,
                FilterState.NewerFirst,
                FilterState.OlderFirst,
                FilterState.Title,
            )
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(5.dp))
                Card(
                    modifier = Modifier.width(60.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = RoundedCornerShape(50),
                ) {}
                Text(
                    stringResource(Res.string.sort_by),
                    style = typo().labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                        Modifier
                            .padding(start = 16.dp, top = 16.dp, bottom = 24.dp)
                            .align(Alignment.Start),
                )
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
                    items(filterOptions, key = { it.hashCode() }) { filterOption ->
                        val isSelected = filterOption == selectedState
                        Row(
                            Modifier
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onSortChanged(filterOption)
                                    onDismiss()
                                }.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(filterOption.displayNameRes()),
                                style = typo().labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) seed else rememberSurfaceDarkColors().content,
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            if (isSelected) {
                                Image(
                                    imageVector = SimpIcons.Done,
                                    contentDescription = "Selected",
                                    colorFilter = ColorFilter.tint(seed),
                                    modifier = Modifier.size(32.dp),
                                )
                            } else {
                                Spacer(modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
                EndOfModalBottomSheet()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevLogInBottomSheet(
    onDismiss: () -> Unit,
    type: DevLogInType,
    onDone: (String) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var value by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(5.dp))
                Card(
                    modifier = Modifier.width(60.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = RoundedCornerShape(50),
                ) {}
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = runBlocking { type.getTitle() }, style = typo().labelSmall)
                Spacer(modifier = Modifier.height(5.dp))
                OutlinedTextField(
                    value = value,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    onValueChange = { value = it },
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(5.dp))
                TextButton(
                    onClick = {
                        if (value.isNotEmpty() && value.isNotBlank()) {
                            showToast(runBlocking { getString(Res.string.processing) }, ToastGravity.Bottom)
                            onDismiss()
                            onDone(value)
                        } else {
                            showToast(runBlocking { getString(Res.string.can_not_be_empty) }, ToastGravity.Bottom)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                ) {
                    Text(text = stringResource(Res.string.set), style = typo().labelSmall)
                }
                Spacer(modifier = Modifier.height(5.dp))
                EndOfModalBottomSheet()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevCookieLogInBottomSheet(
    onDismiss: () -> Unit,
    type: DevLogInType,
    cookies: List<Pair<String, String?>>,
) {
    val clipboardManager = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(5.dp))
                Card(
                    modifier = Modifier.width(60.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = RoundedCornerShape(50),
                ) {}
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.list_all_cookies_of_this_page),
                    style = typo().labelSmall,
                )
                cookies.forEach { cookie ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(text = cookie.first, style = typo().bodyMedium, modifier = Modifier.weight(1f))
                        SelectionContainer(modifier = Modifier.weight(2f)) {
                            Text(text = cookie.second ?: "", style = typo().bodyMedium)
                        }
                        val copied = stringResource(Res.string.copied_to_clipboard)
                        IconButton(onClick = {
                            copyToClipboard(cookie.first, cookie.second ?: "")
                            showToast(copied, ToastGravity.Bottom)
                        }) {
                            Icon(imageVector = SimpIcons.ContentCopy, contentDescription = "Copy")
                        }
                    }
                }
                EndOfModalBottomSheet()
            }
        }
    }
}

@Composable
fun EndOfModalBottomSheet() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(
                    WindowInsets.navigationBars
                        .asPaddingValues()
                        .calculateBottomPadding()
                        .value
                        .toInt()
                        .dp + 8.dp,
                ),
    ) {}
}

sealed class DevLogInType {
    data object Spotify : DevLogInType()

    data object YouTube : DevLogInType()

    data object Discord : DevLogInType()

    data object NetEase : DevLogInType()

    suspend fun getTitle(): String =
        when (this) {
            is Spotify -> getString(Res.string.your_sp_dc_param_of_spotify_cookie)
            is YouTube -> getString(Res.string.your_youtube_cookie)
            is Discord -> getString(Res.string.your_discord_token)
            is NetEase -> getString(Res.string.netease_dev_login_title)
        }
}
/**
 * 评论弹窗排序档(官方 app 三标签):wire=v2 sortType(99=推荐/2=最热/3=最新),
 * firstCursor=首页游标(服务端算下一页,直接透传)。楼层数(replyCount)只有 v2 响应有。
 */
private enum class NeteaseCommentSort(val wire: Int, val firstCursor: String) {
    RECOMMEND(99, "0"),
    HOT(2, "normalHot#0"),
    LATEST(3, "0"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeteaseCommentsSheet(
    onDismiss: () -> Unit,
    songId: String,
    /** 评论线程 id;null=歌曲默认(R_SO_4)。播客节目传 A_DJ_1_<programId>;""=反查完成未命中(禁用写入) */
    threadId: String? = null,
    /** 播客节目(不依赖 threadId 反查时序):标题从节目详情/评论线程取数。threadId 为按需反查,
     *  null 且 isPodcast=true 表示反查在途——首载等它落地,否则会拿 R_SO_4 歌曲线程加载错评论 */
    isPodcast: Boolean = false,
    neteaseRepository: com.maxrave.data.repository.NeteaseRepositoryImpl = koinInject(),
    dataStoreManager: DataStoreManager = koinInject(),
) {
    val coroutineScope = rememberCoroutineScope()
    val isMv = songId.startsWith(NETEASE_MV_MEDIA_ID_PREFIX)
    val commentThreadId =
        if (isMv) {
            threadId?.takeIf { it.startsWith("R_MV_5_") }
                ?: "R_MV_5_${songId.removePrefix(NETEASE_MV_MEDIA_ID_PREFIX)}"
        } else if (isPodcast) {
            threadId?.takeIf { it.startsWith("A_DJ_1_") && it.removePrefix("A_DJ_1_").toLongOrNull() != null }
        } else {
            threadId?.takeIf { it.isNotEmpty() }
        }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dark = rememberSurfaceDarkColors()
    // 面板可在切歌时保持打开；列表、排序和请求状态必须跟评论线程一起切换。
    var sort by remember(songId, commentThreadId) { mutableStateOf(NeteaseCommentSort.RECOMMEND) }
    var comments by remember(songId, commentThreadId) {
        mutableStateOf<List<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment>>(emptyList())
    }
    var pendingLocalComments by remember(songId, commentThreadId) {
        mutableStateOf<List<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment>>(emptyList())
    }
    var fetchedTotalCount by remember(songId, commentThreadId) { mutableStateOf<Int?>(null) }
    var programDetailCount by remember(songId, commentThreadId) { mutableStateOf<Int?>(null) }
    var localCountFloor by remember(songId, commentThreadId) { mutableStateOf<Int?>(null) }
    val knownServerCount = fetchedTotalCount ?: programDetailCount
    val displayTotalCount = maxOf(knownServerCount ?: 0, localCountFloor ?: 0)
    // 歌曲/MV 等对应评论线程首屏响应；节目详情的 commentCount 可独立填播客标题。
    // 详情卡计数可能是旧值或失败时的默认 0，不能拿来充当评论区的已加载计数。
    LaunchedEffect(isPodcast, commentThreadId) {
        val programId = if (isPodcast) commentThreadId?.removePrefix("A_DJ_1_")?.toLongOrNull() else null
        if (programId != null) {
            programDetailCount = neteaseRepository.getDjProgramLikeInfo(programId).getOrNull()
                ?.commentCount?.coerceIn(0L, Int.MAX_VALUE.toLong())?.toInt()
        }
    }
    // 首载/切档=loading,追加=loadingMore(重入守卫读两者);失败置 failed 出重试行——
    // 旧版失败直接 hasMore=false 假装到底,网络抖一下评论列表就"没了"
    var loading by remember(songId, commentThreadId) { mutableStateOf(true) }
    var loadingMore by remember(songId, commentThreadId) { mutableStateOf(false) }
    var hasMore by remember(songId, commentThreadId) { mutableStateOf(true) }
    var failed by remember(songId, commentThreadId) { mutableStateOf(false) }
    var requestVersion by remember(songId, commentThreadId) { mutableIntStateOf(0) }
    // v2 cursor 分页:服务端算好下一页游标,透传即可(null=没有更多);
    // pageNo 必须随页递增(恒 1 时服务端无视 cursor 原样返回第一页,探针实证)
    var cursor by remember(songId, commentThreadId) { mutableStateOf<String?>(null) }
    var pageNo by remember(songId, commentThreadId) { mutableStateOf(1) }
    // 楼中楼:同时只展开一条,收起即清
    var expandedCommentId by remember(songId, commentThreadId) { mutableStateOf<Long?>(null) }
    var floorComments by remember(songId, commentThreadId) {
        mutableStateOf<List<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment>>(emptyList())
    }
    var floorCursor by remember(songId, commentThreadId) { mutableStateOf<Long?>(null) }
    var floorLoading by remember(songId, commentThreadId) { mutableStateOf(false) }
    var floorFailed by remember(songId, commentThreadId) { mutableStateOf(false) }

    fun loadFirst(target: NeteaseCommentSort) {
        if (isPodcast && commentThreadId == null) { failed = true; return }
        if (loading && requestVersion != 0) return
        loading = true
        failed = false
        cursor = null
        pageNo = 1
        requestVersion += 1
        val version = requestVersion
        coroutineScope.launch {
            val page =
                neteaseRepository.getSongCommentsPage(
                    songId,
                    sortType = target.wire,
                    cursor = target.firstCursor,
                    pageNo = 1,
                    threadId = commentThreadId,
                )
            if (version != requestVersion) return@launch
            if (page == null) {
                failed = true
            } else {
                comments = page.items
                fetchedTotalCount = page.totalCount
                // 回显去重:有 id 的按 id 匹配;id 缺失(xeapi 偶不回 id)的 ghost 一并摘除
                // ——顶层回显永远匹配不上它,留在 pending 里会以残影形式永久置顶
                pendingLocalComments = pendingLocalComments.filterNot { pending ->
                    pending.commentId == null || page.items.any { it.commentId == pending.commentId }
                }
                hasMore = page.hasMore
                cursor = page.nextCursor
            }
            loading = false
        }
    }

    fun loadMore() {
        if (isPodcast && commentThreadId == null) return
        if (loading || loadingMore || !hasMore) return
        val next = cursor ?: return
        loadingMore = true
        pageNo += 1
        val version = requestVersion
        coroutineScope.launch {
            val page =
                neteaseRepository.getSongCommentsPage(
                    songId,
                    sortType = sort.wire,
                    cursor = next,
                    pageNo = pageNo,
                    threadId = commentThreadId,
                )
            if (version != requestVersion) return@launch
            if (page == null) {
                failed = true
                pageNo -= 1
            } else {
                fetchedTotalCount = page.totalCount ?: fetchedTotalCount
                // 同一条评论跨页/跨档可能重复,按评论 id 去重
                val oldSize = comments.size
                val deduped = (comments + page.items).distinctBy { it.commentId }
                comments = deduped
                hasMore = page.hasMore
                cursor = page.nextCursor
                failed = false
                // 停滞防护:服务端返回了一页但没有任何新评论(游标不推进/重叠页),
                // 继续拉只会原地打转,直接按到底处理
                if (page.items.isNotEmpty() && deduped.size == oldSize) {
                    hasMore = false
                }
            }
            loadingMore = false
        }
    }

    fun collapseFloor() {
        expandedCommentId = null
        floorComments = emptyList()
        floorCursor = null
        floorLoading = false
        floorFailed = false
    }

    fun loadFloorPage(
        parentId: Long,
        time: Long,
        isFirstPage: Boolean,
    ) {
        if (isPodcast && commentThreadId == null) return
        if (floorLoading) return
        floorLoading = true
        floorFailed = false
        coroutineScope.launch {
            val page =
                neteaseRepository.getSongCommentFloorPage(
                    songId,
                    parentCommentId = parentId,
                    limit = 20,
                    time = time,
                    threadId = commentThreadId,
                )
            if (page == null) {
                floorFailed = true
            } else {
                floorComments =
                    if (isFirstPage) page.first else (floorComments + page.first).distinctBy { it.commentId }
                floorCursor = page.second
            }
            floorLoading = false
        }
    }

    // 点赞乐观更新+失败回退:服务端按账号/设备可能风控拒绝(250"存在安全风险"等)
    var likePending by remember(songId, commentThreadId) { mutableStateOf<Set<Long>>(emptySet()) }

    fun toggleLike(
        comment: com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment,
        isFloor: Boolean,
    ) {
        val id = comment.commentId ?: return
        if (id in likePending) return
        // 节目线程未解析时禁止回退到 mainSong 的歌曲评论。
        if (isPodcast && commentThreadId == null) {
            showToast(
                message = runBlocking { getString(Res.string.netease_action_failed) },
                duration = ToastDuration.Short,
                gravity = ToastGravity.Bottom,
            )
            return
        }
        val oldLiked = comment.liked
        val oldCount = comment.likedCount ?: 0
        fun patch(list: List<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment>): List<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment> =
            list.map {
                if (it.commentId == id) {
                    it.copy(
                        liked = !oldLiked,
                        likedCount = if (oldLiked) maxOf(oldCount - 1, 0) else oldCount + 1,
                    )
                } else {
                    it
                }
            }
        if (isFloor) floorComments = patch(floorComments) else comments = patch(comments)
        likePending = likePending + id
        coroutineScope.launch {
            neteaseRepository.setCommentLiked(songId, id, like = !oldLiked, threadId = commentThreadId).onFailure { e ->
                fun revert(list: List<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment>): List<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment> =
                    list.map {
                        if (it.commentId == id) {
                            it.copy(liked = oldLiked, likedCount = oldCount)
                        } else {
                            it
                        }
                    }
                if (isFloor) floorComments = revert(floorComments) else comments = revert(comments)
                showToast(
                    message = e.message ?: "failed",
                    duration = ToastDuration.Short,
                    gravity = ToastGravity.Bottom,
                )
            }
            likePending = likePending - id
        }
    }

    LaunchedEffect(songId, commentThreadId) {
        // 播客 threadId 缺失时绝不请求歌曲线程。
        if (isPodcast && commentThreadId == null) {
            if (threadId != null) failed = true
            return@LaunchedEffect
        }
        loadFirst(sort)
    }

    // 发表/回复评论:官方交互=点评论弹回复框;对话框形态(居中 AlertDialog)避开
    // ModalBottomSheet 内 IME inset 不可用的已知问题
    var showPostDialog by remember(songId, commentThreadId) { mutableStateOf(false) }
    var replyTarget by remember(songId, commentThreadId) {
        mutableStateOf<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment?>(null)
    }
    var postText by remember(songId, commentThreadId) { mutableStateOf("") }
    var posting by remember(songId, commentThreadId) { mutableStateOf(false) }
    val postSuccessText = stringResource(Res.string.post_comment_success)
    val waitingToSyncText = stringResource(Res.string.comment_waiting_to_sync)

    // 删除自己发的评论:入口=长按自己的评论(服务端 userId 比对)或本会话刚发的回显条
    // (timeStr=等待同步标记)。ghost(xeapi 偶不回 id)只做本地摘除,无 id 删不了服务端
    var currentUserId by remember(songId, commentThreadId) { mutableStateOf<Long?>(null) }
    LaunchedEffect(songId, commentThreadId) {
        currentUserId = runCatching { neteaseRepository.currentNeteaseUserId() }.getOrNull()
    }
    var pendingDelete by remember(songId, commentThreadId) {
        mutableStateOf<com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment?>(null)
    }
    var deletePending by remember(songId, commentThreadId) { mutableStateOf(false) }
    val deleteTitleText = stringResource(Res.string.delete_comment_title)
    val deleteMessageText = stringResource(Res.string.delete_comment_message)
    val deleteConfirmText = stringResource(Res.string.delete)
    val deleteCancelText = stringResource(Res.string.cancel)

    fun isOwnComment(comment: com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment): Boolean =
        (comment.userId != null && comment.userId == currentUserId) ||
            comment.timeStr == waitingToSyncText

    fun confirmDelete() {
        val comment = pendingDelete ?: return
        pendingDelete = null
        if (deletePending) return
        // 弹窗期间列表可能已被重载/收起,目标不在了就不再处理
        val isFloor = floorComments.any { it === comment }
        if (!isFloor && (pendingLocalComments + comments).none { it === comment }) return
        if (isPodcast && commentThreadId == null) {
            showToast(
                message = runBlocking { getString(Res.string.netease_action_failed) },
                duration = ToastDuration.Short,
                gravity = ToastGravity.Bottom,
            )
            return
        }
        val floorIndex = floorComments.indexOf(comment)
        val topLevelIndex = (pendingLocalComments + comments).indexOf(comment)
        // 乐观摘除
        pendingLocalComments = pendingLocalComments.filterNot { it === comment }
        comments = comments.filterNot { it === comment }
        floorComments = floorComments.filterNot { it === comment }
        if (isFloor) {
            // 楼层删除:父评论 replyCount-1(与乐观回复 +1 对称)
            comments =
                comments.map {
                    if (it.commentId == expandedCommentId && it.replyCount > 0) {
                        it.copy(replyCount = it.replyCount - 1)
                    } else {
                        it
                    }
                }
        } else {
            // 顶层删除:本地计数叠层-1(与发评 +1 对称),下次进弹窗以服务端计数为准
            localCountFloor = maxOf(displayTotalCount, localCountFloor ?: 0) - 1
        }
        val id = comment.commentId ?: return
        deletePending = true
        coroutineScope.launch {
            neteaseRepository
                .deleteSongComment(songId, id, threadId = commentThreadId)
                .onFailure { e ->
                    // 失败回插原位(越界钳尾)+计数回滚
                    if (isFloor) {
                        val at = floorIndex.coerceIn(0, floorComments.size)
                        floorComments = floorComments.toMutableList().apply { add(at, comment) }
                        comments =
                            comments.map {
                                if (it.commentId == expandedCommentId) it.copy(replyCount = it.replyCount + 1) else it
                            }
                    } else {
                        val at = (topLevelIndex - pendingLocalComments.size).coerceIn(0, comments.size)
                        comments = comments.toMutableList().apply { add(at, comment) }
                        localCountFloor = maxOf(displayTotalCount, localCountFloor ?: 0) + 1
                    }
                    showToast(
                        message = e.message ?: "failed",
                        duration = ToastDuration.Short,
                        gravity = ToastGravity.Bottom,
                    )
                }
            deletePending = false
        }
    }

    fun submitPost() {
        if (isPodcast && commentThreadId == null) return
        val text = postText.trim()
        if (text.isEmpty() || posting) return
        val target = replyTarget
        posting = true
        coroutineScope.launch {
            neteaseRepository
                .postSongComment(songId, text, replyTo = target?.commentId, threadId = commentThreadId)
                .onSuccess { newCommentId ->
                    posting = false
                    showPostDialog = false
                    postText = ""
                    replyTarget = null
                    val accountName = runCatching { dataStoreManager.neteaseAccountName.first() }.getOrNull()
                    val accountAvatar = runCatching { dataStoreManager.neteaseAccountThumbUrl.first() }.getOrNull()
                    if (target == null) {
                        // 顶层评论:pending 置顶展示,重载首屏后按 id 去重摘除(loadFirst 里)
                        pendingLocalComments =
                            listOf(
                                com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment(
                                    nickname = accountName?.takeIf { it.isNotBlank() },
                                    avatarUrl = accountAvatar?.takeIf { it.isNotBlank() },
                                    content = text,
                                    commentId = newCommentId,
                                    timeStr = waitingToSyncText,
                                ),
                            ) + pendingLocalComments
                        localCountFloor = maxOf(displayTotalCount, localCountFloor ?: 0) + 1
                        showToast(message = postSuccessText, duration = ToastDuration.Short, gravity = ToastGravity.Bottom)
                        // 新评论在"最新"档最前,发布后切到最新并重载首屏让它立即可见
                        if (sort != NeteaseCommentSort.LATEST) {
                            sort = NeteaseCommentSort.LATEST
                        }
                        collapseFloor()
                        loadFirst(NeteaseCommentSort.LATEST)
                    } else {
                        // 回复属楼中楼,绝不进顶层 pending——顶层重拉永远等不到它的回显,
                        // 按摘除条件会永久钉在列表顶。乐观落位:目标所在楼层正展开时插入
                        // 该楼层(楼层新→旧排,前插)+楼层所属父评论 replyCount+1 让
                        // "N 条回复"入口即时出现;顶层列表内容未变,不切档不重载
                        // (重载只会覆盖乐观计数,回复本身也不会出现在顶层页)
                        val optimisticReply =
                            com.maxrave.domain.data.entities.NeteaseSongInfoEntity.HotComment(
                                nickname = accountName?.takeIf { it.isNotBlank() },
                                avatarUrl = accountAvatar?.takeIf { it.isNotBlank() },
                                content = text,
                                commentId = newCommentId,
                                timeStr = waitingToSyncText,
                                beRepliedNickname = target.nickname,
                                beRepliedContent = target.content,
                            )
                        if (expandedCommentId != null &&
                            (
                                target.commentId == expandedCommentId ||
                                    floorComments.any { it.commentId == target.commentId }
                            )
                        ) {
                            floorComments = listOf(optimisticReply) + floorComments
                        }
                        val parentId =
                            if (comments.any { it.commentId == target.commentId }) {
                                target.commentId
                            } else {
                                expandedCommentId ?: target.commentId
                            }
                        comments =
                            comments.map {
                                if (it.commentId == parentId) it.copy(replyCount = it.replyCount + 1) else it
                            }
                        showToast(message = postSuccessText, duration = ToastDuration.Short, gravity = ToastGravity.Bottom)
                    }
                }
                .onFailure { e ->
                    posting = false
                    showToast(
                        message = e.message ?: "failed",
                        duration = ToastDuration.Short,
                        gravity = ToastGravity.Bottom,
                    )
                }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        // sheet=独立窗口,根点击观察器看不到——这里挂同款旁观观察器(网易评论面板)
        modifier = Modifier.hapticTapFeedback(),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        // 头部跟随上游 YT 评论页形态(2026-10-28):全屏 Card 从状态栏下起(YT 版同款),
        // 拖拽条 32×4 对齐;不再用 0.95 留呼吸位的旧形态
        val localDensity = LocalDensity.current
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(top = with(localDensity) { WindowInsets.statusBars.getTop(localDensity).toDp() }),
        ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            colors = CardDefaults.cardColors().copy(containerColor = dark.container),
        ) {
            Column(Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier =
                        Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(32.dp)
                            .height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = dark.handle),
                    shape = RoundedCornerShape(50),
                ) {}
                // 头部行跟随 YT 版形态:标题+计数同排,下方分割线。
                // 关闭叉号已按用户要求移除(2026-11-02,与 YT 版同步)——下拉拖拽条或点遮罩关闭
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 6.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.comment_label),
                        style = typo().titleMedium,
                        color = dark.content,
                    )
                    if (knownServerCount != null && displayTotalCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatCompactCount(displayTotalCount),
                            style = typo().bodyMedium,
                            color = dark.subtitle,
                        )
                    }
                }
                // 热门/最新排序切换:热门=服务端精华热评一次拉全,最新=offset 翻页
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NeteaseCommentSort.entries.forEach { candidate ->
                        Surface(
                            onClick = {
                                if (sort != candidate && !loading) {
                                    sort = candidate
                                    collapseFloor()
                                    comments = emptyList()
                                    hasMore = true
                                    failed = false
                                    loadFirst(candidate)
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = if (sort == candidate) dark.handle.copy(alpha = 0.45f) else Color.Transparent,
                        ) {
                            Text(
                                text =
                                    stringResource(
                                        when (candidate) {
                                            NeteaseCommentSort.RECOMMEND -> Res.string.sort_recommend
                                            NeteaseCommentSort.HOT -> Res.string.sort_hot
                                            NeteaseCommentSort.LATEST -> Res.string.sort_by_newest
                                        },
                                    ),
                                style = typo().labelMedium,
                                color = if (sort == candidate) dark.content else dark.subtitle,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
                HorizontalDivider(color = dark.handle, thickness = 0.5.dp)
                // 手势隔离:吃掉列表滚动/惯性的一切剩余量,使下滑关闭手势不作用于评论
                // 内容(0.95 全屏下列表顶部下拉极易误触 sheet 拖拽);关闭手势保留在
                // 标题/拖拽条区域(无列表消费,剩余量仍归 sheet)
                val listGestureSink =
                    remember {
                        object : NestedScrollConnection {
                            override fun onPostScroll(
                                consumed: Offset,
                                available: Offset,
                                source: NestedScrollSource,
                            ): Offset =
                                // 只拦下拉(available.y>0=内容滚到顶后继续下拉);上滑剩余不拦,
                                // 否则影响 sheet 自身展开语义
                                if (available.y > 0) Offset(0f, available.y) else Offset.Zero

                            override suspend fun onPostFling(
                                consumed: Velocity,
                                available: Velocity,
                            ): Velocity =
                                if (available.y > 0) available else Velocity.Zero
                        }
                    }
                val commentListState = remember(songId, commentThreadId, sort) {
                    androidx.compose.foundation.lazy.LazyListState()
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).nestedScroll(listGestureSink),
                    state = commentListState,
                    contentPadding = PaddingValues(vertical = 6.dp),
                ) {
                    items(pendingLocalComments + comments) { comment ->
                        Column(Modifier.fillMaxWidth()) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                            ) {
                                AsyncImage(
                                    model = comment.avatarUrl,
                                    contentDescription = null,
                                    modifier =
                                        Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(50)),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                // 点评论=回复该条(官方交互);长按自己的评论=删除;点赞按钮在右侧独立处理点击
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .combinedClickable(
                                            onClick = {
                                                if (comment.commentId != null) {
                                                    replyTarget = comment
                                                    postText = ""
                                                    showPostDialog = true
                                                }
                                            },
                                            onLongClick = { if (isOwnComment(comment)) pendingDelete = comment },
                                        ),
                                ) {
                                    Text(
                                        text =
                                            listOfNotNull(
                                                comment.nickname,
                                                comment.location,
                                                comment.timeStr,
                                            ).joinToString(" · "),
                                        style = typo().labelSmall,
                                        color = dark.subtitle,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    NeteaseEmojiText(
                                        text = comment.content,
                                        style = typo().bodyMedium,
                                        color = dark.content,
                                    )
                                    // 本条是回复时引用的父评论摘要(官方 app "回复 @xx: ..." 同款)
                                    comment.beRepliedNickname?.let { repliedTo ->
                                        NeteaseEmojiText(
                                            text = "回复 @${repliedTo}: ${comment.beRepliedContent.orEmpty()}",
                                            style = typo().labelSmall,
                                            color = dark.subtitle,
                                            maxLines = 2,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                    val commentId = comment.commentId
                                    if (comment.replyCount > 0 && commentId != null) {
                                        TextButton(
                                            onClick = {
                                                if (expandedCommentId == commentId) {
                                                    collapseFloor()
                                                } else {
                                                    collapseFloor()
                                                    expandedCommentId = commentId
                                                    loadFloorPage(commentId, -1L, isFirstPage = true)
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 4.dp),
                                            modifier = Modifier.height(26.dp),
                                        ) {
                                            Text(
                                                text =
                                                    stringResource(
                                                        Res.string.n_replies,
                                                        formatCompactCount(comment.replyCount),
                                                    ) + " ›",
                                                style = typo().labelMedium,
                                                color = dark.subtitle,
                                            )
                                        }
                                    }
                                }
                                // 点赞/取消点赞:乐观更新,风控/未登录拒绝时回退并 toast 服务端文案
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    modifier =
                                        Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { toggleLike(comment, isFloor = false) }
                                            .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
                                ) {
                                    Icon(
                                        imageVector = if (comment.liked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (comment.liked) Color(0xFFEC4141) else dark.subtitle,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = comment.likedCount?.let { formatCompactCount(it) } ?: "",
                                        style = typo().labelSmall,
                                        color = if (comment.liked) Color(0xFFEC4141) else dark.subtitle,
                                    )
                                }
                            }
                            // 楼中楼展开区:缩进对齐主评论内容列(20+36+12)
                            val expandedId = comment.commentId
                            if (expandedId != null && expandedCommentId == expandedId) {
                                Column(Modifier.padding(start = 68.dp)) {
                                    floorComments.forEach { reply ->
                                        Row(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(end = 20.dp, bottom = 8.dp),
                                        ) {
                                            AsyncImage(
                                                model = reply.avatarUrl,
                                                contentDescription = null,
                                                modifier =
                                                    Modifier
                                                        .size(24.dp)
                                                        .clip(RoundedCornerShape(50)),
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(
                                                Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .combinedClickable(
                                                        onClick = {
                                                            if (reply.commentId != null) {
                                                                replyTarget = reply
                                                                postText = ""
                                                                showPostDialog = true
                                                            }
                                                        },
                                                        onLongClick = { if (isOwnComment(reply)) pendingDelete = reply },
                                                    ),
                                            ) {
                                                Text(
                                                    text =
                                                        listOfNotNull(
                                                            reply.nickname,
                                                            reply.location,
                                                            reply.timeStr,
                                                        ).joinToString(" · "),
                                                    style = typo().labelSmall,
                                                    color = dark.subtitle,
                                                )
                                                NeteaseEmojiText(
                                                    text = reply.content,
                                                    style = typo().bodySmall,
                                                    color = dark.content,
                                                )
                                            }
                                            // 楼层回复同样可点赞(乐观+失败回退)
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                modifier =
                                                    Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { toggleLike(reply, isFloor = true) }
                                                        .padding(start = 8.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (reply.liked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                                                    contentDescription = null,
                                                    tint = if (reply.liked) Color(0xFFEC4141) else dark.subtitle,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                                reply.likedCount?.let { count ->
                                                    Text(
                                                        text = formatCompactCount(count),
                                                        style = typo().labelSmall,
                                                        color = if (reply.liked) Color(0xFFEC4141) else dark.subtitle,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    when {
                                        floorFailed ->
                                            TextButton(
                                                onClick = {
                                                    loadFloorPage(
                                                        expandedId,
                                                        floorCursor ?: -1L,
                                                        isFirstPage = floorComments.isEmpty(),
                                                    )
                                                },
                                            ) {
                                                Text(text = stringResource(Res.string.retry), style = typo().labelMedium)
                                            }
                                        floorLoading -> Box(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp))
                                        }
                                        // 尾部占位滚进组合视口即自动续拉(时间戳游标),拉完为止
                                        floorCursor != null -> Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            LaunchedEffect(floorComments.size, floorCursor) {
                                                loadFloorPage(expandedId, floorCursor ?: -1L, isFirstPage = false)
                                            }
                                        }
                                        floorComments.isNotEmpty() -> TextButton(onClick = { collapseFloor() }) {
                                            Text(
                                                text = stringResource(Res.string.collapse_replies),
                                                style = typo().labelMedium,
                                                color = dark.subtitle,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                failed ->
                                    TextButton(
                                        onClick = { if (comments.isEmpty()) loadFirst(sort) else loadMore() },
                                    ) {
                                        Text(text = stringResource(Res.string.retry), style = typo().labelMedium)
                                    }
                                loading && comments.isEmpty() ->
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                comments.isEmpty() && pendingLocalComments.isEmpty() ->
                                    Text(
                                        text = stringResource(Res.string.no_comments),
                                        style = typo().labelMedium,
                                        color = dark.subtitle,
                                    )
                                hasMore -> {
                                    // 尾部占位滚进组合视口(LazyColumn 预组合=近底)即自动翻页;
                                    // key 挂列表长度,每页落地后自然续拉下一页
                                    LaunchedEffect(comments.size, cursor, sort) {
                                        loadMore()
                                    }
                                    if (loadingMore) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    }
                                }
                                else ->
                                    Text(
                                        text = stringResource(Res.string.end_of_list),
                                        style = typo().labelSmall,
                                        color = dark.subtitle,
                                    )
                            }
                        }
                    }
                }
                if ((!isPodcast && (threadId == null || isMv)) || (isPodcast && commentThreadId != null)) Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .background(dark.container)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = dark.handle.copy(alpha = 0.35f),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            // 回复目标在输入框内部展示(用户定案,不单独出按钮)
                            replyTarget?.let { target ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.reply_hint, target.nickname ?: ""),
                                        style = typo().labelSmall,
                                        color = dark.content,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = SimpIcons.Close,
                                        contentDescription = "Cancel reply",
                                        tint = dark.subtitle,
                                        modifier =
                                            Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .clickable { replyTarget = null }
                                                .padding(2.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 32.dp),
                            ) {
                                if (postText.isEmpty()) {
                                    Text(
                                        text = stringResource(Res.string.post_comment_hint),
                                        style = typo().bodyMedium,
                                        color = dark.subtitle,
                                        maxLines = 1,
                                    )
                                }
                                BasicTextField(
                                    value = postText,
                                    onValueChange = { postText = it },
                                    textStyle = typo().bodyMedium.copy(color = dark.content),
                                    cursorBrush = SolidColor(dark.content),
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        enabled = postText.isNotBlank() && !posting,
                        onClick = { submitPost() },
                    ) {
                        Text(
                            text = stringResource(Res.string.send),
                            style = typo().labelMedium,
                            color = if (postText.isNotBlank()) dark.content else dark.subtitle,
                        )
                    }
                }
            }
        }
        }
    }
    // 删除确认:居中 AlertDialog(sheet 内不需要输入,天然避开 IME/inset 限制)
    pendingDelete?.let {
        AlertDialog(
            onDismissRequest = { if (!deletePending) pendingDelete = null },
            title = {
                Text(text = deleteTitleText, style = typo().titleMedium, color = dark.content)
            },
            text = {
                Text(text = deleteMessageText, style = typo().bodyMedium, color = dark.subtitle)
            },
            confirmButton = {
                TextButton(onClick = { confirmDelete() }) {
                    Text(text = deleteConfirmText, style = typo().labelLarge, color = Color(0xFFEC4141))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(text = deleteCancelText, style = typo().labelLarge, color = dark.content)
                }
            },
            containerColor = dark.container,
        )
    }
}
/** The YouTube Dislike action's three states, for the song sheet and the player rows. */
enum class YouTubeDislikeState {
    DISLIKE,
    DISLIKING,
    DISLIKED,
}
