package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.domain.data.entities.NewFormatEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.streams.TimeLine
import com.maxrave.domain.data.player.GenericCastState
import com.maxrave.domain.mediaservice.handler.ControlState
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.expect.HapticFeedback
import com.maxrave.simpmusic.extension.GradientOffset
import com.maxrave.simpmusic.viewModel.LyricsProvider
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData
import com.maxrave.simpmusic.viewModel.RemoteSongLikeState
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

/**
 * Whether the lyrics currently on screen can be rated.
 *
 * SimpMusic Lyrics is the only provider with a vote endpoint, and the vote is cast against the
 * SimpMusic record itself — so the provider tag alone is NOT the condition: `simpMusicLyrics`
 * must actually be there. Either half qualifying is enough, because the dialog rates whichever
 * of the two came from SimpMusic.
 *
 * Lives on the contract the three styles share. The Apple Music style shipped its floating vote
 * button ungated — offering a rating on YouTube, LRCLIB and Spotify lyrics alike — precisely
 * because this rule existed only as an expression copy-pasted inside the other two styles, where
 * a new style had no reason to go looking for it.
 */
internal fun NowPlayingScreenData.LyricsData?.canVote(): Boolean {
    val data = this ?: return false
    val votableLyrics =
        data.lyricsProvider == LyricsProvider.SIMPMUSIC && data.lyrics.simpMusicLyrics != null
    val votableTranslation =
        data.translatedLyrics?.second == LyricsProvider.SIMPMUSIC &&
            data.translatedLyrics?.first?.simpMusicLyrics != null
    return votableLyrics || votableTranslation
}

// Apple Music's animated covers arrive as HLS (.m3u8) from Apple's video CDN; Spotify's canvases
// are MP4. Only the former is album art, shaped like album art (3:4 or 1:1), so every style plays it
// at the top of the page in a frame of its own shape, under controls that never hide.
internal fun NowPlayingScreenData.CanvasData.isAnimatedArtwork(): Boolean = url.contains(".m3u8")

/**
 * The canvas that takes the whole page and hides the controls — a Spotify canvas (9:16, made to fill
 * a phone) — or null when there is none or it is Apple Music's animated artwork.
 */
internal fun NowPlayingScreenData.fullscreenCanvas(): NowPlayingScreenData.CanvasData? = canvasData?.takeUnless { it.isAnimatedArtwork() }

/**
 * Colour of the secondary text in the track and time rows. Over animated artwork the page is a mesh
 * of the sleeve's own colours and can be bright, which turns the body grey into a smudge, so the text
 * becomes a veil of white instead. Unspecified elsewhere: the style's own text style decides.
 */
internal fun NowPlayingContentState.secondaryTextColor(): Color =
    if (screenData.canvasData?.isAnimatedArtwork() == true) Color.White.copy(alpha = 0.7f) else Color.Unspecified

// Backdrop behind the player. A dark surface rather than pure black: #000000 reads as a hole
// next to the artwork-tinted gradient and cards, which is why Spotify sits its player on a
// near-black surface instead. Used for the gradient's end colour, the fade-to target and the
// area below the gradient so all three match exactly and leave no seam.
internal val PlayerBackdropColor = Color(0xFF121212)

/**
 * Drag the Pager by exactly the consumed finger delta, capped at one neighbouring page. Pager's
 * fling is disabled: release sends the player skip once and animates only the remaining distance
 * with [ArtworkPagerSnapAnimation]. No velocity decay or spring can overshoot and pull the cover
 * back. The shell keeps the visual track on the old page until both player and Pager agree.
 *
 * (fix) 手势仲裁(2026-11-16,用户报"下拉关闭半截还能触发左右切封面")两层修复:
 * ①方向支配 slop:库层 draggable(Horizontal) 的 slop 判定只看主轴 |x|(foundation
 *   TouchSlopDetector 主轴规则,竖向分量完全不参与),下拉开局带一点横向漂移就会抢先认领
 *   指针、把整条下拉劫持成横向滑动。自定义探测改为累计 x/y、总位移过 slop 时判 |x|>|y|
 *   才认领横拖;竖向主导直接弃权、零消费,自然交还 sheet/verticalScroll。
 * ②下拉/回弹期缴械:enabled 挂上 !isPullingDown——sheet 处于下拉跟手或弹回动画(offset>8)
 *   时不接单,半截态/回弹窗内的触碰不再被横滑吃掉。
 * 认领后消费位移饿死祖先,同 draggable 语义。
 *
 * (fix 2026-11-17)未认领阶段**不得**做 Final 通道复核(曾在循环内对同一事件再
 * await 一次 Final pass 查祖先消费):快手势事件背靠背时,这种"一事件双 pass 等待"
 * 会打乱祖先 sheet 拖拽的事件时序——封面区起手的竖向快扫 sheet 只跟 ~16px 就死在
 * 半路(速度 1249px/s 却无任何关页决策,模拟器 SheetVeto 日志实锤;删掉双看后同手势
 * vel=1240/off=131/confirm 放行关页)。方向支配裁决本身已足够:竖向主导在 slop 处
 * break 弃权,祖先认领后 positionChange() 归零、total 不再增长,不会误认领。
 */
