package com.maxrave.simpmusic.ui.screen.library

import androidx.compose.foundation.clickable
import com.maxrave.domain.data.model.library.LibraryCollectionPreview
import com.maxrave.simpmusic.ui.component.CollectionCard
import com.maxrave.simpmusic.ui.component.WideCard
import com.maxrave.simpmusic.ui.component.taste.libraryCardColor
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.list.FollowedArtistsDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.maxrave.simpmusic.ui.screen.library.LibraryDynamicPlaylistType
import simpmusic.composeapp.generated.resources.replay_mix
import simpmusic.composeapp.generated.resources.library_artist_count
import simpmusic.composeapp.generated.resources.liked_songs_count
import simpmusic.composeapp.generated.resources.replay_mix_subtitle
import simpmusic.composeapp.generated.resources.favorite
import org.jetbrains.compose.resources.pluralStringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.utils.LocalResource
import com.maxrave.simpmusic.extension.scrollReportingEffect
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.HomeItemContentPlaylist
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.screen.home.NeteaseAlbumRow
import com.maxrave.simpmusic.ui.theme.LibraryGridDefaults
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.confirm
import simpmusic.composeapp.generated.resources.followed
import simpmusic.composeapp.generated.resources.collected_playlists
import simpmusic.composeapp.generated.resources.created_playlists
import simpmusic.composeapp.generated.resources.create_new_playlist
import simpmusic.composeapp.generated.resources.delete_playlist_title
import simpmusic.composeapp.generated.resources.delete_youtube_playlist_message
import simpmusic.composeapp.generated.resources.no_YouTube_playlists
import simpmusic.composeapp.generated.resources.starred_albums
import simpmusic.composeapp.generated.resources.unsubscribe_playlist_title
import simpmusic.composeapp.generated.resources.unsubscribe_youtube_playlist_message

