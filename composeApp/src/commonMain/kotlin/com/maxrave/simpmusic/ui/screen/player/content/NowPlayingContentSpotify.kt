@file:OptIn(ExperimentalMaterial3Api::class)

package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.animation.Animatable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmpalette.rememberPaletteState
import com.maxrave.common.Config.MAIN_PLAYER
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.MediaPlayerView
import com.maxrave.simpmusic.expect.ui.MediaPlayerViewWithSubtitle
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.elapsedLabel
import com.maxrave.simpmusic.extension.formatDuration
import com.maxrave.simpmusic.extension.lengthLabel
import com.maxrave.simpmusic.extension.mouseDragScroll
import com.maxrave.simpmusic.extension.getColorFromPalette
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.extension.isElementVisible
import com.maxrave.simpmusic.extension.parseTimestampToMilliseconds
import com.maxrave.simpmusic.extension.smoothScrimBrush
import com.maxrave.simpmusic.extension.titleMarquee
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.LyricText
import com.maxrave.simpmusic.ui.component.AIBadge
import com.maxrave.simpmusic.ui.component.DescriptionView
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.component.HeartCheckBox
import com.maxrave.simpmusic.ui.component.LyricsOffsetBar
import com.maxrave.simpmusic.ui.component.LyricsView
import com.maxrave.simpmusic.ui.component.PlayPauseButton
import com.maxrave.simpmusic.ui.component.PlayerControlLayout
import com.maxrave.simpmusic.ui.component.ValueSlider
import com.maxrave.simpmusic.ui.component.hasTiming
import com.maxrave.simpmusic.ui.component.lyrics.ShareLyricsSheet
import com.maxrave.simpmusic.ui.component.lyrics.toShareLyricsLines
import com.maxrave.simpmusic.ui.component.SourceBadge
import com.maxrave.simpmusic.ui.component.artworkBadgeSource
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.AddCircleOutline
import com.maxrave.simpmusic.ui.icon.AvTimer
import com.maxrave.simpmusic.ui.icon.CheckCircle
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Forward5
import com.maxrave.simpmusic.ui.icon.Fullscreen
import com.maxrave.simpmusic.ui.icon.Headphones
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.Comment
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Replay5
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Subtitles
import com.maxrave.simpmusic.ui.icon.SubtitlesOff
import com.maxrave.simpmusic.ui.icon.ThumbsUpDown
import com.maxrave.simpmusic.ui.utils.formatCompactCount
import com.maxrave.simpmusic.ui.screen.player.content.applemusic.AudioOutputSheetHost
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.theme.blackMoreOverlay
import com.maxrave.simpmusic.ui.theme.overlay
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.LyricsProvider
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.radio_mix_upper
import simpmusic.composeapp.generated.resources.artists
import simpmusic.composeapp.generated.resources.audio_output
import simpmusic.composeapp.generated.resources.crossfading
import simpmusic.composeapp.generated.resources.description
import simpmusic.composeapp.generated.resources.like_and_dislike
import simpmusic.composeapp.generated.resources.comments
import simpmusic.composeapp.generated.resources.comments_count
import simpmusic.composeapp.generated.resources.fans_count
import simpmusic.composeapp.generated.resources.likes_count
import simpmusic.composeapp.generated.resources.line_synced
import simpmusic.composeapp.generated.resources.lyrics
import simpmusic.composeapp.generated.resources.lyrics_offset
import simpmusic.composeapp.generated.resources.lyrics_provider_betterlyrics
import simpmusic.composeapp.generated.resources.lyrics_provider_lrc
import simpmusic.composeapp.generated.resources.lyrics_provider_simpmusic
import simpmusic.composeapp.generated.resources.lyrics_provider_youtube
import simpmusic.composeapp.generated.resources.now_playing_upper
import simpmusic.composeapp.generated.resources.offline_mode
import simpmusic.composeapp.generated.resources.netease_lyrics
import simpmusic.composeapp.generated.resources.playing_on_device
import simpmusic.composeapp.generated.resources.published_at
import simpmusic.composeapp.generated.resources.rate_lyrics
import simpmusic.composeapp.generated.resources.rich_synced
import simpmusic.composeapp.generated.resources.share_lyrics
import simpmusic.composeapp.generated.resources.track_count_short
import simpmusic.composeapp.generated.resources.show
import simpmusic.composeapp.generated.resources.spotify_lyrics_provider
import simpmusic.composeapp.generated.resources.unsynced
import simpmusic.composeapp.generated.resources.view_count

// stripRichSyncTimestamps() lives in NowPlayingContentState.kt (same package) so both
// content styles share one copy.

