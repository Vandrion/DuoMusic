package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.materialkolor.PaletteStyle
import com.materialkolor.ktx.themeColorOrNull
import com.materialkolor.rememberDynamicColorScheme
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.Platform
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.simpmusic.expect.ui.toReadableBitmap
import com.maxrave.simpmusic.extension.elapsedLabel
import com.maxrave.simpmusic.extension.formatDuration
import com.maxrave.simpmusic.extension.lengthLabel
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.extension.isElementVisible
import com.maxrave.simpmusic.extension.smoothScrimBrush
import com.maxrave.simpmusic.extension.titleMarquee
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.LyricText
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.component.heartBurst
import com.maxrave.simpmusic.ui.component.rememberHeartBurstState
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.AddCircleOutline
import com.maxrave.simpmusic.ui.icon.CheckCircle
import com.maxrave.simpmusic.ui.icon.Comment
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Headphones
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Repeat
import com.maxrave.simpmusic.ui.icon.RepeatOne
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.screen.player.content.applemusic.AudioOutputSheetHost
import com.maxrave.simpmusic.ui.screen.player.content.expressive.ExpressiveTransportRow
import com.maxrave.simpmusic.ui.screen.player.content.expressive.WavySeekBar
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.theme.seed
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.radio_mix_upper
import simpmusic.composeapp.generated.resources.audio_output
import simpmusic.composeapp.generated.resources.crossfading
import simpmusic.composeapp.generated.resources.now_playing_upper

/**
 * The Material 3 Expressive ("Tonal pills") Now Playing style.
 *
 * A full dark tonal scheme is derived from the artwork palette (materialKolor Vibrant) and
 * everything renders through Material color roles — no black gradient, no hardcoded whites
 * on semantic surfaces. Layout skeleton (scroll, artwork pager sync, vertical rhythm,
 * below-the-fold cards, sticky toolbar) mirrors [NowPlayingContentSpotify] one-to-one so
 * both styles behave identically; only the presentation differs.
 *
 * Apple Music's animated artwork plays the Apple Music style's way instead (see
 * [AppleMusicAnimatedArtworkPage]), under controls that never hide.
 *
 * Canvas mode behaves exactly like Classic: when a Spotify canvas exists the page goes flat
 * black, the canvas plays fullscreen as the bottom layer of the current pager page and the
 * artwork card hides while keeping its layout slot. The info block fades with
 * [NowPlayingContentState.controlLayoutAlpha], a tap on the page toggles it via
 * [NowPlayingContentActions.onToggleControls], and while hidden
 * ([NowPlayingContentState.showControlLayout] false) the Classic "unfocused" metadata
 * overlay renders over the info area. The shell owns the auto-hide state machine.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingContentM3Expressive(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    NowPlayingExpressiveTheme(state = state) {
        NowPlayingM3ExpressiveLayout(state = state, actions = actions)
    }
}

/**
 * This style's colour system, shared with the fullscreen lyrics landscape layout, which renders
 * this style's track row and playback controls and must colour them the same way.
 */