@Composable
internal fun Modifier.artworkDragPager(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
): Modifier {
    val pager = state.artworkPagerState
    val onUIEvent by rememberUpdatedState(actions.onUIEvent)
    val onDragChanged by rememberUpdatedState(actions.onArtworkDragChanged)
    val onSkipRequested by rememberUpdatedState(actions.onArtworkSkipRequested)
    val isEnabled =
        state.artworkQueue.isNotEmpty() &&
            state.controllerState.repeatState !is RepeatState.One &&
            (!state.artworkMotionInProgress || state.artworkDragInProgress) &&
            !state.isPullingDown
    val enabled by rememberUpdatedState(isEnabled)
    val canNext by rememberUpdatedState(state.controllerState.isNextAvailable)
    val canPrevious by rememberUpdatedState(state.controllerState.isPreviousAvailable)
    val lastIndex by rememberUpdatedState(state.artworkQueue.lastIndex)
    val thresholdPx = with(LocalDensity.current) { 56.dp.toPx() }
    var startPage by remember(pager) { mutableIntStateOf(0) }
    var dragPx by remember(pager) { mutableFloatStateOf(0f) }
    var snapHapticArmed by remember(pager) { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val dragState = rememberDraggableState { delta ->
        val pageWidth = (pager.layoutInfo.pageSize + pager.layoutInfo.pageSpacing).toFloat()
        if (pageWidth > 0f) {
            val next = (dragPx + delta).coerceIn(
                if (canNext) -pageWidth else 0f,
                if (canPrevious) pageWidth else 0f,
            )
            val consumed = next - dragPx
            dragPx = next
            if (snapHapticArmed && (dragPx <= -thresholdPx || dragPx >= thresholdPx)) {
                snapHapticArmed = false
                HapticFeedback.tap()
            } else if (!snapHapticArmed && dragPx > -thresholdPx && dragPx < thresholdPx) {
                snapHapticArmed = true
            }
            pager.dispatchRawDelta(-consumed)
        }
    }

    // 松手落位(原 draggable onDragStopped 同构):过 56dp 线发一次跳歌请求 + 240ms 单向收敛
    fun settleAfterDrag() {
        val target =
            when {
                dragPx <= -thresholdPx && canNext -> startPage + 1
                dragPx >= thresholdPx && canPrevious -> startPage - 1
                else -> startPage
            }.coerceIn(0, lastIndex)
        scope.launch {
            try {
                if (target != startPage) {
                    // Previous would restart the current song after a few seconds; a right drag
                    // always means the previous track, as it did before this gesture rewrite.
                    onSkipRequested(target)
                    onUIEvent(if (target > startPage) UIEvent.Next else UIEvent.SkipToPrevious)
                }
                pager.animateScrollToPage(target, animationSpec = ArtworkPagerSnapAnimation)
            } finally {
                onDragChanged(false)
            }
        }
    }

    // 手势被取消(指针消失):不复位会留下半页偏移+dragInProgress 卡 true
    fun snapBackAfterCancel() {
        dragPx = 0f
        scope.launch {
            try {
                pager.animateScrollToPage(startPage, animationSpec = ArtworkPagerSnapAnimation)
            } finally {
                onDragChanged(false)
            }
        }
    }

    return pointerInput(pager) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var dragging = false
            var total = Offset.Zero
            val slop = viewConfiguration.touchSlop
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Main)
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null) {
                    if (dragging) snapBackAfterCancel()
                    break
                }
                if (!change.pressed) {
                    if (dragging) settleAfterDrag()
                    break
                }
                if (dragging) {
                    // 已认领:横分量全权跟手并消费(饿死祖先 sheet,同 draggable 语义)
                    dragState.dispatchRawDelta(change.positionChange().x)
                    change.consume()
                    continue
                }
                // 未认领:累计 unconsumed 位移,过 slop 后按**带余量的方向支配**裁决
                total += change.positionChange()
                if (total.getDistance() >= slop) {
                    val ax = abs(total.x)
                    val ay = abs(total.y)
                    when {
                        // 横向认领:|x| 须领先清晰余量(slop/2)。2026-11-17 真机死手势根因:
                        // 起手方向天然抖动,过 slop 瞬间 |x| 略>|y|(如 22 vs 18)就会把竖向
                        // 快扫误认领成横滑、消费掉全部剩余事件——sheet 一片事件拿不到
                        // (off=0 无 confirm 页面不动)=真机体感"下滑失灵";直线注入的
                        // adb 手势 |x|/|y| 比例恒定进不了这个窄带,模拟器复现不了
                        // (input motionevent 构造起手横漂才复现,SheetVeto 日志实锤)。
                        ax > ay + slop / 2f && enabled -> {
                            dragging = true
                            startPage = pager.settledPage
                            dragPx = 0f
                            snapHapticArmed = true
                            onDragChanged(true)
                            dragState.dispatchRawDelta(total.x) // slop 段并入首帧(框架 overSlop 同款)
                        }
                        // 竖向弃权:|y| 领先清晰余量,或累计已大仍不明(对角拖延)——关页
                        // 手势优先于切歌,不明判竖。零消费交还 sheet/verticalScroll。
                        ay > ax + slop / 2f || total.getDistance() > slop * 4f -> break
                        // else:两轴接近(|x| 略领先但在余量内)——等待:继续累计、不消费
                        // 零副作用,后续事件让支配关系明朗(真横滑 |x| 两三帧内拉开;
                        // 真竖滑 |y| 反超)。等待期 sheet 的拖拽在并行累计,竖向意图
                        // 它自己会先接手,本探测随后在竖向分支弃权退场。
                    }
                }
            }
        }
    }
}


