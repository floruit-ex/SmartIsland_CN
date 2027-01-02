package com.floruitapp.smartislandcn.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IflyDeviceRulesTest {
    @Test fun measuredBuildAndExplicitModels() {
        val measured = OemDeviceRules.detectIfly("iFLYTEK", "iFLYTEK", "ctg3", "ctg3", "ctg3")
        assertEquals("iFLY A12", measured?.displayName)
        for (model in listOf("A9", "A12", "A12L", "A13", "A15")) {
            val type = OemDeviceRules.detectIfly("", "科大讯飞", "iFLY-${model.lowercase()}", "ctg3")
            assertEquals("iFLY $model", type?.displayName)
            assertEquals(type, OemDeviceRules.resolveEffectiveDevice("IFLY_$model"))
        }
    }

    @Test fun onlyMeasuredOrExplicitA12PanelsUseTopCenter() {
        fun panel(model: String, device: String = "ctg3", product: String = "ctg3", brand: String = "iFLYTEK") =
            OemDeviceRules.matchesA12Panel(brand, brand, model, device, product)
        assertTrue(panel("ctg3"))
        assertTrue(panel("iFLY A12"))
        assertFalse(panel("ctg3", brand = "Samsung"))
        assertFalse(panel("A12", brand = "Samsung"))
        assertFalse(panel("ctg3", product = "A12L"))
        for (model in listOf("A9", "A12L", "A13", "A15", "A12Pro", "unknown")) assertFalse(panel(model))
    }

    @Test fun avoidAmbiguousMatches() {
        assertNull(OemDeviceRules.detectIfly("Samsung", "Samsung", "A12", "ctg3"))
        assertEquals(OemDeviceType.IFLY_GENERIC, OemDeviceRules.detectIfly("iflytek", "", "A120", "A12Pro", "ctg30"))
    }

    @Test fun recordingNeedsTrustedSystemTextAndExcludesCastingAndVoice() {
        for (device in OemDeviceType.entries.filter { it.isIfly }) {
            assertTrue(OemDeviceRules.isScreenRecording("com.android.systemui", "正在录制屏幕", device, true))
            assertFalse(OemDeviceRules.isScreenRecording("com.android.systemui", "正在录屏", device, false))
            assertFalse(OemDeviceRules.isScreenRecording("com.iflytek.aistudy.screencast", "capture screen", device))
            assertFalse(OemDeviceRules.isScreenRecording("com.android.soundrecorder", "voice recording", device))
            assertTrue(OemDeviceRules.isAudioRecording("com.android.soundrecorder", "正在录音"))
        }
    }
}
