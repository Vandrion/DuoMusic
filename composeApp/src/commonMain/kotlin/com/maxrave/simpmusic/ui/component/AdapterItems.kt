package com.maxrave.simpmusic.ui.component

import com.maxrave.simpmusic.ui.component.share.ShareCardItem
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.common.Config
import com.maxrave.domain.data.entities.AlbumEntity
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.entities.PodcastsEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.browse.artist.ResultAlbum
import com.maxrave.domain.data.model.browse.artist.ResultPlaylist
import com.maxrave.domain.data.model.browse.artist.ResultSingle
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.home.HomeItem.MoreEndpoint
import com.maxrave.domain.data.model.home.chart.ItemArtist
import com.maxrave.domain.data.model.home.chart.ItemVideo
import com.maxrave.domain.data.model.mood.genre.ItemsPlaylist
import com.maxrave.domain.data.model.mood.moodmoments.Item
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.streams.YouTubeWatchEndpoint
import com.maxrave.domain.data.type.ChartItem
import com.maxrave.domain.data.type.HomeContentType
import com.maxrave.domain.data.type.MonthlyRecapItem
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.utils.connectArtists
import com.maxrave.domain.utils.toListName
import com.maxrave.domain.utils.toSongEntity
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.HorizontalScrollBar
import com.maxrave.simpmusic.extension.getStringBlocking
import com.maxrave.simpmusic.extension.mouseDragScroll
import com.maxrave.simpmusic.extension.titleMarquee
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.BrowseDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PodcastDestination
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.theme.LocalForceDarkText
import com.maxrave.simpmusic.ui.theme.scaledSp
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.album
import simpmusic.composeapp.generated.resources.app_name
import simpmusic.composeapp.generated.resources.live_badge
import simpmusic.composeapp.generated.resources.description
import simpmusic.composeapp.generated.resources.more
import simpmusic.composeapp.generated.resources.play_all
import simpmusic.composeapp.generated.resources.playlist
import simpmusic.composeapp.generated.resources.radio
import simpmusic.composeapp.generated.resources.subscribers
import simpmusic.composeapp.generated.resources.wrapped_recap_subtitle
import simpmusic.composeapp.generated.resources.you

@Composable
fun HomeItem(
    homeViewModel: HomeViewModel = koinViewModel(),
    navController: NavController,
    data: HomeItem,
) {
    var bottomSheetShow by remember { mutableStateOf(false) }

    var track by remember { mutableStateOf<Track?>(null) }

    if (bottomSheetShow) {
        NowPlayingBottomSheet(
            onDismiss = { bottomSheetShow = false },
            song = track?.toSongEntity(),
            navController = navController,
        )
    }

    MediaRow(
        title = data.title,
        subtitle = data.subtitle,
        headerThumbnail = data.thumbnail?.lastOrNull()?.url,
        // HomeScreen 的 shelf 外层 Column 已提供 15dp 水平边距,行内传 0 防双重缩进
        horizontalPadding = 0.dp,
        onHeaderClick =
            data.channelId?.let { channelId ->
                {
                    navController.navigate(
                        ArtistDestination(
                            channelId = channelId,
                        ),
                    )
                }
            } ?: data.moreEndpoint?.let { endpoint ->
                // No channel of its own: the section title opens the section's page, as on the web.
                { navController.navigateToMoreEndpoint(endpoint, data.title) }
            },
        onMoreClick =
            data.moreEndpoint?.let { endpoint ->
                { navController.navigateToMoreEndpoint(endpoint, data.title) }
            },
    ) {
        items(data.contents) { temp ->
            if (temp != null) {
                val browseId = temp.browseId
                val playlistId = temp.playlistId
                if ((playlistId != null && temp.videoId == null) || (playlistId != null && temp.videoId == "")) {
                    if (playlistId.startsWith("UC")) {
                        HomeItemArtist(onClick = {
                            navController.navigate(
                                ArtistDestination(
                                    channelId = playlistId,
                                ),
                            )
                        }, data = temp)
                    } else {
                        HomeItemContentPlaylist(onClick = {
                            navController.navigate(
                                PlaylistDestination(
                                    playlistId = playlistId,
                                ),
                            )
                        }, data = temp)
                    }
                } else if ((browseId != null && temp.videoId == null) || (browseId != null && temp.videoId == "")) {
                    if (browseId.startsWith("UC")) {
                        HomeItemArtist(onClick = {
                            navController.navigate(
                                ArtistDestination(
                                    channelId = browseId,
                                ),
                            )
                        }, data = temp)
                    } else if (browseId.startsWith("MPSP")) {
                        HomeItemContentPlaylist(onClick = {
                            navController.navigate(
                                PodcastDestination(
                                    podcastId = browseId,
                                ),
                            )
                        }, data = temp)
                    } else {
                        HomeItemContentPlaylist(onClick = {
                            navController.navigate(
                                AlbumDestination(
                                    browseId = browseId,
                                ),
                            )
                        }, data = temp)
                    }
                } else if (temp.thumbnails.firstOrNull()?.width != temp.thumbnails.firstOrNull()?.height) {
                    HomeItemVideo(
                        onClick = {
                            val firstQueue: Track = temp.toTrack()
                            homeViewModel.setQueueData(
                                QueueData.Data(
                                    listTracks = arrayListOf(firstQueue),
                                    firstPlayedTrack = firstQueue,
                                    playlistId = "RDAMVM${temp.videoId}",
                                    playlistName = temp.title,
                                    playlistType = PlaylistType.RADIO,
                                    continuation = null,
                                ),
                            )
                            homeViewModel.loadMediaItem(
                                firstQueue,
                                Config.SONG_CLICK,
                            )
                        },
                        onLongClick = {
                            track = temp.toTrack()
                            bottomSheetShow = true
                        },
                        data = temp,
                    )
                } else {
                    HomeItemSong(
                        onClick = {
                            val firstQueue: Track = temp.toTrack()
                            homeViewModel.setQueueData(
                                QueueData.Data(
                                    listTracks = arrayListOf(firstQueue),
                                    firstPlayedTrack = firstQueue,
                                    playlistId = "RDAMVM${temp.videoId}",
                                    playlistName = temp.title,
                                    playlistType = PlaylistType.RADIO,
                                    continuation = null,
                                ),
                            )
                            homeViewModel.loadMediaItem(
                                firstQueue,
                                Config.SONG_CLICK,
                            )
                        },
                        onLongClick = {
                            track = temp.toTrack()
                            bottomSheetShow = true
                        },
                        data = temp,
                    )
                }
            }
        }
    }
}

/**
 * 统一的"标题 + 横滑卡行"组件(网易主页"每日推荐歌单"同款几何,2026-09-21 起 YTM 主页/
 * 歌手页/专辑页的横行一律走它,替代各自手写的 LazyRow):
 * - 标题与首卡封面严格左对齐(行容器 horizontal=15dp,卡片自身不带外边距);
 * - 卡行 spacedBy(4.dp)、与标题间距 8.dp——卡与卡之间不再紧贴;
 * - 可选:圆形头像 + 副标题 + 整行标题点击(YTM 主页 shelf 跳艺人页)、右侧"更多"按钮
 *   (歌手/专辑页跳 MoreAlbums)。卡片内容(160dp 方卡/180dp 等)由调用方在 [content] 给。
 */