@Composable
internal fun NowPlayingExpressiveTheme(
    state: NowPlayingContentState,
    content: @Composable () -> Unit,
) {
    // === 1. Color system: full dark scheme derived from the artwork ===
    // Seeded the way Material You seeds from a wallpaper: quantize the artwork and score the colours
    // by population and chroma. Not from the shell's palette colour: that is the cover's DARK
    // swatch, chosen for Classic's gradient, and on a light cover it is often a near-grey line whose
    // stray hue the Vibrant style below blows up into a colour the cover does not have (a pink
    // sleeve came out green). The app seed stands in until it resolves, and for a colourless cover.
    val artwork = state.screenData.bitmap
    // Fork(2026-11-16"打开动画突兀"):seed 按曲 id 缓存。sheet 内容每次打开都重建,原实现每开
    // 必从 app seed 起步、等 bitmap 回来再异步采样,整页配色 800ms tween 漂移,且下面的
    // rememberDynamicColorScheme 随动画逐帧重建整套色调色板——与 sheet 上滑动画抢帧=掉帧+颜色
    // 漂移,SoundCloud 大面积平色 surface 上尤其显眼。缓存命中(重开同一首:mediaItem 在播,
    // 曲 id 第一帧就可得,不用等 bitmap 回来)则第一帧配色直接就位:零漂移、零重建、零采样。
    // 采样出的 seed 持在上一个组合存活的状态里:切歌采样期间保持旧 seed,动画从旧 seed 滑向
    // 新 seed,不再中途塌回 app seed。缓存只存色值不持 bitmap;上量整表清掉防无限增长。
    val frameHitSeed = state.videoId?.let { expressiveSeedCache[it] }
    var snapPending by remember { mutableStateOf(frameHitSeed != null) }
    var heldSeed by remember { mutableStateOf(frameHitSeed) }
    val artworkSeed by produceState<Color?>(initialValue = frameHitSeed, artwork) {
        if (frameHitSeed != null) return@produceState
        value =
            artwork?.let { image ->
                withContext(Dispatchers.Default) {
                    runCatching { image.toReadableBitmap(SEED_SAMPLE_PX, SEED_SAMPLE_PX).themeColorOrNull() }.getOrNull()
                }
            }
        // 落缓存:bitmap 与 videoId 同帧喂入(key 重启时闭包是最新组合的,两者成对),归到当曲名下。
        state.videoId?.let { trackId ->
            if (expressiveSeedCache.size > SEED_CACHE_MAX_ENTRIES) expressiveSeedCache.clear()
            expressiveSeedCache[trackId] = value
        }
    }
    LaunchedEffect(artworkSeed) { artworkSeed?.let { heldSeed = it } }
    val seedColor = heldSeed ?: seed
    // Track changes must GLIDE between palettes: the shell's startColor spring is quick, and a
    // whole tonal scheme snapping at once reads as a flash. 800ms matches the palette crossfade
    // feel of the other immersive screens. A reopen of the same track snaps instead (snap spec
    // while the frame-1 cache hit flag stands, cleared as soon as it has fired): its seed was
    // there from the first frame, so there is nothing to glide from.
    val animatedSeedColor by animateColorAsState(
        targetValue = seedColor,
        animationSpec = if (snapPending) snap() else tween(durationMillis = 800),
        label = "m3eSeedColor",
    )
    LaunchedEffect(animatedSeedColor) {
        if (snapPending && animatedSeedColor == seedColor) snapPending = false
    }
    val derivedScheme =
        rememberDynamicColorScheme(
            seedColor = animatedSeedColor,
            isDark = true,
            isAmoled = false,
            style = PaletteStyle.Vibrant,
        )
    MaterialExpressiveTheme(colorScheme = derivedScheme) {
        content()
    }
}

// The artwork is scored at this size: the seed depends on which colours cover the sleeve and how
// strongly, which a full-resolution read would only make slower to find.
private const val SEED_SAMPLE_PX = 112

// Expressive scheme(SoundCloud/M3E 共用)的封面 seed 缓存:曲 id → 采样色(可为 null=采样失败,
// 也缓存住防每开重采)。见 NowPlayingExpressiveTheme 注释。
private val expressiveSeedCache = HashMap<String, Color?>()

