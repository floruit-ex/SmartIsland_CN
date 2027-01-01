/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.util

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.floruitapp.smartislandcn.R
import com.floruitapp.smartislandcn.data.INotificationRepository
import com.floruitapp.smartislandcn.model.CallEnd
import com.floruitapp.smartislandcn.model.CallEndReason
import com.floruitapp.smartislandcn.model.DeviceStates
import com.floruitapp.smartislandcn.model.DndModes
import com.floruitapp.smartislandcn.model.IslandEvent
import com.floruitapp.smartislandcn.model.IslandMode
import com.floruitapp.smartislandcn.model.IslandNotification
import com.floruitapp.smartislandcn.model.IslandNotificationAction
import com.floruitapp.smartislandcn.model.IslandTimings
import com.floruitapp.smartislandcn.model.ModeKind
import com.floruitapp.smartislandcn.model.VolumeDirection
import com.floruitapp.smartislandcn.model.VolumeStates
import com.floruitapp.smartislandcn.model.VolumeStream
import com.floruitapp.smartislandcn.model.ModeStatus
import com.floruitapp.smartislandcn.model.TransferKind
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

object DemoEvents {
    const val KEY_PREFIX = "demo_"

    private val exceptionHandler = CoroutineExceptionHandler { _, error ->
        AppLogRecorder.e("DemoEvents", "Demo event coroutine failed", error)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main + exceptionHandler)
    private val dismissJobs = ConcurrentHashMap<String, Job>()

    /** Events with a sample card. Face ID is an animation, so it is listed but returns none. */
    val available: List<IslandEvent> = IslandEvent.entries.toList()

    fun isDemoKey(key: String): Boolean = key.startsWith(KEY_PREFIX) || DemoNotification.isDemoKey(key)

    /** Replaces the previous sample of the same event. */
    fun show(
        context: Context,
        repo: INotificationRepository,
        event: IslandEvent,
        autoExpand: Boolean = true,
        batteryWarningMs: Long = IslandTimings.BATTERY_WARNING_CARD_MS
    ) {
        // Face ID is not a card, the Demo tab starts it directly (see DemoSection)
        if (event == IslandEvent.FACE_UNLOCK) return
        // App notifications are posted to the system for real, the listener turns them into the card
        if (event == IslandEvent.NOTIFICATION) {
            DemoNotification.post(context)
            return
        }
        val card = build(context, event) ?: return
        dismissJobs.remove(card.key)?.cancel()
        repo.postNotification(card, autoExpand = autoExpand)
        val lifetime = lifetimeMs(event, batteryWarningMs)
        if (lifetime > 0L) {
            dismissJobs[card.key] = scope.launch {
                runSuspendCatchingLogged("DemoEvents", "Demo card auto-dismiss failed") {
                    delay(lifetime)
                    repo.removeNotification(card.key)
                    dismissJobs.remove(card.key)
                }
            }
        }
    }

    fun clear(repo: INotificationRepository, event: IslandEvent, context: Context? = null) {
        if (event == IslandEvent.NOTIFICATION) context?.let { DemoNotification.cancel(it) }
        val key = keyFor(event)
        dismissJobs.remove(key)?.cancel()
        repo.removeNotification(key)
    }

    fun clearAll(repo: INotificationRepository, context: Context? = null) {
        context?.let { DemoNotification.cancel(it) }
        dismissJobs.values.forEach { it.cancel() }
        dismissJobs.clear()
        repo.notifications.value.filter { isDemoKey(it.key) }.forEach { repo.removeNotification(it.key) }
    }

    fun keyFor(event: IslandEvent): String = KEY_PREFIX + event.id

    internal fun lifetimeMs(
        event: IslandEvent,
        batteryWarningMs: Long = IslandTimings.BATTERY_WARNING_CARD_MS
    ): Long = when (event) {
        IslandEvent.PLUGGED_IN -> IslandTimings.PLUGGED_IN_CARD_MS
        IslandEvent.PLUGGED_OUT -> IslandTimings.UNPLUGGED_CARD_MS
        IslandEvent.LOW_BATTERY, IslandEvent.BATTERY_SAVER, IslandEvent.FULLY_CHARGED -> batteryWarningMs
        IslandEvent.WIFI, IslandEvent.VPN, IslandEvent.USB_CONNECTED, IslandEvent.HEADPHONES_CONNECTED ->
            IslandTimings.CONNECTIVITY_CARD_MS
        IslandEvent.WIFI_DISCONNECTED, IslandEvent.VPN_DISCONNECTED,
        IslandEvent.USB_DISCONNECTED, IslandEvent.HEADPHONES_DISCONNECTED -> IslandTimings.DISCONNECT_CARD_MS
        IslandEvent.VOLUME -> IslandTimings.VOLUME_CARD_MS
        else -> 0L
    }