@Composable
fun MediaRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    headerThumbnail: String? = null,
    onHeaderClick: (() -> Unit)? = null,
    onPlayAll: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    moreColor: Color = MaterialTheme.colorScheme.primary,
    horizontalPadding: Dp = 15.dp,
    content: LazyListScope.() -> Unit,
) {
    val lazyListState = rememberLazyListState()
    val snapperFlingBehavior = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyListState = lazyListState))
    Column(modifier = modifier.padding(horizontal = horizontalPadding)) {
        Row(
            modifier =
                if (onHeaderClick != null) {
                    Modifier
                        .focusable(true)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onHeaderClick() }
                } else {
                    Modifier
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = (headerThumbnail != null),
                modifier = Modifier.align(Alignment.CenterVertically),
            ) {
                AsyncImage(
                    model =
                        ImageRequest
                            .Builder(LocalPlatformContext.current)
                            .data(headerThumbnail)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .diskCacheKey(headerThumbnail)
                            .crossfade(550)
                            .build(),
                    contentDescription = "",
                    placeholder = rememberHolderPainter(),
                    error = rememberHolderPainter(),
                    modifier =
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape),
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    // 有头像时标题跟在头像后 10dp;无头像时与下方首卡封面严格对齐(15dp)
                    .padding(start = if (headerThumbnail != null) 10.dp else 0.dp),
            ) {
                AnimatedVisibility(visible = (subtitle != null && subtitle != "")) {
                    Text(
                        text = subtitle ?: "",
                        style = typo().bodySmall,
                    )
                }
                Text(
                    text = title,
                    style = typo().headlineMedium,
                    color = titleColor,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ShelfTrailingButtons(
                onPlayAll = onPlayAll,
                onMoreClick = onMoreClick,
                moreColor = moreColor,
            )
        }
        LazyRow(
            state = lazyListState,
            flingBehavior = snapperFlingBehavior,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 8.dp),
            content = content,
        )
        if (getPlatform() == Platform.Desktop) {
            HorizontalScrollBar(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                scrollState = lazyListState,
                flingBehavior = snapperFlingBehavior,
            )
        }
    }
}

/**
 * 横滑行头部的尾钮区:按 YTM HomeSectionHeader 的语义组装——"更多"(有二级页)与
 * "Play all"(整队可播)按传入与否渲染,两者并存时 Play all 在前。
 * 占位机制已拆(2026-10-13 三轮修订,用户:"有更多按钮那就是能跳转二级页的,要不就是
 * 数据比较少不需要跳转")——按钮只在真能导航时出现;曾经的透明占位因 typo() 自带颜色
 * 实际可见可点(点击无效果),连同概念一起移除。
 */
@Composable
private fun ShelfTrailingButtons(
    onPlayAll: (() -> Unit)?,
    onMoreClick: (() -> Unit)?,
    moreColor: Color,
) {
    if (onPlayAll != null) {
        TextButton(
            onClick = onPlayAll,
            colors =
                ButtonDefaults
                    .textButtonColors()
                    .copy(contentColor = moreColor),
        ) {
            Text(stringResource(Res.string.play_all), style = typo().bodySmall)
        }
    }
    if (onMoreClick != null) {
        TextButton(
            onClick = onMoreClick,
            colors =
                ButtonDefaults
                    .textButtonColors()
                    .copy(contentColor = moreColor),
        ) {
            Text(stringResource(Res.string.more), style = typo().bodySmall)
        }
    }
}

/**
 * 单行横滑行的标题行(体不是 LazyRow 的行——三行歌曲网格/网格行/分区标题共用):
 * 标题 + [ShelfTrailingButtons],几何与 MediaRow 头部一致,让一页里两种行的
 * 标题基线与尾钮位完全对齐。
 */
@Composable
fun ShelfTitleRow(
    title: String,
    modifier: Modifier = Modifier,
    onPlayAll: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    moreColor: Color = MaterialTheme.colorScheme.primary,
    horizontalPadding: Dp = 15.dp,
    // 非空时整个尾钮区换成它——如新歌速递切地区时的小转圈,占住同一槽位
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = typo().headlineMedium,
            color = titleColor,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            trailing()
        } else {
            ShelfTrailingButtons(
                onPlayAll = onPlayAll,
                onMoreClick = onMoreClick,
                moreColor = moreColor,
            )
        }
    }
}

/**
 * A Home shelf's header: the optional avatar, strapline and title, plus the one button YouTube
 * sends with the shelf — "More" (a browse page) or "Play all" (a watch endpoint). Every shelf
 * style uses it, so the two buttons look and behave the same everywhere.
 */
@Composable
fun HomeSectionHeader(
    data: HomeItem,
    navController: NavController,
    onPlayAll: () -> Unit,
) {
    val channelId = data.channelId
    val moreEndpoint = data.moreEndpoint
    Row(
        modifier =
            if (channelId != null) {
                Modifier
                    .focusable(true)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        navController.navigate(
                            ArtistDestination(
                                channelId = channelId,
                            ),
                        )
                    }
            } else if (moreEndpoint != null) {
                // The section title carries the same endpoint as its "More" button, as on the web.
                Modifier
                    .focusable(true)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { navController.navigateToMoreEndpoint(moreEndpoint, data.title) }
            } else {
                Modifier
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(
            visible = (data.thumbnail?.lastOrNull() != null),
            modifier = Modifier.align(Alignment.CenterVertically),
        ) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(data.thumbnail?.lastOrNull()?.url)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .diskCacheKey(data.thumbnail?.lastOrNull()?.url)
                        .crossfade(550)
                        .build(),
                contentDescription = "",
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                // The gap belongs to the picture: a shelf without one starts its title on the
                // section's edge, where Quick picks and the other headers start theirs.
                modifier =
                    Modifier
                        .padding(end = 10.dp)
                        .size(36.dp)
                        .clip(
                            CircleShape,
                        ),
            )
        }
        Column(
            Modifier
                .weight(1f),
        ) {
            AnimatedVisibility(visible = (data.subtitle != null && data.subtitle != "")) {
                Text(
                    text = data.subtitle ?: "",
                    style = typo().bodySmall,
                )
            }
            Text(
                text = data.title,
                style = typo().headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (moreEndpoint != null) {
            SectionHeaderButton(
                text = stringResource(Res.string.more),
                onClick = { navController.navigateToMoreEndpoint(moreEndpoint, data.title) },
            )
        } else if (data.playAllEndpoint != null) {
            SectionHeaderButton(text = stringResource(Res.string.play_all), onClick = onPlayAll)
        }
    }
}