private const val SEED_CACHE_MAX_ENTRIES = 128

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NowPlayingM3ExpressiveLayout(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val screenInfo = getScreenSizeInfo()
    val localDensity = LocalDensity.current
    val colorScheme = MaterialTheme.colorScheme

    val isRepeatOne = state.controllerState.repeatState is RepeatState.One
    var showOutputSheet by rememberSaveable { mutableStateOf(false) }

    // Canvas mode fades the info block in and out. The shell's shared 500ms linear alpha exposes
    // a long half-blended phase in which container-backed buttons pick up the bright canvas
    // behind them and read lighter than the header's (which never fades, like Classic) — the
    // "top bar buttons are darker" report. Fading IN fast makes that frame effectively
    // invisible; fading OUT keeps Classic's relaxed 500ms feel. Steady states are untouched.
    val m3eControlsAlpha by animateFloatAsState(
        targetValue = if (state.showControlLayout) 1f else 0f,
        animationSpec =
            tween(
                durationMillis = if (state.showControlLayout) 180 else 500,
                easing = LinearEasing,
            ),
        label = "m3eControlsAlpha",
    )

    // === 2. Vertical rhythm — identical mechanism to NowPlayingContentSpotify ===
    // The pre-fold section fills exactly one screen: measured header/artwork/info heights,
    // and the artwork sits between two equal gaps of `middleLayoutPaddingDp`.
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
        // Unlike Classic, the M3E artwork frame CHANGES height (square ↔ the video's shape while
        // a video plays), so the fold math must re-run when the measured middle height moves too —
        // without this key the gap keeps the previous track's numbers and the layout drifts.
        middleLayoutHeightDp,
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

    // Video overlay controls (fullscreen / ±5s / subtitles) auto-hide after 3s.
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
                // Tonal design: the page is a plain surface — the artwork card carries the
                // color. While a canvas is active (showHideMiddleLayout is false exactly
                // then) the page goes flat black instead, exactly like Classic.
                .background(if (state.showHideMiddleLayout) colorScheme.surface else Color.Black),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // === 4. Artwork pager — same state/sync as Classic, card presentation ===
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
                    ExpressiveArtworkCardPage(
                        state = state,
                        actions = actions,
                        page = page,
                        topAppBarHeightDp = topAppBarHeightDp,
                        middleLayoutPaddingDp = middleLayoutPaddingDp,
                        showHideFullscreenOverlay = showHideFullscreenOverlay,
                        onToggleFullscreenOverlay = {
                            showHideFullscreenOverlay = !showHideFullscreenOverlay
                        },
                    )
                }

                // === 3. Header row ===
                Row(
                    verticalAlignment = Alignment.CenterVertically,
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
                            ).padding(top = 8.dp, start = 20.dp, end = 20.dp),
                ) {
                    IconButton(
                        onClick = { actions.onDismiss() },
                        shape = CircleShape,
                        colors =
                            IconButtonDefaults.iconButtonColors(
                                containerColor = colorScheme.surfaceContainerHigh,
                                contentColor = colorScheme.onSurface,
                            ),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(
                            imageVector = state.dismissIcon,
                            contentDescription = "",
                        )
                    }
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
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
                    IconButton(
                        onClick = { actions.onShowMoreSheet() },
                        shape = RoundedCornerShape(14.dp),
                        colors =
                            IconButtonDefaults.iconButtonColors(
                                containerColor = colorScheme.surfaceContainerHigh,
                                contentColor = colorScheme.onSurface,
                            ),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(
                            imageVector = SimpIcons.MoreVert,
                            contentDescription = "",
                        )
                    }
                }

                Column {
                    Spacer(
                        modifier =
                            Modifier.height(
                                topAppBarHeightDp.dp,
                            ),
                    )
                    Column(
                        Modifier
                            .fillMaxWidth(),
                    ) {
                        Spacer(
                            modifier =
                                Modifier
                                    .animateContentSize()
                                    .height(
                                        middleLayoutPaddingDp.dp,
                                    ).fillMaxWidth(),
                        )

                        // The artwork card is rendered by the pager above; reserve the same
                        // vertical space so the info layout keeps its Y position. Spacer has
                        // no pointer input so artwork swipes fall through. Its ratio MUST match
                        // the card's slot (the video's shape capped at square while a video
                        // plays, else square) or the fold math drifts from what the pager
                        // actually draws — hence the one shared expressiveCardSlotRatio().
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
                                    }.aspectRatio(state.expressiveCardSlotRatio()),
                        )

                        // === 5. Inline current-lyric line, centered in the lower gap ===
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier =
                                Modifier
                                    .animateContentSize()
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
                            val currentLyricLineText =
                                if (!hasSyncedLyrics ||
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
                                label = "inlineLyricLineExpressive",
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

                        // === 6. Info block ===
                        Box {
                            Column(
                                Modifier
                                    .alpha(m3eControlsAlpha)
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
                                ExpressiveTrackInfoRow(state = state, actions = actions)
                                if (getPlatform() == Platform.Android) {
                                    ExpressivePlaybackControls(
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
                                Spacer(Modifier.height(12.dp))
                                ExpressiveConnectedGroup(
                                    state = state,
                                    actions = actions,
                                    onOpenOutput = { showOutputSheet = true },
                                )
                            }
                            // Canvas-unfocused overlay — Classic verbatim: covers the info
                            // area, a tap re-shows the controls, and the metadata row (plus
                            // the current lyric line) sits over a black-fading scrim.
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
                                    // Gradient backdrop — transparent at top so the canvas
                                    // shows through, fading to dark under the metadata row.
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
                                            // Canvas subtitle — lyric line above the metadata
                                            // row. White/yellow kept from Classic: the backdrop
                                            // is black in both styles.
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
                                        ExpressiveTrackInfoRow(state = state, actions = actions)
                                    }
                                }
                            }
                        }
                    }
                    // === 7. Below the fold ===
                    ExpressiveBelowTheFold(state = state, actions = actions)
                }
            }
        }
        // === 8. Collapsed sticky toolbar ===
        ExpressiveCollapsedToolbar(state = state, actions = actions)
    }

    if (showOutputSheet) {
        AudioOutputSheetHost(
            castState = state.castState,
            onDismiss = { showOutputSheet = false },
        )
    }
}

