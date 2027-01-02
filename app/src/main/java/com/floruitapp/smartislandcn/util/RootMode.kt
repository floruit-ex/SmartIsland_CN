package com.floruitapp.smartislandcn.util

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal enum class RootAction { ENABLE, DIAGNOSE, FAST, NORMAL, RESTORE }
internal data class RootResult(val enabled: Boolean, val message: String)

// Never interpolate a raw setting or a raw backup into a privileged command.
internal class AnimationSnapshot private constructor(private val values: List<String>) {
    companion object {
        private val literal = Regex("(?:[0-9]|10)(?:\\.[0-9]{1,8})?")
        private val keys = listOf("window_animation_scale", "transition_animation_scale", "animator_duration_scale")
        val readScript = keys.joinToString(" && ") { "/system/bin/settings get global $it" }

        fun parse(text: String): AnimationSnapshot? {
            val values = text.removeSuffix("\n").split('\n')
            if (values.size != keys.size || values.any {
                    it != "null" && (!literal.matches(it) || it.toDouble() > 10.0)
                }) return null
            return AnimationSnapshot(values)
        }
    }

    fun encode() = values.joinToString("\n")

    fun writeScript() = keys.zip(values).joinToString(" && ") { (key, value) ->
        if (value == "null") "/system/bin/settings delete global $key >/dev/null"
        else "/system/bin/settings put global $key $value"
    }
}

private const val DIAGNOSTICS = """
for node in /sys/class/power_supply/battery/cycle_count /sys/class/power_supply/battery/health /sys/class/power_supply/battery/temp /proc/uptime /proc/loadavg; do
    if read -r first rest < "${'$'}node"; then echo "${'$'}first"; else echo '-'; fi
done
"""

internal fun rootDiagnostics(raw: String): String {
    val fields = raw.lines()
    val cycles = fields.getOrNull(0)?.toIntOrNull()?.takeIf { it >= 0 }?.let { "$it 次" }
    val health = when (fields.getOrNull(1)) {
        "Good" -> "良好"
        "Overheat" -> "过热"
        "Cold" -> "过冷"
        "Dead" -> "失效"
        "Overvoltage" -> "过压"
        else -> null
    }
    val temp = fields.getOrNull(2)?.toIntOrNull()?.takeIf { it in -500..1200 }?.let { "${it / 10.0} ℃" }
    val uptime = fields.getOrNull(3)?.substringBefore('.')?.toLongOrNull()?.takeIf { it >= 0 }
        ?.let { "${it / 3600} 小时 ${it / 60 % 60} 分钟" }
    val load = fields.getOrNull(4)?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    return listOf("电池循环" to cycles, "健康状态" to health, "电池温度" to temp,
        "开机时长" to uptime, "近 1 分钟平均负载" to load)
        .joinToString("\n") { (name, value) -> "$name：${value ?: "暂不可用"}" }
}

/** Per-section consent. No persistent grant flag, background probes or persistent shells. */
internal class RootMode {
    private companion object { val lock = Mutex() }
    private var enabled = false
    private class Failure(val reason: String, val disable: Boolean = false) : Exception()

    suspend fun perform(context: Context, action: RootAction): RootResult = withContext(Dispatchers.IO) {
        lock.withLock {
            if (!enabled && action != RootAction.ENABLE) return@withLock RootResult(false, "请先启用 Root 模式。")
            try {
                val message = when (action) {
                    RootAction.ENABLE -> {
                        if (execute(Probe.Identity).trim() != "0") throw Failure("未能验证 Root 身份。", true)
                        enabled = true
                        "本次授权验证成功。"
                    }
                    RootAction.DIAGNOSE -> rootDiagnostics(execute(Probe.Diagnostics))
                    else -> change(context, action)
                }
                RootResult(enabled, message)
            } catch (e: Failure) {
                if (e.disable) enabled = false
                RootResult(enabled, e.reason)
            } catch (_: IOException) {
                RootResult(enabled, "无法读写本机备份，请检查存储空间。")
            } catch (_: SecurityException) {
                enabled = false
                RootResult(false, "系统拒绝访问，Root 模式已关闭。")
            }
        }
    }

    private suspend fun change(context: Context, action: RootAction): String {
        val file = AtomicFile(File(context.noBackupFilesDir, "root-animation-v1"))
        val original = if (file.baseFile.exists() || File("${file.baseFile}.bak").exists()) {
            AnimationSnapshot.parse(file.readFully().decodeToString()) ?: throw Failure("备份无效，已停止修改。")
        } else null
        val target = when (action) {
            RootAction.RESTORE -> original ?: throw Failure("没有需要还原的备份。")
            RootAction.FAST -> checkNotNull(AnimationSnapshot.parse("0.5\n0.5\n0.5"))
            RootAction.NORMAL -> checkNotNull(AnimationSnapshot.parse("1.0\n1.0\n1.0"))
            else -> error("Not an animation action")
        }
        if (original == null) {
            val before = AnimationSnapshot.parse(execute(Probe.Scales))
                ?: throw Failure("当前动画参数不受支持，未修改系统。")
            val stream = file.startWrite()
            try {
                stream.write(before.encode().encodeToByteArray())
                file.finishWrite(stream)
            } catch (e: IOException) {
                file.failWrite(stream)
                throw e
            }
            if (file.readFully().decodeToString() != before.encode()) throw Failure("备份校验失败，未修改系统。")
        }
        val result = execute(Probe.Apply(target))
        if (AnimationSnapshot.parse(result)?.encode() != target.encode()) {
            throw Failure("未能确认全部修改，备份已保留，请检查或还原。")
        }
        if (action == RootAction.RESTORE) {
            file.delete()
            return "已还原原有的三项系统动画设置。"
        }
        return "已修改并核对三项系统动画设置，首次修改前的备份已保留。"
    }

    private sealed class Probe(val script: String) {
        object Identity : Probe("/system/bin/id -u")
        object Diagnostics : Probe(DIAGNOSTICS)
        object Scales : Probe(AnimationSnapshot.readScript)
        class Apply(snapshot: AnimationSnapshot) : Probe(snapshot.writeScript() + " && " + AnimationSnapshot.readScript)
    }

    private suspend fun execute(probe: Probe): String {
        currentCoroutineContext().ensureActive()
        val script = "[ \"${'$'}(/system/bin/id -u)\" = 0 ] || exit 1\n" + probe.script
        val process = try {
            ProcessBuilder("su", "-c", script).redirectError(ProcessBuilder.Redirect.to(File("/dev/null"))).start()
        } catch (_: IOException) {
            throw Failure("无法启动 su，请检查设备是否已 Root。", true)
        }
        try {
            process.outputStream.close()
            if (!process.waitFor(20, TimeUnit.SECONDS)) throw Failure("授权或操作超时，结果未知，已关闭 Root 模式。", true)
            if (process.exitValue() != 0) throw Failure("授权被拒绝、已撤销或命令失败，已关闭 Root 模式。", true)
            // Bounded output; never wait for EOF from a descendant holding the pipe open.
            return process.inputStream.use { input ->
                val size = input.available()
                if (size > 512) throw Failure("返回内容异常，已关闭 Root 模式。", true)
                val bytes = ByteArray(size)
                if (size > 0 && input.read(bytes) != size) throw Failure("读取不完整，已关闭 Root 模式。", true)
                bytes.decodeToString()
            }
        } catch (_: IOException) {
            throw Failure("无法确认操作结果，已关闭 Root 模式。", true)
        } finally {
            if (process.isAlive) process.destroyForcibly()
        }
    }
}