/** Monotonic page transition shared by transport buttons and artwork swipes. */
internal val ArtworkPagerSnapAnimation: AnimationSpec<Float> =
    tween(
        durationMillis = 240,
        easing = LinearOutSlowInEasing,
    )

/** 迷你播放条原有的拉断回弹；与全屏封面 Pager 的单向吸附刻意分离。 */
internal val ArtworkSnapSpring: AnimationSpec<Float> =
    spring(
        dampingRatio = 0.38f,
        stiffness = 700f,
    )

private val RICH_SYNC_TIMESTAMP_REGEX = Regex("""<\d{2}:\d{2}\.\d{2,3}>\s*""")
private val WHITESPACE_REGEX = Regex("""\s+""")

// Word-by-word lyrics carry a timestamp per word; replace each with a space
// (not ""), then collapse — otherwise the words run together.
// Shared by every Now Playing content style (Spotify + M3 Expressive).
internal fun String.stripRichSyncTimestamps(): String =
    replace(RICH_SYNC_TIMESTAMP_REGEX, " ")
        .replace(WHITESPACE_REGEX, " ")
        .trim()

/**
 * Codec label for the Apple Music style's progress-bar badge. Derived from the stream's
 * mimeType (e.g. `audio/webm; codecs="opus"`, `audio/mp4; codecs="mp4a.40.2"`) rather than the
 * itag, which the two YouTube audio families always encode as one of these two codecs. Returns
 * null for anything else so the badge hides instead of showing a guess.
 */
