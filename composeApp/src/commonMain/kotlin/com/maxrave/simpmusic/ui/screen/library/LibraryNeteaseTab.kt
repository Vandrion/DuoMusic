package com.maxrave.simpmusic.ui.screen.library

import androidx.compose.foundation.Image
import com.maxrave.simpmusic.ui.component.CollectionCard
import androidx.compose.foundation.lazy.LazyRow
import org.jetbrains.compose.resources.pluralStringResource
import com.maxrave.domain.data.model.library.LibraryCollectionPreview
import com.maxrave.simpmusic.ui.component.WideCard
import com.maxrave.simpmusic.ui.component.taste.libraryCardColor
import com.maxrave.simpmusic.ui.screen.library.LibraryDynamicPlaylistType
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.FollowedArtistsDestination
import simpmusic.composeapp.generated.resources.replay_mix
import simpmusic.composeapp.generated.resources.library_artist_count
import simpmusic.composeapp.generated.resources.replay_mix_subtitle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.maxrave.common.NETEASE_CLOUD_DISK_PLAYLIST_ID
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.utils.LocalResource
import com.maxrave.simpmusic.extension.scrollReportingEffect
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.HomeItemContentPlaylist
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.Cloud
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.list.MvListDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.screen.home.NeteaseAlbumRow
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.theme.LibraryGridDefaults
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.logger.Logger
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.confirm
import simpmusic.composeapp.generated.resources.cloud_disk
import simpmusic.composeapp.generated.resources.cloud_disk_entry_hint
import simpmusic.composeapp.generated.resources.delete_playlist_message
import simpmusic.composeapp.generated.resources.delete_playlist_title
import simpmusic.composeapp.generated.resources.favorite_mvs
import simpmusic.composeapp.generated.resources.mv_count_short
import simpmusic.composeapp.generated.resources.followed
import simpmusic.composeapp.generated.resources.track_count_short
import simpmusic.composeapp.generated.resources.collected_playlists
import simpmusic.composeapp.generated.resources.created_playlists
import simpmusic.composeapp.generated.resources.create_new_playlist
import simpmusic.composeapp.generated.resources.unsubscribe_album_message
import simpmusic.composeapp.generated.resources.unsubscribe_album_title
import simpmusic.composeapp.generated.resources.unsubscribe_playlist_message
import simpmusic.composeapp.generated.resources.unsubscribe_playlist_title
import simpmusic.composeapp.generated.resources.no_netease_content
import simpmusic.composeapp.generated.resources.starred_albums

