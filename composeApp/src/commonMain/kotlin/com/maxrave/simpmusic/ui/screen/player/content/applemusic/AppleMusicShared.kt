package com.maxrave.simpmusic.ui.screen.player.content.applemusic

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.mediaservice.handler.ControlState
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.domain.repository.ListenTogetherRepository
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.DeviceVolumeController
import com.maxrave.simpmusic.extension.formatDuration
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.component.ValueSlider
import com.maxrave.simpmusic.ui.component.heartBurst
import com.maxrave.simpmusic.ui.component.rememberHeartBurstState
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.FastForward
import com.maxrave.simpmusic.ui.icon.FastRewind
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.Comment
import com.maxrave.simpmusic.ui.icon.Groups
import com.maxrave.simpmusic.ui.icon.Headphones
import com.maxrave.simpmusic.ui.icon.Lyrics
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Repeat
import com.maxrave.simpmusic.ui.icon.RepeatOne
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.VolumeDown
import com.maxrave.simpmusic.ui.icon.VolumeUp
import com.maxrave.simpmusic.ui.screen.player.content.CrossfadeLabel
import com.maxrave.simpmusic.ui.screen.player.content.HandoverHalo
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentActions
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentState
import com.maxrave.simpmusic.ui.screen.player.content.YouTubeLikedGlyph
import com.maxrave.simpmusic.ui.screen.player.content.lineSwapSpec
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.UIEvent
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.live_badge
import kotlin.math.roundToLong
import org.koin.compose.koinInject

/** Which body the dock is currently showing. Held by the top-level Apple Music composable. */
internal enum class AppleMusicView { MAIN, LYRICS, QUEUE }

/**
 * The page gradient's colour at [fraction] of the screen height: the seed barely darkened at the
 * top, ~32%-darkened by mid-page (48%), ~78%-darkened at the bottom. Used to BUILD the gradient
 * and to land the artwork fade on the gradient's own colour at the exact Y where it ends.
 */
internal fun appleMusicGradientColorAt(
    seedColor: Color,
    fraction: Float,
): Color {
    // Every stop is the SEED darkened, never a fixed near-black: the old bottom stop was a
    // hardcoded warm black, so on the artwork view — where only the lower half of the gradient
    // is visible under the artwork — the page read as plain black instead of tinted.
    val top = lerp(seedColor, Color.Black, 0.05f)
    val mid = lerp(seedColor, Color.Black, 0.32f)
    val bottom = lerp(seedColor, Color.Black, 0.78f)
    return if (fraction <= 0.48f) {
        lerp(top, mid, (fraction / 0.48f).coerceIn(0f, 1f))
    } else {
        lerp(mid, bottom, ((fraction - 0.48f) / 0.52f).coerceIn(0f, 1f))
    }
}

internal val AppleMusicTextSecondary = Color.White.copy(alpha = 0.72f)

// Artist, times and captions.
internal val AppleMusicSecondaryText = Color.White.copy(alpha = 0.55f)
internal val AppleMusicPillInactive = Color.White.copy(alpha = 0.24f)
internal val AppleMusicTrackInactive = Color.White.copy(alpha = 0.26f)
internal val AppleMusicTrackActive = Color.White.copy(alpha = 0.92f)

/**
 * Small translucent circle for overlay buttons floating over the artwork-derived background
 * (lyrics share/vote/fullscreen, queue locate). Was private in AppleMusicLyricsView; promoted
 * when the queue view needed the same button.
 */
@Composable
internal fun AppleMusicFloatingCircleButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "",
) {
    Box(
        modifier =
            modifier
                .appleMusicPressInflate()
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.24f))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Immutable
internal data class AppleMusicTypography(
    val mainTitle: TextStyle,
    val mainArtist: TextStyle,
    val compactTitle: TextStyle,
    val compactArtist: TextStyle,
    val queueSectionHeader: TextStyle,
    val queueSectionSubtitle: TextStyle,
    val times: TextStyle,
    val footer: TextStyle,
    val idleLyric: TextStyle,
    val idleTranslated: TextStyle,
    val lyricStrip: TextStyle,
)

/**
 * Maps every Apple Music text slot 1:1 onto the [typo] roles the OTHER styles use for the same
 * element — no custom sizes, no custom scaling (owner's rule: this style types like the rest of
 * the app). Precedents: M3E's track title/artist row (titleMedium/bodyMedium), LyricsView's
 * in-player line (headlineMedium), SongFullWidthItems rows (titleSmall/bodySmall), the queue
 * sheet's section headers (titleMedium) and M3E's canvas overlay lines (bodyMedium white/yellow).
 *
 * Secondary text is a translucent white rather than typo()'s body grey: an opaque
 * #A8A8A8 is darker than a bright sleeve's page and read as a dark grey smudge on it, where a
 * translucent white stays lighter than whatever it sits on.
 */