/**
 * The original Spotify-inspired Now Playing UI, moved verbatim out of
 * [com.maxrave.simpmusic.ui.screen.player.NowPlayingScreenContent]. Reads only
 * [NowPlayingContentState] and calls back only through [NowPlayingContentActions].
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingContentSpotify(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val screenInfo = getScreenSizeInfo()

    val localDensity = LocalDensity.current
    val uriHandler = LocalUriHandler.current


    var showShareLyricsSheet by rememberSaveable { mutableStateOf(false) }
    var showLyricsOffsetBar by rememberSaveable { mutableStateOf(false) }
    var showOutputSheet by rememberSaveable { mutableStateOf(false) }

    // Height
    var topAppBarHeightDp by rememberSaveable {
        mutableIntStateOf(0)
    }
    var middleLayoutHeightDp by rememberSaveable {
        mutableIntStateOf(0)
    }
    var infoLayoutHeightDp by rememberSaveable {
        mutableIntStateOf(0)
    }
    var middleLayoutPaddingDp by rememberSaveable {
        mutableIntStateOf(0)
    }
    val minimumPaddingDp by rememberSaveable {
        mutableIntStateOf(
            30,
        )
    }
    LaunchedEffect(
        topAppBarHeightDp,
        screenInfo,
        infoLayoutHeightDp,
        minimumPaddingDp,
    ) {
        if (topAppBarHeightDp > 0 && middleLayoutHeightDp > 0 && infoLayoutHeightDp > 0 && screenInfo.hDP > 0) {
            val result = (screenInfo.hDP - topAppBarHeightDp - middleLayoutHeightDp - infoLayoutHeightDp - minimumPaddingDp) / 2
            middleLayoutPaddingDp =
                if (result > minimumPaddingDp) {
                    result
                } else {
                    minimumPaddingDp
                }
        }
    }

    // Fullscreen overlay
    var showHideFullscreenOverlay by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(key1 = showHideFullscreenOverlay) {
        if (showHideFullscreenOverlay) {
            delay(3000)
            showHideFullscreenOverlay = false
        }
    }

    Box {
        Column(
            Modifier
                .verticalScroll(
                    state.mainScrollState,
                    enabled = state.isExpanded,
                )
                // Horizontal swipe is handled by the unified ArtworkPager below.
                // Spacers in this Column have no pointer input and don't block hits, so
                // drags fall through to the Pager.
                .then(
                    if (state.showHideMiddleLayout) {
                        Modifier
                            // The backdrop fills the whole scrollable content, then the gradient
                            // is drawn over just the first screen height. Using background() for
                            // the gradient instead would stretch it across the entire content,
                            // which is what made it run on forever while scrolling.
                            .background(PlayerBackdropColor)
                            .drawBehind {
                                val gradientHeight = screenInfo.hPX.toFloat()
                                val area = Size(size.width, gradientHeight)
                                // Palette gradient, keeping its diagonal angle.
                                drawRect(
                                    brush =
                                        Brush.linearGradient(
                                            colors =
                                                listOf(
                                                    state.startColor.value,
                                                    state.endColor.value,
                                                ),
                                            start = state.gradientOffset.start,
                                            end = state.gradientOffset.end,
                                        ),
                                    size = area,
                                )
                                // Vertical fade to the backdrop colour, fully opaque from 90%
                                // down, so the bottom edge meets the area underneath seamlessly
                                // across the whole width. Adding the same colour as a stop to
                                // the diagonal gradient above could not do that — it would only
                                // arrive in one corner and leave a visible diagonal seam.
                                drawRect(
                                    brush =
                                        smoothScrimBrush(
                                            from = PlayerBackdropColor.copy(alpha = 0f),
                                            to = PlayerBackdropColor,
                                            startY = 0f,
                                            // Reaches full opacity at 95% and is held there by Clamp,
                                            // same as the old `0.95f to PlayerBackdropColor` stop.
                                            endY = gradientHeight * 0.95f,
                                        ),
                                    size = area,
                                )
                            }
                    } else {
                        Modifier.background(Color.Black)
                    },
                ),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // === Unified ArtworkPager (Spotify-style swipe) ===
                // ONE HorizontalPager wraps both the fullscreen canvas backdrop AND the
                // centered square thumbnail. Both layers slide together as a single page
                // so a swipe during canvas mode uses the same page movement as the skip buttons.
                HorizontalPager(
                    state = state.artworkPagerState,
                    modifier =
                        Modifier
                            .height(screenInfo.hDP.dp)
                            .fillMaxWidth()
                            .artworkDragPager(state, actions),
                    beyondViewportPageCount = 1,
                    userScrollEnabled = false,
                    key = { idx -> state.artworkPageKeys.getOrElse(idx) { "artwork$idx" } },
                ) { page ->
                    val pageTrack = state.artworkQueue.getOrNull(page)
                    val isCurrentArtworkPage = page == state.currentOrderIndex
                    val isVisualArtworkPage = page == state.visualOrderIndex
                    val pageHasCanvas =
                        !state.artworkMotionInProgress &&
                            isCurrentArtworkPage &&
                            state.screenData.canvasData != null
                    // A canvas that fills the page; Apple Music animated artwork (Layer 3). fork: 翻页运动中只保持静态封面
                    val pageAnimatedArtwork = state.screenData.canvasData?.takeIf { isCurrentArtworkPage && it.isAnimatedArtwork() }

                    // Per-page palette state. Adjacent artwork is decoded before it becomes
                    // current, so the shell can glide to its palette after the pager settles.
                    // The colour itself is deliberately NOT painted as a fullscreen pager page:
                    // two opaque page backgrounds create a moving, full-height colour seam that
                    // reads as a flash even when the artwork movement is perfectly continuous.
                    val pagePaletteState = rememberPaletteState()
                    // (fix) 起步色=壳层当前 startColor,不是 Black:滑入页若为新组合(如打开
                    // 播放页后的首次滑动、远跳),它的按页调色板要 ~100-300ms 才落地,期间
                    // Layer 0 一直是纯黑渐变——滑动安定后背景先黑一段再变绿,正是"跳一下"。
                    // 播种成当前背景色后,新页背景与页面浑然一体,调色板落地后再动画到自己的
                    // 颜色;翻成当前页时的 snap 也因此永远拿到真实色(不再被 Black 守卫拦掉)。
                    val pageStartColor =
                        remember(pageTrack?.videoId) {
                            Animatable(state.startColor.value)
                        }
                    LaunchedEffect(pagePaletteState, pageTrack?.videoId) {
                        snapshotFlow { pagePaletteState.palette }
                            // 同壳层管线:Loading 期 null 不过发(否则 animateTo(Black) 把邻页
                            // 自己的背景瞬间压黑再弹回)
                            .filterNotNull()
                            .distinctUntilChanged()
                            .collectLatest { palette ->
                                pageStartColor.animateTo(
                                    palette.getColorFromPalette(),
                                )
                            }
                    }

                    // Commit the prepared colour only after the page is visually settled. The
                    // outer shell animates to it while remaining spatially fixed, matching the
                    // standard music-player behaviour: artwork moves, ambient colour dissolves.
                    val pagerSettledHere by remember {
                        derivedStateOf { state.artworkPagerState.settledPage == page }
                    }
                    // 只有 Pager 落位且播放器确认同一首时才提交当前页状态。
                    // 过渡期间只移动完整的静态页面。
                    val pageShowsCurrentChrome = pagerSettledHere && isVisualArtworkPage
                    LaunchedEffect(isCurrentArtworkPage, pagerSettledHere, pageTrack?.videoId) {
                        if (pageShowsCurrentChrome && pageStartColor.value != Color.Black) {
                            actions.onSnapPaletteColor(pageStartColor.value)
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                // Prevent the canvas video (9:16 aspect, can be wider than the
                                // page) and any other content from bleeding into adjacent pages.
                                .clipToBounds()
                                // Tap toggles controls only when the canvas is covering this page;
                                // otherwise no-op (matches the legacy behaviour where the touch
                                // overlay only appeared in canvas mode). The modifier is mounted
                                // CONDITIONALLY, not passed enabled=false: a disabled clickable
                                // still consumes UP on the Final pass, which the global haptic
                                // observer reads as "hit a control" — every tap on the artwork
                                // buzzed even though the tap did nothing.
                                .then(
                                    if (pageHasCanvas) {
                                        Modifier.clickable(
                                            onClick = {
                                                if (state.mainScrollState.value == 0) {
                                                    actions.onToggleControls()
                                                }
                                            },
                                            indication = null,
                                            interactionSource =
                                                remember {
                                                    MutableInteractionSource()
                                                },
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                    ) {
                        // ── Layer 1: fullscreen canvas backdrop (current track + canvas data) ──
                        if (pageHasCanvas) {
                            Crossfade(targetState = state.screenData.canvasData?.isVideo) { isVideo ->
                                if (isVideo == true) {
                                    state.screenData.canvasData?.url?.let { url ->
                                        MediaPlayerView(
                                            url = url,
                                            modifier =
                                                Modifier
                                                    .fillMaxHeight()
                                                    .then(
                                                        if (getPlatform() == Platform.Desktop) {
                                                            Modifier
                                                        } else {
                                                            Modifier
                                                                .wrapContentWidth(unbounded = true, align = Alignment.CenterHorizontally)
                                                                .align(Alignment.Center)
                                                        },
                                                    ),
                                        )
                                    }
                                } else if (isVideo == false) {
                                    AsyncImage(
                                        model =
                                            ImageRequest
                                                .Builder(LocalPlatformContext.current)
                                                .data(state.screenData.canvasData?.url)
                                                .diskCachePolicy(CachePolicy.ENABLED)
                                                .diskCacheKey(state.screenData.canvasData?.url)
                                                .crossfade(550)
                                                .build(),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            // Bottom gradient overlay — different intensity per state:
                            // - Focus: original full-height heavy gradient (controls readability)
                            // - Unfocus: 50% height + 50% lighter colors (just enough for metadata,
                            //   lets more canvas show through)
                            Crossfade(
                                targetState = state.showControlLayout,
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .align(Alignment.BottomCenter),
                            ) { focused ->
                                if (focused) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxSize()
                                                .background(
                                                    smoothScrimBrush(
                                                        from = overlay,
                                                        to = Color.Black,
                                                        startFraction = 0.2f,
                                                    ),
                                                ),
                                    )
                                } else {
                                    // Box fullscreen — gradient stops control where darkening starts.
                                    // Note: pager content can extend past visible viewport bottom due
                                    // to parent offsets. We span the FULL pager height (instead of a
                                    // fixed 120.dp BottomCenter Box) so the colorStops are anchored
                                    // to pager height — guaranteeing the visible viewport bottom
                                    // always falls inside the held-Black region (>=0.85f).
                                    // Unfocused gradient — compact dark coverage at the very bottom only:
                                    //   - 0%-92%: fully Transparent (canvas clear)
                                    //   - 92%-97%: quick fade to Black
                                    //   - 97%-100%: held solid Black (avoids canvas bleed-through
                                    //     at visible viewport bottom — alpha must reach 0xFF before
                                    //     the visible bottom, which sits at ~94-95% of pager).
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxSize()
                                                .background(
                                                    smoothScrimBrush(
                                                        from = Color.Black.copy(alpha = 0f),
                                                        to = Color.Black,
                                                        startFraction = 0.92f,
                                                        endFraction = 0.97f,
                                                    ),
                                                ),
                                    )
                                }
                            }
                        }

                        // ── Layer 2: centered square thumbnail ──
                        // Positioned at the same Y as the original middle layout
                        // (TopAppBar height + middleLayoutPaddingDp from the top of the page).
                        // alpha=0 when the canvas is covering this page; otherwise visible so
                        // adjacent pages always show the upcoming/previous track artwork.
                        Column(modifier = Modifier.fillMaxSize()) {
                            Spacer(modifier = Modifier.height(topAppBarHeightDp.dp))
                            // This gap follows the measured info row. Animating its size turns a
                            // one-pixel text measurement change into a visible spring bounce.
                            Spacer(
                                modifier =
                                    Modifier
                                        .height(middleLayoutPaddingDp.dp)
                                        .fillMaxWidth(),
                            )
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                        .alpha(if (pageHasCanvas) 0f else 1f)
                                        .aspectRatio(1f),
                            ) {
                                // ── Unified per-page artwork ──
                                // ONE data-driven node for every page (PlayerPageArtwork): the
                                // model comes from THIS page's Track, so the current/adjacent flip
                                // is a parameter change, not a subtree swap — no placeholder
                                // round-trip when a swiped page settles. Adjacent pages feed
                                // their own page-backdrop palette via onArtworkLoaded; the current
                                // page additionally feeds the global palette, re-firing at the
                                // flip with the already-decoded bitmap (no reload involved).
                                val palettePageScope = rememberCoroutineScope()
                                val pageIsVideoTrack = pageTrack.playerArtworkIsVideo()
                                val pageHidesArtwork =
                                    !state.artworkMotionInProgress &&
                                        isCurrentArtworkPage &&
                                        state.screenData.isVideo &&
                                        state.shouldShowVideo
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier =
                                        Modifier
                                            .align(Alignment.Center)
                                            .background(Color.Transparent)
                                            .shadow(
                                                elevation = 3.dp,
                                                shape = RoundedCornerShape(8.dp),
                                                spotColor =
                                                    if (pageShowsCurrentChrome) {
                                                        state.spotShadowColor.copy(alpha = 0.6f)
                                                    } else {
                                                        Color.Black.copy(alpha = 0.4f)
                                                    },
                                                ambientColor = Color.Transparent,
                                            ),
                                ) {
                                    // 只在 Pager 唯一落位页向壳层喂色，不跟播放器索引竞速。
                                    PlayerPageArtwork(
                                        pageTrack = pageTrack,
                                        isCurrentPage = pageShowsCurrentChrome,
                                        isSettledPage = pagerSettledHere,
                                        isPagerMoving = state.artworkMotionInProgress,
                                        onArtworkLoaded = { bitmap ->
                                            palettePageScope.launch {
                                                pagePaletteState.generate(bitmap)
                                            }
                                        },
                                        onCurrentArtworkLoaded = { actions.onArtworkBitmap(it) },
                                        modifier =
                                            Modifier
                                                .align(Alignment.Center)
                                                .padding(3.dp)
                                                .fillMaxWidth()
                                                .aspectRatio(if (pageIsVideoTrack) 16f / 9 else 1f)
                                                .clip(ArtworkShape)
                                                .alpha(if (pageHidesArtwork) 0f else 1f),
                                    )

                                    // 封面右上角的源品牌角标(网易/YTM);canvas/视频模式随封面一起隐去
                                    artworkBadgeSource(
                                        pageTrackVideoId = pageTrack?.videoId,
                                        isCurrentPage = pageShowsCurrentChrome,
                                        isNeteaseSong = state.isNeteaseSong,
                                    )?.let { badgeSource ->
                                        SourceBadge(
                                            source = badgeSource,
                                            size = 24.dp,
                                            modifier =
                                                Modifier
                                                   .align(Alignment.TopEnd)
                                                    .padding(10.dp)
                                                    .alpha(if (pageHidesArtwork) 0f else 1f),
                                        )
                                    }
                                }

                                if (isCurrentArtworkPage) {
                                    // Inline video player (current page + isVideo + shouldShowVideo).
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = state.screenData.isVideo && state.shouldShowVideo,
                                        modifier = Modifier.align(Alignment.Center),
                                    ) {
                                        var internalShowSubtitle by rememberSaveable {
                                            mutableStateOf(true)
                                        }
                                        // The frame takes the video's own shape, fitted into the
                                        // square slot: a wide video spans its width, a tall one
                                        // its height. The slot itself never changes, so nothing
                                        // below the artwork moves.
                                        Box(
                                            modifier =
                                                Modifier
                                                    .aspectRatio(state.videoAspectRatio)
                                                    .clip(ArtworkShape)
                                                    .background(Color.Black),
                                        ) {
                                            Box(Modifier.fillMaxSize()) {
                                                MediaPlayerViewWithSubtitle(
                                                    playerName = MAIN_PLAYER,
                                                    modifier = Modifier.align(Alignment.Center),
                                                    shouldShowSubtitle = internalShowSubtitle,
                                                    shouldPip = false,
                                                    shouldScaleDownSubtitle = true,
                                                    timelineFlow = state.timelineFlow,
                                                    lyricsData = state.screenData.lyricsData?.lyrics,
                                                    translatedLyricsData = state.screenData.lyricsData?.translatedLyrics?.first,
                                                    isInPipMode = state.isInPipMode,
                                                    mainTextStyle = typo().bodyLarge,
                                                    translatedTextStyle = typo().bodyMedium,
                                                )
                                            }
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .fillMaxSize()
                                                        .clickable(
                                                            onClick = { showHideFullscreenOverlay = !showHideFullscreenOverlay },
                                                            indication = null,
                                                            interactionSource =
                                                                remember {
                                                                    MutableInteractionSource()
                                                                },
                                                        ),
                                            ) {
                                                Crossfade(targetState = showHideFullscreenOverlay) {
                                                    if (it) {
                                                        Box(
                                                            modifier =
                                                                Modifier
                                                                    .fillMaxSize()
                                                                    .background(
                                                                        // The old middle stop (0.15f to overlay)
                                                                        // hand-approximated a convex falloff;
                                                                        // smoothstep does that on its own.
                                                                        smoothScrimBrush(
                                                                            from = blackMoreOverlay,
                                                                            to = overlay.copy(alpha = 0f),
                                                                            startFraction = 0.03f,
                                                                            endFraction = 0.8f,
                                                                        ),
                                                                    ),
                                                        ) {
                                                            IconButton(
                                                                onClick = {
                                                                    actions.onEnterFullscreenVideo()
                                                                },
                                                                Modifier.align(Alignment.TopEnd),
                                                            ) {
                                                                Icon(
                                                                    imageVector = SimpIcons.Fullscreen,
                                                                    contentDescription = "",
                                                                    tint = Color.White,
                                                                )
                                                            }
                                                            Row(
                                                                Modifier
                                                                    .align(Alignment.Center)
                                                                    .fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                            ) {
                                                                FilledTonalIconButton(
                                                                    colors =
                                                                        IconButtonDefaults.iconButtonColors().copy(
                                                                            containerColor = Color.Transparent,
                                                                        ),
                                                                    modifier =
                                                                        Modifier
                                                                            .size(48.dp)
                                                                            .aspectRatio(1f)
                                                                            .clip(CircleShape),
                                                                    onClick = {
                                                                        actions.onUIEvent(UIEvent.Backward)
                                                                    },
                                                                ) {
                                                                    Icon(
                                                                        imageVector = SimpIcons.Replay5,
                                                                        tint = Color.White,
                                                                        contentDescription = "",
                                                                        modifier =
                                                                            Modifier
                                                                                .size(36.dp)
                                                                                .alpha(0.8f),
                                                                    )
                                                                }
                                                                FilledTonalIconButton(
                                                                    colors =
                                                                        IconButtonDefaults.iconButtonColors().copy(
                                                                            containerColor = Color.Transparent,
                                                                        ),
                                                                    modifier =
                                                                        Modifier
                                                                            .size(48.dp)
                                                                            .aspectRatio(1f)
                                                                            .clip(CircleShape),
                                                                    onClick = {
                                                                        actions.onUIEvent(UIEvent.Forward)
                                                                    },
                                                                ) {
                                                                    Icon(
                                                                        imageVector = SimpIcons.Forward5,
                                                                        tint = Color.White,
                                                                        contentDescription = "",
                                                                        modifier =
                                                                            Modifier
                                                                                .size(36.dp)
                                                                                .alpha(0.8f),
                                                                    )
                                                                }
                                                            }
                                                            if (state.screenData.lyricsData != null) {
                                                                IconButton(
                                                                    onClick = {
                                                                        internalShowSubtitle = !internalShowSubtitle
                                                                    },
                                                                    Modifier.align(Alignment.BottomEnd),
                                                                ) {
                                                                    Icon(
                                                                        imageVector =
                                                                            if (internalShowSubtitle) {
                                                                                SimpIcons.SubtitlesOff
                                                                            } else {
                                                                                SimpIcons.Subtitles
                                                                            },
                                                                        contentDescription = "",
                                                                        tint = Color.White,
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ── Layer 3: Apple Music's animated artwork (current track) ──
                        // Not a canvas: it plays the Apple Music style's way, edge to edge at the
                        // top of the page and dissolving into a mesh of its own colours, under
                        // controls that never hide. Covers Layers 0–2 once its still is up.
                        if (pageAnimatedArtwork != null) {
                            AppleMusicAnimatedArtworkPage(
                                canvas = pageAnimatedArtwork,
                                cover = state.screenData.bitmap,
                                topChrome = topAppBarHeightDp.dp,
                                pageColor = PlayerBackdropColor,
                            )
                        }
                    }
                }

                CenterAlignedTopAppBar(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .onGloballyPositioned {
                                topAppBarHeightDp =
                                    with(localDensity) {
                                        it.size.height
                                            .toDp()
                                            .value
                                            .toInt()
                                    }
                            }.padding(
                                top = with(localDensity) { WindowInsets.statusBars.getTop(localDensity).toDp() },
                            ),
                    colors =
                        TopAppBarDefaults.topAppBarColors().copy(
                            containerColor = Color.Transparent,
                        ),
                    // Position-aware insets shrink per frame while the sheet is dragged (pinned
                    // bar + layout jitter) — status-bar space is static padding on the modifier.
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text =
                                    stringResource(
                                        if (state.screenData.isRadioQueue) Res.string.radio_mix_upper else Res.string.now_playing_upper,
                                    ),
                                style = typo().bodyMedium,
                                color = Color.White,
                            )
                            Text(
                                text = state.screenData.playlistName,
                                style = typo().labelMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(align = Alignment.CenterVertically)
                                        .titleMarquee(
                                            iterations = Int.MAX_VALUE,
                                            animationMode = MarqueeAnimationMode.Immediately,
                                        ).focusable(),
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            actions.onDismiss()
                        }) {
                            Icon(
                                imageVector = state.dismissIcon,
                                contentDescription = "",
                                tint = Color.White,
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            actions.onShowMoreSheet()
                        }) {
                            Icon(
                                imageVector = SimpIcons.MoreVert,
                                contentDescription = "",
                                tint = Color.White,
                            )
                        }
                    },
                )
                Column {
                    Spacer(
                        modifier =
                            Modifier.height(
                                topAppBarHeightDp.dp,
                            ),
                    )
                    Box {
                        Column(
                            Modifier
                                .fillMaxWidth(),
                        ) {
                            Spacer(
                                modifier =
                                    Modifier
                                        .height(
                                            middleLayoutPaddingDp.dp,
                                        ).fillMaxWidth(),
                            )

                            // Artwork is rendered by the unified ArtworkPager above (which lives in the
                            // outer Box). Reserve the same vertical space here so the Info Layout below
                            // stays at its original Y position. Spacer has no pointer input so it does
                            // not block the artwork swipe detector beneath it.
                            Spacer(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                        .onGloballyPositioned { coords ->
                                            middleLayoutHeightDp =
                                                with(localDensity) {
                                                    coords.size.height
                                                        .toDp()
                                                        .value
                                                        .toInt()
                                                }
                                        }.aspectRatio(1f),
                            )

                            // Spotify-style current lyric line — vertically centered in the gap
                            // between the artwork and the info layout below. This Box replaces the
                            // plain gap Spacer at the same middleLayoutPaddingDp height, so the
                            // info layout position never moves; the line just lives inside the gap.
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier =
                                    Modifier
                                        .height(
                                            middleLayoutPaddingDp.dp,
                                        ).fillMaxWidth(),
                            ) {
                                val inlineLyrics = state.screenData.lyricsData?.lyrics
                                val hasSyncedLyrics =
                                    inlineLyrics != null &&
                                        inlineLyrics.syncType != null &&
                                        inlineLyrics.syncType != "UNSYNCED" &&
                                        inlineLyrics.lines != null
                                // Canvas mode has its own subtitle overlay — never show both.
                                // 非完整挂载云盘歌:词卡/歌词钮已按同一信号关掉,这行内嵌
                                // 当前词也一并置空(2026-10-10,与 below-fold 卡片口径一致)
                                val currentLyricLineText =
                                    if (!hasSyncedLyrics ||
                                        state.cloudLyricsBlocked ||
                                        state.screenData.fullscreenCanvas() != null ||
                                        state.currentLyricLineIndex < 0
                                    ) {
                                        ""
                                    } else {
                                        inlineLyrics
                                            ?.lines
                                            ?.getOrNull(state.currentLyricLineIndex)
                                            ?.words
                                            ?.stripRichSyncTimestamps()
                                            .orEmpty()
                                    }
                                Crossfade(
                                    targetState = currentLyricLineText,
                                    animationSpec = tween(durationMillis = 300),
                                    label = "inlineLyricLine",
                                ) { lineText ->
                                   LyricText(
                                        text = lineText,
                                        style = typo().labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp)
                                                .titleMarquee(
                                                    iterations = Int.MAX_VALUE,
                                                    animationMode = MarqueeAnimationMode.Immediately,
                                                ).focusable(),
                                    )
                                }
                            }

                            // Info Layout
                            Box {
                                    Column(
                                        Modifier
                                            .alpha(state.controlLayoutAlpha)
                                            .onGloballyPositioned {
                                                infoLayoutHeightDp =
                                                    with(localDensity) {
                                                        it.size.height
                                                            .toDp()
                                                            .value
                                                            .toInt()
                                                    }
                                            },
                                ) {
                                    NowPlayingTrackInfoRow(
                                        state = state,
                                        actions = actions,
                                    )
                                    if (getPlatform() == Platform.Android) {
                                        SpotifyPlaybackControls(
                                            state = state,
                                            actions = actions,
                                            sliderModifier =
                                                Modifier.isElementVisible {
                                                    actions.onToolbarVisibilityChange(!it && state.isExpanded && state.mainScrollState.value > 0)
                                                },
                                        )
                                    } else {
                                        Spacer(Modifier.height(16.dp))
                                    }
                                    // List Bottom Buttons: Info+Cast 左 · 加歌+队列 右。评论已移到
                                    // NowPlayingTrackInfoRow 的收藏心右侧,和歌曲互动操作归为一组。
                                    Row(
                                        modifier =
                                            Modifier
                                                .height(32.dp)
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        // Info + Cast Buttons (Left)
                                        // weight(fill = false) keeps a long device name from shoving the
                                        // playlist/queue buttons off the end of this SpaceBetween row.
                                        Row(
                                            modifier = Modifier.weight(1f, fill = false),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            IconButton(
                                                modifier =
                                                    Modifier
                                                        .size(24.dp)
                                                        .aspectRatio(1f)
                                                        .clip(CircleShape),
                                                onClick = {
                                                    actions.onShowInfo()
                                                },
                                            ) {
                                                Icon(imageVector = SimpIcons.Info, tint = Color.White, contentDescription = "")
                                            }
                                            // Where the sound goes: the phone's own outputs and the Cast
                                            // receivers in one sheet, the same one the Apple Music style opens.
                                            // Cyan rather than colorScheme.primary: this screen is force-dark whatever
                                            // the app theme is, so a light-theme primary would sink into the black
                                            // backdrop. Mirrors the `if (forceDark) Color.Cyan` rule in FullWidthItems.
                                            IconButton(
                                                modifier =
                                                    Modifier
                                                        .size(24.dp)
                                                        .aspectRatio(1f)
                                                        .clip(CircleShape),
                                                onClick = { showOutputSheet = true },
                                            ) {
                                                Icon(
                                                    imageVector = SimpIcons.Headphones,
                                                    tint = if (state.castState.isRemote) Color.Cyan else Color.White,
                                                    contentDescription = stringResource(Res.string.audio_output),
                                                )
                                            }
                                            androidx.compose.animation.AnimatedVisibility(visible = state.castState.isRemote) {
                                                Text(
                                                    text =
                                                        stringResource(
                                                            Res.string.playing_on_device,
                                                            state.castState.deviceName ?: "Cast",
                                                        ),
                                                    style = typo().bodySmall,
                                                    color = Color.Cyan,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                                // Add to Playlist Button (Right)
                                                IconButton(
                                                    modifier =
                                                        Modifier
                                                            .size(24.dp)
                                                            .aspectRatio(1f)
                                                            .clip(CircleShape),
                                                    // 播客节目进不了歌曲歌单(/song/like 同源链路分离)——置灰禁用(槽位保留,UI 协调);
                                                    // 网易 MV 同款置灰(官方 MV 不进歌单,弹窗只会剩 YT 分区);云盘私人
                                                    // 文件同款置灰(写类语义未验证,与三点菜单同门控)
                                                    enabled = state.likeEnabled && !state.isPodcastSong && !state.isNeteaseMv && !state.cloudPrivateFile,
                                                    onClick = {
                                                        actions.onShowAddToPlaylist()
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = SimpIcons.PlaylistAdd,
                                                        tint = if (state.likeEnabled && !state.isPodcastSong && !state.isNeteaseMv && !state.cloudPrivateFile) Color.White else Color.White.copy(alpha = 0.38f),
                                                        contentDescription = "Add to Playlist",
                                                    )
                                                }

                                                // Queue Button (Right)
                                                IconButton(
                                                    modifier =
                                                        Modifier
                                                            .size(24.dp)
                                                            .aspectRatio(1f)
                                                            .clip(CircleShape),
                                                    onClick = {
                                                        actions.onShowQueue()
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = SimpIcons.QueueMusic,
                                                        tint = Color.White,
                                                        contentDescription = "",
                                                    )
                                                }
                                            }
                                    }
                                }
                                this@Column.AnimatedVisibility(
                                    visible = !state.showControlLayout,
                                    enter = fadeIn(),
                                    exit = fadeOut(),
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .height(
                                                    infoLayoutHeightDp.dp,
                                                ).fillMaxWidth()
                                                .clickable(
                                                    onClick = {
                                                        if (state.mainScrollState.value == 0) {
                                                            actions.onToggleControls()
                                                        }
                                                    },
                                                    indication = null,
                                                    interactionSource =
                                                        remember {
                                                            MutableInteractionSource()
                                                        },
                                                ),
                                        contentAlignment = Alignment.BottomStart,
                                    ) {
                                        // Gradient backdrop — transparent at top so Canvas shows
                                        // through, fading to dark at the bottom for a Spotify-like
                                        // backdrop under the metadata row.
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        smoothScrimBrush(
                                                            from = Color.Black.copy(alpha = 0f),
                                                            to = Color.Black.copy(alpha = 0.85f),
                                                        ),
                                                    ),
                                        )

                                        Column(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .animateContentSize(),
                                        ) {
                                            this@Column.AnimatedVisibility(
                                                visible = state.currentLyricLineIndex > -1,
                                                enter = fadeIn() + expandVertically(),
                                                exit = fadeOut() + shrinkVertically(),
                                            ) {
                                                // Canvas subtitle - Spotify-style: lyrics line above metadata row
                                                val lineText =
                                                    state.screenData.lyricsData
                                                        ?.lyrics
                                                        ?.lines
                                                        ?.getOrNull(state.currentLyricLineIndex)
                                                        ?.words
                                                        ?.stripRichSyncTimestamps()
                                                if (!lineText.isNullOrBlank()) {
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth(),
                                                    ) {
                                                        LyricText(
                                                            modifier =
                                                                Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(horizontal = 20.dp)
                                                                    .padding(bottom = 4.dp)
                                                                    .titleMarquee(
                                                                        iterations = Int.MAX_VALUE,
                                                                        animationMode = MarqueeAnimationMode.Immediately,
                                                                    ).focusable(),
                                                            text = lineText,
                                                            style = typo().bodyMedium,
                                                            color = Color.White,
                                                            maxLines = 1,
                                                        )
                                                        val translatedLineText =
                                                            state.screenData.lyricsData
                                                                ?.translatedLyrics
                                                                ?.first
                                                                ?.lines
                                                                ?.getOrNull(state.currentLyricLineIndex)
                                                                ?.words
                                                                ?.stripRichSyncTimestamps()
                                                        if (!translatedLineText.isNullOrBlank()) {
                                                            LyricText(
                                                                modifier =
                                                                    Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(horizontal = 20.dp)
                                                                        .padding(bottom = 8.dp)
                                                                        .titleMarquee(
                                                                            iterations = Int.MAX_VALUE,
                                                                            animationMode = MarqueeAnimationMode.Immediately,
                                                                        ).focusable(),
                                                                text = translatedLineText,
                                                                alignmentText = lineText,
                                                                style = typo().bodyMedium,
                                                                color = Color.Yellow,
                                                                maxLines = 1,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            NowPlayingTrackInfoRow(
                                                state = state,
                                                actions = actions,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        // The original Touch Area overlay was removed: tap-to-toggle is now
                        // wired directly onto each ArtworkPager page (canvas + middle), so
                        // drag gestures reach HorizontalPager without competing with a
                        // sibling clickable.
                    }
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        // Lyrics Layout
                        AnimatedVisibility(
                            // 播客节目拿不到歌词(stale 词也会残留窗口)——整卡不展示;
                            // 非完整挂载云盘歌词=「暂无歌词」占位(非 null),同样塌缩
                            visible = state.screenData.lyricsData != null && !state.isPodcastSong && !state.cloudLyricsBlocked,
                            modifier = Modifier.padding(top = 10.dp),
                        ) {
                            ElevatedCard(
                                onClick = {},
                                shape = RoundedCornerShape(8.dp),
                                colors =
                                    CardDefaults.elevatedCardColors().copy(
                                        containerColor = state.startColor.value,
                                    ),
                            ) {
                                Column(modifier = Modifier.padding(15.dp)) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = stringResource(Res.string.lyrics),
                                            style = typo().labelMedium,
                                            color = Color.White,
                                        )
                                        if (state.screenData.lyricsData?.translatedLyrics?.second == LyricsProvider.AI) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            AIBadge()
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        // Vote button — only when the lyrics or the translation came from
                                        // SimpMusic Lyrics. The rule itself lives on the shared contract
                                        // (canVote), so a style cannot ship without it the way the Apple
                                        // Music tab did.
                                        if (!state.isNeteaseSong && state.screenData.lyricsData.canVote()) {
                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                IconButton(
                                                    onClick = {
                                                        actions.onShowVoteDialog()
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = SimpIcons.ThumbsUpDown,
                                                        contentDescription = stringResource(Res.string.rate_lyrics),
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        if (state.screenData.lyricsData.hasTiming()) {
                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                IconButton(
                                                    onClick = { showLyricsOffsetBar = !showLyricsOffsetBar },
                                                ) {
                                                    Icon(
                                                        imageVector = SimpIcons.AvTimer,
                                                        contentDescription = stringResource(Res.string.lyrics_offset),
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                            IconButton(
                                                onClick = { showShareLyricsSheet = true },
                                            ) {
                                                Icon(
                                                    imageVector = SimpIcons.Share,
                                                    contentDescription = stringResource(Res.string.share_lyrics),
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                            TextButton(
                                                onClick = {
                                                    actions.onShowFullscreenLyrics()
                                                },
                                                // 非完整挂载云盘歌/播客:置灰不可点无涟漪
                                                enabled = !state.cloudFeaturesBlocked,
                                                contentPadding = PaddingValues(0.dp),
                                                modifier =
                                                    Modifier
                                                        .height(20.dp)
                                                        .wrapContentWidth()
                                                        .alpha(if (state.cloudFeaturesBlocked) 0.4f else 1f),
                                            ) {
                                                Text(text = stringResource(Res.string.show), color = Color.White)
                                            }
                                        }
                                    }
                                    AnimatedVisibility(
                                        visible = showLyricsOffsetBar && state.screenData.lyricsData.hasTiming(),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                            horizontalArrangement = Arrangement.End,
                                        ) {
                                            LyricsOffsetBar(
                                                offsetMs = state.lyricsOffsetMs.toInt(),
                                                onOffsetChange = actions.onLyricsOffsetChange,
                                            )
                                        }
                                    }
                                    // Lyrics Layout
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(300.dp),
                                    ) {
                                        state.screenData.lyricsData?.let {
                                            LyricsView(
                                                lyricsData = it,
                                                timeLine = state.timelineFlow,
                                                onLineClick = { f ->
                                                    actions.onUIEvent(UIEvent.UpdateProgress(f))
                                                },
                                            )
                                        }
                                    }

                                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                                        Text(
                                            text =
                                                when (state.screenData.lyricsData?.lyrics?.syncType) {
                                                    "LINE_SYNCED" -> stringResource(Res.string.line_synced)
                                                    "RICH_SYNCED" -> stringResource(Res.string.rich_synced)
                                                    else -> stringResource(Res.string.unsynced)
                                                },
                                            style = typo().bodySmall,
                                            textAlign = TextAlign.End,
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 10.dp),
                                        )
                                        Text(
                                            text =
                                                when (state.screenData.lyricsData?.lyricsProvider) {
                                                    LyricsProvider.SIMPMUSIC -> {
                                                        stringResource(Res.string.lyrics_provider_simpmusic)
                                                    }

                                                    LyricsProvider.LRCLIB -> {
                                                        stringResource(Res.string.lyrics_provider_lrc)
                                                    }

                                                    LyricsProvider.YOUTUBE -> {
                                                        stringResource(Res.string.lyrics_provider_youtube)
                                                    }

                                                    LyricsProvider.SPOTIFY -> {
                                                        stringResource(Res.string.spotify_lyrics_provider)
                                                    }

                                                    LyricsProvider.NETEASE -> {
                                                        stringResource(Res.string.netease_lyrics)
                                                    }

                                                    LyricsProvider.OFFLINE -> {
                                                        stringResource(Res.string.offline_mode)
                                                    }

                                                    LyricsProvider.BETTER_LYRICS -> {
                                                        stringResource(Res.string.lyrics_provider_betterlyrics)
                                                    }

                                                    else -> {
                                                        ""
                                                    }
                                                },
                                            style = typo().bodySmall,
                                            textAlign = TextAlign.End,
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        // 艺人卡按源取数:网易歌来自 neteaseSongData(头像/粉丝数),YT 歌来自 songInfoData
                        val neteaseMeta = state.screenData.neteaseSongData
                        // 播客节目无艺人数据(详情卡端点对 mainSong 只回部分字段,卡会空壳)——不展示
                        AnimatedVisibility(visible = (state.screenData.songInfoData != null || neteaseMeta != null) && !state.isPodcastSong && !state.cloudLyricsBlocked) {
                            ElevatedCard(
                                onClick = {
                                    actions.onNavigateToArtist()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors =
                                    CardDefaults.elevatedCardColors().copy(
                                        containerColor = Color(0xFF212121),
                                    ),
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Artwork occupies the top of the card; only the section
                                    // label sits on top of it. Name and subscriber count moved
                                    // below onto the solid card surface so they stay readable
                                    // regardless of how bright the artist photo is.
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(250.dp),
                                    ) {
                                        val thumb =
                                            neteaseMeta?.artistAvatar
                                                ?: state.screenData.songInfoData?.authorThumbnail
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
                                            // No explicit clip: the ElevatedCard already clips to
                                            // its 8.dp shape, so only the card's top corners round
                                            // and the image meets the panel below flush.
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        // Scrim behind the label: artist photos are often bright
                                        // at the top, which swallowed the white text.
                                        Box(
                                            modifier =
                                                Modifier
                                                    .matchParentSize()
                                                    .background(
                                                        smoothScrimBrush(
                                                            from = Color.Black.copy(alpha = 0.6f),
                                                            to = Color.Black.copy(alpha = 0f),
                                                            endFraction = 0.4f,
                                                        ),
                                                    ),
                                        )
                                        Text(
                                            text = stringResource(Res.string.artists),
                                            style = typo().labelMedium,
                                            color = Color.White,
                                            modifier =
                                                Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(15.dp),
                                        )
                                    }
                                    Column(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 15.dp, vertical = 12.dp),
                                    ) {
                                        Text(
                                            text = neteaseMeta?.artistName ?: state.screenData.songInfoData?.author ?: "",
                                            style = typo().titleMedium,
                                            color = Color.White,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text =
                                                neteaseMeta?.artistFans?.let {
                                                    stringResource(Res.string.fans_count, formatCompactCount(it))
                                                } ?: state.screenData.songInfoData?.subscribers ?: "",
                                            style = typo().bodySmall,
                                            color = Color.White.copy(alpha = 0.7f),
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        // 说明卡同艺人卡:播客节目端点字段全空/零值,展示只会剩空壳——不展示
                        AnimatedVisibility(visible = (state.screenData.songInfoData != null || neteaseMeta != null || state.screenData.neteaseMvData != null) && !state.isPodcastSong && !state.cloudLyricsBlocked) {
                            ElevatedCard(
                                onClick = {},
                                shape = RoundedCornerShape(8.dp),
                                colors =
                                    CardDefaults.elevatedCardColors().copy(
                                        containerColor = state.startColor.value,
                                    ),
                            ) {
                                Column(
                                    Modifier
                                        .padding(15.dp)
                                        .fillMaxWidth(),
                                ) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    if (state.screenData.neteaseMvData != null) {
                                        NeteaseMvDescription(state.screenData.neteaseMvData!!, neteaseMeta?.artistBriefDesc)
                                    } else if (neteaseMeta != null) {
                                        // 网易版说明卡三层:发行信息(日期·曲目数·唱片公司) →
                                        // 数据行(红心总数;评论入口已上移到底部行中间,评论数在评论弹窗标题) → 简介(艺人优先,专辑兜底)
                                        val releaseInfo =
                                            listOfNotNull(
                                                neteaseMeta.albumPublishDate?.let { stringResource(Res.string.published_at, it) },
                                                neteaseMeta.albumTrackCount?.let {
                                                    stringResource(Res.string.track_count_short, it.toString())
                                                },
                                                neteaseMeta.albumCompany,
                                            ).joinToString(" · ")
                                        if (releaseInfo.isNotEmpty()) {
                                            Text(
                                                text = releaseInfo,
                                                style = typo().labelSmall,
                                                color = Color.White,
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                        }
                                        neteaseMeta.likeCount?.let { likeCount ->
                                            Text(
                                                text = stringResource(Res.string.likes_count, formatCompactCount(likeCount)),
                                                style = typo().labelMedium,
                                                color = Color.White,
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                        }
                                        val bio =
                                            neteaseMeta.artistBriefDesc
                                                ?: neteaseMeta.albumDescription
                                        if (!bio.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            // 与 YT 分支同款:简介块前带"描述"标签行
                                            Text(
                                                text = stringResource(Res.string.description),
                                                style = typo().labelSmall,
                                                color = Color.White,
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            DescriptionView(
                                                text = bio,
                                                onTimeClicked = { },
                                                onURLClicked = { url ->
                                                    uriHandler.openUri(url)
                                                },
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = stringResource(Res.string.published_at, state.screenData.songInfoData?.uploadDate ?: ""),
                                            style = typo().labelSmall,
                                            color = Color.White,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text =
                                                stringResource(
                                                    Res.string.view_count,
                                                    formatCompactCount(state.screenData.songInfoData?.viewCount ?: 0),
                                                ),
                                            style = typo().labelMedium,
                                            color = Color.White,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text =
                                                stringResource(
                                                    Res.string.like_and_dislike,
                                                    formatCompactCount(state.screenData.songInfoData?.like ?: 0),
                                                    formatCompactCount(state.screenData.songInfoData?.dislike ?: 0),
                                                ),
                                            style = typo().bodyMedium,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = stringResource(Res.string.description),
                                            style = typo().labelSmall,
                                            color = Color.White,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        // (perf) 点击才需要时长:只收 total(每歌一变),不收 50ms 流。
                                        val infoTotalMs by state.timelineFlow.collectTotalMs()
                                        DescriptionView(
                                            text = state.screenData.songInfoData?.description ?: "",
                                            onTimeClicked = { raw ->
                                                val timestamp = parseTimestampToMilliseconds(raw)
                                                if (timestamp != 0.0 && infoTotalMs > 0L && timestamp < infoTotalMs) {
                                                    actions.onUIEvent(
                                                        UIEvent.UpdateProgress(
                                                            ((timestamp * 100) / infoTotalMs).toFloat(),
                                                        ),
                                                    )
                                                }
                                            },
                                            onURLClicked = { url ->
                                                uriHandler.openUri(
                                                    url,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Spacer(
                            modifier =
                                Modifier.height(
                                    with(localDensity) { WindowInsets.systemBars.getBottom(localDensity).toDp() },
                                ),
                        )
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = state.shouldShowToolbar && state.isExpanded,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
        ) {
            ElevatedCard(
                elevation = CardDefaults.elevatedCardElevation(10.dp),
                shape = RectangleShape,
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor =
                            state.startColor.value
                                .copy(
                                    red = state.startColor.value.red - 0.05f,
                                    green = state.startColor.value.green - 0.05f,
                                    blue = state.startColor.value.blue - 0.05f,
                                ),
                    ),
                modifier =
                    Modifier
                        .clipToBounds()
                        .wrapContentHeight()
                        .fillMaxWidth(),
            ) {
                Box(
                    modifier =
                        Modifier.padding(
                            top = with(localDensity) { WindowInsets.statusBars.getTop(localDensity).toDp() },
                        ),
                ) {
                    // (perf) The 50 ms flow is collected only while this collapsed toolbar exists,
                    // so its ticks recompose this row and never the page behind it.
                    val timeline by state.timelineFlow.collectAsStateWithLifecycle()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .padding(
                                    vertical = 8.dp,
                                    horizontal = 15.dp,
                                ).fillMaxWidth(),
                    ) {
                        Spacer(modifier = Modifier.size(8.dp))
                        Box(modifier = Modifier.weight(1F)) {
                            Column(
                                Modifier
                                    .wrapContentHeight(),
                            ) {
                                Text(
                                    text = state.displayTitle,
                                    // lineHeight 钉死防中英文行高差(见 NowPlayingTrackInfoRow 注释)。
                                    style = typo().bodyMedium.copy(lineHeight = 20.sp),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .wrapContentHeight(
                                                align = Alignment.CenterVertically,
                                            ).titleMarquee(
                                                iterations = Int.MAX_VALUE,
                                                animationMode = MarqueeAnimationMode.Immediately,
                                            ).focusable(),
                                )
                                val artistRowState = rememberLazyListState()
                                LazyRow(
                                    modifier = Modifier.mouseDragScroll(artistRowState),
                                    state = artistRowState,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    item {
                                        AnimatedVisibility(
                                            visible = state.displayIsExplicit,
                                            enter = fadeIn(tween(220)) + expandVertically(tween(220)),
                                            exit = fadeOut(tween(160)) + shrinkVertically(tween(160)),
                                        ) {
                                            ExplicitBadge(
                                                modifier =
                                                    Modifier
                                                        .size(20.dp)
                                                        .padding(end = 4.dp)
                                                        .weight(1f),
                                            )
                                        }
                                    }
                                    item(
                                        key = state.displayArtistName,
                                    ) {
                                        Text(
                                            text = state.displayArtistName,
                                            style = typo().bodySmall.copy(lineHeight = 16.sp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .wrapContentHeight(
                                                        align = Alignment.CenterVertically,
                                                    ).titleMarquee(
                                                        iterations = Int.MAX_VALUE,
                                                        animationMode = MarqueeAnimationMode.Immediately,
                                                    ).focusable(),
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(15.dp))
                        HeartCheckBox(
                            checked = state.controllerState.isLiked,
                            size = 30,
                            enabled = state.likeEnabled,
                            modifier = Modifier.alpha(if (state.likeEnabled) 1f else 0.38f),
                        ) {
                            actions.onUIEvent(UIEvent.ToggleLike)
                        }
                        Spacer(modifier = Modifier.width(15.dp))
                        Crossfade(targetState = timeline.loading, label = "") {
                            if (it) {
                                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.LightGray,
                                        strokeWidth = 3.dp,
                                    )
                                }
                            } else {
                                PlayPauseButton(isPlaying = state.controllerState.isPlaying, modifier = Modifier.size(48.dp)) {
                                    actions.onUIEvent(UIEvent.PlayPause)
                                }
                            }
                        }
                    }
                    Box(
                        modifier =
                            Modifier
                                .wrapContentSize(Alignment.Center)
                                .align(Alignment.BottomCenter),
                    ) {
                        LinearProgressIndicator(
                            progress = { timeline.current.toFloat() / timeline.total },
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(
                                        color = Color.Transparent,
                                        shape = RoundedCornerShape(4.dp),
                                    ),
                            color = Color.White,
                            trackColor = Color.Gray.copy(alpha = 0.4f),
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {},
                        )
                    }
                }
            }
        }
    }

    state.screenData.lyricsData?.let { lyricsData ->
        if (showShareLyricsSheet) {
            ShareLyricsSheet(
                lines = lyricsData.toShareLyricsLines(),
                songTitle = state.displayTitle,
                artistName = state.displayArtistName,
                artwork = state.screenData.bitmap,
                seedColor = state.startColor.value,
                initialLineIndex = state.currentLyricLineIndex,
                onDismiss = { showShareLyricsSheet = false },
            )
        }
    }

    if (showOutputSheet) {
        AudioOutputSheetHost(
            castState = state.castState,
            onDismiss = { showOutputSheet = false },
        )
    }
}

// The focused info layout (controls visible) and the canvas-unfocused overlay rendered this
// exact metadata row twice — thumbnail-when-canvas, title, explicit badge + artists,
// YouTube like button, favourite heart. Extracted once; both call sites pass the same holders.
// The fullscreen lyrics landscape layout reuses it too, with the thumbnail off: that layout
// already shows the artwork at full size right above the row.
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun NowPlayingTrackInfoRow(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    showCanvasThumbnail: Boolean = true,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // canvas 缩略图 55dp 高于文字行:出现/消失会改行高,默认 spring 过冲会把下方
        // 布局弹一下,与标题区同一类病,换成无过冲 tween。
        AnimatedVisibility(
            visible = showCanvasThumbnail && state.screenData.canvasData != null,
            enter = fadeIn(tween(220)) + expandVertically(tween(220)),
            exit = fadeOut(tween(160)) + shrinkVertically(tween(160)),
        ) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(state.screenData.thumbnailURL)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .diskCacheKey(state.screenData.thumbnailURL + "BIGGER")
                        .crossfade(true)
                        .build(),
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier =
                    Modifier
                        .heightIn(0.dp, 55.dp)
                        .width(55.dp)
                        .padding(end = 10.dp)
                        .clip(
                            ArtworkShape,
                        ).align(Alignment.CenterVertically),
            )
        }

        Column(Modifier.weight(1f)) {
            // 切歌文字过渡:旧结构是裸 Text 硬切 + marquee 重置,和封面 crossfade 不同
            // 步,读作"闪一下"。标题在固定槽位内上滑淡入淡出。
            AnimatedContent(
                targetState = state.displayTitle,
                transitionSpec = {
                    // 默认 SizeTransform 是 spring:中英文歌名 1px 的测量行高差会被放大成
                    // 5-6px 过冲,把进度条以下的整页内容推得上下弹跳。跟 fade 同步的
                    // tween 让尺寸平滑走完,不做反向修正。
                    (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }) togetherWith
                        (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 3 }) using
                        SizeTransform(sizeAnimationSpec = { _, _ -> tween(220) })
                },
                // lineHeight alone does not fix Text's measured height when Android switches
                // between Poppins and a CJK fallback. Keep the parent slot independent of text.
                modifier = Modifier.height(with(LocalDensity.current) { 27.sp.toDp() }),
                label = "nowPlayingTitle",
            ) { title ->
                // marquee 不放进 AnimatedContent 内容里:Immediately 模式在过渡期旧/新两份
                // 内容同时组合会互相抢焦点/重启滚动,实测直接把标题渲染成空白。
                // Keep a consistent line box inside the fixed title slot. Android may still
                // report different Text bounds for Poppins and the CJK fallback.
                Text(
                    text = title,
                    style = typo().titleMedium.copy(lineHeight = 27.sp),
                    maxLines = 1,
                    color = Color.White,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically),
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            val artistRowState = rememberLazyListState()
            LazyRow(
                modifier = Modifier.fillMaxWidth().mouseDragScroll(artistRowState),
                state = artistRowState,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item(state.displayIsExplicit) {
                    AnimatedVisibility(
                        visible = state.displayIsExplicit,
                        enter = fadeIn(tween(220)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(160)) + shrinkVertically(tween(160)),
                    ) {
                        ExplicitBadge(
                            modifier =
                                Modifier
                                    .size(20.dp)
                                    .padding(end = 4.dp)
                                    .weight(1f),
                        )
                    }
                }
                item(state.displayArtistName) {
                    AnimatedContent(
                        targetState = state.displayArtistName,
                        transitionSpec = {
                            // 同标题:尺寸跟随 tween,不吃默认 spring 过冲(艺人名中英文行高差同理)。
                            (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }) togetherWith
                                (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 3 }) using
                                SizeTransform(sizeAnimationSpec = { _, _ -> tween(220) })
                        },
                        modifier = Modifier.height(with(LocalDensity.current) { 20.sp.toDp() }),
                        label = "nowPlayingArtist",
                    ) { artist ->
                        // marquee 同样不进 AnimatedContent(见上方标题注释),超长用省略号。
                        // lineHeight 保持字行一致,外层固定槽位隔离字体回退的测量差异。
                        Text(
                            text = artist,
                            style = typo().bodyMedium.copy(lineHeight = 20.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(align = Alignment.CenterVertically)
                                    .clickable {
                                        actions.onNavigateToArtist()
                                    },
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.size(12.dp))
        // 歌曲/节目互动区:红心在左、网易评论在右；节目红心由播放 VM 走资源赞。
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 红心=云端账号喜欢态;未登录源置灰,点击提示登录
            run {
                Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    HeartCheckBox(
                        checked = state.controllerState.isLiked,
                        size = 32,
                        enabled = state.likeEnabled,
                        modifier = Modifier.alpha(if (state.likeEnabled) 1f else 0.38f),
                    ) {
                        actions.onUIEvent(UIEvent.ToggleLike)
                    }
                }
            }
            // 评论入口双源统一(2026-10-27):网易歌→NeteaseCommentsSheet(M7),
            // YT 歌→上游 InnerTube CommentsBottomSheet;云盘置灰仅网易分支
            run {
                IconButton(
                    modifier = Modifier.size(36.dp).alpha(if (state.isNeteaseSong && state.isCloudDiskQueue && !state.cloudFullyMounted) 0.4f else 1f).clip(CircleShape),
                    onClick = {
                        if (state.isNeteaseSong) actions.onShowNeteaseComments() else actions.onShowComments()
                    },
                ) {
                    Icon(
                        imageVector = SimpIcons.Comment,
                        tint = Color.White,
                        contentDescription = stringResource(Res.string.comments),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

// Seek bar, time row and transport — the playback half of the info layout, shared with the
// fullscreen lyrics landscape layout. Emits straight into the caller's Column rather than wrapping
// itself in one: isElementVisible (passed in through [sliderModifier]) compares the slider against
// its PARENT layout, so a wrapper here would silently change what it compares against.
@Composable
internal fun ColumnScope.SpotifyPlaybackControls(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    sliderModifier: Modifier = Modifier,
) {
    // (perf) 高频层:50ms 的进度流只进这根滑条与时间行,壳层与其余控件不再逐帧重建。
    val timeline by state.timelineFlow.collectAsStateWithLifecycle()
    var scrubValue by remember { mutableFloatStateOf(0f) }
    var isScrubbing by remember { mutableStateOf(false) }
    // Real Slider
    Box(
        Modifier
            .padding(
                top = 15.dp,
            ).padding(horizontal = 20.dp)
            .then(sliderModifier),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(timeline.loading) {
                if (it) {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                        LinearProgressIndicator(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .padding(
                                        horizontal = 3.dp,
                                    ).clip(
                                        RoundedCornerShape(8.dp),
                                    ),
                            color = Color.Gray,
                            trackColor = Color.DarkGray,
                            strokeCap = StrokeCap.Round,
                        )
                    }
                } else {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                        LinearProgressIndicator(
                            progress = { timeline.bufferedPercent.toFloat() / 100 },
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .padding(
                                        horizontal = 3.dp,
                                    ).clip(
                                        RoundedCornerShape(8.dp),
                                    ),
                            color = Color.Gray,
                            trackColor =
                                Color.Gray.copy(
                                    alpha = 0.6f,
                                ),
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {},
                        )
                    }
                }
            }
        }
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            ValueSlider(
                // material3 1.5.0-alpha25 keeps a
                // binary-compatibility overload of Slider that
                // accepts valueRange and then forwards without
                // it, so the slider silently runs on the
                // default 0f..1f and anything larger is clamped
                // to a full track. Hand it a fraction instead;
                // sliderValue stays on the 0..100 scale that
                // UIEvent.UpdateProgress and the time labels
                // are built around.
                value =
                    if (isScrubbing) {
                        scrubValue / 100f
                    } else if (timeline.total > 0L) {
                        timeline.current.toFloat() / timeline.total
                    } else {
                        0f
                    },
                onValueChangeFinished = {
                    actions.onUIEvent(UIEvent.UpdateProgress(scrubValue))
                    isScrubbing = false
                },
                onValueChange = {
                    isScrubbing = true
                    scrubValue = it * 100f
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp)
                        .align(
                            Alignment.TopCenter,
                        ),
                track = { sliderState ->
                    SliderDefaults.Track(
                        modifier =
                            Modifier
                                .height(5.dp),
                        enabled = true,
                        sliderState = sliderState,
                        colors =
                            SliderDefaults.colors().copy(
                                thumbColor = state.sliderTrackColor,
                                activeTrackColor = state.sliderTrackColor,
                                inactiveTrackColor = Color.Transparent,
                            ),
                        thumbTrackGapSize = 0.dp,
                        drawTick = { _, _ -> },
                        drawStopIndicator = null,
                    )
                },
                thumb = {
                    SliderDefaults.Thumb(
                        modifier =
                            Modifier
                                .height(18.dp)
                                .width(8.dp)
                                .padding(
                                    vertical = 4.dp,
                                ),
                        thumbSize = DpSize(8.dp, 8.dp),
                        interactionSource =
                            remember {
                                MutableInteractionSource()
                            },
                        colors =
                            SliderDefaults.colors().copy(
                                thumbColor = state.sliderTrackColor,
                                activeTrackColor = state.sliderTrackColor,
                                inactiveTrackColor = Color.Transparent,
                            ),
                        enabled = true,
                    )
                },
            )
        }
    }
    // Time Layout
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Text(
            text =
                timeline.elapsedLabel(
                    if (isScrubbing) scrubValue / 100f
                    else if (timeline.total > 0L) timeline.current.toFloat() / timeline.total else 0f,
                ),
            style = typo().bodyMedium,
            color = state.secondaryTextColor(),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Left,
        )
        // Sweep head for the "Crossfading" shimmer, 0..1. Runs
        // unconditionally: behind the crossfade check it would
        // restart from zero each time the label appears (same
        // rationale as MiniPlayer's crossfadeSweep).
        val sweepTransition = rememberInfiniteTransition(label = "nowPlayingCrossfadeSweep")
        val crossfadeSweep by sweepTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(3200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "nowPlayingSweepHead",
        )
        AnimatedVisibility(
            enter = fadeIn(),
            exit = fadeOut(),
            visible = timeline.isCrossfading,
        ) {
            // Same effect as the desktop MiniPlayer label: a
            // highlight sweeping through the glyphs via a text
            // brush — no overlay, no clipping.
            val shimmerSpan = 140f
            val shimmerHead = crossfadeSweep * (shimmerSpan * 3f) - shimmerSpan
            val labelColor = typo().bodyMedium.color
            Text(
                text = stringResource(Res.string.crossfading),
                style =
                    typo().bodyMedium.copy(
                        brush =
                            Brush.horizontalGradient(
                                0f to labelColor.copy(alpha = 0.45f),
                                // The sweep head is PURE white, not the resting label colour — the label
                                // colour is an adaptive grey, and a grey gleam reads as no gleam at all.
                                0.5f to Color.White,
                                1f to labelColor.copy(alpha = 0.45f),
                                startX = shimmerHead,
                                endX = shimmerHead + shimmerSpan,
                                tileMode = TileMode.Clamp,
                            ),
                    ),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = timeline.lengthLabel(),
            style = typo().bodyMedium,
            color = state.secondaryTextColor(),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Right,
        )
    }

    Spacer(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(5.dp),
    )
    // Control Button Layout
    PlayerControlLayout(
        state.controllerState,
    ) {
        actions.onUIEvent(it)
    }
}

// 邻页渐变层在翻成当前页时的淡出时长:盖住壳层 startColor snap/动画追上来的 1-3 帧
// (硬跳过会露出还停在上一首歌颜色的壳层渐变,即滑停瞬间"背景闪旧色")。
