package com.floruitapp.smartislandcn.ui.sections

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.floruitapp.smartislandcn.data.AppShortcutProvider
import com.floruitapp.smartislandcn.data.LaunchableApp
import com.floruitapp.smartislandcn.service.Partner
import com.floruitapp.smartislandcn.service.PartnerCards
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun PartnerApiSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allowed by PartnerCards.allowed.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<Partner?>(null) }
    var message by remember { mutableStateOf("") }
    Card(Modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = { Text("第三方卡片 API") },
            leadingContent = { Icon(Icons.Rounded.Extension, null) },
            supportingContent = { Text(if (allowed.isEmpty()) "未授权任何应用" else "已授权 ${allowed.size} 个应用") },
            trailingContent = { TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "收起" else "管理") } },
            colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent)
        )
        if (expanded) Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)) {
            Text("仅授权可信应用。授权在本次进程中有效，进程结束后需重新授权。撤销会移除对应卡片。", style = MaterialTheme.typography.bodyMedium)
            allowed.keys.sorted().forEach { pkg ->
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(pkg, Modifier.weight(1f))
                    TextButton(onClick = { PartnerCards.revoke(context, pkg) }) { Text("撤销") }
                }
            }
            if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.error)
            Row {
                FilledTonalButton(onClick = { message = ""; picking = true }) { Text("添加应用") }
                TextButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://floruit-ex.github.io/SmartIsland_CN/api/"))) }
                        .onFailure { message = "无法打开文档，请检查浏览器。" }
                }) { Text("接口文档") }
            }
        }
    }
    if (picking) {
        var query by remember { mutableStateOf("") }
        val apps by produceState<List<LaunchableApp>?>(null, context) {
            value = withContext(Dispatchers.IO) { runCatching { AppShortcutProvider.installedApps(context) }.getOrDefault(emptyList()) }
        }
        AlertDialog(onDismissRequest = { picking = false }, title = { Text("选择接入应用") }, text = {
            Column {
                OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true, label = { Text("搜索应用或包名") })
                val choices = apps.orEmpty().filter { it.packageName !in allowed && (it.label.contains(query, true) || it.packageName.contains(query, true)) }
                if (apps == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                else if (choices.isEmpty()) Text("没有可选的应用")
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(choices, key = { it.packageName }) { app ->
                        TextButton(onClick = {
                            picking = false
                            scope.launch {
                                confirm = withContext(Dispatchers.IO) { runCatching { PartnerCards.identify(context, app.packageName) }.getOrNull() }
                                if (confirm == null) message = "无法确认应用身份，或该应用与其他应用共享用户编号。"
                            }
                        }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(app.label.take(48)); Text(app.packageName, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { picking = false }) { Text("取消") } })
    }
    confirm?.let { app ->
        AlertDialog(onDismissRequest = { confirm = null }, title = { Text("允许发送卡片？") }, text = {
            Text("${app.pkg}\n\n可在灵动岛显示、更新和撤下自己的卡片。内容可能出现在锁屏，请勿发送敏感信息。不能读取其他通知或执行 Root 操作。")
        }, confirmButton = { Button(onClick = { PartnerCards.grant(app); confirm = null }) { Text("允许") } },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("取消") } })
    }
}