/**
 * "您的网易云"tab(M2 库融合 + 原主页两行迁入):三分区单页——
 * 歌单(红心置顶)132dp tile 网格 / 收藏的专辑(主页新碟上架行同款横滑) /
 * 关注的歌手(主页热门歌手行同款 3 行横滑,沉底)。三分区并行拉取、独立降级(失败的分区
 * 直接隐藏,不拖垮整页);全部分区空才显示空态。下拉刷新 force 绕过行缓存,
 * 且不清空已显示分区(原地替换)。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryNeteaseTab(
    navController: NavController,
    contentPadding: PaddingValues,
    playlists: LocalResource<List<PlaylistEntity>>,
    artists: LocalResource<List<ArtistsResult>>,
    albums: LocalResource<List<AlbumsResult>>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    // 自建歌单 ID 集 + 红心歌单 id:长按三分支——收藏歌单=取消收藏,自建(非红心)=删除歌单,红心=无操作
    ownPlaylistIds: Set<String> = emptySet(),
    likedPlaylistId: String? = null,
    onUnsubscribePlaylist: (playlistId: String) -> Unit = {},
    onDeletePlaylist: (playlistId: String) -> Unit = {},
    /** 分区标题行尾 + 号:命名弹窗→建隐私歌单(VM 管成功 toast+本地插入) */
    onCreatePlaylist: (name: String) -> Unit = {},
    onUnsubscribeAlbum: (albumId: String) -> Unit = {},
    /** 收藏的 MV 概要(count+前 3 支封面);null=尚未拉取(卡暂不显示,拉完即常驻) */
    subscribedMv: Pair<Int, List<String>>? = null,
    /** 云盘概要(前 3 首封面+总数);null=空云盘/未拉到(卡恒显示,空扇兜底) */
    cloudDiskEntry: Pair<List<String>, Int>? = null,
    onScrolling: (onTop: Boolean) -> Unit = {},
    // 上游 2.7.0 新卡片风格(2026-11-28 用户定案重构):全套 WideCard 统一视觉。
    // 收藏/已关注扇形读本地镜像(跨源);已下载/已缓存卡不做——下载管理是独立 chip 页
    replayMixPreview: LibraryCollectionPreview? = null,
    showReplayMix: Boolean = false,
    favoritePreview: LibraryCollectionPreview? = null,
) {
    // 长按目标:待确认取消收藏/删除的歌单/专辑(均为写操作,弹窗确认;删除不可逆,文案更强)
    var unsubscribePlaylistTarget by remember { mutableStateOf<PlaylistEntity?>(null) }
    var deletePlaylistTarget by remember { mutableStateOf<PlaylistEntity?>(null) }
    var unsubscribeAlbumTarget by remember { mutableStateOf<AlbumsResult?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    val state = rememberLazyGridState()
    state.scrollReportingEffect(onScrolling)
    val pullToRefreshState = rememberPullToRefreshState()

    // 排针(临时):三分区状态每次变化打一行,排查"切 YTM 后歌单分区不渲染"
    LaunchedEffect(playlists, artists, albums) {
        Logger.w(
            "LIBPROBE",
            "NeteaseTab states: playlists=${playlists::class.simpleName}(${(playlists as? LocalResource.Success)?.data?.size}) " +
                "artists=${artists::class.simpleName}(${(artists as? LocalResource.Success)?.data?.size}) " +
                "albums=${albums::class.simpleName}(${(albums as? LocalResource.Success)?.data?.size})",
        )
    }

    val playlistList = (playlists as? LocalResource.Success)?.data.orEmpty()
    val artistList = (artists as? LocalResource.Success)?.data.orEmpty()
    val albumList = (albums as? LocalResource.Success)?.data.orEmpty()
    val anyLoading =
        playlists is LocalResource.Loading || artists is LocalResource.Loading || albums is LocalResource.Loading
    // 收藏的 MV 入口常驻(2026-10-09 CR 二轮):概要拉取后恒非 null(空集/失败都是
    // (0,null)),拉到即算有内容——歌单/歌手/专辑/MV 全空的账号也渲染网格露出 MV
    // 入口(占位封面,0 不显计数死文案),不再被整页空态挡住;null=还没拉到,不算
    val hasContent =
        playlistList.isNotEmpty() || artistList.isNotEmpty() || albumList.isNotEmpty() ||
            subscribedMv != null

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
            // 首拉:整页 spinner(与其它库分区 tab 的 Loading 态一致)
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
                        text = stringResource(Res.string.no_netease_content),
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

            else -> {
                // 红心歌单单独一行(用户 2026-09-20 定案):从网格里抽出,满行横卡置顶;
                // 其余按自建/收藏分区(用户点名:要区分自己歌单和收藏歌单)。
                // 全宽行(专辑/歌手/标题)不再自带水平 padding——网格整体已缩进。
                val heartPlaylist = playlistList.firstOrNull { it.id == likedPlaylistId }
                val otherPlaylists = playlistList.filterNot { it.id == likedPlaylistId }
                val ownPlaylists = otherPlaylists.filter { it.id in ownPlaylistIds }
                val collectedPlaylists = otherPlaylists.filter { it.id !in ownPlaylistIds }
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
                    // 新卡片风格顶区(2026-11-28 用户两轮定案):全套 WideCard 统一视觉,
                    // 封面扇=各集合前 3 张封面(同收藏卡)。红心/已关注扇读本地镜像(跨源),
                    // 云盘/MV 扇=端点 limit 3。已下载/已缓存卡不做(下载管理独立 chip 页)
                    item(span = { GridItemSpan(maxLineSpan) }, key = "netease_top_cards") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (heartPlaylist != null) {
                                WideCard(
                                    title = heartPlaylist.title,
                                    subtitle =
                                        stringResource(Res.string.track_count_short, heartPlaylist.trackCount.toString()),
                                    preview = favoritePreview,
                                    container = libraryCardColor(),
                                ) {
                                    navController.navigate(PlaylistDestination(heartPlaylist.id))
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
                                        LibraryDynamicPlaylistDestination(
                                            type = LibraryDynamicPlaylistType.ReplayMix.toStringParams(),
                                        ),
                                    )
                                }
                            }
                            WideCard(
                                title = stringResource(Res.string.cloud_disk),
                                subtitle =
                                    cloudDiskEntry?.second?.let { stringResource(Res.string.track_count_short, it.toString()) }
                                        ?: stringResource(Res.string.cloud_disk_entry_hint),
                                preview =
                                    LibraryCollectionPreview(
                                        cloudDiskEntry?.second ?: 0,
                                        cloudDiskEntry?.first.orEmpty(),
                                    ),
                                container = libraryCardColor(),
                            ) {
                                navController.navigate(PlaylistDestination(NETEASE_CLOUD_DISK_PLAYLIST_ID))
                            }
                            // 收藏的视频 | 已关注:一行两张小卡(CollectionCard,已关注圆扇)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CollectionCard(
                                    title = stringResource(Res.string.favorite_mvs),
                                    preview =
                                        subscribedMv?.let {
                                            LibraryCollectionPreview(it.first, it.second)
                                        },
                                    countText =
                                        subscribedMv?.takeIf { it.first > 0 }
                                            ?.let { stringResource(Res.string.mv_count_short, it.first.toString()) },
                                    round = false,
                                    container = libraryCardColor(),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    navController.navigate(MvListDestination)
                                }
                                // 已关注=云端关注列表(subscribedArtists,与原底部"已关注"
                                // 分区同源),扇形取前 3 位艺人头像;非本地镜像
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
                                    // 已关注=云端列表页(subscribedArtists),非本地 Followed 动态页
                                    navController.navigate(FollowedArtistsDestination(source = "NETEASE"))
                                }
                            }
                        }
                    }
                    // "创建的歌单"分区:标题行尾 + 号新建入口(fork 2026-12-20 用户定案,取代
                    // 11-28 四轮"tile 删除+空分区整段隐藏"——建单管线 createNeteasePlaylistInLibrary
                    // 一直在,缺的只是入口;挂在标题行尾后分区头常驻,空账号也有建单入口)。
                    // tile 仍按有内容才渲染
                    item(span = { GridItemSpan(maxLineSpan) }, key = "netease_created_header") {
                        SectionHeader(
                            stringResource(Res.string.created_playlists),
                            trailing = {
                                IconButton(onClick = { showCreateDialog = true }) {
                                    Icon(
                                        // 用户 2026-12-20 定案图案:歌单行+加号(Material playlist_add)
                                        imageVector = SimpIcons.PlaylistAdd,
                                        contentDescription = stringResource(Res.string.create_new_playlist),
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            },
                        )
                    }
                    if (ownPlaylists.isNotEmpty()) {
                        items(ownPlaylists, key = { "netease_pl_${it.id}" }) { playlist ->
                            NeteasePlaylistTile(
                                playlist = playlist,
                                likedPlaylistId = likedPlaylistId,
                                ownPlaylistIds = ownPlaylistIds,
                                navController = navController,
                                onUnsubscribe = { unsubscribePlaylistTarget = playlist },
                                onDelete = { deletePlaylistTarget = playlist },
                                fillMaxWidth = true,
                            )
                        }
                    }

                    if (collectedPlaylists.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "netease_collected_header") {
                            SectionHeader(stringResource(Res.string.collected_playlists))
                        }
                        item(span = { GridItemSpan(maxLineSpan) }, key = "netease_collected_shelf") {
                            LazyRow {
                                // forEach+item:同上,避开 items 重载歧义
                                collectedPlaylists.forEach { playlist ->
                                    item(key = "netease_pl_${playlist.id}") {
                                        NeteasePlaylistTile(
                                            playlist = playlist,
                                            likedPlaylistId = likedPlaylistId,
                                            ownPlaylistIds = ownPlaylistIds,
                                            navController = navController,
                                            onUnsubscribe = { unsubscribePlaylistTarget = playlist },
                                            onDelete = { deletePlaylistTarget = playlist },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (albumList.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "netease_albums_row") {
                            NeteaseAlbumRow(
                                title = stringResource(Res.string.starred_albums),
                                albums = albumList,
                                navController = navController,
                                onAlbumLongClick = { album -> unsubscribeAlbumTarget = album },
                                horizontalPadding = 0.dp,
                            )
                        }
                    }

                    item(span = { GridItemSpan(maxLineSpan) }, key = "netease_end") {
                        EndOfPage()
                    }
                }
            }
        }
    }

    // 取消收藏/删除确认(写操作):与库页"移除下载"弹窗同款结构(共享组件,YT tab 同款)
    unsubscribePlaylistTarget?.let { target ->
        LibraryRemoveConfirmDialog(
            title = stringResource(Res.string.unsubscribe_playlist_title),
            message = stringResource(Res.string.unsubscribe_playlist_message, target.title),
            confirmLabel = stringResource(Res.string.confirm),
            onConfirm = {
                onUnsubscribePlaylist(target.id)
                unsubscribePlaylistTarget = null
            },
            onDismiss = { unsubscribePlaylistTarget = null },
        )
    }
    deletePlaylistTarget?.let { target ->
        LibraryRemoveConfirmDialog(
            title = stringResource(Res.string.delete_playlist_title),
            message = stringResource(Res.string.delete_playlist_message, target.title),
            onConfirm = {
                onDeletePlaylist(target.id)
                deletePlaylistTarget = null
            },
            onDismiss = { deletePlaylistTarget = null },
        )
    }
    unsubscribeAlbumTarget?.let { target ->
        LibraryRemoveConfirmDialog(
            title = stringResource(Res.string.unsubscribe_album_title),
            message = stringResource(Res.string.unsubscribe_album_message, target.title),
            confirmLabel = stringResource(Res.string.confirm),
            onConfirm = {
                onUnsubscribeAlbum(target.browseId)
                unsubscribeAlbumTarget = null
            },
            onDismiss = { unsubscribeAlbumTarget = null },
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

/** 分区标题:对齐网易主页行标题(headlineMedium);网格已统一 15dp 边距,行内不再水平 pad。
 *  [trailing]=标题行尾动作位("创建的歌单"的 + 新建钮),整行竖直居中 */
@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = typo().headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f, fill = false),
        )
        trailing?.invoke()
    }
}

/** 歌单 tile(自建/收藏两分区共用,横滑货架 160dp 方卡):长按三分支——收藏=取消收藏,
 *  自建非红心=删除,红心=无 */
@Composable
private fun NeteasePlaylistTile(
    playlist: PlaylistEntity,
    likedPlaylistId: String?,
    ownPlaylistIds: Set<String>,
    navController: NavController,
    onUnsubscribe: () -> Unit,
    onDelete: () -> Unit,
    // 自建分区=网格 fillMaxWidth;收藏分区=横滑固定 160dp(fillMaxWidth=true 会撑满
    // LazyRow 整屏宽)
    fillMaxWidth: Boolean = false,
) {
    HomeItemContentPlaylist(
        onClick = {
            // 纯数字 ID 自动走网易歌单详情(M2 同页路由)
            navController.navigate(PlaylistDestination(playlist.id))
        },
        data = playlist,
        onLongClick =
            when {
                playlist.id !in ownPlaylistIds -> onUnsubscribe
                playlist.id != likedPlaylistId -> onDelete
                else -> null
            },
        fillMaxWidth = fillMaxWidth,
    )
}

