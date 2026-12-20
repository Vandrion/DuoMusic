package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.maxrave.common.ITAG
import com.maxrave.common.QUALITY
import com.maxrave.common.VIDEO_QUALITY
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.hapticTapFeedback
import com.maxrave.simpmusic.expect.ui.DesktopMiniPlayerClearance
import com.maxrave.simpmusic.expect.ui.VerticalScrollBar
import com.maxrave.simpmusic.extension.barBlurStyle
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.SettingGroup
import com.maxrave.simpmusic.ui.component.SettingItem
import com.maxrave.simpmusic.ui.icon.ArrowDropDown
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.MediaQualityViewModel
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.media_quality
import simpmusic.composeapp.generated.resources.media_quality_artwork
import simpmusic.composeapp.generated.resources.media_quality_download_fold_note
import simpmusic.composeapp.generated.resources.media_quality_kbps
import simpmusic.composeapp.generated.resources.media_quality_mobile
import simpmusic.composeapp.generated.resources.media_quality_note
import simpmusic.composeapp.generated.resources.media_quality_rate
import simpmusic.composeapp.generated.resources.media_quality_rate_premium
import simpmusic.composeapp.generated.resources.media_quality_same_as_wifi
import simpmusic.composeapp.generated.resources.media_quality_section_audio
import simpmusic.composeapp.generated.resources.media_quality_section_download
import simpmusic.composeapp.generated.resources.media_quality_section_video
import simpmusic.composeapp.generated.resources.media_quality_streaming
import simpmusic.composeapp.generated.resources.media_quality_video_shared_note
import simpmusic.composeapp.generated.resources.media_quality_wifi
import simpmusic.composeapp.generated.resources.netease
import simpmusic.composeapp.generated.resources.netease_quality_exhigh
import simpmusic.composeapp.generated.resources.smaller_artwork_mobile
import simpmusic.composeapp.generated.resources.smaller_artwork_mobile_description

/** The kbps written in a `QUALITY` label ("Medium - 129kps"), or null. */
internal fun qualityKbps(label: String): Int? = Regex("""(\d+)kps""").find(label)?.groupValues?.get(1)?.toIntOrNull()

/** The name part of a `QUALITY` label: "High Opus - 256kps (YT Premium)" → "High Opus". */
private fun qualityName(label: String): String = label.substringBefore(" - ")

/** A NetEase tier without its bracketed note: "极高（320kbps）" → "极高", "超清母带（VIP）" → "超清母带". */
internal fun neteaseTierName(label: String): String = label.replace(Regex("""\s*[(（][^()（）]*[)）]\s*$"""), "").trim()

/** [key] as the tier's full localized name; an unknown or unloaded one reads as the default, 极高. */
@Composable
internal fun neteaseTierLabel(key: String?): String =
    key?.let { NETEASE_QUALITY_OPTIONS[it] }?.let { stringResource(it) } ?: stringResource(Res.string.netease_quality_exhigh)

/** Which setting the picker is changing. */
private enum class QualitySetting {
    YOUTUBE_AUDIO,
    YOUTUBE_AUDIO_MOBILE,
    NETEASE_AUDIO,
    NETEASE_AUDIO_MOBILE,
    VIDEO,
    VIDEO_MOBILE,
    DOWNLOAD_AUDIO,
    DOWNLOAD_VIDEO,
}

/** One row of the picker; [note] is the line under the title, if it has one. */
private data class PickerOption(
    val value: String,
    val title: String,
    val note: String? = null,
)

/** What the picker opened from a chip shows: its title, its rows and the value in effect. */
private data class QualityPicker(
    val title: String,
    val options: List<PickerOption>,
    val selected: String,
)

/**
 * Media quality, as a matrix instead of one list per setting (fork, 2026-12-20): each chip shows
 * the value in effect for one setting and opens a single-choice picker. Audio is per source; video
 * and the download tier are one setting for both sources. Desktop has no mobile data, so its chips
 * are the Wi-Fi ones alone, captioned "Streaming".
 */
