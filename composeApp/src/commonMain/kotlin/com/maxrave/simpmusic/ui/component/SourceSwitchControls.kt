/*
 * 音源切换的共享交互件:长按手势 + 标准下拉菜单。
 * 扁平导航栏和液态玻璃导航栏的搜索按钮共用同一套逻辑,避免三处复制。
 */
package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maxrave.domain.source.MusicSource
import com.maxrave.simpmusic.expect.HapticFeedback
import com.maxrave.simpmusic.ui.icon.Check
import com.maxrave.simpmusic.ui.icon.NeteaseCloudMusic
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.YouTubeMusic
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.netease

/**
 * 通用长按:按住超过系统长按时长 → 震动 + [onLongPress];短按 → [onTap]。
 * 超时基于绝对 deadline —— 按住不动(无事件流)也能按时触发;
 * 位移容差 touchSlop*3,超过视为滑动,两个回调都不发。
 */
@Composable
fun Modifier.sourceSwitchGesture(
    onLongPress: () -> Unit,
    onTap: () -> Unit,
): Modifier {
    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val start = down.position
            var longPressed = false
            var moved = false
            var lastEventUptime = down.uptimeMillis
            val longPressTimeout = viewConfiguration.longPressTimeoutMillis
            val moveTolerance = viewConfiguration.touchSlop * 3
            while (true) {
                val remaining =
                    if (longPressed) {
                        60_000L
                    } else {
                        (longPressTimeout - (lastEventUptime - down.uptimeMillis)).coerceAtLeast(16L)
                    }
                val event = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                // 显式计时判定:只要挂钟时间过了长按阈值就立即触发,不等事件静默——
                // 真手指按住必然持续流 micro-move(模拟器 60Hz/真机 120Hz),事件一直来,
                // 旧的"withTimeoutOrNull 超时=无事件"分支就永远走不到,长按失效(2026-11-29)
                val nowUptime =
                    event?.changes?.maxOfOrNull { it.uptimeMillis } ?: (lastEventUptime + remaining)
                if (!longPressed && !moved && nowUptime - down.uptimeMillis >= longPressTimeout) {
                    longPressed = true
                    // 长按专属即时震感(全局点击观察器按时长排除了长按,这里不受双重振动影响;
                    // 取代原 LocalHapticFeedback.LongPress,受设置"触感反馈"与系统触摸振动开关共同管控)。
                    // 比当前档位高一档的强调震动:长按弹菜单是低频关键动作,要更突出(用户 2026-09-24)
                    HapticFeedback.tapEmphasized()
                    onLongPress()
                    if (event == null) continue
                }
                if (event == null) continue
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                lastEventUptime = change.uptimeMillis
                if (!change.pressed) {
                    if (!longPressed && !moved) {
                        // 点击路径必须消费 UP:全局触感观察器按"UP 被消费=命中交互控件"判震,
                        // 不消费的话这个按钮的点击震感会被当死区丢掉
                        change.consume()
                        onTap()
                    }
                    break
                }
                if (!longPressed && (change.position - start).getDistance() > moveTolerance) {
                    moved = true
                }
            }
        }
    }
}

/**
 * 搜索圆钮的无障碍语义(UI-CR-07)。手势本体是 [sourceSwitchGesture] 的 pointerInput,
 * TalkBack 看不到也不可激活——这里补 Button 角色、内容描述和点击动作,长按切源以
 * 自定义无障碍动作暴露(读作"操作:切换音源")。三处搜索钮(扁平底栏/玻璃底栏/横屏 rail)共用。
 */
fun Modifier.searchButtonSemantics(
    description: String,
    switchSourceLabel: String,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
): Modifier = semantics {
    contentDescription = description
    role = Role.Button
    onClick(label = description) {
        onTap()
        true
    }
    customActions =
        listOf(
            CustomAccessibilityAction(switchSourceLabel) {
                onLongPress()
                true
            },
        )
}

/** 音源菜单:标准 Material DropdownMenu,锚定在调用方(搜索按钮)上,自动翻到按钮上方弹出 */
@Composable
fun SourceSwitchMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    selectedSource: MusicSource,
    neteaseLoggedIn: Boolean,
    onSourceSelected: (MusicSource) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        // 网易在前(用户 2026-09-20 定序,与库页 chip 顺序一致)
        DropdownMenuItem(
            // 勾选图标对 TalkBack 不可见(无描述),用 selected 语义把当前音源读出来
            modifier = Modifier.semantics { selected = selectedSource == MusicSource.NETEASE },
            text = { Text(stringResource(Res.string.netease)) },
            leadingIcon = {
                Icon(
                    SimpIcons.NeteaseCloudMusic,
                    null,
                    tint = com.maxrave.simpmusic.ui.component.NeteaseBrandRed,
                    modifier = Modifier.size(24.dp),
                )
            },
            trailingIcon = {
                if (selectedSource == MusicSource.NETEASE) Icon(SimpIcons.Check, null)
            },
            // 未登录仍可点:统一在 switchSource 里 toast 提示(2026-09-25 用户定案,
            // 此前 enabled=false 点了毫无反应)
            onClick = {
                onSourceSelected(MusicSource.NETEASE)
                onDismiss()
            },
        )
        DropdownMenuItem(
            modifier = Modifier.semantics { selected = selectedSource == MusicSource.YOUTUBE_MUSIC },
            text = { Text("YouTube Music") },
            leadingIcon = {
                Icon(
                    SimpIcons.YouTubeMusic,
                    null,
                    tint = com.maxrave.simpmusic.ui.component.YouTubeBrandRed,
                    modifier = Modifier.size(24.dp),
                )
            },
            trailingIcon = {
                if (selectedSource == MusicSource.YOUTUBE_MUSIC) Icon(SimpIcons.Check, null)
            },
            onClick = {
                onSourceSelected(MusicSource.YOUTUBE_MUSIC)
                onDismiss()
            },
        )
    }
}