/**
 * Title + artist + the two 48dp tonal circles (YouTube liked, favourite heart).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ExpressiveTrackInfoRow(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    showCanvasThumbnail: Boolean = true,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // While a canvas hides the big artwork, a small thumbnail joins the row — Classic
        // verbatim (its shared NowPlayingTrackInfoRow does exactly this). Switched off by the
        // fullscreen lyrics landscape layout, which shows the full artwork right above the row.
        // 55dp 高于文字行,出现/消失会改行高:显式 tween 防默认 spring 过冲推挤下方布局。
        AnimatedVisibility(
            visible = showCanvasThumbnail && state.screenData.fullscreenCanvas() != null,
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
            // 切歌文字过渡(与 Classic 同款):裸 Text 硬切 + marquee 重置读作"闪一下"。
            AnimatedContent(
                targetState = state.displayTitle,
                transitionSpec = {
                    // 默认 SizeTransform 是 spring:中英文歌名 1px 的测量行高差会被放大成
                    // 5-6px 过冲,整页下方内容跟着弹跳。tween 与 fade 同步,无反向修正。
                    (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }) togetherWith
                        (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 3 }) using
                        SizeTransform(sizeAnimationSpec = { _, _ -> tween(220) })
                },
                modifier = Modifier.height(with(LocalDensity.current) { 27.sp.toDp() }),
                label = "expressiveTitle",
            ) { title ->
                // marquee 不放进 AnimatedContent 内容里(Immediately 模式在过渡期旧/新两份
                // 内容同时组合会互相抢焦点/重启滚动,实测直接把文本渲染成空白),超长省略号。
                // 固定槽位隔离中英文 Text 测量差异,lineHeight 保持字行一致。
                Text(
                    text = title,
                    style = typo().titleMedium.copy(lineHeight = 27.sp),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically),
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedVisibility(
                    visible = state.displayIsExplicit,
                    enter = fadeIn(tween(220)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(160)) + shrinkVertically(tween(160)),
                ) {
                    ExplicitBadge(
                        modifier =
                            Modifier
                                .size(20.dp)
                                .padding(end = 4.dp),
                    )
                }
                AnimatedContent(
                    targetState = state.displayArtistName,
                    transitionSpec = {
                        // 同标题:尺寸跟随 tween,不吃默认 spring 过冲。
                        (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }) togetherWith
                            (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 3 }) using
                            SizeTransform(sizeAnimationSpec = { _, _ -> tween(220) })
                    },
                    modifier = Modifier.weight(1f).height(with(LocalDensity.current) { 20.sp.toDp() }),
                    label = "expressiveArtist",
                ) { artist ->
                    // marquee 同上,超长省略号。
                    // 固定槽位隔离艺人名的字体回退测量差异。
                    // color=secondaryTextColor:动画封面上行文本转白(上游 animated artwork 配套)
                    Text(
                        text = artist,
                        style = typo().bodyMedium.copy(lineHeight = 20.sp),
                        color = state.secondaryTextColor(),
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
        Spacer(modifier = Modifier.size(8.dp))
        // 播客节目由 SharedViewModel 分流到 A_DJ_1_ 资源赞。
        run {
        val likeBurst = rememberHeartBurstState()
        Box(modifier = Modifier.size(48.dp).heartBurst(likeBurst).alpha(if (state.likeEnabled) 1f else 0.38f)) {
            FilledIconToggleButton(
                checked = state.controllerState.isLiked,
                enabled = state.likeEnabled,
                onCheckedChange = {
                    if (!state.controllerState.isLiked) likeBurst.fire()
                    actions.onUIEvent(UIEvent.ToggleLike)
                },
                shape = CircleShape,
                colors =
                    IconButtonDefaults.filledIconToggleButtonColors(
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurfaceVariant,
                        checkedContainerColor = colorScheme.primaryContainer,
                        checkedContentColor = colorScheme.onPrimaryContainer,
                    ),
                modifier = Modifier.fillMaxSize(),
            ) {
                Crossfade(targetState = state.controllerState.isLiked) { liked ->
                    Icon(
                        imageVector = if (liked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                        contentDescription = "",
                    )
                }
            }
        }
        }
        // 评论=网易歌专属常驻入口,放红心右侧与互动区同行(详情卡里的旧入口已删);
        // 视觉语言与左侧红心圆钮同款(tonal 圆面+暗图标)
        // 评论入口双源统一(2026-10-27):网易→M7 sheet,YT→上游 sheet;云盘置灰仅网易分支
        run {
            Spacer(modifier = Modifier.size(8.dp))
            Surface(
                onClick = {
                    if (state.isNeteaseSong) actions.onShowNeteaseComments() else actions.onShowComments()
                },
                shape = CircleShape,
                color = colorScheme.surfaceContainerHigh,
                // 非完整挂载云盘歌:评论区无效置灰(点击由壳层 toast);完整挂载开放
                modifier = Modifier.size(48.dp).alpha(if (state.isNeteaseSong && state.isCloudDiskQueue && !state.cloudFullyMounted) 0.4f else 1f),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = SimpIcons.Comment,
                        contentDescription = "Comments",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

/**
 * Wavy seek bar + time row + transport — the playback half of the info block, shared with the
 * fullscreen lyrics landscape layout. Must be composed inside [NowPlayingExpressiveTheme]. Emits
 * straight into the caller's Column: isElementVisible (passed in through [sliderModifier]) compares
 * the seek bar against its PARENT layout, so a wrapper here would change what it compares against.
 */
