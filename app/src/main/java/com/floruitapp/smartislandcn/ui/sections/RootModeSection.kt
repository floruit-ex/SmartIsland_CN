package com.floruitapp.smartislandcn.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.floruitapp.smartislandcn.util.RootAction
import com.floruitapp.smartislandcn.util.RootMode
import com.floruitapp.smartislandcn.util.RootResult
import kotlinx.coroutines.launch

@Composable
internal fun RootModeSection() {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf(false) }
    var session by remember { mutableStateOf(RootMode()) }
    var result by remember { mutableStateOf(RootResult(false, "")) }
    var pending by remember { mutableStateOf<RootAction?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun runAction(action: RootAction) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                result = session.perform(context, action)
            } finally {
                busy = false
            }
        }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Root 模式 · ${if (result.enabled) "已启用" else "已关闭"}",
                    Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "收起" else "展开") }
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (expanded) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("本次启用", Modifier.weight(1f))
                    Switch(checked = result.enabled, enabled = !busy, onCheckedChange = { checked ->
                        if (checked) pending = RootAction.ENABLE else {
                            session = RootMode()
                            result = RootResult(false, "已关闭。系统动画不会自动还原。")
                        }
                    })
                }
                Text("仅限已 Root 的设备。每次操作都会验证权限。要撤销长期授权，请前往 Root 管理器。",
                    style = MaterialTheme.typography.bodySmall)
                if (result.message.isNotEmpty() && !busy) {
                    Text(result.message, style = MaterialTheme.typography.bodyMedium)
                }
                if (result.enabled) {
                    OutlinedButton(onClick = { runAction(RootAction.DIAGNOSE) }, enabled = !busy) {
                        Text("读取电池和运行状态")
                    }
                    Text("系统动画时长", style = MaterialTheme.typography.titleSmall)
                    Text("影响所有应用。关闭模式不会还原；清除数据或卸载前请先还原。",
                        style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { pending = RootAction.FAST }, enabled = !busy) { Text("0.5 倍") }
                        OutlinedButton(onClick = { pending = RootAction.NORMAL }, enabled = !busy) { Text("1 倍") }
                    }
                    TextButton(onClick = { pending = RootAction.RESTORE }, enabled = !busy) { Text("还原首次备份") }
                }
            }
        }
    }

    pending?.let { action ->
        val description = when (action) {
            RootAction.ENABLE -> "将调用 su 验证权限，请在 Root 管理器中授权。仅在你点击时读取本机状态或修改动画，不上传数据。"
            RootAction.RESTORE -> "将用首次备份覆盖当前的窗口动画、过渡动画和动画程序时长设置。核对成功后会删除备份。"
            RootAction.FAST, RootAction.NORMAL -> {
                val scale = if (action == RootAction.FAST) "0.5" else "1"
                "将全系统的窗口动画、过渡动画和动画程序时长统一设为 $scale 倍。首次修改前会在本机备份原值，后续修改不会覆盖备份。"
            }
            RootAction.DIAGNOSE -> return@let
        }
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(if (action == RootAction.ENABLE) "启用 Root 模式？" else "修改系统动画？") },
            text = { Text(description) },
            confirmButton = { TextButton(onClick = { pending = null; runAction(action) }) { Text("确认") } },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("取消") } }
        )
    }
}