@Composable
fun MediaQualityScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: MediaQualityViewModel = koinViewModel(),
) {
    val audio by viewModel.audio.collectAsStateWithLifecycle()
    val audioMobile by viewModel.audioMobile.collectAsStateWithLifecycle()
    val neteaseAudio by viewModel.neteaseAudio.collectAsStateWithLifecycle()
    val neteaseAudioMobile by viewModel.neteaseAudioMobile.collectAsStateWithLifecycle()
    val neteaseLoggedIn by viewModel.neteaseLoggedIn.collectAsStateWithLifecycle()
    val audioDownload by viewModel.audioDownload.collectAsStateWithLifecycle()
    val video by viewModel.video.collectAsStateWithLifecycle()
    val videoMobile by viewModel.videoMobile.collectAsStateWithLifecycle()
    val videoDownload by viewModel.videoDownload.collectAsStateWithLifecycle()
    val smallerArtwork by viewModel.smallerArtwork.collectAsStateWithLifecycle()
    val hasMobileData = getPlatform() != Platform.Desktop
    val audioCaption = stringResource(Res.string.media_quality_section_audio)
    val videoCaption = stringResource(Res.string.media_quality_section_video)
    val downloadCaption = stringResource(Res.string.media_quality_section_download)
    val wifiCaption = stringResource(if (hasMobileData) Res.string.media_quality_wifi else Res.string.media_quality_streaming)
    val mobileCaption = stringResource(Res.string.media_quality_mobile)
    val sameAsWifi = stringResource(Res.string.media_quality_same_as_wifi)
    var picking by remember { mutableStateOf<QualitySetting?>(null) }
    val title = stringResource(Res.string.media_quality)
    val listState = rememberLazyListState()
    val hazeState = rememberHazeState()
    val showPinnedBar by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val listSidePadding = 16.dp

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = innerPadding,
            modifier =
                Modifier
                    .padding(horizontal = listSidePadding)
                    .hazeSource(hazeState),
        ) {
            item(key = "top") {
                Column {
                    // Settings' in-list toolbar, stretched back across the list's side margin.
                    SettingTopBar(
                        onBack = { navController.navigateUp() },
                        title = title,
                        windowInsets = WindowInsets(0),
                        modifier =
                            Modifier.layout { measurable, constraints ->
                                val bleed = listSidePadding.roundToPx()
                                val width = constraints.maxWidth + 2 * bleed
                                val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                                layout(constraints.maxWidth, placeable.height) { placeable.place(-bleed, 0) }
                            },
                    )
                    Text(
                        text = stringResource(Res.string.media_quality_note),
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            item(key = "audio") {
                SettingGroup(title = audioCaption) {
                    QualitySettingRow(name = "YouTube Music") {
                        QualityChip(
                            caption = wifiCaption,
                            value = kbpsLabel(audio),
                            modifier = chipWidth(hasMobileData),
                            onClick = { picking = QualitySetting.YOUTUBE_AUDIO },
                        )
                        if (hasMobileData) {
                            QualityChip(
                                caption = mobileCaption,
                                value = if (audioMobile.isEmpty()) sameAsWifi else kbpsLabel(audioMobile),
                                modifier = chipWidth(hasMobileData),
                                onClick = { picking = QualitySetting.YOUTUBE_AUDIO_MOBILE },
                            )
                        }
                    }
                    if (neteaseLoggedIn) {
                        QualitySettingRow(name = stringResource(Res.string.netease), divider = true) {
                            QualityChip(
                                caption = wifiCaption,
                                value = neteaseTierName(neteaseTierLabel(neteaseAudio)),
                                modifier = chipWidth(hasMobileData),
                                onClick = { picking = QualitySetting.NETEASE_AUDIO },
                            )
                            if (hasMobileData) {
                                QualityChip(
                                    caption = mobileCaption,
                                    value =
                                        if (neteaseAudioMobile.isEmpty()) {
                                            sameAsWifi
                                        } else {
                                            neteaseTierName(neteaseTierLabel(neteaseAudioMobile))
                                        },
                                    modifier = chipWidth(hasMobileData),
                                    onClick = { picking = QualitySetting.NETEASE_AUDIO_MOBILE },
                                )
                            }
                        }
                    }
                }
            }
            item(key = "video") {
                // One setting for YouTube videos and NetEase MVs alike: they already read the same keys.
                SettingGroup(
                    title = videoCaption,
                    footer = { FooterText(Res.string.media_quality_video_shared_note) },
                ) {
                    QualitySettingRow(name = null) {
                        QualityChip(
                            caption = wifiCaption,
                            value = video,
                            modifier = chipWidth(hasMobileData),
                            onClick = { picking = QualitySetting.VIDEO },
                        )
                        if (hasMobileData) {
                            QualityChip(
                                caption = mobileCaption,
                                value = videoMobile.ifEmpty { sameAsWifi },
                                modifier = chipWidth(hasMobileData),
                                onClick = { picking = QualitySetting.VIDEO_MOBILE },
                            )
                        }
                    }
                }
            }
            item(key = "download") {
                // 下载音频 = 网易在线音质同款 8 档(含 VIP 档),网易直传降级链兜底,YT 折 itag——与设置页
                // 旧「下载音质」行同梯,不用上游 YT 梯(档位对不上)
                SettingGroup(
                    title = downloadCaption,
                    footer = { FooterText(Res.string.media_quality_download_fold_note) },
                ) {
                    QualitySettingRow(name = null) {
                        QualityChip(
                            caption = audioCaption,
                            value = neteaseTierName(neteaseTierLabel(audioDownload)),
                            modifier = chipWidth(hasMobileData),
                            onClick = { picking = QualitySetting.DOWNLOAD_AUDIO },
                        )
                        QualityChip(
                            caption = videoCaption,
                            value = videoDownload,
                            modifier = chipWidth(hasMobileData),
                            onClick = { picking = QualitySetting.DOWNLOAD_VIDEO },
                        )
                    }
                }
            }
            if (hasMobileData) {
                item(key = "artwork") {
                    SettingGroup(title = stringResource(Res.string.media_quality_artwork)) {
                        SettingItem(
                            title = stringResource(Res.string.smaller_artwork_mobile),
                            subtitle = stringResource(Res.string.smaller_artwork_mobile_description),
                            smallSubtitle = true,
                            switch = (smallerArtwork to { viewModel.setSmallerArtwork(it) }),
                        )
                    }
                }
            }
            item(key = "end") {
                EndOfPage()
            }
        }
        VerticalScrollBar(
            scrollState = listState,
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding(), bottom = DesktopMiniPlayerClearance),
        )
        // The pinned copy of the toolbar once the in-list one has scrolled away, as on Settings.
        val barTint = MaterialTheme.colorScheme.background
        AnimatedVisibility(
            visible = showPinnedBar,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
        ) {
            SettingTopBar(
                onBack = { navController.navigateUp() },
                title = title,
                modifier = Modifier.hazeBlur(HazeInput.Sources(hazeState), barBlurStyle(barTint, 0.3f)),
            )
        }
    }

    picking?.let { setting ->
        val neteaseName = stringResource(Res.string.netease)
        val youtubeAudio = youtubeAudioOptions()
        val neteaseQualityOptions = neteaseAudioOptions()
        val videoQualityOptions = videoOptions()
        val picker =
            when (setting) {
                QualitySetting.YOUTUBE_AUDIO -> QualityPicker("YouTube Music · $audioCaption · $wifiCaption", youtubeAudio, audio)
                QualitySetting.YOUTUBE_AUDIO_MOBILE ->
                    QualityPicker("YouTube Music · $audioCaption · $mobileCaption", listOf(PickerOption("", sameAsWifi)) + youtubeAudio, audioMobile)
                QualitySetting.NETEASE_AUDIO -> QualityPicker("$neteaseName · $audioCaption · $wifiCaption", neteaseQualityOptions, neteaseAudio)
                QualitySetting.NETEASE_AUDIO_MOBILE ->
                    QualityPicker(
                        "$neteaseName · $audioCaption · $mobileCaption",
                        listOf(PickerOption("", sameAsWifi)) + neteaseQualityOptions,
                        neteaseAudioMobile,
                    )
                QualitySetting.VIDEO -> QualityPicker("$videoCaption · $wifiCaption", videoQualityOptions, video)
                QualitySetting.VIDEO_MOBILE -> QualityPicker("$videoCaption · $mobileCaption", listOf(PickerOption("", sameAsWifi)) + videoQualityOptions, videoMobile)
                QualitySetting.DOWNLOAD_AUDIO -> QualityPicker("$downloadCaption · $audioCaption", neteaseQualityOptions, audioDownload)
                QualitySetting.DOWNLOAD_VIDEO -> QualityPicker("$downloadCaption · $videoCaption", videoQualityOptions, videoDownload)
            }
        QualityPickerDialog(
            title = picker.title,
            options = picker.options,
            selected = picker.selected,
            onPick = { value ->
                when (setting) {
                    QualitySetting.YOUTUBE_AUDIO -> viewModel.setAudio(value)
                    QualitySetting.YOUTUBE_AUDIO_MOBILE -> viewModel.setAudioMobile(value)
                    QualitySetting.NETEASE_AUDIO -> viewModel.setNeteaseAudio(value)
                    QualitySetting.NETEASE_AUDIO_MOBILE -> viewModel.setNeteaseAudioMobile(value)
                    QualitySetting.VIDEO -> viewModel.setVideo(value)
                    QualitySetting.VIDEO_MOBILE -> viewModel.setVideoMobile(value)
                    QualitySetting.DOWNLOAD_AUDIO -> viewModel.setAudioDownload(value)
                    QualitySetting.DOWNLOAD_VIDEO -> viewModel.setVideoDownload(value)
                }
                picking = null
            },
            onDismiss = { picking = null },
        )
    }
}

