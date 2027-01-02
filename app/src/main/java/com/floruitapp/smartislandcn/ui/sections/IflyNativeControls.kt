package com.floruitapp.smartislandcn.ui.sections

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.floruitapp.smartislandcn.service.SmartIslandNotificationListenerService
import com.floruitapp.smartislandcn.ui.isNotificationListenerEnabled
import com.floruitapp.smartislandcn.util.isOverlayAccessibilityServiceEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class IflyEntry(val label: String, val targets: List<Intent>)

private fun Context.iflySettings(): List<IflyEntry> {
    val notifications = getSystemService(NotificationManager::class.java)
    val app = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
    val main = Intent(Settings.ACTION_SETTINGS)
    fun status(enabled: String = "已开启", disabled: String = "未开启", read: () -> Boolean?): String =
        when (runCatching(read).getOrNull()) {
            true -> enabled
            false -> disabled
            null -> "状态未知"
        }
    val listener = status {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            notifications?.isNotificationListenerAccessGranted(
                ComponentName(this, SmartIslandNotificationListenerService::class.java)
            )
        } else isNotificationListenerEnabled(this)
    }
    val battery = status("已豁免", "优化中") {
        getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(packageName)
    }
    val policy = status("已授权", "未授权") { notifications?.isNotificationPolicyAccessGranted }
    val zen = status {
        when (notifications?.currentInterruptionFilter) {
            null, NotificationManager.INTERRUPTION_FILTER_UNKNOWN -> null
            NotificationManager.INTERRUPTION_FILTER_ALL -> false
            else -> true
        }
    }
    val posting = status { notifications?.areNotificationsEnabled() }
    val overlay = status { isOverlayAccessibilityServiceEnabled() }
    return listOf(
        IflyEntry("应用通知 · $posting", listOf(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName), app, main
        )),
        IflyEntry("通知读取 · $listener", listOf(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS), main)),
        IflyEntry("无障碍 · $overlay", listOf(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS), main)),
        IflyEntry("电池 · $battery", listOf(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS), app, main)),
        IflyEntry("勿扰 · $zen", listOf(Intent("android.settings.ZEN_MODE_SETTINGS"), Intent(Settings.ACTION_SOUND_SETTINGS), main)),
        IflyEntry("勿扰控制 · $policy", listOf(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS), main)),
        IflyEntry("系统通知", listOf(Intent("android.settings.NOTIFICATION_SETTINGS"), main)),
        IflyEntry("系统隐私", listOf(Intent(Settings.ACTION_PRIVACY_SETTINGS), main)),
        IflyEntry("应用详情", listOf(app, main))
    )
}

private fun Context.iflyShortcuts(): List<IflyEntry> = buildList {
    val pm = packageManager
    fun shortcut(label: String, pkg: String, action: String? = null, fallback: String? = null) {
        val launch = runCatching { pm.getLaunchIntentForPackage(pkg) }.getOrNull()
        val candidates = listOfNotNull(
            action?.let { Intent(it).setPackage(pkg) }, action?.let { Intent(it) }, launch,
            fallback?.let { Intent(it) }
        ).filter { runCatching { it.resolveActivity(pm) != null }.getOrDefault(false) }
        if (candidates.isNotEmpty()) add(IflyEntry(label, candidates))
    }
    // Omit time / duration and SKIP_UI: the clock asks the user for the details.
    shortcut("设闹钟", "com.android.deskclock", AlarmClock.ACTION_SET_ALARM)
    shortcut("计时器", "com.android.deskclock", AlarmClock.ACTION_SET_TIMER)
    shortcut("录音机", "com.android.soundrecorder", MediaStore.Audio.Media.RECORD_SOUND_ACTION)
    shortcut("投屏", "com.iflytek.aistudy.screencast", fallback = Settings.ACTION_CAST_SETTINGS)
    shortcut("护眼助手", "com.iflytek.eyecareassistant")
    shortcut("翻译", "com.iflytek.aistudyclient.translate")
    shortcut("阅读", "com.iflytek.cbg.aistudy.bookreader")
    shortcut("相册", "com.iflytek.gallery")
}

private fun Context.openIflyEntry(entry: IflyEntry) {
    for ((index, target) in entry.targets.withIndex()) {
        if (runCatching { startActivity(target) }.isSuccess) {
            if (index > 0) Toast.makeText(this, "首选入口不可用，已打开备用入口", Toast.LENGTH_SHORT).show()
            return
        }
    }
    Toast.makeText(this, "当前系统未开放此入口", Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IflyNativeControls() {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var refresh by remember { mutableStateOf(false) }
    val entries by produceState<Pair<List<IflyEntry>, List<IflyEntry>>?>(null, context, lifecycle, refresh) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            value = withContext(Dispatchers.IO) { context.iflySettings() to context.iflyShortcuts() }
        }
    }
    val (permissions, shortcuts) = entries ?: return
    Text("通知与隐私", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (entry in permissions) {
            OutlinedButton(onClick = { context.openIflyEntry(entry) }) { Text(entry.label) }
        }
        OutlinedButton(onClick = { refresh = !refresh }) { Text("刷新状态") }
    }
    if (shortcuts.isNotEmpty()) {
        Text("原生快捷方式", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in shortcuts) {
                OutlinedButton(onClick = { context.openIflyEntry(entry) }) { Text(entry.label) }
            }
        }
    }
}
