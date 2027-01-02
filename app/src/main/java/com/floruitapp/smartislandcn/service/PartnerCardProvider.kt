package com.floruitapp.smartislandcn.service

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Binder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.floruitapp.smartislandcn.data.INotificationRepository
import com.floruitapp.smartislandcn.di.SmartIslandRepositories
import com.floruitapp.smartislandcn.model.IslandNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

internal data class Partner(val pkg: String, val uid: Int, val installed: Long)

/** Grants and cards are deliberately process-local. No secrets or caller-supplied identity. */
internal object PartnerCards {
    private val grants = MutableStateFlow<Map<String, Partner>>(emptyMap())
    val allowed = grants.asStateFlow()
    private val timers = mutableMapOf<String, Runnable>()
    private val lastPost = mutableMapOf<String, Long>()
    private val handler by lazy { Handler(Looper.getMainLooper()) }
    private val idFormat = Regex("[a-zA-Z0-9_-]{1,32}")
    private val forbidden = Regex("[\\p{Cc}\\p{Cf}]")

    @Suppress("DEPRECATION")
    fun identify(context: Context, pkg: String): Partner? {
        val pm = context.packageManager
        val info = pm.getPackageInfo(pkg, 0)
        val uid = info.applicationInfo?.uid ?: return null
        if (pkg == context.packageName || pm.getPackagesForUid(uid)?.singleOrNull() != pkg) return null
        return Partner(pkg, uid, info.firstInstallTime)
    }

    @Synchronized fun grant(partner: Partner) {
        grants.value = grants.value + (partner.pkg to partner)
    }

    @Synchronized fun revoke(context: Context, pkg: String) {
        grants.value = grants.value - pkg
        lastPost.remove(pkg)
        val repo = SmartIslandRepositories.notificationRepository(context)
        timers.keys.filter { it.startsWith("partner:$pkg:") }.forEach { remove(repo, it) }
    }

    private fun remove(repo: INotificationRepository, key: String) {
        timers.remove(key)?.let { handler.removeCallbacks(it) }
        repo.removeNotification(key)
    }

    internal fun validId(id: String) = idFormat.matches(id)
    internal fun validText(value: String, limit: Int) = value.length <= limit && !forbidden.containsMatchIn(value)

    @Synchronized fun dispatch(repo: INotificationRepository, caller: Partner, method: String, json: JSONObject): String {
        if (grants.value[caller.pkg] != caller) return "denied"
        val id = json.opt("id") as? String ?: return "invalid"
        if (!validId(id)) return "invalid"
        val prefix = "partner:${caller.pkg}:"
        val key = prefix + id
        if (method == "v1.dismiss") {
            if (key in timers) remove(repo, key)
            return "ok"
        }
        if (method != "v1.show") return "unsupported"
        val title = json.opt("title") as? String ?: return "invalid"
        val text = (json.opt("text") ?: "") as? String ?: return "invalid"
        val ttl = (json.opt("ttl") ?: 30) as? Int ?: return "invalid"
        val progress = if (json.has("progress")) json.opt("progress") as? Int ?: return "invalid" else null
        if (title.isBlank() || !validText(title, 48) || !validText(text, 160) || ttl !in 5..300 ||
            (progress != null && progress !in 0..100)) return "invalid"
        val now = SystemClock.elapsedRealtime()
        if (now - (lastPost[caller.pkg] ?: -1000L) < 500L) return "rate_limited"
        if (key !in timers && (timers.size >= 12 || timers.keys.count { it.startsWith(prefix) } >= 3)) return "limit"
        lastPost[caller.pkg] = now
        val body = if (progress == null) text else listOf("$progress%", text).filter { it.isNotBlank() }.joinToString(" · ")
        repo.postNotification(IslandNotification(
            key = key, packageName = caller.pkg, appName = caller.pkg,
            title = title.trim(), text = body, timeMillis = System.currentTimeMillis(),
            progress = progress ?: 0, progressMax = if (progress == null) 0 else 100,
            isSilent = true, quietArrival = key in timers
        ), autoExpand = false)
        val expiry = object : Runnable {
            override fun run() = synchronized(this@PartnerCards) {
                if (timers[key] === this) remove(repo, key)
            }
        }
        timers.put(key, expiry)?.let { handler.removeCallbacks(it) }
        handler.postDelayed(expiry, ttl * 1000L)
        return "ok"
    }
}

/** A call-only provider. No database, file access, PendingIntent, settings or privileged command endpoint. */
class PartnerCardProvider : ContentProvider() {
    override fun onCreate() = true
    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val status = try { handle(method, arg) } catch (_: Exception) { "unavailable" }
        return Bundle().apply { putString("status", status); putInt("version", 1) }
    }

    private fun handle(method: String, arg: String?): String {
        val app = context ?: return "unavailable"
        val pkg = callingPackage ?: return "denied"
        val uid = Binder.getCallingUid()
        val caller = PartnerCards.allowed.value[pkg] ?: return "denied"
        if (caller.uid != uid) return "denied"
        val identity = Binder.clearCallingIdentity()
        try {
            if (PartnerCards.identify(app, pkg) != caller) return "denied"
            if (method == "v1.check") return "ok"
            if (method != "v1.show" && method != "v1.dismiss") return "unsupported"
            if (arg == null || arg.length > 2048) return "invalid"
            val json = try { JSONObject(arg) } catch (_: org.json.JSONException) { return "invalid" }
            if (method == "v1.show") {
                val settings = runBlocking { withTimeoutOrNull(1500L) { SmartIslandRepositories.settingsRepository(app).settings.first() } }
                    ?: return "unavailable"
                if (!settings.enabled || !settings.notificationsEnabled || pkg in settings.disabledNotificationPackages) return "disabled"
            }
            return PartnerCards.dispatch(SmartIslandRepositories.notificationRepository(app), caller, method, json)
        } finally {
            Binder.restoreCallingIdentity(identity)
        }
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
}