/** The chip's share of its row: half of it where a second chip sits beside it, its own width on Desktop. */
@Composable
private fun RowScope.chipWidth(hasMobileData: Boolean): Modifier = if (hasMobileData) Modifier.weight(1f) else Modifier.widthIn(min = 200.dp)

/**
 * One setting of the matrix: the source it is for over its chips, or the chips alone when the
 * setting covers both sources. [divider] draws the hairline the rows of a group are separated by.
 */
@Composable
private fun QualitySettingRow(
    name: String?,
    divider: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (divider) {
                        val y = 0.25.dp.toPx()
                        drawLine(dividerColor, Offset(16.dp.toPx(), y), Offset(size.width, y), strokeWidth = 0.5.dp.toPx())
                    }
                },
    ) {
        if (name != null) {
            Text(
                text = name,
                style = typo().labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/**
 * One value of the matrix: what it is for, the value in effect, and a tap to change it. It sits one
 * step above the group's card; a long value steps its text down instead of wrapping or cutting off.
 */
@Composable
private fun QualityChip(
    caption: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)) {
            Text(
                text = caption,
                style = typo().bodySmall,
                maxLines = 1,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = value,
                    style =
                        typo().bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                        ),
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 13.sp),
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                    imageVector = SimpIcons.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

/** The YouTube ladder as picker rows: the step's name, and its rate with the data an hour of it takes. */
@Composable
private fun youtubeAudioOptions(): List<PickerOption> =
    QUALITY.items.mapIndexed { index, item ->
        val label = item.toString()
        // iOS decodes AAC only, so each step plays its AAC rendition, whose rate the label does not carry.
        val kbps = if (getPlatform() == Platform.iOS) ITAG.aacKbpsOf(QUALITY.itags[index]) else qualityKbps(label)
        val premium = QUALITY.itags[index] in setOf(ITAG.AUDIO_OPUS_HIGH, ITAG.AUDIO_AAC_HIGH)
        PickerOption(
            value = label,
            title = qualityName(label),
            note =
                if (kbps == null) {
                    null
                } else {
                    // Data an hour of streaming takes at this rate: kbps × 3600 / 8 / 1000.
                    stringResource(
                        if (premium) Res.string.media_quality_rate_premium else Res.string.media_quality_rate,
                        kbps.toString(),
                        ((kbps * 3600L / 8 + 500) / 1000).toString(),
                    )
                },
        )
    }

/** The NetEase ladder, the same eight tiers for streaming and for downloads. */
@Composable
private fun neteaseAudioOptions(): List<PickerOption> =
    NETEASE_QUALITY_OPTIONS.entries.map { (key, res) ->
        PickerOption(value = key, title = stringResource(res))
    }

private fun videoOptions(): List<PickerOption> =
    VIDEO_QUALITY.items.map { item ->
        val label = item.toString()
        PickerOption(value = label, title = label)
    }

/** A single-choice list. A row applies at once and closes the picker, as the page's inline radios did. */
@Composable
private fun QualityPickerDialog(
    title: String,
    options: List<PickerOption>,
    selected: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        // 弹窗是独立窗口,不经主窗口的全局触感观察器,自己挂一个
        modifier = Modifier.hapticTapFeedback(),
        title = {
            Text(
                text = title,
                style = typo().titleSmall,
            )
        },
        text = {
            LazyColumn(
                modifier =
                    Modifier
                        .padding(vertical = 6.dp)
                        .heightIn(max = 500.dp),
            ) {
                items(options, key = { it.value }) { option ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onPick(option.value) }
                                .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option.value == selected,
                            onClick = { onPick(option.value) },
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                style = typo().bodyMedium,
                            )
                            if (option.note != null) {
                                Text(
                                    text = option.note,
                                    style = typo().bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun FooterText(text: StringResource) {
    Text(
        text = stringResource(text),
        style = typo().bodySmall,
    )
}