@Composable
internal fun rememberAppleMusicTypography(): AppleMusicTypography {
    val t = typo()
    return AppleMusicTypography(
        mainTitle = t.titleMedium,
        mainArtist = t.bodyMedium.copy(color = AppleMusicSecondaryText),
        // The compact header — Lyrics, Queue, and the row under a running canvas — carries the
        // SIZES FullscreenLyricsSheet uses for the same job (LyricsView.kt: labelSmall over
        // bodySmall), while mainTitle/mainArtist stay 18/13 because they head the controller
        // layout. Borrow the size from labelSmall but keep the titleMedium ROLE: typo() bakes a
        // color into every role — title* carry titleColor, body*/label* carry bodyColor — so
        // switching the title to labelSmall outright would also switch it to the subtitle's grey.
        compactTitle = t.titleMedium.copy(fontSize = t.labelSmall.fontSize),
        compactArtist = t.bodySmall.copy(color = AppleMusicSecondaryText),
        queueSectionHeader = t.titleMedium,
        queueSectionSubtitle = t.bodySmall.copy(color = AppleMusicSecondaryText),
        times = t.bodyMedium.copy(color = AppleMusicSecondaryText),
        footer = t.bodySmall.copy(color = AppleMusicSecondaryText),
        idleLyric = t.bodyMedium.copy(color = Color.White),
        idleTranslated = t.bodyMedium.copy(color = Color.Yellow),
        // The line over the progress bar is the inline lyric line Classic and M3E draw under their
        // artwork: labelSmall in white, the same role and colour.
        lyricStrip = t.labelSmall.copy(color = Color.White),
    )
}

/**
 * True alpha fade at the top/bottom edges of a scrolling region (DstIn mask): content dissolves
 * into whatever is behind it — the missing "scrim" on the lyrics list's hard-clipped edges —
 * without painting a color and without touching the wrapped component.
 *
 * Both ramps follow smoothstep, the curve [com.maxrave.simpmusic.extension.smoothScrimBrush] uses and
 * for the reason it gives: a linear ramp has a corner where it leaves 0, and the eye reads that corner
 * as an edge — on the artwork it was a visible line where the picture started to dissolve.
 */
internal fun Modifier.appleMusicVerticalFadeEdges(
    topFade: Dp,
    bottomFade: Dp,
): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val topPx = topFade.toPx().coerceAtMost(size.height / 2f)
            val bottomPx = bottomFade.toPx().coerceAtMost(size.height / 2f)
            val topStop = if (size.height > 0f) topPx / size.height else 0f
            val bottomStop = if (size.height > 0f) 1f - bottomPx / size.height else 1f
            drawRect(
                brush = Brush.verticalGradient(colorStops = fadeEdgeStops(topStop, bottomStop)),
                blendMode = BlendMode.DstIn,
            )
        }

/**
 * Transparent at [transparentAt] and beyond it, opaque at [opaqueAt] and beyond it, on the same
 * smoothstep curve as [appleMusicVerticalFadeEdges] — a fade placed anywhere in the element rather
 * than at its edge, in either direction.
 */
internal fun Modifier.appleMusicFadeBetween(
    transparentAt: Dp,
    opaqueAt: Dp,
): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            drawRect(
                brush =
                    Brush.verticalGradient(
                        colorStops = fadeEdgeStops(1f, 1f),
                        startY = transparentAt.toPx(),
                        endY = opaqueAt.toPx(),
                    ),
                blendMode = BlendMode.DstIn,
            )
        }

private const val FADE_EDGE_STEPS = 24

private fun smoothstep(t: Float): Float = t * t * (3f - 2f * t)

// Transparent → opaque over [0, topStop], held, then opaque → transparent over [bottomStop, 1]. A
// zero-length ramp is skipped rather than drawn as a pile of stops at one position.
private fun fadeEdgeStops(
    topStop: Float,
    bottomStop: Float,
): Array<Pair<Float, Color>> =
    buildList {
        if (topStop > 0f) {
            for (i in 0..FADE_EDGE_STEPS) {
                val t = i / FADE_EDGE_STEPS.toFloat()
                add(topStop * t to Color.Black.copy(alpha = smoothstep(t)))
            }
        } else {
            add(0f to Color.Black)
        }
        if (bottomStop < 1f) {
            for (i in 0..FADE_EDGE_STEPS) {
                val t = i / FADE_EDGE_STEPS.toFloat()
                add(bottomStop + (1f - bottomStop) * t to Color.Black.copy(alpha = 1f - smoothstep(t)))
            }
        } else {
            add(1f to Color.Black)
        }
    }.toTypedArray()

/**
 * Press-to-swell ("phồng to ra") like the liquid-glass buttons: the control springs up while a
 * finger is on it and settles back on release.
 *
 * Detection is a plain awaitEachGesture down/up watch, NOT GlassInteraction's drag inspector —
 * that one only starts its animation from a DRAG start, so a normal tap on these buttons never
 * animated anything. `requireUnconsumed = false` keeps it working under the wrapped `clickable`,
 * and nothing here consumes events, so clicks and slider drags still land.
 */
@Composable
internal fun Modifier.appleMusicPressInflate(
    pressedScale: Float = 1.35f,
    /** 置灰时禁用按压膨胀动画(自带的 pointerInput 不看 clickable 的 enabled,
     *  会"点了没反应但有动画"——2026-10-10 用户反馈的"还有点击效果"即此) */
    enabled: Boolean = true,
): Modifier {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 380f),
        label = "appleMusicPressInflate",
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }.then(
            // disabled 时不挂手势检测:触摸零反馈
            if (enabled) {
                Modifier.pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        waitForUpOrCancellation()
                        pressed = false
                    }
                }
            } else {
                Modifier
            },
        )
}

