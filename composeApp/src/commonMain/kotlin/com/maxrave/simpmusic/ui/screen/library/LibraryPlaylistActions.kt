package com.maxrave.simpmusic.ui.screen.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color as GrafColor
import com.maxrave.simpmusic.expect.hapticTapFeedback
import com.maxrave.simpmusic.extension.angledGradientBackground
import com.maxrave.simpmusic.ui.component.SheetSurface
import com.maxrave.simpmusic.expect.ui.LocalAppBackdrop
import com.maxrave.simpmusic.ui.theme.LocalLiquidGlassEnabled
import com.maxrave.simpmusic.ui.component.rememberSurfaceDarkColors
import com.maxrave.simpmusic.ui.icon.Add
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.seed
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.create
import simpmusic.composeapp.generated.resources.create_new_playlist
import simpmusic.composeapp.generated.resources.delete
import simpmusic.composeapp.generated.resources.playlist_name

/**
 * 库页两个云端 tab("您的网易云"/"您的 YouTube Music")"创建的歌单"分区的固定入口:
 * 视觉对齐本地歌单网格的既有新建 tile(种子色渐变+白加号),与
 * [com.maxrave.simpmusic.ui.component.HomeItemContentPlaylist](fillWidth=true) 同足迹——
 * 方形占位块 + 下方标题行;点击弹 [CreatePlaylistDialog]。
 */
@Composable
internal fun CreatePlaylistTile(onClick: () -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClick),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .angledGradientBackground(
                        colors =
                            listOf(
                                seed,
                                Color.White.copy(alpha = 0.8f),
                            ),
                        degrees = 45f,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SimpIcons.Add,
                contentDescription = stringResource(Res.string.create_new_playlist),
                tint = Color.White,
                modifier = Modifier.size(84.dp),
            )
        }
        Text(
            text = stringResource(Res.string.create_new_playlist),
            style = typo().titleSmall,
            // 与本地歌单新建 tile 同款:文字落在页面背景上,跟主题色而非硬编码白
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
        )
    }
}

/**
 * 新建云端歌单弹窗(库页入口,无初始曲目):点"创建"即乐观关闭,成败 toast 由 VM 提示
 * (成功后 VM 静默刷新,新歌单几秒内出现在分区里)。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CreatePlaylistDialog(
    onCreate: (name: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    // 统一底部弹出(用户 2026-11-29:扁平态也和玻璃态一样从下面出来);键盘 inset 走
    // contentWindowInsets=ime(2026-11-29 重测可用)。玻璃可用=SheetSurface 同壳,
    // 否则=M3 原生扁平面(containerColor 按主题 surface 色)
    val glassReady = LocalLiquidGlassEnabled.current && LocalAppBackdrop.current != null
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // 弹窗是独立窗口,不经主窗口 Scaffold 的全局触感观察器,自己挂一个(2026-09-26 规则)
        modifier = Modifier.hapticTapFeedback(),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor =
            if (glassReady) {
                GrafColor.Transparent
            } else {
                rememberSurfaceDarkColors().container
            },
        contentColor = GrafColor.Transparent,
        dragHandle = null,
        scrimColor = GrafColor.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets.ime },
    ) {
        val content: @Composable ColumnScope.() -> Unit = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = stringResource(Res.string.create_new_playlist),
                    style = MaterialTheme.typography.titleMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(text = stringResource(Res.string.playlist_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = stringResource(Res.string.cancel))
                    }
                    TextButton(
                        enabled = name.isNotBlank(),
                        onClick = {
                            val trimmed = name.trim()
                            if (trimmed.isNotEmpty()) {
                                onDismiss()
                                onCreate(trimmed)
                            }
                        },
                    ) {
                        Text(text = stringResource(Res.string.create))
                    }
                }
            }
        }
        if (glassReady) {
            SheetSurface(content = content)
        } else {
            content()
        }
    }
}

/**
 * 库页云端 tab("您的网易云"/"您的 YouTube Music")分区标题,两 tab 同一份(原两份私有
 * 拷贝已合并,防再漂移):小号大写标题+圆角卡内容,行尾 [trailing] 动作位挂
 * "创建的歌单"的 + 新建钮(PlaylistAdd)。
 */
@Composable
internal fun SectionHeader(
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

/**
 * 库页移除类操作的确认弹窗(取消收藏歌单/专辑、删除歌单共用,原 NeteaseUnsubscribeDialog
 * 提升共用——YT tab 对齐网易逻辑后两 tab 同款)。取消收藏不是删除,按钮文案用
 * [confirmLabel] 传"确认";真删除(自建歌单)走默认"删除"。
 */
@Composable
internal fun LibraryRemoveConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        containerColor = rememberSurfaceDarkColors().container,
        titleContentColor = rememberSurfaceDarkColors().content,
        textContentColor = rememberSurfaceDarkColors().content,
        title = { Text(text = title) },
        text = { Text(text = message) },
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmLabel ?: stringResource(Res.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.cancel))
            }
        },
    )
}