/**
 * The "More" / "Play all" button beside a section title. Material reserves 48dp around every
 * clickable and gives a button a 40dp minimum height, which made a header carrying this button
 * 20dp taller than one without it. This one is only its text plus 2dp above and below, so a header
 * with the button and a header without it stand the same height. Fingers still get a 48dp target:
 * Compose widens the touch bounds of anything smaller than that on its own.
 */
@Composable
fun SectionHeaderButton(
    text: String,
    onClick: () -> Unit,
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        TextButton(
            onClick = onClick,
            // Any non-zero minimum here keeps TextButton's own 40dp minimum height from applying.
            modifier = Modifier.defaultMinSize(minHeight = 1.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
            colors =
                ButtonDefaults
                    .textButtonColors()
                    .copy(contentColor = MaterialTheme.colorScheme.onSurface),
        ) {
            Text(text, style = typo().bodySmall)
        }
    }
}

/**
 * One shelf item, drawn as the card its ids call for, with Home's click handling: a song or video
 * starts its radio, anything else opens its page. Shared by Home's rows and the "More" page, so an
 * item behaves the same in both.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContentCard(
    temp: Content,
    navController: NavController,
    viewModel: BaseViewModel,
    onLongClick: (Content) -> Unit,
    // Every card fills its grid cell, as on the "More" page; Home's rows keep the fixed sizes.
    fillMaxWidth: Boolean = false,
) {
    val browseId = temp.browseId
    val playlistId = temp.playlistId
    if ((playlistId != null && temp.videoId == null) || (playlistId != null && temp.videoId == "")) {
        if (playlistId.startsWith("UC")) {
            HomeItemArtist(onClick = {
                navController.navigate(
                    ArtistDestination(
                        channelId = playlistId,
                    ),
                )
            }, data = temp, fillMaxWidth = fillMaxWidth)
        } else {
            // A long press offers Like and Share for the playlist or radio without opening it.
            var showMenu by remember { mutableStateOf(false) }
            HomeItemContentPlaylist(
                onClick = {
                    navController.navigate(
                        PlaylistDestination(
                            playlistId = playlistId,
                        ),
                    )
                },
                onLongClick = { showMenu = true },
                data = temp,
                fillMaxWidth = fillMaxWidth,
                onPlay = temp.hoverPlay(viewModel),
            )
            if (showMenu) {
                PlaylistBottomSheet(
                    onDismiss = { showMenu = false },
                    playlistId = playlistId,
                    playlistName = temp.title,
                    // The id the card opens, which is also the id the playlist page saves under.
                    saveAs =
                        PlaylistEntity(
                            id = playlistId,
                            title = temp.title,
                            // The card's own subtitle is every run YouTube sent joined ("Thế Anh Trần •
                            // 9.8K views"); the author is its first part. `artists` cannot be used here:
                            // on playlist cards it holds the view count.
                            author = temp.description?.substringBefore(" • ")?.trim()?.takeIf { it.isNotEmpty() },
                            thumbnails = temp.thumbnails.lastOrNull()?.url ?: "",
                        ),
                    shareCard =
                        ShareCardItem(
                            title = temp.title,
                            subtitle =
                                listOfNotNull(
                                    stringResource(Res.string.playlist),
                                    temp.description?.substringBefore(" • ")?.trim()?.takeIf { it.isNotEmpty() },
                                ).joinToString(" · "),
                            artworkUrl = temp.thumbnails.lastOrNull()?.url,
                        ),
                )
            }
        }
    } else if ((browseId != null && temp.videoId == null) || (browseId != null && temp.videoId == "")) {
        if (browseId.startsWith("UC")) {
            HomeItemArtist(onClick = {
                navController.navigate(
                    ArtistDestination(
                        channelId = browseId,
                    ),
                )
            }, data = temp, fillMaxWidth = fillMaxWidth)
        } else if (browseId.startsWith("MPSP")) {
            HomeItemContentPlaylist(onClick = {
                navController.navigate(
                    PodcastDestination(
                        podcastId = browseId,
                    ),
                )
            }, data = temp, fillMaxWidth = fillMaxWidth, onPlay = temp.hoverPlay(viewModel))
        } else {
            HomeItemContentPlaylist(onClick = {
                navController.navigate(
                    AlbumDestination(
                        browseId = browseId,
                    ),
                )
            }, data = temp, fillMaxWidth = fillMaxWidth, onPlay = temp.hoverPlay(viewModel))
        }
    } else if (temp.thumbnails.firstOrNull()?.width != temp.thumbnails.firstOrNull()?.height) {
        HomeItemVideo(
            onClick = { temp.playRadio(viewModel) },
            onLongClick = { onLongClick(temp) },
            data = temp,
            fillMaxWidth = fillMaxWidth,
            onPlay = temp.hoverPlay(viewModel),
        )
    } else {
        HomeItemSong(
            onClick = { temp.playRadio(viewModel) },
            onLongClick = { onLongClick(temp) },
            data = temp,
            fillMaxWidth = fillMaxWidth,
            onPlay = temp.hoverPlay(viewModel),
        )
    }
}

/**
 * The card's hover play button. A song or video plays exactly as a tap on the card does, so every
 * one of them gets it. A playlist or album plays what YouTube's own play button points at, straight
 * from Home; a playlist card that came without one still plays by its id. Artists and podcasts,
 * which have nothing to play, get no button.
 */
private fun Content.hoverPlay(viewModel: BaseViewModel): (() -> Unit)? {
    if (!videoId.isNullOrEmpty()) return { playRadio(viewModel) }
    val endpoint =
        playEndpoint
            ?: playlistId?.takeUnless { it.startsWith("UC") }?.let { YouTubeWatchEndpoint(playlistId = it.removePrefix("VL")) }
            ?: return null
    return { viewModel.playFromEndpoint(endpoint, title) }
}

// Android packs the Home-family cards tighter than Desktop: 8dp sides, so two artworks sit 16dp apart
// instead of 20. Desktop keeps the values it was tuned with.
private val compactCards = getPlatform() == Platform.Android
private val cardSidePadding = if (compactCards) 8.dp else 10.dp

/**
 * The tallest text block under a Home card's artwork — HomeItemSong's: 8dp, two title lines, and the
 * subtitle row (its line plus 6dp, or the 20dp explicit badge) — measured in this device's own text.
 * Android floors a card at artwork + this, so the tallest card in a row ends right under its subtitle.
 * Desktop keeps its fixed 70dp, measured where Skia counts Poppins' line gap; on Android that left ~10dp spare.
 */
@Composable
private fun cardTextBlockFloor(): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val title = typo().titleSmall
    val subtitle = typo().bodySmall
    return remember(measurer, density, title, subtitle) {
        with(density) {
            val titleLines = measurer.measure("A\nA", title).size.height.toDp()
            val subtitleRow = maxOf(measurer.measure("A", subtitle).size.height.toDp() + 6.dp, 20.dp)
            8.dp + titleLines + subtitleRow
        }
    }
}