/**
 * One 25dp glyph button with a tight circular ripple — [IconButton] sized and clipped exactly
 * like Classic/M3E's plain icon buttons (Info, PlaylistAdd, Queue, Replay5…), not a custom
 * Box+clickable and not an unconstrained [com.maxrave.simpmusic.ui.component.RippleIconButton].
 */
@Composable
internal fun AppleMusicGlyphButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Color.White,
    /** 置灰外观(按钮仍可点,提示由调用链上层发) */
    dimmed: Boolean = false,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.appleMusicPressInflate(enabled = !dimmed).size(size).clip(CircleShape),
    ) {
        Icon(imageVector = icon, contentDescription = "", tint = if (dimmed) tint.copy(alpha = 0.4f) else tint)
    }
}

/**
 * The ⊕ (YouTube-liked) / ♡ (favourite heart, with the heart-burst) / ⋯ (more sheet) trio — shared by
 * the MAIN title row and the LYRICS/QUEUE compact header. Fires the heart-burst on the tap that
 * likes, never on state, matching every other style's like button.
 */
@Composable
internal fun AppleMusicHeaderActions(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Upstream: ⊕ YouTube-liked glyph (signed in only) — the same add-to-"Liked Music"
        // badge the other three styles carry beside their heart. Fork's heart below stays the
        // like control (P0 single-heart); this one reflects YouTube's own answer directly.
        if (state.isUserLoggedIn) {
            // 40dp target around a 22dp glyph: a bare 22dp clickable is under half the Material
            // minimum, on the row that gets tapped most.
            Box(
                modifier =
                    Modifier
                        .appleMusicPressInflate()
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable { actions.onAddToYouTubeLiked() },
                contentAlignment = Alignment.Center,
            ) {
                YouTubeLikedGlyph(liked = state.likeStatus, pending = state.youTubeLikePending, videoId = state.videoId, tint = Color.White)
            }
        }
        val likeBurst = rememberHeartBurstState()
        // 红心(星)=云端账号喜欢态;未登录源置灰,点击提示登录。
        // 图标 24dp=与同排评论/更多钮(AppleMusicGlyphButton 默认)视觉同大(2026-10-28 用户定案);
        // 容器 32dp 只做命中区(2026-10-29 CR P2:裸 Box+clickable 不像 IconButton 有最小触控
        // 保障,size 24 会把命中区也钉死在 24dp,比改动前 32dp 明显难点中)。32dp=10-28 改动
        // 前的几何,compact 头部在该布局下长期无恙。
        run {
            Box(
                modifier =
                    Modifier
                        .appleMusicPressInflate()
                        .size(32.dp)
                        .heartBurst(likeBurst)
                        .alpha(if (state.likeEnabled) 1f else 0.38f)
                        .clip(CircleShape)
                        .clickable(enabled = state.likeEnabled) {
                            if (!state.controllerState.isLiked) likeBurst.fire()
                            actions.onUIEvent(UIEvent.ToggleLike)
                        },
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(targetState = state.controllerState.isLiked, label = "appleMusicFavorite") { liked ->
                    Icon(
                        // 心形收藏(2026-10-28 用户定案,弃 Apple Music 星形):与 M3E/经典
                        // 两主题同款 Favorite/FavoriteBorder,红心爆裂动画本来就是心形
                        imageVector = if (liked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                        contentDescription = "",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
        // 网易歌:评论入口(收藏心右边),打开 NeteaseCommentsSheet;与 dock 版互斥——2026-10-02
        // 用户定案从 dock 第四钮移到这里,更贴近"对这首歌"的语义。
        // 评论入口双源统一(2026-10-27):网易→M7 sheet,YT→上游 sheet;云盘置灰仅网易分支
        run {
            AppleMusicGlyphButton(
                icon = SimpIcons.Comment,
                onClick = {
                    if (state.isNeteaseSong) actions.onShowNeteaseComments() else actions.onShowComments()
                },
                dimmed = state.isNeteaseSong && state.isCloudDiskQueue && !state.cloudFullyMounted,
            )
        }
        AppleMusicGlyphButton(icon = SimpIcons.MoreVert, onClick = { actions.onShowMoreSheet() })
    }
}

/**
 * 56dp rounded thumbnail + title/artist column + [AppleMusicHeaderActions], used where the
 * artwork isn't on screen (LYRICS and QUEUE bodies). [compact] shrinks the thumbnail and its
 * vertical padding for the landscape side panel, where this header plus the ~378dp bottom
 * cluster overflowed the panel and squeezed the list to nothing.
 */
@Composable
internal fun AppleMusicCompactHeader(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    typography: AppleMusicTypography,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    // A back button ahead of the artwork; only the SoundCloud style passes one, to leave its
    // borrowed Lyrics page for its card.
    onBack: (() -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 16.dp else 20.dp,
                    vertical = if (compact) 8.dp else 12.dp,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            // On the circle the page's floating buttons sit on.
            AppleMusicFloatingCircleButton(icon = SimpIcons.ArrowBackIosNew, onClick = onBack)
            Spacer(modifier = Modifier.width(12.dp))
        }
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(state.screenData.thumbnailURL)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .diskCacheKey(state.screenData.thumbnailURL)
                    .crossfade(300)
                    .build(),
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            contentDescription = null,
            modifier =
                Modifier
                    .size(if (compact) 44.dp else 55.dp)
                    .clip(ArtworkShape),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            // Ellipsis, not marquee: a marquee in this narrow header scrolls constantly and
            // snapshots as garbage ("Vill Be Okay … Eve" in the first device screenshots).
            Text(
                text = state.displayTitle,
                style = typography.compactTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.displayIsExplicit) {
                    ExplicitBadge(modifier = Modifier.size(20.dp).padding(end = 4.dp))
                }
                Text(
                    text = state.displayArtistName,
                    style = typography.compactArtist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { actions.onNavigateToArtist() },
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        if (onBack != null) {
            // The SoundCloud style keeps like and add-to-liked on its card, so only more stays here.
            AppleMusicGlyphButton(icon = SimpIcons.MoreVert, onClick = { actions.onShowMoreSheet() })
        } else {
            AppleMusicHeaderActions(state = state, actions = actions)
        }
    }
}

/** 8.4dp track shared by the progress bar and the volume row — same visual language, only the color and callbacks differ. */
@Composable
internal fun AppleMusicThinSlider(
    value: Float,
    activeColor: Color,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    // Drawn under the track, whose height it is given, and outside the clip that would cut a light off.
    halo: @Composable (Dp) -> Unit = {},
) {
    // The slider's "phồng" is a track that thickens while touched/dragged — same spring feel as
    // the button inflate, expressed the way a bar can.
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val dragged by interactionSource.collectIsDraggedAsState()
    // 20% thicker than the original 7dp/14dp at the owner's request, so the bar is easier to hit.
    // The swollen height still fits the 18dp shells both callers wrap it in.
    val trackHeight by animateDpAsState(
        targetValue = if (pressed || dragged) 16.8.dp else 8.4.dp,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 300f),
        label = "appleMusicSliderInflate",
    )
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        ValueSlider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            modifier = modifier,
            interactionSource = interactionSource,
            track = {
                // Hand-drawn instead of SliderDefaults.Track. M3 rounds each half of the track with
                // TWO different radii: the OUTER end with trackCornerSize (height/2 — fully round)
                // and the INNER end, where the two halves meet, with trackInsideCornerSize (2dp —
                // reads as square). At value 0 the inactive half owns the entire bar, so its square
                // inner end lands on the LEFT while its round outer end sits on the right — the
                // mismatched bar. Clipping ONE container and drawing the played portion inside it
                // keeps both ends of the bar equally round, and gives the played portion the flat
                // right edge Apple's own bar has.
                val fraction = value.coerceIn(0f, 1f)
                Box(contentAlignment = Alignment.CenterStart) {
                    halo(trackHeight)
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(trackHeight)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(AppleMusicTrackInactive),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction)
                                    .background(activeColor),
                        )
                    }
                }
            },
            thumb = {
                // No thumb — the approved mock and Apple's own bars are track-only; the
                // active/inactive split marks the position (same call the MiniPlayer makes).
                Spacer(Modifier.size(0.dp))
            },
        )
    }
}