    private fun build(context: Context, event: IslandEvent): IslandNotification? {
        val cards = DemoCards(keyFor(event), System.currentTimeMillis(), demoNoopIntent(context), context)
        return cards.power(event)
            ?: cards.connectivity(event)
            ?: cards.deviceState(event)
            ?: cards.apps(event)
            ?: cards.transfers(event)
            ?: cards.utilities(event)
    }
}

private class DemoCards(private val key: String, private val now: Long, private val pi: PendingIntent, private val context: Context) {
    private fun button(title: String) = IslandNotificationAction(title = title, pendingIntent = pi)
    private fun battery(category: String, title: String, text: String) = IslandNotification(
        key = key, packageName = "com.android.systemui", appName = "System",
        title = title, text = text, category = category, mode = IslandMode.Battery, timeMillis = now
    )
    private fun transfer(
        kind: TransferKind, pkg: String, app: String, title: String, text: String,
        progress: Int, detail: String
    ) = IslandNotification(
        key = key, packageName = pkg, appName = app, title = title, text = text,
        progress = progress, progressMax = if (progress > 0) 100 else 0,
        mode = IslandMode.DownloadUpload, transferKind = kind, transferDetail = detail, timeMillis = now
    )

    fun power(event: IslandEvent): IslandNotification? = when (event) {
        IslandEvent.PLUGGED_IN -> battery("battery_plugged_in", context.getString(R.string.demo_plugged_title), "78%")
        IslandEvent.PLUGGED_OUT -> battery("battery_plugged_out", context.getString(R.string.label_unplugged), "78%")
        IslandEvent.FULLY_CHARGED -> battery("battery_full", "Fully charged", "100%")
        IslandEvent.LOW_BATTERY -> battery("battery_low", context.getString(R.string.label_low_battery), "15%")
        IslandEvent.BATTERY_SAVER -> battery("battery_saver", "Battery Saver", "18%")
        else -> null
    }

