/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.model

enum class IslandEvent(val id: String, val label: String, val shortLabel: String, val group: String) {
    PLUGGED_IN("battery_plugged_in", "已接入充电器（短暂卡片）", "开始充电", "Power"),
    PLUGGED_OUT("battery_plugged_out", "已拔下充电器", "停止充电", "Power"),
    FULLY_CHARGED("battery_full", "电量已充满", "已充满", "Power"),
    LOW_BATTERY("battery_low", "电量偏低", "低电量", "Power"),
    BATTERY_SAVER("battery_saver", "省电模式", "省电", "Power"),

    WIFI("wifi", "Wi-Fi 已连接（显示网络名称）", "Wi-Fi", "Connectivity"),
    VPN("vpn", "VPN 已连接（显示位置）", "VPN", "Connectivity"),
    WIFI_DISCONNECTED("wifi_disconnected", "Wi-Fi 已断开", "Wi-Fi 断开", "Connectivity"),
    VPN_DISCONNECTED("vpn_disconnected", "VPN 已断开（流量不再受保护）", "VPN 断开", "Connectivity"),
    BLUETOOTH("bluetooth", "蓝牙已连接", "蓝牙", "Connectivity"),
    USB_CONNECTED("usb_connected", "USB 设备已接入", "USB 已接入", "Connectivity"),
    USB_DISCONNECTED("usb_disconnected", "USB 设备已拔出", "USB 已拔出", "Connectivity"),
    HEADPHONES_CONNECTED("headphones_connected", "有线耳机已接入", "耳机已接入", "Connectivity"),
    HEADPHONES_DISCONNECTED("headphones_disconnected", "有线耳机已拔出", "耳机已拔出", "Connectivity"),
    HOTSPOT("hotspot", "热点", "热点", "Connectivity"),

    AIRPLANE_MODE("airplane_mode", "飞行模式开关", "飞行模式", "Modes"),
    RING("ring_mode", "响铃模式", "响铃", "Modes"),
    VIBRATE("vibrate_mode", "振动模式", "振动", "Modes"),
    SILENT("silent_mode", "静音模式", "静音", "Modes"),
    DND("dnd", "勿扰模式开关", "勿扰", "Modes"),
    MODE("mode", "模式（例如驾驶或就寝，Android 15 及以上）", "模式", "Modes"),
    VOLUME("volume", "音量调节", "音量", "Modes"),

    CALL("call", "来电和通话", "通话", "Activities"),
    CALL_ENDED("call_ended", "通话结束（显示通话时长）", "通话结束", "Activities"),
    MUSIC("music", "音乐播放器", "音乐", "Activities"),
    NOTIFICATION("notification", "应用通知", "通知", "Activities"),
    NAVIGATION("navigation", "导航", "导航", "Activities"),
    LIVE_ACTIVITY("live_activity", "实时动态", "实时动态", "Activities"),
    DOWNLOAD("download", "下载", "下载", "Activities"),
    UPLOAD("upload", "上传", "上传", "Activities"),
    BACKUP("backup", "备份与恢复", "备份", "Activities"),
    FILE_COPY_MOVE("file_copy_move", "文件复制与移动", "复制/移动", "Activities"),
    FILE_DELETE("file_delete", "文件删除", "删除文件", "Activities"),
    APP_INSTALL("app_install", "应用安装与更新", "应用安装", "Activities"),
    FLASHLIGHT("flashlight", "手电筒", "手电筒", "Activities"),
    SCREEN_RECORDING("screen_recording", "屏幕录制", "屏幕录制", "Activities"),
    AUDIO_RECORDING("audio_recording", "录音", "录音", "Activities"),
    TIMER("timer", "计时器", "计时器", "Activities"),
    TIMER_FINISHED("timer_finished", "计时结束", "计时结束", "Activities"),
    STOPWATCH("stopwatch", "秒表", "秒表", "Activities"),
    FACE_UNLOCK("face_unlock", "人脸解锁动画", "人脸解锁", "Activities");

    val canSwitchAutoExpand: Boolean get() = this != FACE_UNLOCK

    /**
     * True when the event has its own "hide on the lock screen" switch. Calls never do, a ringing call must stay
     * reachable
     */
    val canHideOnLockScreen: Boolean get() = this != CALL && this != FACE_UNLOCK