internal fun String?.toAudioCodecLabel(): String? {
    // Fed NewFormatEntity.codecs — "opus", or "mp4a.40.2" for AAC. The regex that fills that
    // column falls back to the WHOLE mimeType when it fails to match, so both shapes have to be
    // recognised here; "aac" covers the Piped path, which reports the codec by name.
    // 网易流按 mimeType 归一成 "flac"/"mp3" 存进同一列(见 StreamRepositoryImpl 网易分支)。
    val codec = this ?: return null
    return when {
        codec.contains("opus", ignoreCase = true) -> "OPUS"
        codec.contains("mp4a", ignoreCase = true) || codec.contains("aac", ignoreCase = true) -> "AAC"
        codec.contains("flac", ignoreCase = true) -> "FLAC"
        codec.contains("mp3", ignoreCase = true) || codec.contains("mpeg", ignoreCase = true) -> "MP3"
        else -> null
    }
}

/**
 * "154 kbps · 48 kHz" — the Apple Music style's quality line, read off the format YouTube served
 * for the track now playing: its `bitrate` (the figure the Info sheet prints in bps) and its
 * `sampleRate`. A figure the format does not carry is dropped rather than guessed, and null comes
 * back when neither is known, so the line hides instead of showing a placeholder.
 */
internal fun NewFormatEntity?.toAudioQualityLabel(): String? {
    val format = this ?: return null
    val parts =
        buildList {
            format.bitrate?.takeIf { it > 0 }?.let { add("${(it / 1000.0).roundToInt()} kbps") }
            format.sampleRate?.takeIf { it > 0 }?.let { add(it.toKhzLabel()) }
        }
    return parts.joinToString(" · ").takeIf { it.isNotEmpty() }
}

// 48000 → "48 kHz", 44100 → "44.1 kHz": one decimal, and none when it would be ".0".
private fun Int.toKhzLabel(): String {
    val tenths = (this + 50) / 100
    return if (tenths % 10 == 0) "${tenths / 10} kHz" else "${tenths / 10}.${tenths % 10} kHz"
}

/**
 * Everything a Now Playing content layer reads. The shell ([com.maxrave.simpmusic.ui.screen.player.NowPlayingScreenContent])
 * owns the ViewModel collection, palette animation, sheets/dialogs and gesture state machines;
 * a content composable only renders from this snapshot.
 */