/** Elapsed time, the quality line (hidden when unknown), and the remaining time as "-m:ss". */
@Composable
internal fun AppleMusicTimesRow(
    state: NowPlayingContentState,
    typography: AppleMusicTypography,
    modifier: Modifier = Modifier,
    // (perf) The finger's position while the slider is being dragged, 0..1 — null when not
    // scrubbing, in which case the collected flow's own position is used.
    scrubFraction: Float? = null,
) {
    // (perf) The 50 ms flow is collected HERE — only this row recomposes with it.
    val timeline by state.timelineFlow.collectAsStateWithLifecycle()
    // `total` stays -1 until the player reports a duration, and SimpleMediaState.Ready carries
    // ONLY the duration — never a position. After a queue restore nothing is playing, and the
    // position poll only runs while isPlaying, so no later event arrives to correct it. Deriving
    // elapsed from total therefore zeroed BOTH numbers at once, which is why a restored queue read
    // 00:00 / -00:00: the played time was never actually unknown, TimeLine.current held it.
    val knownTotal = timeline.total.takeIf { it > 0L }
    val elapsedMs =
        if (knownTotal != null) {
            // Still derived from the slider while the duration IS known, so this number tracks the
            // finger while scrubbing instead of waiting for the player to report the seek back.
            val fraction = scrubFraction ?: (timeline.current.toFloat() / timeline.total)
            (knownTotal * fraction).roundToLong()
        } else {
            timeline.current.coerceAtLeast(0L)
        }
    // Clamp BEFORE formatDuration — it renders any negative as "NA:NA", and the remaining time
    // must never show that at the end of a track whose length IS known. An UNKNOWN length is
    // exactly what that string is for, so null deliberately takes the negative path below.
    val remainingMs = knownTotal?.let { (it - elapsedMs).coerceAtLeast(0L) }
    // A Box, not a three-way weighted Row: the quality line ("154 kbps · 48 kHz") is far wider than
    // the codec pill it replaced, and a third of the row wrapped it onto two lines. Pinned to the
    // row's own centre it has everything between the two times, and a minute rolling over on
    // either side cannot nudge it.
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                // Blank for a live broadcast: where it sits in the broadcast's seek window means nothing.
                text = if (timeline.isLive) "" else formatDuration(elapsedMs),
                style = typography.times,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Left,
            )
            Text(
                // No leading "-" when the length is unknown: "-NA:NA" reads as a negative amount of
                // nothing. formatDuration's own out-of-range string is the app's established way to
                // say "no value here".
                text =
                    if (timeline.isLive) {
                        stringResource(Res.string.live_badge)
                    } else {
                        remainingMs?.let { "-" + formatDuration(it) } ?: formatDuration(-1L)
                    },
                style = typography.times,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Right,
            )
        }
        // ONE slot for two lines in turn. The quality line stays composed, at alpha 0 while the crossfade
        // label has the slot or no quality is known, because it holds the slot's height: without it the row
        // would be resized at every swap, shoving the transport below it.
        Box(contentAlignment = Alignment.Center) {
            val crossfading = timeline.isCrossfading
            val quality = state.audioQualityLabel
            val showsQuality = !crossfading && quality != null
            val qualityLabelAlpha by animateFloatAsState(
                targetValue = if (showsQuality) 1f else 0f,
                animationSpec = lineSwapSpec(entering = showsQuality),
                label = "appleMusicQualityLabelAlpha",
            )
            CrossfadeLabel(
                crossfading = crossfading,
                outgoingCover = state.outgoingCover,
                incomingCover = state.incomingCover,
                style = typography.times,
                light = state.crossfadeLight,
            )
            // The quality line: a small headphones glyph ahead of the stream's own figures,
            // bare on the page and dimmer than the times either side of it. The figures change
            // with the track and so crossfade in with it rather than snapping.
            Crossfade(
                targetState = quality,
                animationSpec = tween(300),
                label = "appleMusicQualityLabel",
                modifier = Modifier.alpha(qualityLabelAlpha),
            ) { label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = SimpIcons.Headphones,
                        contentDescription = null,
                        tint = AppleMusicQualityLabel,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    // orEmpty(), not label!!: the null check drives the alpha above rather than
                    // guarding this branch. It also renders while alpha is 0, which keeps the slot
                    // its height.
                    Text(
                        text = label.orEmpty(),
                        style = typography.times.copy(color = AppleMusicQualityLabel),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

// The quality line sits a step below the times either side of it, as BitChord's does.
private val AppleMusicQualityLabel = Color.White.copy(alpha = 0.45f)

/**
 * FastRewind(44dp) → Previous, Play/Pause(62dp, plain white — no container disc), FastForward(44dp) → Next.
 *
 * The 58dp gap is a PORTRAIT number: the row's fixed parts (56+76+56) plus two of them need 344dp,
 * which the landscape side panel (~268dp) cannot hold — the prev/next buttons ended up clipped at
 * the panel edges. So the gap scales DOWN with the available width first, and below a 24dp gap the
 * whole row drops to a small-button tier (48/64dp) the way Apple's own compact players do. Portrait
 * keeps the 58dp gap untouched: its available width never falls that far.
 */
@Composable
internal fun AppleMusicTransportRow(
    controllerState: ControlState,
    onUIEvent: (UIEvent) -> Unit,
    modifier: Modifier = Modifier,
    // Only the fullscreen lyrics page asks for these; the Now Playing page keeps its three buttons.
    showShuffleAndRepeat: Boolean = false,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val sideButton = 56.dp
        val playButton = 76.dp
        val wideContent = sideButton * 2 + playButton
        val wideGap = ((maxWidth - wideContent) / 2).coerceIn(12.dp, 58.dp)
        // Gap would fall under 24dp: squeeze the buttons themselves rather than the air between
        // them. 48dp stays above M3's minimum touch target.
        val small = maxWidth < wideContent + 48.dp
        val (prevNextSize, playSize, iconPrevNext, iconPlay) =
            if (small) listOf(48.dp, 64.dp, 38.dp, 54.dp) else listOf(sideButton, playButton, 46.dp, 66.dp)
        val gap =
            if (small) {
                ((maxWidth - (48.dp * 2 + 64.dp)) / 2).coerceIn(16.dp, 58.dp)
            } else {
                wideGap
            }
        Row(
            // (fix) The Row must FILL the BoxWithConstraints: a wrap-content row hugs the box's
            // start, so the "centered cluster" sat ~30dp left of centre (user 2026-10-03: 播放按钮
            // 一排左右边距不一样). CenterHorizontally inside a wrap-content row is a no-op.
            modifier = Modifier.fillMaxWidth(),
            // Mock: a tight centered cluster — NOT SpaceEvenly, which spreads the
            // rewind/forward glyphs to the screen edges (first device screenshots).
            // With shuffle and repeat on the two ends the five span the row instead, the way
            // Apple's desktop player lays them out.
            horizontalArrangement =
                if (showShuffleAndRepeat) {
                    Arrangement.SpaceBetween
                } else {
                    Arrangement.spacedBy(gap, Alignment.CenterHorizontally)
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showShuffleAndRepeat) {
                AppleMusicGlyphButton(
                    icon = SimpIcons.Shuffle,
                    onClick = { onUIEvent(UIEvent.Shuffle) },
                    size = 40.dp,
                    tint = Color.White.copy(alpha = if (controllerState.isShuffle) 1f else 0.4f),
                )
            }
            IconButton(
                onClick = {
                    if (controllerState.isPreviousAvailable) {
                        onUIEvent(UIEvent.Previous)
                    }
                },
                modifier = Modifier.appleMusicPressInflate().size(prevNextSize).clip(CircleShape),
            ) {
                Icon(
                    imageVector = SimpIcons.FastRewind,
                    contentDescription = "",
                    tint = Color.White.copy(alpha = if (controllerState.isPreviousAvailable) 1f else 0.4f),
                    modifier = Modifier.size(iconPrevNext),
                )
            }
            // No loading state on this button. It is play/pause and nothing else: it stays pressable
            // and keeps showing the transport glyph even while the player is buffering, so the control
            // never disappears out from under a finger reaching for it.
            Box(
                modifier =
                    Modifier
                        .appleMusicPressInflate()
                        .size(playSize)
                        .clip(CircleShape)
                        .clickable { onUIEvent(UIEvent.PlayPause) },
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(targetState = controllerState.isPlaying, label = "appleMusicPlayPauseIcon") { isPlaying ->
                    Icon(
                        imageVector = if (isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                        contentDescription = "",
                        tint = Color.White,
                        modifier = Modifier.size(iconPlay),
                    )
                }
            }
            IconButton(
                onClick = {
                    if (controllerState.isNextAvailable) {
                        onUIEvent(UIEvent.Next)
                    }
                },
                modifier = Modifier.appleMusicPressInflate().size(prevNextSize).clip(CircleShape),
            ) {
                Icon(
                    imageVector = SimpIcons.FastForward,
                    contentDescription = "",
                    tint = Color.White.copy(alpha = if (controllerState.isNextAvailable) 1f else 0.4f),
                    modifier = Modifier.size(iconPrevNext),
                )
            }
            if (showShuffleAndRepeat) {
                val repeatState = controllerState.repeatState
                AppleMusicGlyphButton(
                    icon = if (repeatState is RepeatState.One) SimpIcons.RepeatOne else SimpIcons.Repeat,
                    onClick = { onUIEvent(UIEvent.Repeat) },
                    size = 40.dp,
                    tint = Color.White.copy(alpha = if (repeatState !is RepeatState.None) 1f else 0.4f),
                )
            }
        }
    }
}

@Composable
internal fun AppleMusicVolumeRow(
    controller: DeviceVolumeController,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = SimpIcons.VolumeDown,
            contentDescription = "",
            tint = AppleMusicTextSecondary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(modifier = Modifier.weight(1f).height(18.dp), contentAlignment = Alignment.Center) {
            AppleMusicThinSlider(
                value = controller.volumeFraction,
                activeColor = AppleMusicTrackActive,
                onValueChange = { controller.setVolumeFraction(it) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            imageVector = SimpIcons.VolumeUp,
            contentDescription = "",
            tint = AppleMusicTextSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** One 44dp dock button: a light circle behind a DARK glyph while [active] (white-on-light was unreadable). */
@Composable
internal fun AppleMusicDockButton(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    activeContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier =
            modifier
                .appleMusicPressInflate(enabled = enabled)
                .size(40.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else Color.Transparent)
                .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "",
            tint =
                when {
                    !enabled -> Color.White.copy(alpha = 0.4f)
                    active -> activeContentColor
                    else -> Color.White.copy(alpha = 0.85f)
                },
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * Lyrics · [Output | Listen Together] · Queue — BitChord's arrangement. The capsule holds the two
 * answers to "where is this playing": which speaker (the output sheet, which is also where Cast
 * lives now) and which people (Listen Together). Joined by a hairline rather than a gap, so the
 * two read as one object.
 *
 */
@Composable
internal fun AppleMusicActionRow(
    viewState: AppleMusicView,
    onSelectView: (AppleMusicView) -> Unit,
    lyricsAvailable: Boolean,
    activeColor: Color,
    activeContentColor: Color,
    onOpenOutput: () -> Unit,
    onOpenListenTogether: () -> Unit,
    /** 一起听段可用性(非完整挂载云盘歌/播客置灰不可点) */
    listenTogetherEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    // Straight off the repository, like ListenTogetherIconButton: one boolean off a StateFlow is all
    // the capsule needs, and a ViewModel for it would be built every time the player opens.
    val listenTogether = koinInject<ListenTogetherRepository>()
    val room by listenTogether.room.collectAsStateWithLifecycle()
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // A quarter of the spare width at each end, the rest between. SpaceEvenly
        // over the full row pushed the two glyphs out to the gutters, away from the capsule.
        val content = DOCK_BUTTON_SIZE * 2 + CAPSULE_SEGMENT_WIDTH * 2 + 1.dp
        val edgeInset = ((maxWidth - content) / 4).coerceAtLeast(0.dp)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = edgeInset),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Re-tapping the active tab returns to MAIN — the dock is a toggle, not one-way nav.
            AppleMusicDockButton(
                icon = SimpIcons.Lyrics,
                active = viewState == AppleMusicView.LYRICS,
                activeColor = activeColor,
                activeContentColor = activeContentColor,
                // 已在歌词页时恒可点:这个钮是歌词页的返回口,置灰它=把用户锁在
                // 歌词页(切歌竞态窗口的兜底;正常路径由壳层 auto-exit 处理)
                enabled = lyricsAvailable || viewState == AppleMusicView.LYRICS,
                onClick = {
                    onSelectView(if (viewState == AppleMusicView.LYRICS) AppleMusicView.MAIN else AppleMusicView.LYRICS)
                },
            )
            Row(
                modifier =
                    Modifier
                        .height(DOCK_BUTTON_SIZE)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppleMusicCapsuleSegment(
                    icon = SimpIcons.Headphones,
                    // Headphones is a tall, narrow glyph and Groups a wide one; these are the sizes at
                    // which the two read as a matched pair rather than one looking bigger.
                    iconSize = 23.dp,
                    highlighted = false,
                    onClick = onOpenOutput,
                )
                Box(
                    modifier =
                        Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(Color.White.copy(alpha = 0.20f)),
                )
                AppleMusicCapsuleSegment(
                    icon = SimpIcons.Groups,
                    iconSize = 24.dp,
                    highlighted = room.inRoom,
                    onClick = onOpenListenTogether,
                    enabled = listenTogetherEnabled,
                )
            }
            AppleMusicDockButton(
                icon = SimpIcons.QueueMusic,
                active = viewState == AppleMusicView.QUEUE,
                activeColor = activeColor,
                activeContentColor = activeContentColor,
                onClick = {
                    onSelectView(if (viewState == AppleMusicView.QUEUE) AppleMusicView.MAIN else AppleMusicView.QUEUE)
                },
            )
        }
    }
}

/**
 * One half of the capsule. Its highlight fills the segment edge to edge — a circle sized to the
 * glyph, as the dock buttons use, would stop the join reading as one object. The glyph swells on
 * press like every other control in this style; the segment itself cannot, or it would spill past
 * the capsule's rounded ends.
 */
@Composable
private fun AppleMusicCapsuleSegment(
    icon: ImageVector,
    iconSize: Dp,
    highlighted: Boolean,
    onClick: () -> Unit,
    /** 置灰即不可点(无涟漪无按压动画) */
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val glyphScale by animateFloatAsState(
        targetValue = if (pressed) 1.25f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 380f),
        label = "appleMusicCapsuleGlyph",
    )
    val background by animateColorAsState(
        targetValue = if (highlighted) Color.White.copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = tween(220),
        label = "appleMusicCapsuleHighlight",
    )
    Box(
        modifier =
            Modifier
                .width(CAPSULE_SEGMENT_WIDTH)
                .fillMaxHeight()
                .background(background)
                .then(
                    if (enabled) {
                        Modifier.clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = onClick)
                    } else {
                        Modifier
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint =
                if (!enabled) {
                    Color.White.copy(alpha = 0.4f)
                } else if (highlighted) {
                    Color.White
                } else {
                    Color.White.copy(alpha = 0.85f)
                },
            modifier =
                Modifier
                    .graphicsLayer {
                        scaleX = glyphScale
                        scaleY = glyphScale
                    }.size(iconSize),
        )
    }
}

private val DOCK_BUTTON_SIZE = 40.dp
private val CAPSULE_SEGMENT_WIDTH = 64.dp

/**
 * Progress bar + times + transport — the playback half of [AppleMusicBottomCluster], shared with
 * the fullscreen lyrics landscape layout. Emits straight into the caller's Column; the horizontal
 * gutter belongs to that Column, as it does in the cluster.
 */
@Composable
internal fun ColumnScope.AppleMusicPlaybackControls(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    typography: AppleMusicTypography,
    showShuffleAndRepeat: Boolean = false,
) {
    // (perf) The high-frequency layer. The 50 ms position flow is collected here and in the times
    // row below — the transport row and everything above this block never see it.
    val timeline by state.timelineFlow.collectAsStateWithLifecycle()
    // Slider drag state is local now: the shell no longer mirrors it, and the seek lands as a
    // direct UpdateProgress event when the finger lifts.
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    var isScrubbing by remember { mutableStateOf(false) }
    // Fixed 18dp shell: the track swells on touch, but inside a CONSTANT footprint —
    // otherwise the growing slider re-measures this whole column and the artwork above
    // it visibly jumps. It also gives the bar a real 18dp touch target instead of 8.4dp.
    Box(modifier = Modifier.fillMaxWidth().height(18.dp), contentAlignment = Alignment.Center) {
        AppleMusicThinSlider(
            value =
                if (isScrubbing) {
                    scrubFraction
                } else {
                    // Crossfade handover (upstream): the outgoing song's bar runs back
                    // to where the incoming one is instead of jumping.
                    state.sliderHandover.shown(
                        if (timeline.total > 0L) timeline.current.toFloat() / timeline.total else 0f,
                    )
                },
            activeColor = if (timeline.isCrossfading) state.sliderTrackColor else AppleMusicTrackActive,
            // The handover light running under the bar (upstream), fed the same raw
            // fraction the bar's value derives from.
            halo =
                { height ->
                    HandoverHalo(
                        state.sliderHandover,
                        fraction =
                            if (isScrubbing) {
                                scrubFraction
                            } else if (timeline.total > 0L) {
                                timeline.current.toFloat() / timeline.total
                            } else {
                                0f
                            },
                        height = height,
                        light = state.crossfadeLight,
                    )
                },
            onValueChange = {
                isScrubbing = true
                scrubFraction = it
            },
            onValueChangeFinished = {
                actions.onUIEvent(UIEvent.UpdateProgress(scrubFraction * 100f))
                isScrubbing = false
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    AppleMusicTimesRow(
        state = state,
        typography = typography,
        modifier = Modifier.padding(top = 8.dp),
        scrubFraction = if (isScrubbing) scrubFraction else null,
    )
    Spacer(modifier = Modifier.height(22.dp))
    AppleMusicTransportRow(
        controllerState = state.controllerState,
        onUIEvent = actions.onUIEvent,
        showShuffleAndRepeat = showShuffleAndRepeat,
    )
}

/**
* Progress bar + times + transport + volume + action row + output caption — the fixed block every
 * Apple Music body (MAIN, LYRICS, QUEUE) renders at the bottom, identically. On Desktop only the
 * action row renders (no slider/transport/volume), matching the `Platform.Android` gate the other
 * two styles use.
 *
 * [outputName] names the device the sound leaves by ("maxrave's Phone", a Bluetooth headset, a
 * Cast receiver); the slot keeps its height while it is unknown, so nothing above it moves.
 *
 * (fork) [compact] (landscape side panel and other sub-450dp bodies): tighter gutters/spacers and
 * no volume row — the block alone overflows a ~411dp panel and was crushing the Lyrics/Queue
 * lists to nothing. [transportOnly] goes further for QUEUE, whose list has no tap-to-toggle
 * surface the way the lyrics page does: it drops the slider, times and volume so the list keeps
 * a usable slice of the panel.
 */
@Composable
internal fun AppleMusicBottomCluster(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    typography: AppleMusicTypography,
    viewState: AppleMusicView,
    onSelectView: (AppleMusicView) -> Unit,
    activePillContainer: Color,
    activePillContent: Color,
    deviceVolumeController: DeviceVolumeController?,
    outputName: String?,
    onOpenOutput: () -> Unit,
    modifier: Modifier = Modifier,
    topPadding: Dp = 8.dp,
    compact: Boolean = false,
    transportOnly: Boolean = false,
) {
    val localDensity = LocalDensity.current
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 16.dp else 20.dp)
                .padding(top = topPadding),
    ) {
        if (getPlatform() == Platform.Android || getPlatform() == Platform.iOS) {
            if (!transportOnly) {
                // 上游抽取的共用控件(滑条 18dp 常量壳+时间行+传输行);compact 只收间距。
                AppleMusicPlaybackControls(state = state, actions = actions, typography = typography)
                Spacer(modifier = Modifier.height(if (compact) 12.dp else 18.dp))
            } else {
                AppleMusicTransportRow(
                    controllerState = state.controllerState,
                    onUIEvent = actions.onUIEvent,
                )
                Spacer(modifier = Modifier.height(if (compact) 8.dp else 14.dp))
            }
            if (!compact) {
                deviceVolumeController?.let { controller ->
                    AppleMusicVolumeRow(controller = controller)
                    Spacer(modifier = Modifier.height(24.dp))
                }            }
        } else {
            Spacer(modifier = Modifier.height(16.dp))
        }
        AppleMusicActionRow(
            viewState = viewState,
            onSelectView = onSelectView,
            // 播客节目拿不到歌词(stale 词也会残留窗口)——dock 歌词钮恒不可用;
            // 非完整挂载云盘歌同样置灰(2026-10-10 用户定,置灰即不可点)
            lyricsAvailable = state.screenData.lyricsData != null && !state.isPodcastSong && !state.cloudFeaturesBlocked,
            activeColor = activePillContainer,
            activeContentColor = activePillContent,
            onOpenOutput = onOpenOutput,
            onOpenListenTogether = actions.onOpenListenTogether,
            listenTogetherEnabled = !state.cloudFeaturesBlocked,        )
        Spacer(modifier = Modifier.height(14.dp))
        // Crossfaded, since it changes on its own — a headset connecting renames the line under the
        // user's thumb. Tappable: it names the output, so it opens the output sheet.
        Crossfade(
            targetState = outputName.orEmpty(),
            animationSpec = tween(300),
            label = "appleMusicOutputCaption",
            modifier = Modifier.fillMaxWidth(),
        ) { name ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = name,
                    style = typography.footer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
                            .fillMaxWidth(0.65f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onOpenOutput,
                            ),
                )
            }
        }
        Spacer(
            modifier =
                Modifier.height(
                    if (getPlatform() == Platform.iOS) {
                        // iOS has no navigation bar, only the home indicator's zone: Apple Music's own
                        // caption ends about 27pt above the edge, i.e. inset 34 minus 7. Never below
                        // 8dp, so a device without the indicator keeps a gap and the height never goes negative.
                        (with(localDensity) { WindowInsets.systemBars.getBottom(localDensity).toDp() } - 7.dp).coerceAtLeast(8.dp)
                    } else {
                    // Room under the caption, above the gesture bar — the owner asked for the whole
                    // block to sit higher than the bare inset put it.
                    with(localDensity) { WindowInsets.systemBars.getBottom(localDensity).toDp() } + 36.dp
                    },
                ),
        )
    }
}
