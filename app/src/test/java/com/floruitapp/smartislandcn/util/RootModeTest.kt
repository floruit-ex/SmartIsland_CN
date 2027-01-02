package com.floruitapp.smartislandcn.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RootModeTest {
    @Test fun restoreKeepsMissingAndDistinctSettings() {
        val snapshot = requireNotNull(AnimationSnapshot.parse("null\n0.75\n1.0\n"))
        assertEquals("null\n0.75\n1.0", snapshot.encode())
        assertEquals(
            "/system/bin/settings delete global window_animation_scale >/dev/null && " +
                "/system/bin/settings put global transition_animation_scale 0.75 && " +
                "/system/bin/settings put global animator_duration_scale 1.0",
            snapshot.writeScript()
        )
    }

    @Test fun rejectUntrustedBackupOrPartialOutput() {
        listOf("1\n1", "1\n1\n1\n1", "1; echo x", "-1", "10.01", "Infinity", "NaN", "1e2", "", " 1")
            .forEach { value ->
                assertNull(AnimationSnapshot.parse(value))
                assertNull(AnimationSnapshot.parse("1\n$value\n1"))
            }
    }

    @Test fun formatKnownDiagnosticsWithoutRawOutput() {
        val report = rootDiagnostics("187\nGood\n314\n3723.14\n0.83\n")
        listOf("187 次", "良好", "31.4 ℃", "1 小时 2 分钟", "0.83").forEach { assertTrue(report.contains(it)) }
        val fallback = rootDiagnostics("-1\nnot-a-status\n9999\n-\nNaN")
        assertFalse(fallback.contains("not-a-status"))
        assertEquals(5, fallback.lines().count { it.endsWith("暂不可用") })
    }
}