@Stable
class NowPlayingContentState(
    val screenData: NowPlayingScreenData,
    val controllerState: ControlState,
    // (perf) The 50 ms position snapshot does NOT live here on purpose: a TimeLine field made this
    // whole object new twenty times a second, re-executing every style's tree on each tick. The
    // flow is the only timeline channel — the widgets that actually render position (the three
    // styles' playback controls, the Apple lyric strip's sweep) collect it inside themselves.
    val timelineFlow: StateFlow<TimeLine>,
    val likeStatus: Boolean,
    // The add-to-YouTube-Liked request is still waiting for YouTube.
    val youTubeLikePending: Boolean,
    val castState: GenericCastState,
    val shouldShowVideo: Boolean,
    /** 当前歌曲是否来自网易；用于元数据加载前也能立即应用源特有 UI 规则。 */
    val isNeteaseSong: Boolean,
    /** 下拉跟手激活中(壳层维护):拖动期间冻结重效果层(模糊/波形滚动)——iOS 控制中心
     *  同款降级渲染,拖动是低频交互,视觉降级无感知,换每帧满帧。 */
    val isPullingDown: Boolean = false,
    /** 播客节目(队列指纹判定):歌曲红心对节目无效(524),三主题红心隐藏 */
    val isPodcastSong: Boolean = false,
    /** 网易 MV(媒体 id=NETEASE_MV_ 哨兵):MV 不进歌单(官方同款,歌单只装歌曲)——
     *  "添加到歌单"按钮三处(Spotify/M3E 控制行+AM 队列药丸)置灰,与播客同款 */
    val isNeteaseMv: Boolean = false,
    /** 云盘队列(NETEASE_CLOUD_DISK 哨兵):评论端点对云盘 id 无效(与相似/歌词同族),
     *  三主题评论入口置灰,点击 toast"无法评论云盘歌曲"(壳层 onShowNeteaseComments 拦) */
    val isCloudDiskQueue: Boolean = false,
    /** 非完整挂载云盘歌/播客:歌词与一起听不可用——按钮置灰不可点,壳层拦手势
     *  (onShowFullscreenLyrics/全局歌词请求都过 cloudFeaturesBlocked 门) */
    val cloudFeaturesBlocked: Boolean = false,
    /** 云盘歌完整挂载(真实艺人 id):评论区对其开放(2026-10-10 用户定)——
     *  非完整挂载仍置灰+toast */
    val cloudFullyMounted: Boolean = true,
    /** 非完整挂载云盘歌(不含播客):经典/MD 主题 below-fold 词卡+信息卡塌缩
     *  (2026-10-10 用户定"不能下拉")——内容塌了滚动钳制自动回弹,无需手势拦截 */
    val cloudLyricsBlocked: Boolean = false,
    /** 云盘私人文件(未匹配曲库,core 显式挂载标记 false;标记缺席退艺人形状启发式):
     *  写类语义未验证——三主题快捷"加歌单"置灰禁用,与三点菜单 isCloudPrivateFile
     *  同一判据(旧持久化队列标记缺席时靠 songEntity 艺人空兜底,见壳层注释) */
    val cloudPrivateFile: Boolean = false,
    /** 红心=云端账号状态;该源未登录时置灰(onLoginRequired 提示) */
    val likeEnabled: Boolean = true,
    val remoteLikeState: RemoteSongLikeState,
    val isUserLoggedIn: Boolean,
    val artworkQueue: List<Track>,
    /**
     * 每页的稳定 key(videoId + 同 id 出现序号)。不能直接用 videoId(队列可含重复歌,
     * Compose key 必须唯一),更不能掺 index(重排后 key 变=页面销毁重建=封面闪一下
     * 别的歌)。出现序号在重排后可能互换,但同 id 两首内容相同,视觉无差。
     */
    val artworkPageKeys: List<String> = emptyList(),
    val currentOrderIndex: Int,
    /** Pager 已经落稳、用户此刻实际看到的页面。文字和颜色只跟它走。 */
    val visualOrderIndex: Int,
    val artworkPagerState: PagerState,
    val artworkDragInProgress: Boolean,
    /** 播放器触发的程序化翻页期间为 true；封面据此锁住可见位图。 */
    val artworkMotionInProgress: Boolean,
    val startColor: Animatable<Color, AnimationVector4D>,
    val endColor: Animatable<Color, AnimationVector4D>,
    val spotShadowColor: Color,
    val gradientOffset: GradientOffset,
    val sliderTrackColor: Color,
    /** The colour of the light in the "Crossfading" label, from the cover. */
    val crossfadeLight: State<Color>,
    /** The covers of the crossfade that is running, or of the last one. */
    val outgoingCover: String?,
    val incomingCover: String?,
    val sliderValue: Float,
    /** Draws the bar from the outgoing song's length to this one's: a slider shows `sliderHandover.shown(sliderValue / 100f)`. */
    val sliderHandover: SliderHandover,
    val currentLyricLineIndex: Int,
    val showControlLayout: Boolean,
    val controlLayoutAlpha: Float,
    val showHideMiddleLayout: Boolean,
    val shouldShowToolbar: Boolean,
    val isInPipMode: Boolean,
    val mainScrollState: ScrollState,
    val isExpanded: Boolean,
    val dismissIcon: ImageVector,
    /** "154 kbps · 48 kHz" for the stream now playing, or null while unknown — see [toAudioQualityLabel]. */
    val audioQualityLabel: String? = null,
    /** AM 进度条时间行旁的编解码徽章(OPUS/AAC/FLAC/MP3);见 toAudioCodecLabel。 */
    val audioCodecLabel: String? = null,
    /**
     * The user's lyrics delay, applied at read time. [currentLyricLineIndex] already has it baked in;
     * this is for anything that times WITHIN a line (the Apple Music lyric strip's word sweep).
     */
    val lyricsOffsetMs: Long = 0L,
    /**
     * Width / height of the video now playing, 16:9 until the player knows it. Every style sizes
     * its video frame from this one value, so a frame and the spacer that measures it cannot drift.
     */
    val videoAspectRatio: Float = 16f / 9,
    /**
     * The YouTube id of the track playing, "Video" prefix stripped, or null before anything plays.
     * Read off the media item rather than the queue's track, which is null while the queue restored
     * at startup is still being rebuilt: the same id the comments sheet uses.
     */
    val videoId: String? = null,
) {
    val visualTrack: Track?
        get() = artworkQueue.getOrNull(visualOrderIndex)

    val displayTitle: String
        get() = visualTrack?.title ?: screenData.nowPlayingTitle

    val displayArtistName: String
        get() =
            visualTrack
                ?.artists
                ?.joinToString(", ") { it.name }
                ?.takeIf { it.isNotBlank() }
                ?: screenData.artistName

    val displayIsExplicit: Boolean
        get() = visualTrack?.isExplicit ?: screenData.isExplicit
}