/**
 * Spotify-style hover for a Home card: while the pointer is over it, or keyboard focus is on it,
 * the card sits on a faint onSurface tint and [HoverPlayButton] rises onto the artwork. Touch
 * screens never hover, so phones keep the plain card. Returns the card's modifier (it has to come
 * before the card's own focusable to see its focus) and whether the card is active.
 */
@Composable
internal fun rememberCardHover(enabled: Boolean): Pair<Modifier, Boolean> {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    val active = enabled && (hovered || focused)
    val tint by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f) else Color.Transparent,
        label = "cardHoverTint",
    )
    val modifier =
        Modifier
            .onFocusChanged { focused = it.isFocused }
            .hoverable(source)
            .drawBehind { drawRoundRect(color = tint, cornerRadius = CornerRadius(8.dp.toPx())) }
    return modifier to active
}

/**
 * Zooms a hovered Home card's artwork inside its own frame. It goes after the frame's clip, so the
 * picture grows while the frame stays put and never spills onto the next card in the row.
 */
@Composable
internal fun Modifier.hoverZoom(active: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.06f else 1f,
        animationSpec = tween(200),
        label = "hoverZoom",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** The theme-coloured play button of a hovered Home card, rising onto the artwork's corner. */
@Composable
internal fun BoxScope.HoverPlayButton(
    visible: Boolean,
    onClick: () -> Unit,
) {
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(200),
        label = "hoverPlay",
    )
    Box(
        Modifier
            .align(Alignment.BottomEnd)
            .padding(8.dp)
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 8.dp.toPx()
            }.size(44.dp)
            .shadow(6.dp, CircleShape)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .clickable(enabled = visible, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = SimpIcons.PlayArrow,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * The thumbnail shape [HomeContentCard] draws for [this]: 16:9 for the video card, square for every
 * other card. It mirrors the card's dispatch, so a layout can size a row before drawing it.
 */
fun Content.homeCardAspectRatio(): Float {
    val opensPage = (playlistId != null || browseId != null) && videoId.isNullOrEmpty()
    val wide = thumbnails.firstOrNull()?.width != thumbnails.firstOrNull()?.height
    return if (!opensPage && wide) 16f / 9f else 1f
}

internal fun Content.playRadio(viewModel: BaseViewModel) {
    val firstQueue: Track = toTrack()
    viewModel.setQueueData(
        QueueData.Data(
            listTracks = arrayListOf(firstQueue),
            firstPlayedTrack = firstQueue,
            playlistId = "RDAMVM$videoId",
            playlistName = "\"$title\" ${getStringBlocking(Res.string.radio)}",
            playlistType = PlaylistType.RADIO,
            continuation = null,
        ),
    )
    viewModel.loadMediaItem(
        firstQueue,
        Config.SONG_CLICK,
    )
}

/**
 * Opens what a section's "More" endpoint points to. YouTube names the page type on the endpoint, so
 * an album, playlist, artist or podcast opens its own screen; an unnamed one (`FEmusic_*`) is a
 * generic shelf page.
 */
fun NavController.navigateToMoreEndpoint(
    endpoint: MoreEndpoint,
    title: String?,
) {
    when (endpoint.pageType) {
        MoreEndpoint.PAGE_TYPE_ALBUM, MoreEndpoint.PAGE_TYPE_AUDIOBOOK -> {
            navigate(AlbumDestination(browseId = endpoint.browseId))
        }

        MoreEndpoint.PAGE_TYPE_PLAYLIST -> {
            navigate(PlaylistDestination(playlistId = endpoint.browseId))
        }

        MoreEndpoint.PAGE_TYPE_ARTIST, MoreEndpoint.PAGE_TYPE_USER_CHANNEL -> {
            navigate(ArtistDestination(channelId = endpoint.browseId))
        }

        MoreEndpoint.PAGE_TYPE_PODCAST -> {
            navigate(PodcastDestination(podcastId = endpoint.browseId))
        }

        else -> {
            navigate(BrowseDestination(browseId = endpoint.browseId, params = endpoint.params, title = title))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeItemContentPlaylist(
    onClick: () -> Unit,
    data: HomeContentType,
    thumbSize: Dp = 160.dp,
    forceDark: Boolean = LocalForceDarkText.current,
    // Null keeps the plain tap behaviour; set only where a long-press action exists (the
    // Library's downloaded-playlist grid uses it to offer removing the download).
    onLongClick: (() -> Unit)? = null,
    // 混源网格(收藏/下载)里标记来源的双品牌角标(网易/YT);纯源页面不传。
    showSourceBadge: Boolean = false,
    // true=封面铺满所在网格槽宽(Adaptive/More 页网格,槽宽>thumbSize 时保持左右边距对称);
    // false=固定 thumbSize 方卡(主页 LazyRow 等固定尺寸场景)。
    fillMaxWidth: Boolean = false,
    // Home's hover play button; null leaves the card exactly as it was.
    onPlay: (() -> Unit)? = null,
) {
    val titleColor = if (forceDark) Color.White else MaterialTheme.colorScheme.onSurface
    val thumbModifier =
        if (fillMaxWidth) {
            Modifier.fillMaxWidth().aspectRatio(1f)
        } else {
            Modifier.size(thumbSize)
        }
    val textWidth = if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier.width(thumbSize)
    val (hoverModifier, hovered) = rememberCardHover(enabled = onPlay != null)
    Box(
        Modifier
            .then(hoverModifier)
            .wrapContentSize()
            .focusable(true)
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Column(
            // 无横向 padding:tile 内容宽必须等于封面宽(=网格槽宽),否则 wrapContentSize
            // 允许溢出放置,角标/封面会被顶出槽外(真机不同屏宽下可见)。文本行的横向
            // 边距由各自 Text 的 padding 提供,视觉与原 10dp 等价。
            modifier =
                Modifier
                    .padding(start = cardSidePadding, top = 10.dp, end = cardSidePadding, bottom = 6.dp)
                    // One floor for every home card, so a row mixing them stays one height. 70
                    // covers the tallest text block among them, HomeItemSong's: 69.5dp when the
                    // text engine counts Poppins' line gap (Skia on Desktop does), 65.8dp when not.
                    // A cell-filling card has no such row to match and its artwork is narrower than
                    // thumbSize, so the floor would only add empty space under every tile.
                    .then(if (fillMaxWidth) Modifier else Modifier.heightIn(min = thumbSize + if (compactCards) cardTextBlockFloor() else 70.dp)),
        ) {
            val thumb =
                when (data) {
                    is Content -> data.thumbnails.lastOrNull()?.url
                    is com.maxrave.domain.data.model.mood.genre.Content -> data.thumbnail?.lastOrNull()?.url
                    is com.maxrave.domain.data.model.mood.moodmoments.Content -> data.thumbnails?.lastOrNull()?.url
                    is LocalPlaylistEntity -> data.thumbnail
                    is ChartItem -> null
                    is PlaylistsResult -> data.thumbnails.lastOrNull()?.url
                    is AlbumEntity -> data.thumbnails
                    is PlaylistEntity -> data.thumbnails
                    is ResultSingle -> data.thumbnails.lastOrNull()?.url
                    is ResultAlbum -> data.thumbnails.lastOrNull()?.url
                    is ResultPlaylist -> data.thumbnails.lastOrNull()?.url
                    is PodcastsEntity -> data.thumbnail
                    is AlbumsResult -> data.thumbnails.lastOrNull()?.url
                    // A recap owns no artwork; it borrows the month's own top song's, resolved
                    // where the recap itself is (LibraryViewModel.getMonthlyRecaps).
                    // Deliberately null: a recap has no artwork of its own, so it falls to
                    // the title placeholder below — the same tile a local playlist without
                    // a thumbnail gets. Same reason ChartItem above is null.
                    is MonthlyRecapItem -> null
                    else -> null
                }
            Box(modifier = thumbModifier) {
                AsyncImage(
                    model =
                        ImageRequest
                            .Builder(LocalPlatformContext.current)
                            .data(thumb)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .diskCacheKey(thumb)
                            .crossfade(550)
                            .build(),
                    placeholder =
                        when (data) {
                            is LocalPlaylistEntity -> {
                                painterPlaylistThumbnail(
                                    data.title,
                                    style = typo().bodySmall,
                                    thumbSize * 0.9f to thumbSize * 0.9f,
                                )
                            }

                            is PlaylistsResult -> {
                                painterPlaylistThumbnail(
                                    data.title,
                                    style = typo().bodySmall,
                                    thumbSize * 0.9f to thumbSize * 0.9f,
                                )
                            }

                            is ChartItem -> {
                                painterPlaylistThumbnail(
                                    data.name,
                                    style = typo().bodySmall,
                                    thumbSize * 0.9f to thumbSize * 0.9f,
                                    // 排行榜 tile 的右上角改叠 YTM 品牌角标(showSourceBadge),
                                    // 不再画 painter 内置的 app 图标白圆
                                    showAppBadge = false,
                                )
                            }

                            // A month whose top song has no artwork still has a name, and the
                            // deterministic title tile reads as a playlist where the grey holder
                            // reads as a failed load.
                            is MonthlyRecapItem -> {
                                painterPlaylistThumbnail(
                                    data.title,
                                    style = typo().bodySmall,
                                    thumbSize * 0.9f to thumbSize * 0.9f,
                                )
                            }

                            // 网络行封面缺席(建单本地插入的占位行/搜索缺图):标题字 tile
                            // 比灰占位框更接近真实歌单行的观感(2026-09-22 建单不网络刷新)
                            is PlaylistsResult -> {
                                painterPlaylistThumbnail(
                                    data.title,
                                    style = typo().bodySmall,
                                    thumbSize * 0.9f to thumbSize * 0.9f,
                                )
                            }

                            else -> {
                                rememberHolderPainter()
                            }
                        },
                    error =
                        when (data) {
                            is LocalPlaylistEntity -> {
                                painterPlaylistThumbnail(
                                    data.title,
                                    style = typo().bodySmall,
                                    thumbSize * 0.9f to thumbSize * 0.9f,
                                )
                            }

                            is ChartItem -> {
                                painterPlaylistThumbnail(
                                    data.name,
                                    style = typo().bodySmall,
                                    thumbSize * 0.9f to thumbSize * 0.9f,
                                    showAppBadge = false,
                                )
                            }

                            // A month whose top song has no artwork still has a name, and the
                            // deterministic title tile reads as a playlist where the grey holder
                            // reads as a failed load.
                            is MonthlyRecapItem -> {
                                painterPlaylistThumbnail(
                                    data.title,
                                    style = typo().bodySmall,
                                    thumbSize * 0.9f to thumbSize * 0.9f,
                                )
                            }

                            else -> {
                                rememberHolderPainter()
                            }
                        },
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier =
                        thumbModifier
                            .clip(
                                ArtworkShape,
                            ).hoverZoom(hovered),
                )
                if (showSourceBadge) {
                    contentSource(data)?.let { src ->
                        SourceBadge(
                            source = src,
                            modifier =
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp),
                        )
                    }
                }
                if (onPlay != null) HoverPlayButton(visible = hovered, onClick = onPlay)
            }
            Text(
                text =
                    when (data) {
                        is Content -> data.title
                        is com.maxrave.domain.data.model.mood.genre.Content -> data.title.title
                        is com.maxrave.domain.data.model.mood.moodmoments.Content -> data.title
                        is LocalPlaylistEntity -> data.title
                        is ChartItem -> data.name
                        is PlaylistsResult -> data.title
                        is AlbumEntity -> data.title
                        is PlaylistEntity -> data.title
                        is ResultSingle -> data.title
                        is ResultAlbum -> data.title
                        is ResultPlaylist -> data.title
                        is PodcastsEntity -> data.title
                        is AlbumsResult -> data.title
                        is MonthlyRecapItem -> data.title
                        else -> ""
                    },
                style = typo().titleSmall,
                color = titleColor,
                // 卡下文本两行全静态省略(2026-10-13 七轮:主标题跑马灯"感觉有点乱"停用——卡族跑马灯整体退场)
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    textWidth
                        .wrapContentHeight(align = Alignment.CenterVertically)
                    .padding(start = 10.dp, top = 8.dp),
            )
            Text(
                text =
                    when (data) {
                        is Content -> {
                            data.description
                                ?: if (data.playlistId == null) {
                                    (
                                        if (!data.artists.isNullOrEmpty()) {
                                            data.artists
                                                .toListName()
                                                .connectArtists()
                                        } else {
                                            stringResource(Res.string.album)
                                        }
                                    )
                                } else {
                                    stringResource(Res.string.playlist)
                                }
                        }

                        is com.maxrave.domain.data.model.mood.genre.Content -> {
                            data.title.subtitle
                        }

                        is com.maxrave.domain.data.model.mood.moodmoments.Content -> {
                            data.subtitle
                        }

                        is LocalPlaylistEntity -> {
                            stringResource(Res.string.you)
                        }

                        is ChartItem -> {
                            stringResource(Res.string.app_name)
                        }

                        is PlaylistsResult -> {
                            data.author
                        }

                        is AlbumEntity -> {
                            data.artistName?.connectArtists() ?: stringResource(Res.string.album)
                        }

                        is PlaylistEntity -> {
                            data.author ?: stringResource(Res.string.playlist)
                        }

                        is ResultSingle -> {
                            data.year
                        }

                        is ResultAlbum -> {
                            data.year
                        }

                        is ResultPlaylist -> {
                            data.author
                        }

                        is PodcastsEntity -> {
                            data.authorName
                        }

                        is MonthlyRecapItem -> {
                            stringResource(Res.string.wrapped_recap_subtitle)
                        }

                        is AlbumsResult -> {
                            // 副标签=歌手,缺失回退年份(2026-10-13 用户反馈"新碟上架
                            // 卡片副标签怎么都显示年份"——官方 app 显示歌手)
                            data.artists.toListName().connectArtists().ifBlank { data.year }
                        }

                        else -> {
                            ""
                        }
                    },
                style = typo().bodySmall,
                minLines = 1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    textWidth
                        .wrapContentHeight(align = Alignment.CenterVertically)
                        // start=10 与标题同一边距(同 HomeItemVideo 副标题 2026-10-13 的修法:
                        // 该行此前零 padding,作者名顶到卡左缘、比歌单/专辑名凸出 10dp)
                        .padding(start = 10.dp)
                        .titleMarquee(
                            initialDelayMillis = 2000,
                            repeatDelayMillis = 2000,
                            velocity = 25.dp,
                        ),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuickPicksItem(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    widthDp: Dp,
    data: Content,
) {
    val tag = "QuickPicksItem"
    Box(
        modifier =
            Modifier
                .wrapContentHeight()
                .width(widthDp - 30.dp)
                .focusable(true)
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    // 44dp artwork plus this padding is the grid's cell: 64dp, or 56dp on Android.
                    .padding(horizontal = 10.dp, vertical = if (compactCards) 6.dp else 10.dp),
        ) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(data.thumbnails.lastOrNull()?.url)
                        .crossfade(550)
                        .diskCacheKey(data.thumbnails.lastOrNull()?.url)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build(),
                placeholder = rememberHolderPainter(),
                contentDescription = stringResource(Res.string.description),
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .align(Alignment.CenterVertically)
                        .size(44.dp)
                        .clip(
                            ArtworkShape,
                        ),
            )
            Column(
                Modifier
                    .padding(
                        start = 16.dp,
                    ).align(Alignment.CenterVertically),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                // One line + marquee, NOT maxLines = 2: the parent LazyHorizontalGrid uses
                // GridCells.Fixed(4) over a fixed 256.dp (224.dp on Android), so every cell is exactly 64.dp (56.dp) and a
                // second title line pushes the artist row out of the cell, where the grid clips it.
                Text(
                    text = data.title,
                    style = typo().titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .padding(
                                bottom = 3.dp,
                            ).titleMarquee(
                                iterations = Int.MAX_VALUE,
                                initialDelayMillis = 2000,
                                repeatDelayMillis = 2000,
                                velocity = 25.dp,
                            ),
                )
                LazyRow(verticalAlignment = Alignment.CenterVertically) {
                    item {
                        androidx.compose.animation.AnimatedVisibility(visible = data.isExplicit == true) {
                            ExplicitBadge(
                                modifier =
                                    Modifier
                                        .size(20.dp)
                                        .padding(end = 4.dp)
                                        .weight(1f),
                            )
                        }
                    }
                    if (data.isLive) {
                        item { LiveBadge(modifier = Modifier.padding(end = 6.dp)) }
                    }
                    item {
                        Text(
                            text = data.artists.toListName().connectArtists(),
                            style = typo().bodySmall,
                            minLines = 1,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(align = Alignment.CenterVertically)
                                    .titleMarquee(
                                        initialDelayMillis = 2000,
                                        repeatDelayMillis = 2000,
                                        velocity = 25.dp,
                                    ),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeItemSong(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    data: Content,
    // Fill a grid cell instead of the fixed 160dp, as Metrolist's browse grid does.
    fillMaxWidth: Boolean = false,
    // Home's hover play button; null leaves the card exactly as it was.
    onPlay: (() -> Unit)? = null,
) {
    val textWidth = if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier.width(160.dp)
    val (hoverModifier, hovered) = rememberCardHover(enabled = onPlay != null)
    Box(
        modifier =
            Modifier
                .then(hoverModifier)
                .fillMaxSize()
                .focusable(true)
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
    ) {
        // 与 HomeItemContentPlaylist 同款几何:封面贴行首(无外边距,标题行对齐靠行的 15dp
        // 容器),标题 minLines=2 恒占两行——标题长短不再改变卡高,行内所有卡统一 236dp。
        Column(
            modifier =
                Modifier
                    .padding(start = cardSidePadding, top = 10.dp, end = cardSidePadding, bottom = 6.dp)
                    .heightIn(min = if (compactCards) 160.dp + cardTextBlockFloor() else 230.dp),
        ) {
            val thumb =
                data.thumbnails.lastOrNull()?.url?.let {
                    if (it.contains("w120")) {
                        Regex("([wh])120").replace(it, "$1544")
                    } else {
                        it
                    }
                }
            Box(Modifier.align(Alignment.CenterHorizontally)) {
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
                            .then(if (fillMaxWidth) Modifier.fillMaxWidth().aspectRatio(1f) else Modifier.size(160.dp))
                            .clip(
                                ArtworkShape,
                            ).hoverZoom(hovered),
                )
                if (onPlay != null) HoverPlayButton(visible = hovered, onClick = onPlay)
            }
            Text(
                text = data.title,
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                // 卡下文本两行全静态省略(2026-10-13 七轮:主标题跑马灯"感觉有点乱"停用——卡族跑马灯整体退场)
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    textWidth
                        .wrapContentHeight(align = Alignment.CenterVertically)
                    .padding(start = 10.dp, top = 8.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedVisibility(visible = data.isExplicit == true) {
                    ExplicitBadge(
                        modifier =
                            Modifier
                                .size(20.dp)
                                .padding(end = 4.dp)
                                .weight(1f),
                    )
                }
                Text(
                    text =
                        listOfNotNull(
                            data.artists
                                .toListName()
                                .connectArtists()
                                .takeIf { it.isNotBlank() },
                            data.album?.name?.takeIf { it.isNotBlank() },
                        ).joinToString(" • "),
                    style = typo().bodySmall,
                    minLines = 1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        textWidth
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                initialDelayMillis = 2000,
                                repeatDelayMillis = 2000,
                                velocity = 25.dp,
                            ).padding(vertical = 3.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeItemVideo(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    data: Content,
    forceDark: Boolean = LocalForceDarkText.current,
    // Fill a grid cell instead of the fixed 284.5dp, as Metrolist's browse grid does.
    fillMaxWidth: Boolean = false,
    // Home's hover play button; null leaves the card exactly as it was.
    onPlay: (() -> Unit)? = null,
) {
    val titleColor = if (forceDark) Color.White else MaterialTheme.colorScheme.onSurface
    val textWidth = if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier.width(284.5.dp)
    val (hoverModifier, hovered) = rememberCardHover(enabled = onPlay != null)
    Box(
        Modifier
            .then(hoverModifier)
            .fillMaxSize()
            .focusable(true)
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        // 与 HomeItemSong 同款几何:封面贴行首、标题 minLines=2 恒占两行,行内卡高统一 236dp
        Column(
            modifier =
                Modifier
                    .padding(start = cardSidePadding, top = 10.dp, end = cardSidePadding, bottom = 6.dp)
                    // 主页货架的行高下限只对固定宽货架成立;网格单元(fillMaxWidth)的封面
                    // 更矮,套用会留下 ~70dp 空白带(MV 网格页"每行空白太大"根因)——
                    // 与 HomeItemContentPlaylist 的 fillMaxWidth guard 同款
                    .then(
                        if (fillMaxWidth) {
                            Modifier
                        } else {
                            Modifier.heightIn(min = if (compactCards) 160.dp + cardTextBlockFloor() else 230.dp)
                        },
                    ),
        ) {
            val thumb = data.thumbnails.lastOrNull()?.url
            Box(Modifier.align(Alignment.CenterHorizontally)) {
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
                            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier.height(160.dp))
                            .aspectRatio(16f / 9f)
                            .clip(
                                ArtworkShape,
                            ).hoverZoom(hovered),
                )
                if (onPlay != null) HoverPlayButton(visible = hovered, onClick = onPlay)
            }
            Text(
                text = data.title,
                style = typo().titleSmall,
                color = titleColor,
                // 卡下文本两行全静态省略(2026-10-13 七轮:主标题跑马灯"感觉有点乱"停用——卡族跑马灯整体退场)
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    textWidth
                        .wrapContentHeight(align = Alignment.CenterVertically)
                    .padding(start = 10.dp, top = 8.dp),
            )
            Row(
                // start=10 与标题同一边距(2026-10-13 用户反馈视频卡副标题没左对齐——
                // 此前该行只有 vertical padding,副标题顶到卡左缘,比标题凸出 10dp)
                modifier = textWidth.padding(start = 10.dp, top = 2.dp, end = 10.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Ahead of the channel name, where YouTube Music puts it.
                if (data.isLive) LiveBadge(modifier = Modifier.padding(end = 6.dp))
                Text(
                    text =
                        listOfNotNull(
                            data.artists
                                .toListName()
                                .connectArtists()
                                .takeIf { it.isNotBlank() },
                            data.views?.takeIf { it.isNotBlank() },
                        ).joinToString(" • "),
                    style = typo().bodySmall,
                    minLines = 1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .weight(1f)
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                initialDelayMillis = 2000,
                                repeatDelayMillis = 2000,
                                velocity = 25.dp,
                            ),
                )
            }
        }
    }
}

/**
 * The red LIVE chip on a broadcast that is on air right now. Sized off the subtitle beside it
 * (bodySmall, 11sp) and kept a step smaller, as on the web — this app's labelSmall is 14sp
 * SemiBold, which made the chip taller than the line it sits on.
 */
@Composable
internal fun LiveBadge(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.live_badge),
        style = typo().bodySmall.copy(fontSize = scaledSp(9), lineHeight = scaledSp(11), fontWeight = FontWeight.Bold),
        color = Color.White,
        maxLines = 1,
        modifier =
            modifier
                // YouTube's own live red, so the chip reads the same as on the web.
                .background(LiveBadgeRed, RoundedCornerShape(2.dp))
                .padding(horizontal = 3.dp),
    )
}

private val LiveBadgeRed = Color(0xFFCC0000)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeItemArtist(
    onClick: () -> Unit,
    data: Content,
    forceDark: Boolean = LocalForceDarkText.current,
    // Fill a grid cell instead of the fixed 160dp, as Metrolist's browse grid does.
    fillMaxWidth: Boolean = false,
) {
    val titleColor = if (forceDark) Color.White else MaterialTheme.colorScheme.onSurface
    val textWidth = if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier.width(160.dp)
    Box(
        Modifier
            .fillMaxSize()
            .focusable(true)
            .clip(RoundedCornerShape(8.dp))
            .clickable {
                onClick()
            },
    ) {
        // 与 HomeItemSong 同款几何:封面贴行首、标题 minLines=2 恒占两行,行内卡高统一 236dp
        Column(
            modifier =
                Modifier
                    .padding(start = cardSidePadding, top = 10.dp, end = cardSidePadding, bottom = 6.dp)
                    .heightIn(min = if (compactCards) 160.dp + cardTextBlockFloor() else 230.dp),
        ) {
            val thumb = data.thumbnails.lastOrNull()?.url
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
                        .align(Alignment.CenterHorizontally)
                        .then(if (fillMaxWidth) Modifier.fillMaxWidth().aspectRatio(1f) else Modifier.size(160.dp))
                        .clip(
                            CircleShape,
                        ),
            )
            Text(
                text = data.title,
                style = typo().titleSmall,
                color = titleColor,
                // 卡下文本两行全静态省略(2026-10-13 七轮:主标题跑马灯"感觉有点乱"停用——卡族跑马灯整体退场)
                // (标准档:2s 间隔重复,非 Immediately——性能优先,不超宽零动画)
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier =
                    textWidth
                        .wrapContentHeight(align = Alignment.CenterVertically)
                    .padding(top = 8.dp),
            )
            Text(
                text = data.description?.takeIf { it.isNotBlank() }.orEmpty(),
                style = typo().bodySmall,
                minLines = 1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier =
                    textWidth
                        .wrapContentHeight(align = Alignment.CenterVertically)
                        .titleMarquee(
                            initialDelayMillis = 2000,
                            repeatDelayMillis = 2000,
                            velocity = 25.dp,
                        ),
            )
        }
    }
}

@Composable
fun MoodMomentAndGenreHomeItem(
    title: String,
    stripeColor: Long,
    // Fill a grid cell instead of the fixed 160dp.
    fillMaxWidth: Boolean = false,
    onClick: () -> Unit,
) {
    ElevatedCard(
        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 6.dp,
            ),
        onClick = onClick,
        shape = RoundedCornerShape(5.dp),
        modifier =
            (if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier.width(160.dp))
                .height(50.dp)
                .padding(8.dp),
    ) {
        Row {
            Box(
                // `solid.leftStripeColor` straight from the API (full ARGB). This used to be
                // generateRandomColor(), which — being outside remember — rolled a new colour on
                // every recomposition, so the stripes flickered while scrolling.
                Modifier
                    .width(10.dp)
                    .height(64.dp)
                    .background(Color(stripeColor)),
            )
            Text(
                text = title,
                style = typo().titleSmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.CenterVertically),
            )
        }
    }
}

@Composable
fun ItemVideoChart(
    onClick: () -> Unit,
    data: ItemVideo,
    position: Int,
) {
    Box(
        Modifier
            .wrapContentSize()
            .focusable(true)
            .clip(RoundedCornerShape(8.dp))
            .clickable {
                onClick()
            },
    ) {
        Column(
            modifier =
                Modifier
                    .padding(10.dp),
        ) {
            val thumb = data.thumbnails.lastOrNull()?.url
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
                        .align(Alignment.CenterHorizontally)
                        .width(280.dp)
                        .height(160.dp)
                        .clip(
                            ArtworkShape,
                        ),
            )
            Row {
                Text(
                    text = position.toString(),
                    style = typo().titleLarge,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier =
                        Modifier
                            .width(40.dp)
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .align(Alignment.CenterVertically),
                )
                Column(Modifier.padding(start = 10.dp)) {
                    Text(
                        text = data.title,
                        style = typo().titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier =
                            Modifier
                                .width(210.dp)
                                .wrapContentHeight(align = Alignment.CenterVertically)
                                .padding(top = 10.dp),
                    )
                    Text(
                        text =
                            listOfNotNull(
                                data.artists
                                    .toListName()
                                    .connectArtists()
                                    .takeIf { it.isNotBlank() },
                                data.views.takeIf { it.isNotBlank() },
                            ).joinToString(" • "),
                        style = typo().bodyMedium,
                        minLines = 1,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier
                                .width(210.dp)
                                .wrapContentHeight(align = Alignment.CenterVertically)
                                .titleMarquee(
                                    initialDelayMillis = 2000,
                                    repeatDelayMillis = 2000,
                                    velocity = 25.dp,
                                ).padding(vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ItemArtistChart(
    onClick: () -> Unit,
    data: ItemArtist,
    widthDp: Dp,
    // The chart's podcast rows reuse this row: a square cover, and the author shown as-is.
    thumbnailShape: Shape = CircleShape,
    subtitle: String? = null,
) {
    Box(
        Modifier
            .wrapContentSize()
            .focusable(true)
            .clip(RoundedCornerShape(8.dp))
            .clickable {
                onClick()
            },
    ) {
        Row(
            modifier =
                Modifier
                    .padding(10.dp)
                    .width(widthDp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 空排名(网易"关注的歌手"行)不占位,卡片整体收窄——与有榜的行共用同一组件
            if (data.rank.isNotEmpty()) {
                Text(
                    text = data.rank,
                    style = typo().titleLarge,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier =
                        Modifier
                            .wrapContentSize(Alignment.Center)
                            .align(Alignment.CenterVertically)
                            .padding(end = 20.dp),
                )
            }
            val thumb = data.thumbnails.lastOrNull()?.url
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
                        .size(60.dp)
                        .clip(thumbnailShape),
            )
            Column(
                Modifier
                    .padding(start = 15.dp)
                    .width(160.dp)
                    .align(Alignment.CenterVertically),
            ) {
                Text(
                    text = data.title,
                    style = typo().titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .wrapContentHeight(align = Alignment.CenterVertically),
                )
                // 无订阅数数据(网易行)时隐藏副标题,YT 恒有值不受影响;subtitle 覆写(播客榜等)不受该门控
                if (subtitle != null || data.subscribers.isNotEmpty()) {
                    Text(
                        text =
                            subtitle ?: if (data.subscribers.contains(
                                    stringResource(Res.string.subscribers).replace("%1\$s ", ""),
                                )
                            ) {
                                data.subscribers
                            } else {
                                stringResource(
                                    Res.string.subscribers,
                                    data.subscribers,
                                )
                            },

                    style = typo().bodySmall,
                    minLines = 1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                initialDelayMillis = 2000,
                                repeatDelayMillis = 2000,
                                velocity = 25.dp,
                            ),
                )
                }
            }
        }
    }
}

@Composable
fun ItemTrackChart(
    onClick: () -> Unit,
    data: Track,
    position: Int?,
    widthDp: Dp,
) {
    Box(
        modifier =
            Modifier
                .wrapContentSize()
                .focusable(true)
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    onClick()
                },
    ) {
        Row(
            modifier =
                Modifier
                    .width(widthDp)
                    .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Crossfade(targetState = position != null, label = "Chart Track Position") {
                if (it) {
                    Row {
                        Text(
                            text = position.toString(),
                            style = typo().titleLarge,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier =
                                Modifier
                                    .width(40.dp)
                                    .wrapContentHeight(align = Alignment.CenterVertically)
                                    .align(Alignment.CenterVertically),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                }
            }
            val thumb = data.thumbnails?.lastOrNull()?.url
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
                        .size(50.dp)
                        .clip(
                            ArtworkShape,
                        ),
            )
            Column(
                Modifier
                    .padding(
                        start = 20.dp,
                    ).align(Alignment.CenterVertically),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Text(
                    text = data.title,
                    style = typo().titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .padding(
                                bottom = 3.dp,
                            ),
                )

                Text(
                    text = data.artists.toListName().connectArtists(),
                    style = typo().bodySmall,
                    minLines = 1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                initialDelayMillis = 2000,
                                repeatDelayMillis = 2000,
                                velocity = 25.dp,
                            ),
                )
            }
        }
    }
}

@Composable
fun MoodAndGenresContentItem(
    data: Any?,
    navController: NavController,
    homeViewModel: HomeViewModel = koinViewModel(),
) {
    // 统一横行口径(2026-09-28):MediaRow——页边 15dp、封面间 4dp、snap 滑动、节头与首卡对齐。
    // 旧实现是手写 LazyRow:封面 0dp 贴合、行边距 10dp 与节头 15dp 错位,不在统一口径内。
    val header =
        when (data) {
            is ItemsPlaylist -> (data).header
            is Item -> (data).header
            else -> ""
        }
    val itemList =
        when (data) {
            is ItemsPlaylist -> (data).contents
            is Item -> (data).contents
            else -> listOf()
        }
    MediaRow(title = header) {
        items(itemList) { item ->
            HomeItemContentPlaylist(
                onClick = {
                    // The "Songs" shelf mixes tracks into a list that is otherwise all playlists,
                    // so route by videoId: a track starts its radio, everything else opens a page.
                    val moodSong = item as? com.maxrave.domain.data.model.mood.moodmoments.Content
                    val songVideoId = moodSong?.videoId
                    if (moodSong != null && songVideoId != null) {
                        val track =
                            Track(
                                album = null,
                                artists = listOf(Artist(id = null, name = moodSong.subtitle)),
                                duration = null,
                                durationSeconds = null,
                                isAvailable = true,
                                isExplicit = false,
                                likeStatus = null,
                                thumbnails = moodSong.thumbnails,
                                title = moodSong.title,
                                videoId = songVideoId,
                                videoType = null,
                                category = null,
                                feedbackTokens = null,
                                resultType = null,
                            )
                        homeViewModel.setQueueData(
                            QueueData.Data(
                                listTracks = arrayListOf(track),
                                firstPlayedTrack = track,
                                playlistId = "RDAMVM$songVideoId",
                                playlistName = "\"${moodSong.title}\" Radio",
                                playlistType = PlaylistType.RADIO,
                                continuation = null,
                            ),
                        )
                        homeViewModel.loadMediaItem(track, type = Config.SONG_CLICK)
                    } else {
                        navController.navigate(
                            PlaylistDestination(
                                playlistId =
                                    if (item is com.maxrave.domain.data.model.mood.genre.Content) {
                                        item.playlistBrowseId
                                    } else {
                                        (item as com.maxrave.domain.data.model.mood.moodmoments.Content).playlistBrowseId
                                    },
                            ),
                        )
                    }
                },
                data = item,
            )
        }
    }
}