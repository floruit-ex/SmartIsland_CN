/*
 * Smart Island CN (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.ui.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.floruitapp.smartislandcn.R
import com.floruitapp.smartislandcn.data.SmartIslandSettings
import com.floruitapp.smartislandcn.model.SwipeAction
import com.floruitapp.smartislandcn.ui.SettingsCard
import com.floruitapp.smartislandcn.ui.components.CollapsibleCard
import androidx.compose.material3.Card

private data class GestureLine(val icon: ImageVector, val gesture: String, val result: String)

private data class GestureGroup(val title: String, val note: String?, val lines: List<GestureLine>)

@Composable
private fun actionText(id: String, default: SwipeAction, enabled: Boolean): String =
    if (!enabled) "已关闭（上方开关）" else getSwipeActionTitle(SwipeAction.fromId(id, default))

@Composable
private fun gestureGroups(settings: SmartIslandSettings): List<GestureGroup> {
    val pill = settings.enablePillSwipeActions
    val card = settings.enableSwipeActions
    val longPress = SwipeAction.fromId(settings.longPressAction, SwipeAction.TogglePill)
    val longPressTitle = getSwipeActionTitle(longPress)
    val longPressText = if (settings.enableAppShortcuts) {
        "长按图标时，震动和柔光表示已就绪：松开打开应用快捷窗口（见下方“快捷启动窗口”），或向左/右滑重新播放当前动态。在中间区域：$longPressTitle。" +
            "如果中间区域避开相机开孔，长按胶囊任意位置也能打开应用。横屏时长按胶囊始终会打开应用。"
    } else {
        "$longPressTitle，胶囊任意位置均可。"
    }
    return listOf(
        GestureGroup(
            title = stringResource(R.string.label_gg_small_pill),
            note = "三个触控区域：左侧图标、相机开孔上方的空白中间区域、右侧图标或数值。滑动跟随手指，松开前拉回即可取消。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按图标（左或右）", "展开该动态；胶囊已自动隐藏时会重新显示。"),
                GestureLine(
                    Icons.Rounded.TouchApp, "点按中间区域",
                    "竖屏且有卡片：一次清除全部卡片。" +
                        "只有空闲小组件或没有活动卡片时：恢复被空闲超时隐藏的卡片（如有）。" +
                        "横屏：点按胶囊任意位置即展开。"
                ),
                GestureLine(Icons.Rounded.Swipe, "向左滑",
                    actionText(settings.pillSwipeLeftAction, SwipeAction.PreviousNotification, pill)),
                GestureLine(Icons.Rounded.Swipe, "向右滑",
                    actionText(settings.pillSwipeRightAction, SwipeAction.NextNotification, pill)),
                GestureLine(Icons.Rounded.ArrowUpward, "向上滑",
                    actionText(settings.pillSwipeUpAction, SwipeAction.DismissCurrent, pill)),
                GestureLine(Icons.Rounded.TouchApp, "长按", longPressText),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_camera_hole),
            note = "当胶囊未覆盖相机开孔时，开孔本身有独立触控区。胶囊覆盖开孔时，上面的中间区域规则适用。刘海模式同样会覆盖开孔。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按相机开孔", "不做任何操作，避免误触打开或关闭卡片。"),
                GestureLine(Icons.Rounded.TouchApp, "长按相机开孔", "执行$longPressTitle（不会打开应用快捷窗口）。"),
                GestureLine(Icons.Rounded.TouchApp, "点按或长按中间区域（被覆盖时）", "点按收起卡片，长按执行$longPressTitle，两侧图标可展开。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_extra_bubbles),
            note = "主胶囊旁边的小圆点，显示其他正在进行的动态。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按第二个气泡", "切换到该动态；若灵动岛已收起则展开。"),
                GestureLine(Icons.Rounded.TouchApp, "卡片有多条通知时点按第二个气泡", "显示三行并打开该应用的其他通知列表；再次点按关闭。"),
                GestureLine(Icons.Rounded.TouchApp, "点按第三个气泡", "切换到该动态；若灵动岛已收起则展开。"),
                GestureLine(Icons.Rounded.TouchApp, "横屏：胶囊位于已打开的卡片旁边", "点按切换到另一张已保存的卡片；支持与主胶囊相同的滑动和长按。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_idle_circle),
            note = "没有任何活动时显示的小圆点（多见于横屏）。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按", "恢复被空闲超时隐藏的卡片；横屏且有卡片打开时，点一下收起全部卡片。"),
                GestureLine(Icons.Rounded.TouchApp, "长按", "执行$longPressTitle（默认隐藏或显示胶囊）。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_idle_widgets),
            note = "没有活动卡片时显示在胶囊上。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按图标或数值", "打开小组件卡片；再次点按关闭。"),
                GestureLine(Icons.Rounded.TouchApp, "点按中间区域", "恢复被隐藏的卡片（如有）。"),
                GestureLine(Icons.Rounded.TouchApp, "点按小组件卡片外侧", "关闭它。"),
                GestureLine(Icons.Rounded.Swipe, "滑动小组件胶囊", "即使关闭胶囊滑动也有效。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_hidden_pill),
            note = "通过长按或自动隐藏隐藏后，其位置仍可点按。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按它的位置", "唤回自动隐藏的胶囊、恢复超时隐藏的卡片，或展开活动卡片。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_expanded_card),
            note = "在已打开的卡片任意位置触摸。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按卡片", "打开该卡片对应的应用。"),
                GestureLine(Icons.Rounded.TouchApp, "点按顶部中间区域", "关闭并收起卡片；在该处长按执行$longPressTitle；两侧图标可切换卡片。"),
                GestureLine(Icons.Rounded.TouchApp, "点按卡片外侧", "先关闭已打开的图片或列表，再收起回小胶囊。"),
                GestureLine(Icons.Rounded.ArrowUpward, "向上滑",
                    actionText(settings.swipeUpAction, SwipeAction.DismissCurrent,
                    card) + "。在多步卡片中会先返回一步。"),
                GestureLine(Icons.Rounded.DeleteSweep, "长按后向上滑",
                    actionText(settings.swipeHoldUpAction, SwipeAction.DismissAll,
                    card) + "。长按片刻感到震动后再滑动。"),
                GestureLine(Icons.Rounded.ArrowDownward, "向下滑", "有全文、图片或表情时显示完整内容。"),
                GestureLine(Icons.Rounded.Swipe, "向左滑",
                    actionText(settings.swipeLeftAction, SwipeAction.None, card)),
                GestureLine(Icons.Rounded.Swipe, "向右滑",
                    actionText(settings.swipeRightAction, SwipeAction.None, card)),
                GestureLine(Icons.Rounded.ArrowDownward, "下拉底部把手", "向下拉底部把手，以悬浮窗打开应用。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_reading),
            note = "向下滑可在全文、预览、缩略图和原图之间逐步切换；查看步骤时普通卡片滑动会暂停。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按箭头", "打开下一步，或将缩略图放大查看。"),
                GestureLine(Icons.Rounded.ArrowDownward, "向下滑", "向消息或图片的下一层深入一步。"),
                GestureLine(Icons.Rounded.ArrowUpward, "向上滑", "返回上一步，不关闭通知。"),
                GestureLine(Icons.Rounded.Swipe, "向左或向右滑", "此处忽略，避免滚动触发误操作。"),
                GestureLine(Icons.Rounded.TouchApp, "点按图片", "直接查看原图，不启动应用。"),
                GestureLine(Icons.Rounded.ArrowUpward, "滚动长文本", "正常滚动消息，不会触发滑动操作。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_same_app_cards),
            note = "当应用有多条通知时，点按第二个气泡打开。",
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按某一行", "切换到该通知卡片。"),
                GestureLine(Icons.Rounded.Swipe, "在列表上拖动", "滚动通知列表。"),
                GestureLine(Icons.Rounded.TouchApp, "再次点按第二个气泡或点按外侧", "关闭列表。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_quick_launch),
            note = "由上方长按打开（需开启应用快捷方式）。灵动岛上没有卡片时，其中的任意拖动都属于窗口。",
            lines = listOf(
                GestureLine(Icons.Rounded.ArrowUpward, "上下滑", "在应用和实用工具页面之间切换，循环往复。"),
                GestureLine(Icons.Rounded.Swipe, "左右滑", "在应用和最近使用之间切换（需开启最近使用）。"),
                GestureLine(Icons.Rounded.TouchApp, "点按应用", "全屏打开。"),
                GestureLine(Icons.Rounded.TouchApp, "长按应用", "应用信息、悬浮窗或分屏；继续拖动可移动位置，或拖到另一个应用上创建文件夹。"),
                GestureLine(Icons.Rounded.TouchApp, "点按外侧", "关闭窗口。"),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.label_gg_utilities),
            note = null,
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, "点按工具块", "执行：手电筒、Wi-Fi、计时器、秒表等；计时器会先询问时长。"),
                GestureLine(Icons.Rounded.ArrowUpward, "在可滚动小组件边缘滑动", "上下滚动的小组件会保留自身滑动，请使用其左右边缘的细条返回应用页面。"),
            )
        ),
    )
}

/** Full list of gestures, grouped by where they happen. */
@Composable
fun GestureReferenceCard(settings: SmartIslandSettings) {
    val groups = gestureGroups(settings)
    SettingsCard {
        Column(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconBadge(Icons.Rounded.Gesture, size = 38)
                Column {
                    Text(
                        text = stringResource(R.string.gesture_ref_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.gesture_ref_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            groups.forEachIndexed { index, group ->
                SettingsDivider(0.25f)
                CollapsibleCard(
                    title = group.title,
                    stateKey = "gesture_ref_group_$index",
                    summary = stringResource(R.string.gesture_ref_group_count, group.lines.size),
                    initiallyExpanded = index == 0,
                    framed = false
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        group.note?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        group.lines.forEach { line ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconBadge(line.icon, size = 30)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = line.gesture,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = line.result,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun IconBadge(icon: ImageVector, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size((size * 0.55f).dp))
    }
}

// The tour for new users: a few steps, 1 idea each

private data class TourStep(val icon: ImageVector, val title: String, val points: List<String>, val tip: String)

@Composable
private fun tourSteps(settings: SmartIslandSettings): List<TourStep> {
    val left = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeLeftAction, SwipeAction.PreviousNotification))
    val right = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeRightAction, SwipeAction.NextNotification))
    val up = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeUpAction, SwipeAction.DismissCurrent))
    val cardUp = getSwipeActionTitle(SwipeAction.fromId(settings.swipeUpAction, SwipeAction.DismissCurrent))
    val cardHold = getSwipeActionTitle(SwipeAction.fromId(settings.swipeHoldUpAction, SwipeAction.DismissAll))
    return listOf(
        TourStep(
            Icons.Rounded.Gesture, "认识你的灵动岛",
            listOf(
                "Smart Island CN 围绕相机开孔显示正在发生的事：来电、音乐、计时器、充电、下载和通知。",
                "它从小小的胶囊开始；其余内容都从那里点按展开。",
                "它需要几项权限才能工作；应用内的“权限”页面会引导你逐项开启。"
            ),
            "还没有卡片？放一首音乐或启动一个计时器，胶囊就会显示它。"
        ),
        TourStep(
            Icons.Rounded.TouchApp, "点按展开",
            listOf(
                "点按胶囊上的图标一次，即可展开为带按钮的完整卡片。",
                "点按胶囊中间相机开孔上方的空白处，可收起全部卡片；卡片已打开时，再次点按同一位置即可关闭。",
                "点按卡片可打开它对应的应用。",
                "点按卡片外任意位置可再次关闭。",
                "点按主胶囊旁的小气泡可切换到该动态。"
            ),
            "胶囊被隐藏时，点按一次即可唤回；直接点按相机开孔本身不会有任何操作。"
        ),
        TourStep(
            Icons.Rounded.Swipe, "滑动胶囊",
            listOf(
                "向左滑：$left。",
                "向右滑：$right。",
                "向上滑：$up。"
            ),
            "灵动岛会跟随你的手指；中途改变主意，拉回即可取消。"
        ),
        TourStep(
            Icons.Rounded.TouchApp, "长按",
            listOf(
                if (settings.enableAppShortcuts) {
                    "长按胶囊打开应用快捷窗口；在“应用快捷方式”里固定常用应用。"
                } else {
                    "长按胶囊可隐藏或显示它。"
                },
                "长按相机开孔本身（当它位于胶囊外）或中间区域：执行普通长按操作，默认是隐藏/显示。",
                "在小小的空闲圆点上长按可隐藏或显示胶囊。"
            ),
            "想让长按只负责隐藏/显示？关闭应用快捷方式，或修改长按动作。"
        ),
        TourStep(
            Icons.Rounded.ArrowUpward, "在已打开的卡片上",
            listOf(
                "向上滑：$cardUp。",
                "长按片刻感到震动后向上滑：$cardHold。",
                "向下滑可逐步打开长文、图片和表情（卡片有时）；向上滑返回上一步。",
                "下拉卡片底部把手，以悬浮窗打开应用。"
            ),
            "卡片上的按钮是应用自身提供的，回复、暂停或停止与通知栏中完全一致。"
        ),
        TourStep(
            Icons.Rounded.Apps, "快捷启动与实用工具",
            listOf(
                "在快捷启动窗口中上下滑动，可在应用和实用工具页面之间切换。",
                "左右滑动可切换到最近使用（需开启最近使用）。",
                "实用工具是一键工具块：手电筒、Wi-Fi、计时器、秒表、截屏等；也可以添加小组件。",
                "上下滚动的小组件左右边缘各有一条细条，可滑回应用页面。"
            ),
            "在“应用快捷方式”里编辑布局。"
        ),
        TourStep(
            Icons.Rounded.Tune, "按你的喜好调整",
            listOf(
                "每个滑动动作都可以在手势页面更改，或直接关闭。",
                "太灵敏或太迟钝？把手势灵敏度设为低、正常或高。",
                "震动强度、动画速度和颜色也都在设置里。"
            ),
            "随时可以从手势页面顶部再次打开本教程。"
        ),
    )
}

@Composable
fun NewUserTour(settings: SmartIslandSettings, onFinish: () -> Unit) {
    val steps = tourSteps(settings)
    var index by rememberSaveable { mutableIntStateOf(0) }
    val step = steps[index.coerceIn(0, steps.lastIndex)]
    val last = index >= steps.lastIndex
    Dialog(onDismissRequest = onFinish, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(12.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "第 ${index + 1} 步，共 ${steps.size} 步",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!last) TextButton(onClick = onFinish) { Text(stringResource(R.string.action_skip)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    steps.indices.forEach { i ->
                        Box(
                            Modifier
                                .height(4.dp)
                                .weight(1f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (i <= index) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(step.icon, size = 48)
                    Text(step.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    step.points.forEach { point ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .padding(top = 7.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(point, style = MaterialTheme.typography.bodyMedium, lineHeight = 20.sp,
                                modifier = Modifier.weight(1f))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(step.tip, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (index > 0) {
                        TextButton(onClick = { index -= 1 }) { Text(stringResource(R.string.action_back)) }
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { if (last) onFinish() else index += 1 }, shape = RoundedCornerShape(14.dp)) {
                        Text(if (last) stringResource(R.string.action_done) else "下一步", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** Card at the top of the Gestures screen that opens the tour. */
@Composable
fun NewUserTourCard(onStart: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onStart),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(Icons.Rounded.Lightbulb, size = 40)
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.desc_new_to_smart_island), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "用一分钟了解手势操作。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(stringResource(R.string.action_start), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