    fun connectivity(event: IslandEvent): IslandNotification? = when (event) {
        IslandEvent.WIFI -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "Wi-Fi",
            title = context.getString(R.string.demo_wifi_title), text = context.getString(R.string.label_connected), category = "wifi",
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.VPN -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "VPN",
            title = context.getString(R.string.demo_vpn_on_title), text = context.getString(R.string.demo_vpn_on_text), category = "vpn",
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.WIFI_DISCONNECTED -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "Wi-Fi",
            title = context.getString(R.string.demo_wifi_title), text = context.getString(R.string.label_disconnected), category = "wifi_disconnected",
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.VPN_DISCONNECTED -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "VPN",
            title = context.getString(R.string.demo_vpn_off_title), text = context.getString(R.string.label_traffic_not_protected), category = "vpn_disconnected",
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.USB_CONNECTED -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "USB",
            title = context.getString(R.string.demo_usb_title), text = context.getString(R.string.label_connected), category = "usb_connected",
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.USB_DISCONNECTED -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "USB",
            title = context.getString(R.string.demo_usb_title), text = context.getString(R.string.label_disconnected), category = "usb_disconnected",
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.HEADPHONES_CONNECTED -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "Headphone",
            title = context.getString(R.string.demo_wired_title), text = context.getString(R.string.label_connected), category = "headphones_connected",
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.HEADPHONES_DISCONNECTED -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "Headphone",
            title = context.getString(R.string.demo_wired_title), text = context.getString(R.string.label_disconnected), category = "headphones_disconnected",
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.BLUETOOTH -> IslandNotification(
            key = key, packageName = "com.android.bluetooth", appName = context.getString(R.string.cd_bluetooth),
            title = context.getString(R.string.demo_earbuds_title), text = context.getString(R.string.label_connected_battery, 82), progress = 82, progressMax = 100,
            mode = IslandMode.Bluetooth, timeMillis = now
        )
        IslandEvent.HOTSPOT -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = context.getString(R.string.cd_hotspot),
            title = context.getString(R.string.demo_hotspot_on_title), text = context.getString(R.string.demo_hotspot_on_text),
            actionIntents = listOf(button("Turn off")),
            mode = IslandMode.Hotspot, timeMillis = now
        )
        IslandEvent.VOLUME -> IslandNotification(
            key = key,
            packageName = "com.android.systemui",
            appName = "System",
            title = VolumeStream.Music.pulseTitle,
            text = "67%",
            category = VolumeStates.encodeCategory(
                stream = VolumeStream.Music,
                direction = VolumeDirection.Up,
                previousPercent = 53,
                muted = false
            ),
            progress = 10,
            progressMax = 15,
            mode = IslandMode.Volume,
            timeMillis = now
        )
        else -> null
    }

    fun deviceState(event: IslandEvent): IslandNotification? {
        val card = when (event) {
            IslandEvent.AIRPLANE_MODE -> DeviceStates.airplane(on = true)
            IslandEvent.RING -> DeviceStates.ringer(DeviceStates.RINGER_MODE_NORMAL)
            IslandEvent.VIBRATE -> DeviceStates.ringer(DeviceStates.RINGER_MODE_VIBRATE)
            IslandEvent.SILENT -> DeviceStates.ringer(DeviceStates.RINGER_MODE_SILENT)
            IslandEvent.DND -> DeviceStates.change(ModeStatus.Off, DndModes.fromFilter(DndModes.FILTER_PRIORITY))
            IslandEvent.MODE -> DeviceStates.change(
                ModeStatus.Off,
                ModeStatus(true, ModeKind.Driving, DndModes.defaultName(ModeKind.Driving), fromRule = true)
            )
            else -> null
        } ?: return null
        return IslandNotification(
            key = key, packageName = "com.android.systemui", appName = event.shortLabel,
            title = card.title, text = card.text, category = card.category,
            mode = IslandMode.Bluetooth, timeMillis = now
        )
    }

    fun apps(event: IslandEvent): IslandNotification? = when (event) {
        IslandEvent.CALL -> IslandNotification(
            key = key, packageName = "com.google.android.dialer", appName = "Phone",
            title = context.getString(R.string.demo_caller_name), text = context.getString(R.string.demo_incoming_call),
            actionIntents = listOf(button("Decline"), button("Answer")),
            mode = IslandMode.IncomingCall, timeMillis = now
        )
        IslandEvent.CALL_ENDED -> IslandNotification(
            key = key, packageName = "com.google.android.dialer", appName = "Phone",
            title = "Alex Morgan", text = "",
            mode = IslandMode.CallEnded, timeMillis = now,
            callEnd = CallEnd(CallEndReason.ByOther, 204_000L)
        )
        IslandEvent.MUSIC -> IslandNotification(
            key = key, packageName = "com.spotify.music", appName = "Music",
            title = context.getString(R.string.demo_music_title), text = context.getString(R.string.demo_music_artist),
            actionIntents = listOf(button("Previous"), button(context.getString(R.string.action_pause)), button("Next")),
            mediaPositionMs = 92_000L, mediaDurationMs = 243_000L, mediaIsPlaying = true,
            mode = IslandMode.Music, timeMillis = now
        )
        IslandEvent.NOTIFICATION -> IslandNotification(
            key = key, packageName = "com.google.android.apps.messaging", appName = "Messages",
            title = context.getString(R.string.demo_msg_title), text = context.getString(R.string.demo_msg_text),
            bigText = "Are we still on for tonight? I booked the table for 8, let me know if that works.",
            mode = IslandMode.Notification, timeMillis = now
        )
        IslandEvent.NAVIGATION -> IslandNotification(
            key = key, packageName = "com.google.android.apps.maps", appName = "Maps",
            title = context.getString(R.string.demo_nav_title), text = context.getString(R.string.demo_nav_text),
            mode = IslandMode.Navigation, timeMillis = now
        )
        IslandEvent.LIVE_ACTIVITY -> IslandNotification(
            key = key, packageName = "com.demo.delivery", appName = "Delivery",
            title = context.getString(R.string.demo_delivery_title), text = context.getString(R.string.demo_delivery_text),
            progress = 60, progressMax = 100,
            mode = IslandMode.LiveActivity, timeMillis = now
        )
        else -> null
    }

    fun transfers(event: IslandEvent): IslandNotification? = when (event) {
        IslandEvent.DOWNLOAD -> transfer(
            TransferKind.DOWNLOAD, "com.android.chrome", "Chrome",
            "holiday-video.mp4", "62% • 4.2 MB/s", 62, "4.2 MB/s • 3 min left"
        )
        IslandEvent.UPLOAD -> transfer(
            TransferKind.UPLOAD, "com.google.android.apps.photos", "Photos",
            "Uploading 24 photos", "35% • 1.8 MB/s", 35, "1.8 MB/s • 6 min left"
        )
        IslandEvent.BACKUP -> transfer(
            TransferKind.BACKUP, "com.whatsapp", "WhatsApp",
            "Backing up chats", "48%", 48, ""
        )
        IslandEvent.FILE_COPY_MOVE -> transfer(
            TransferKind.COPY_MOVE, "com.google.android.apps.nbu.files", "Files",
            "Copying 12 items", "71%", 71, ""
        )
        IslandEvent.FILE_DELETE -> transfer(
            TransferKind.DELETE, "com.google.android.apps.nbu.files", "Files",
            "Deleting 30 files", "Please wait", 0, ""
        )
        IslandEvent.APP_INSTALL -> transfer(
            TransferKind.INSTALL, "com.android.vending", "Play Store",
            "Installing Maps", "55%", 55, ""
        )
        else -> null
    }

    fun utilities(event: IslandEvent): IslandNotification? = when (event) {
        IslandEvent.FLASHLIGHT -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = context.getString(R.string.cd_flashlight),
            title = context.getString(R.string.demo_flashlight_title), text = context.getString(R.string.label_tap_to_turn_off),
            actionIntents = listOf(button("Turn Off")),
            mode = IslandMode.Flashlight, timeMillis = now
        )
        IslandEvent.SCREEN_RECORDING -> IslandNotification(
            key = key, packageName = "com.android.systemui", appName = "Screen recorder",
            title = context.getString(R.string.demo_recording_title), text = context.getString(R.string.demo_recording_text),
            actionIntents = listOf(button("Pause"), button(context.getString(R.string.action_stop))),
            mode = IslandMode.ScreenRecording, timeMillis = now - 12_000L
        )
        IslandEvent.AUDIO_RECORDING -> IslandNotification(
            key = key, packageName = "com.google.android.apps.recorder", appName = "Recorder",
            title = context.getString(R.string.demo_voice_title), text = context.getString(R.string.demo_voice_text),
            actionIntents = listOf(button("Pause"), button(context.getString(R.string.action_stop))),
            mode = IslandMode.AudioRecording, timeMillis = now - 8_000L
        )
        IslandEvent.TIMER -> IslandNotification(
            key = key, packageName = "com.google.android.deskclock", appName = "Clock",
            title = context.getString(R.string.demo_timer_title), text = "05:00",
            actionIntents = listOf(button("Pause"), button(context.getString(R.string.action_stop))),
            mode = IslandMode.Timer, timeMillis = now + 300_000L
        )
        IslandEvent.TIMER_FINISHED -> IslandNotification(
            key = key, packageName = "com.google.android.deskclock", appName = "Clock",
            title = context.getString(R.string.demo_timer_title), text = context.getString(R.string.demo_timer_done_text),
            actionIntents = listOf(button(context.getString(R.string.action_stop))),
            mode = IslandMode.Timer, timeMillis = now, timerFinished = true,
            recordingFrozenMs = 0L
        )
        IslandEvent.STOPWATCH -> IslandNotification(
            key = key, packageName = "com.google.android.deskclock", appName = "Clock",
            title = context.getString(R.string.demo_stopwatch_title), text = context.getString(R.string.demo_stopwatch_text),
            actionIntents = listOf(button("Lap"), button("Pause"), button("Reset")),
            mode = IslandMode.Stopwatch, timeMillis = now - 45_000L
        )
        else -> null
    }
}

private const val NOOP_ACTION = "com.floruitapp.smartislandcn.action.DEMO_NOOP"

/** The do-nothing intent the demo cards carry, shared by the event and landscape demos. */
internal fun demoNoopIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
    context,
    0,
    Intent(NOOP_ACTION).setPackage(context.packageName),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)