@Composable
internal fun ColumnScope.ExpressivePlaybackControls(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    sliderModifier: Modifier = Modifier,
    showShuffleAndRepeat: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    // (perf) 高频层:50ms 的进度流只进这根波形条与时间行,壳层与其余控件不再逐帧重建。
    val timeline by state.timelineFlow.collectAsStateWithLifecycle()
    var scrubValue by remember { mutableFloatStateOf(0f) }
    var isScrubbing by remember { mutableStateOf(false) }
    Box(
        Modifier
            .padding(
                top = 15.dp,
            ).padding(horizontal = 20.dp)
            .then(sliderModifier),
    ) {
        WavySeekBar(
            progressFraction =
                if (isScrubbing) {
                    scrubValue / 100f
                } else if (timeline.total > 0L) {
                    timeline.current.toFloat() / timeline.total
                } else {
                    0f
                },
            isPlaying = state.controllerState.isPlaying,
            // Classic swaps the slider color to the rainbow while
            // crossfading (state.sliderTrackColor); tonal primary
            // otherwise.
            activeColor =
                if (timeline.isCrossfading) {
                    state.sliderTrackColor
                } else {
                    colorScheme.primary
                },
            trackColor = colorScheme.secondaryContainer,
            thumbColor = colorScheme.primary,
            onSliderChange = {
                isScrubbing = true
                scrubValue = it
            },
            onSliderChangeFinished = {
                actions.onUIEvent(UIEvent.UpdateProgress(scrubValue))
                isScrubbing = false
            },
        )
    }
    // Time row — same math and negative guard as Classic
    // (formatDuration renders any negative as NA:NA).
    Row(
        Modifier
            .fillMaxWidth()
            // Drawn 8dp closer to the wave without shrinking the
            // seekbar's 40dp touch target or moving the layout slot:
            // the same 8dp visually opens the gap to the transport
            // row below (owner: times sat too far from the slider,
            // too close to the controls).
            .offset(y = (-8).dp)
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
        // rationale as the desktop MiniPlayer's crossfadeSweep).
        val sweepTransition = rememberInfiniteTransition(label = "m3eCrossfadeSweep")
        val crossfadeSweep by sweepTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(3200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "m3eSweepHead",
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
                .height(8.dp),
    )
    ExpressiveTransportRow(
        controllerState = state.controllerState,
        loading = timeline.loading,
        onUIEvent = actions.onUIEvent,
        modifier = Modifier.padding(horizontal = 20.dp),
        showShuffleAndRepeat = showShuffleAndRepeat,
    )
}

/**
 * Connected button group: six 48dp slots with 3dp gaps and rounded end caps —
 * Info | Output | Shuffle | Repeat | Add-to-playlist | Queue.
 */
@Composable
private fun ExpressiveConnectedGroup(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    onOpenOutput: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val startCap = RoundedCornerShape(topStart = 24.dp, topEnd = 6.dp, bottomEnd = 6.dp, bottomStart = 24.dp)
    val endCap = RoundedCornerShape(topStart = 6.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 6.dp)
    val middle = RoundedCornerShape(6.dp)
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(48.dp),
    ) {
        ExpressiveConnectedSlot(
            shape = startCap,
            onClick = { actions.onShowInfo() },
        ) {
            Icon(
                imageVector = SimpIcons.Info,
                contentDescription = "",
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
        // Output — the phone's own outputs and the Cast receivers in one sheet, the same one the
        // Apple Music style opens. Every build has outputs to pick, so the slot is never hidden.
        // An active Cast session tints primary, like Classic's cyan.
        ExpressiveConnectedSlot(
            shape = middle,
            onClick = onOpenOutput,
        ) {
            Icon(
                imageVector = SimpIcons.Headphones,
                contentDescription = stringResource(Res.string.audio_output),
                tint = if (state.castState.isRemote) colorScheme.primary else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
        ExpressiveConnectedSlot(
            shape = middle,
            active = state.controllerState.isShuffle,
            onClick = { actions.onUIEvent(UIEvent.Shuffle) },
        ) {
            Crossfade(targetState = state.controllerState.isShuffle, label = "expressiveShuffle") { isShuffle ->
                Icon(
                    imageVector = SimpIcons.Shuffle,
                    contentDescription = "",
                    tint = if (isShuffle) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        ExpressiveConnectedSlot(
            shape = middle,
            active = state.controllerState.repeatState !is RepeatState.None,
            onClick = { actions.onUIEvent(UIEvent.Repeat) },
        ) {
            Crossfade(targetState = state.controllerState.repeatState, label = "expressiveRepeat") { rs ->
                when (rs) {
                    is RepeatState.None -> {
                        Icon(
                            imageVector = SimpIcons.Repeat,
                            contentDescription = "",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    RepeatState.All -> {
                        Icon(
                            imageVector = SimpIcons.Repeat,
                            contentDescription = "",
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    RepeatState.One -> {
                        Icon(
                            imageVector = SimpIcons.RepeatOne,
                            contentDescription = "",
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
        ExpressiveConnectedSlot(
            shape = middle,
            // 播客节目进不了歌曲歌单(/song/like 同源链路分离)——置灰禁用(槽位保留,连体胶囊形状不破);
            // 网易 MV 同款置灰(官方 MV 不进歌单,弹窗只会剩 YT 分区);云盘私人文件
            // 同款置灰(写类语义未验证,与三点菜单同门控)
            enabled = state.likeEnabled && !state.isPodcastSong && !state.isNeteaseMv && !state.cloudPrivateFile,
            onClick = { actions.onShowAddToPlaylist() },
        ) {
            Icon(
                imageVector = SimpIcons.PlaylistAdd,
                contentDescription = "Add to Playlist",
                tint = if (state.likeEnabled && !state.isPodcastSong && !state.isNeteaseMv && !state.cloudPrivateFile) colorScheme.onSurfaceVariant else colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                modifier = Modifier.size(22.dp),
            )
        }
        ExpressiveConnectedSlot(
            shape = endCap,
            onClick = { actions.onShowQueue() },
        ) {
            Icon(
                imageVector = SimpIcons.QueueMusic,
                contentDescription = "",
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun RowScope.ExpressiveConnectedSlot(
    shape: Shape,
    onClick: (() -> Unit)?,
    active: Boolean = false,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val container = if (active) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh
    if (onClick != null) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            color = container,
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    } else {
        Surface(
            shape = shape,
            color = container,
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    }
}