    companion object {
        /** Live events that can stay on the island while their own app is open. Timer and stopwatch always hide there. */
        val FOREGROUND_SWITCHABLE: List<IslandEvent> = listOf(
            MUSIC, NAVIGATION, SCREEN_RECORDING, AUDIO_RECORDING, HOTSPOT, LIVE_ACTIVITY,
            DOWNLOAD, UPLOAD, BACKUP, FILE_COPY_MOVE, FILE_DELETE, APP_INSTALL
        )

        /** Music and navigation stay hidden in their own app by default, the rest are shown. */
        val DEFAULT_SHOW_IN_FOREGROUND_IDS: Set<String> = FOREGROUND_SWITCHABLE
            .filter { it != MUSIC && it != NAVIGATION }
            .mapTo(LinkedHashSet()) { it.id }

        val AUTO_EXPAND_BY_DEFAULT: Set<IslandEvent> = setOf(CALL, NOTIFICATION, LOW_BATTERY, VPN_DISCONNECTED, TIMER_FINISHED)

        /**
         * Default of the "no auto-expand" sets: every switchable event outside [AUTO_EXPAND_BY_DEFAULT]. Built from
         * [entries], so an event added later starts off.
         */
        val DEFAULT_NO_AUTO_EXPAND_IDS: Set<String> = entries
            .filter { it.canSwitchAutoExpand && it !in AUTO_EXPAND_BY_DEFAULT }
            .mapTo(LinkedHashSet()) { it.id }

        fun forListenerMode(mode: IslandMode, transferKind: TransferKind = TransferKind.DOWNLOAD): IslandEvent? =
                when (mode) {
            IslandMode.Notification -> NOTIFICATION
            IslandMode.IncomingCall -> CALL
            IslandMode.Music -> MUSIC
            IslandMode.LiveActivity -> LIVE_ACTIVITY
            IslandMode.Navigation -> NAVIGATION
            IslandMode.DownloadUpload -> forTransfer(transferKind)
            IslandMode.Hotspot -> HOTSPOT
            IslandMode.ScreenRecording -> SCREEN_RECORDING
            IslandMode.AudioRecording -> AUDIO_RECORDING
            IslandMode.Timer -> TIMER
            IslandMode.Stopwatch -> STOPWATCH
            else -> null
        }

        fun forTransfer(kind: TransferKind): IslandEvent = when (kind) {
            TransferKind.DOWNLOAD -> DOWNLOAD
            TransferKind.UPLOAD -> UPLOAD
            TransferKind.BACKUP -> BACKUP
            TransferKind.COPY_MOVE -> FILE_COPY_MOVE
            TransferKind.DELETE -> FILE_DELETE
            TransferKind.INSTALL -> APP_INSTALL
        }

        fun forNotification(n: IslandNotification): IslandEvent? = when (n.mode) {
            IslandMode.Empty -> null
            IslandMode.Notification -> NOTIFICATION
            IslandMode.IncomingCall -> CALL
            IslandMode.CallEnded -> CALL_ENDED
            IslandMode.Music -> MUSIC
            IslandMode.Battery -> when (n.category) {
                "battery_plugged_in" -> PLUGGED_IN
                "battery_plugged_out" -> PLUGGED_OUT
                "battery_full" -> FULLY_CHARGED
                "battery_saver" -> BATTERY_SAVER
                "battery_low" -> LOW_BATTERY
                else -> PLUGGED_IN
            }
            IslandMode.LiveActivity -> LIVE_ACTIVITY
            IslandMode.Navigation -> NAVIGATION
            IslandMode.DownloadUpload ->
                if (n.transferKind == TransferKind.DOWNLOAD && n.key.contains("upload", ignoreCase = true)) {
                    UPLOAD
                } else {
                    forTransfer(n.transferKind)
                }
            IslandMode.Hotspot -> HOTSPOT
            IslandMode.Bluetooth -> when (n.category) {
                "wifi" -> WIFI
                "vpn" -> VPN
                "wifi_disconnected" -> WIFI_DISCONNECTED
                "vpn_disconnected" -> VPN_DISCONNECTED
                "usb_connected" -> USB_CONNECTED
                "usb_disconnected" -> USB_DISCONNECTED
                "headphones_connected" -> HEADPHONES_CONNECTED
                "headphones_disconnected" -> HEADPHONES_DISCONNECTED
                else -> DeviceStates.eventOf(n.category) ?: BLUETOOTH
            }
            IslandMode.Flashlight -> FLASHLIGHT
            IslandMode.ScreenRecording -> SCREEN_RECORDING
            IslandMode.AudioRecording -> AUDIO_RECORDING
            IslandMode.Timer -> if (n.timerFinished) TIMER_FINISHED else TIMER
            IslandMode.Stopwatch -> STOPWATCH
            IslandMode.Volume -> VOLUME
        }
    }
}
