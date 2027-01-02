package com.floruitapp.smartislandcn.service

import android.os.Looper
import com.floruitapp.smartislandcn.data.INotificationRepository
import com.floruitapp.smartislandcn.model.IslandNotification
import io.mockk.mockk
import io.mockk.verify
import java.util.concurrent.TimeUnit
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
@LooperMode(LooperMode.Mode.PAUSED)
class PartnerCardsTest {
    @Test fun boundedInput() {
        assertTrue(PartnerCards.validId("task_1-a"))
        assertFalse(PartnerCards.validId("other:task"))
        assertFalse(PartnerCards.validId("a".repeat(33)))
        assertFalse(PartnerCards.validText("abc\n", 48))
        assertFalse(PartnerCards.validText("字".repeat(49), 48))
    }

    @Test fun scopedCardsAndExpiry() {
        val repo = mockk<INotificationRepository>(relaxed = true)
        val caller = Partner("example.one", 12345, 100L)
        val second = Partner("example.two", 12346, 101L)
        val args = JSONObject().put("id", "sync").put("title", "同步").put("ttl", 5).put("progress", 88)
        fun call(p: Partner, method: String) = PartnerCards.dispatch(repo, p, method, args)
        assertEquals("denied", call(caller, "v1.show"))
        PartnerCards.grant(caller)
        PartnerCards.grant(second)
        assertEquals("denied", call(caller.copy(uid = 12346), "v1.show"))
        assertEquals("denied", call(caller.copy(installed = 222L), "v1.show"))
        assertEquals("unsupported", call(caller, "v1.command"))
        args.put("progress", 101)
        assertEquals("invalid", call(caller, "v1.show"))
        args.put("progress", 88)
        assertEquals("ok", call(caller, "v1.show"))
        assertEquals("rate_limited", call(caller, "v1.show"))
        verify(exactly = 1) { repo.postNotification(match<IslandNotification> { it.packageName == caller.pkg && it.progress == 88 && it.actionIntents.isEmpty() }, false) }
        assertEquals("ok", call(second, "v1.dismiss"))
        verify(exactly = 0) { repo.removeNotification(any()) }
        shadowOf(Looper.getMainLooper()).idleFor(5, TimeUnit.SECONDS)
        verify(exactly = 1) { repo.removeNotification("partner:example.one:sync") }
    }
}