/**
 * Everything a Now Playing content layer can do. All callbacks land in the shell, which owns
 * the ViewModel, the navController and the sheet/dialog visibility flags.
 */
@Stable
class NowPlayingContentActions(
    val onUIEvent: (UIEvent) -> Unit,
    val onArtworkDragChanged: (Boolean) -> Unit = {},
    val onArtworkSkipRequested: (Int) -> Unit = {},
    val onSeekToQueueIndex: (Int) -> Unit,
    val onArtworkBitmap: (ImageBitmap) -> Unit,
    /**
     * Spotify 主题:邻页翻成当前页后,让壳层 startColor 平滑收敛到该页自己的按页渐变色。
     * 否则邻页的 per-page backdrop 层随
     * "current 跳过 Layer 0"的设计关掉,露出还停在**上一首歌**颜色的壳层渐变,调色板
     * 重新生成后才从旧色动画到新色——滑切瞬间背景会出现旧色平台。
     */
    val onSnapPaletteColor: (Color) -> Unit = {},
    val onSliderChange: (Float) -> Unit = {},
    val onSliderChangeFinished: () -> Unit = {},
    val onToggleControls: () -> Unit,
    val onNavigateToArtist: () -> Unit,
    val onOpenListenTogether: () -> Unit,
    /** Upstream: adds the track to the user's YouTube "Liked Music" (glyph button next to the heart). */
    val onAddToYouTubeLiked: () -> Unit = {},
    /** 网易歌:打开评论列表弹窗(详情卡评论数点击) */
    val onShowNeteaseComments: () -> Unit = {},

    val onShowMoreSheet: () -> Unit,
    val onShowQueue: () -> Unit,
    val onShowInfo: () -> Unit,
    val onShowAddToPlaylist: () -> Unit,
    val onSetRemoteLiked: (Boolean) -> Unit,
    /** 未登录源上的红心点击:给"需要登录"提示而不是打注定失败的请求 */
    val onLoginRequired: () -> Unit = {},
    /** Opens the comments sheet for the track playing. (fork:评论统一适配前默认空实现) */
    val onShowComments: () -> Unit = {},
    /** Opens the comments sheet with [draft] already in its box (the SoundCloud style's emoji). */
    val onWriteComment: (draft: String) -> Unit = {},
    val onShowFullscreenLyrics: () -> Unit,
    val onShowVoteDialog: () -> Unit,
    /** Writes the lyrics timing offset — the same value Settings › Lyrics edits. */
    val onLyricsOffsetChange: (Int) -> Unit,
    val onEnterFullscreenVideo: () -> Unit,
    val onDismiss: () -> Unit,
    val onToolbarVisibilityChange: (Boolean) -> Unit,
    /** Reorders the queue. `from`/`to` are absolute indices into [NowPlayingContentState.artworkQueue]. */
    val onMoveQueueItem: (from: Int, to: Int) -> Unit,
    /** Removes one queue entry. `index` is an absolute index into [NowPlayingContentState.artworkQueue]. */
    val onRemoveQueueItem: (index: Int) -> Unit,
    /** Opens the full song sheet for one queue entry; `index` is absolute, as above. */
    val onQueueItemMore: (index: Int, track: Track) -> Unit,
)

/**
 * (perf) 只取 [TimeLine.total] 的低频读法(每首歌才变一次):歌词卡时间戳点击这类只在
 * 点击时需要时长的位置用,避免为它收整条 50ms 的 position 流、把所在面板拖进逐帧重组。
 */
@Composable
internal fun StateFlow<TimeLine>.collectTotalMs(): State<Long> =
    map { it.total }.distinctUntilChanged().collectAsStateWithLifecycle(0L)