/**
 * "您的 YouTube Music" tab(2026-09-20 定稿):分区镜像"您的网易云"——
 * 系统歌单置顶满行(红心歌单 Liked Music 等,browseId 固定) / 创建的歌单(云端自建) /
 * 收藏的歌单(他人创建,tab2) / 收藏的专辑(云端) / 关注的歌手(本地镜像;沉底)。
 * **不放本地歌单**——本地歌单/收藏是刻意下线的功能,入口不在这里恢复。
 *
 * 布局走 [LibraryGridDefaults] 统一口径(主页 15dp 边距);专辑/歌手行复用网易 tab 同款
 * 行组件(horizontalPadding=0,网格整体已缩进);分区独立降级,失败分区隐藏。
 * 分区数据来自 [com.maxrave.domain.repository.PlaylistRepository.getLibraryPlaylistSplit]
 * (YTM App"已创建/已喜欢"筛选同源 tab;单 tab 响应退化见其注释)。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryYouTubeTab(
    navController: NavController,
    contentPadding: PaddingValues,
    playlists: LocalResource<List<PlaylistsResult>>,
    likedPlaylists: LocalResource<List<PlaylistsResult>> = LocalResource.Loading(),
    autoPlaylists: LocalResource<List<PlaylistsResult>> = LocalResource.Loading(),
    albums: LocalResource<List<AlbumsResult>>,
    artists: LocalResource<List<ArtistsResult>>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    // 歌单移除操作对齐网易逻辑(2026-09-21):自建=删除、收藏=取消收藏,长按确认弹窗;
    // 系统歌单(LM/SE)置顶行不参与。两端同一 playlist/delete 端点,语义由归属决定
    onDeletePlaylist: (playlistId: String) -> Unit = {},
    onUnsubscribePlaylist: (playlistId: String) -> Unit = {},
    /** 分区标题行尾 + 号:命名弹窗→建 YT 空歌单(VM 管成功 toast+本地插入)——与网易 tab 同款 */
    onCreatePlaylist: (name: String) -> Unit = {},
    onScrolling: (onTop: Boolean) -> Unit = {},
    // 顶区卡片栈数据(follow 网易侧逻辑,2026-11-28):收藏 hero=赞过的音乐(LM 歌单),
    // Replay Mix 卡,小卡行=稍后再听|已关注(云端订阅)。favoritePreview 仅在 LM 缺席时兜底;
    // likedCovers/watchLaterCovers=LM/SE 卡的歌曲封面扇(前三首,browse 拉取),null 回落马赛克单封
    favoritePreview: LibraryCollectionPreview? = null,
    replayMixPreview: LibraryCollectionPreview? = null,
    showReplayMix: Boolean = false,
    likedCovers: List<String>? = null,
    watchLaterCovers: List<String>? = null,
) {
    // 长按目标:待确认删除(自建)/取消收藏(他人歌单)的写操作,均弹窗确认
    var deletePlaylistTarget by remember { mutableStateOf<PlaylistsResult?>(null) }
    var unsubscribePlaylistTarget by remember { mutableStateOf<PlaylistsResult?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    val state = rememberLazyGridState()
    state.scrollReportingEffect(onScrolling)
    val pullToRefreshState = rememberPullToRefreshState()

    val playlistList = (playlists as? LocalResource.Success)?.data.orEmpty()
    val likedList = (likedPlaylists as? LocalResource.Success)?.data.orEmpty()
    val autoList = (autoPlaylists as? LocalResource.Success)?.data.orEmpty()
    // LM(赞过的音乐)/SE(稍后再听)从置顶行拆出做卡片(2026-11-28 用户定案);其余(WL 等)留置顶行
    val likedMusicEntry = autoList.firstOrNull { it.browseId.removePrefix("VL") == "LM" }
    val watchLaterEntry = autoList.firstOrNull { it.browseId.removePrefix("VL") == "SE" }
    val otherAutoList = autoList.filterNot { it.browseId.removePrefix("VL") in setOf("LM", "SE") }
    val albumList = (albums as? LocalResource.Success)?.data.orEmpty()
    val artistList = (artists as? LocalResource.Success)?.data.orEmpty()
    val anyLoading =
        playlists is LocalResource.Loading ||
            likedPlaylists is LocalResource.Loading ||
            autoPlaylists is LocalResource.Loading ||
            albums is LocalResource.Loading ||
            artists is LocalResource.Loading
    val hasContent =
        playlistList.isNotEmpty() || likedList.isNotEmpty() || autoList.isNotEmpty() ||
            albumList.isNotEmpty()

    PullToRefreshBox(
        modifier = Modifier.fillMaxSize(),
        state = pullToRefreshState,
        onRefresh = onRefresh,
        isRefreshing = isRefreshing,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullToRefreshState,
                isRefreshing = isRefreshing,
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = contentPadding.calculateTopPadding()),
                containerColor = PullToRefreshDefaults.indicatorContainerColor,
                color = PullToRefreshDefaults.indicatorColor,
                maxDistance = PullToRefreshDefaults.PositionalThreshold,
            )
        },
    ) {
        when {
            // 首拉:整页 spinner(与其它库分区 tab 一致)
            !hasContent && anyLoading -> CenterLoadingBox(Modifier.fillMaxSize())

            // 三分区全空(或全被独立降级隐藏):空态文案
            !hasContent ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.no_YouTube_playlists),
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

            else -> {
                val layoutDirection = LocalLayoutDirection.current
                val gridContentPadding =
                    PaddingValues(
                        start = contentPadding.calculateStartPadding(layoutDirection) + LibraryGridDefaults.horizontalPadding,
                        top = contentPadding.calculateTopPadding() + 4.dp,
                        end = contentPadding.calculateEndPadding(layoutDirection) + LibraryGridDefaults.horizontalPadding,
                        bottom = 8.dp,
                    )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = LibraryGridDefaults.minTileSize),
                    horizontalArrangement = LibraryGridDefaults.horizontalArrangement,
                    verticalArrangement = LibraryGridDefaults.verticalArrangement,
                    contentPadding = gridContentPadding,
                    state = state,
                ) {
                    // 顶区卡片栈(follow 网易侧):收藏 hero=赞过的音乐(LM 歌单数据/歌单页)
                    // → Replay Mix → 小卡行(稍后再听 | 已关注云端);其余系统歌单(WL 等)留置顶行
                    item(span = { GridItemSpan(maxLineSpan) }, key = "yt_top_cards") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            WideCard(
                                title = likedMusicEntry?.title ?: stringResource(Res.string.favorite),
                                subtitle =
                                    likedMusicEntry?.itemCount
                                        ?: favoritePreview?.count?.let { pluralStringResource(Res.plurals.liked_songs_count, it, it) },
                                preview =
                                    likedCovers?.let { LibraryCollectionPreview(0, it) }
                                        ?: likedMusicEntry?.let {
                                            LibraryCollectionPreview(0, listOfNotNull(it.thumbnails.lastOrNull()?.url))
                                        } ?: favoritePreview,
                                container = libraryCardColor(),
                            ) {
                                if (likedMusicEntry != null) {
                                    navController.navigate(
                                        PlaylistDestination(likedMusicEntry.browseId, isYourYouTubePlaylist = true),
                                    )
                                } else {
                                    navController.navigate(
                                        LibraryDynamicPlaylistDestination(type = LibraryDynamicPlaylistType.Favorite.toStringParams()),
                                    )
                                }
                            }
                            if (showReplayMix) {
                                WideCard(
                                    title = stringResource(Res.string.replay_mix),
                                    subtitle = replayMixPreview?.let { stringResource(Res.string.replay_mix_subtitle) },
                                    preview = replayMixPreview,
                                    container = libraryCardColor(),
                                ) {
                                    navController.navigate(
                                        LibraryDynamicPlaylistDestination(type = LibraryDynamicPlaylistType.ReplayMix.toStringParams()),
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                // 稍后再听小卡(SE 歌单;标题/计数用服务端下发文案,无本地资源)
                                if (watchLaterEntry != null) {
                                    CollectionCard(
                                        title = watchLaterEntry.title,
                                        preview =
                                            watchLaterCovers?.let { LibraryCollectionPreview(0, it) }
                                                ?: LibraryCollectionPreview(0, listOfNotNull(watchLaterEntry.thumbnails.lastOrNull()?.url)),
                                        countText = watchLaterEntry.itemCount,
                                        round = false,
                                        container = libraryCardColor(),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        navController.navigate(
                                            PlaylistDestination(watchLaterEntry.browseId, isYourYouTubePlaylist = true),
                                        )
                                    }
                                }
                                // 已关注小卡(云端订阅列表页)
                                CollectionCard(
                                    title = stringResource(Res.string.followed),
                                    preview =
                                        if (artistList.isNotEmpty()) {
                                            LibraryCollectionPreview(
                                                artistList.size,
                                                artistList.mapNotNull { it.thumbnails.lastOrNull()?.url },
                                            )
                                        } else {
                                            null
                                        },
                                    countText =
                                        if (artistList.isNotEmpty()) {
                                            pluralStringResource(Res.plurals.library_artist_count, artistList.size, artistList.size)
                                        } else {
                                            null
                                        },
                                    round = true,
                                    container = libraryCardColor(),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    navController.navigate(FollowedArtistsDestination(source = "YOUTUBE"))
                                }
                            }
                        }
                    }

                    // 其余系统歌单(WL 等)置顶满行
                    if (otherAutoList.isNotEmpty()) {
                        items(otherAutoList, span = { GridItemSpan(maxLineSpan) }, key = { "yt_auto_${it.browseId}" }) { playlist ->
                            PinnedPlaylistRow(
                                playlist = playlist,
                                onClick = {
                                    navController.navigate(
                                        PlaylistDestination(playlist.browseId, isYourYouTubePlaylist = true),
                                    )
                                },
                            )
                        }
                    }

                    // "创建的歌单"分区:标题行尾 + 号新建入口(fork 2026-12-23 用户定案:与
                    // 网易 tab 同款同位;11-28 四轮曾删 tile);建 YT 空歌单走
                    // createYouTubePlaylistInLibrary(toast+单体回读+事件即时插入)
                    item(span = { GridItemSpan(maxLineSpan) }, key = "yt_cloud_header") {
                        SectionHeader(
                            stringResource(Res.string.created_playlists),
                            trailing = {
                                IconButton(onClick = { showCreateDialog = true }) {
                                    Icon(
                                        imageVector = SimpIcons.PlaylistAdd,
                                        contentDescription = stringResource(Res.string.create_new_playlist),
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            },
                        )
                    }
                    items(playlistList, key = { "yt_${it.browseId}" }) { playlist ->
                        HomeItemContentPlaylist(
                            onClick = {
                                navController.navigate(
                                    PlaylistDestination(playlist.browseId, isYourYouTubePlaylist = true),
                                )
                            },
                            data = playlist,
                            fillMaxWidth = true,
                            onLongClick = { deletePlaylistTarget = playlist },
                        )
                    }

                    if (likedList.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "yt_liked_header") {
                            SectionHeader(stringResource(Res.string.collected_playlists))
                        }
                        items(likedList, key = { "yt_liked_${it.browseId}" }) { playlist ->
                            HomeItemContentPlaylist(
                                onClick = {
                                    navController.navigate(
                                        PlaylistDestination(playlist.browseId, isYourYouTubePlaylist = false),
                                    )
                                },
                                data = playlist,
                                fillMaxWidth = true,
                                onLongClick = { unsubscribePlaylistTarget = playlist },
                            )
                        }
                    }

                    if (albumList.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "yt_albums_row") {
                            NeteaseAlbumRow(
                                title = stringResource(Res.string.starred_albums),
                                albums = albumList,
                                navController = navController,
                                horizontalPadding = 0.dp,
                            )
                        }
                    }

                    item(span = { GridItemSpan(maxLineSpan) }, key = "yt_end") {
                        EndOfPage()
                    }
                }
            }
        }
    }

    // 删除/取消收藏确认(写操作,共享组件,与网易 tab 同款结构)
    deletePlaylistTarget?.let { target ->
        LibraryRemoveConfirmDialog(
            title = stringResource(Res.string.delete_playlist_title),
            message = stringResource(Res.string.delete_youtube_playlist_message, target.title),
            onConfirm = {
                onDeletePlaylist(target.browseId)
                deletePlaylistTarget = null
            },
            onDismiss = { deletePlaylistTarget = null },
        )
    }
    unsubscribePlaylistTarget?.let { target ->
        LibraryRemoveConfirmDialog(
            title = stringResource(Res.string.unsubscribe_playlist_title),
            message = stringResource(Res.string.unsubscribe_youtube_playlist_message, target.title),
            confirmLabel = stringResource(Res.string.confirm),
            onConfirm = {
                onUnsubscribePlaylist(target.browseId)
                unsubscribePlaylistTarget = null
            },
            onDismiss = { unsubscribePlaylistTarget = null },
        )
    }
    // 新建歌单命名弹窗(共享三件套):点创建乐观关闭,toast+本地插入由 VM 管
    if (showCreateDialog) {
        CreatePlaylistDialog(
            onCreate = onCreatePlaylist,
            onDismiss = { showCreateDialog = false },
        )
    }
}

// 分区标题改用 LibraryPlaylistActions 的共享 SectionHeader(2026-12-23 两 tab 合一;
// "创建的歌单"行尾 + 钮与网易 tab 同款)

/** 置顶系统歌单满行横卡(同网易 tab 红心行样式):封面 + 标题 + 创建者副标题 */
@Composable
private fun PinnedPlaylistRow(
    playlist: PlaylistsResult,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(playlist.thumbnails.lastOrNull()?.url)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .crossfade(550)
                    .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(112.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp)),
        )
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
        ) {
            Text(
                text = playlist.title,
                style = typo().titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (playlist.author.isNotBlank()) {
                Text(
                    text = playlist.author,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
