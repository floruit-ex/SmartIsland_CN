package com.floruitapp.smartislandcn.data

import com.floruitapp.smartislandcn.model.LandscapeLayoutStyle
import org.junit.Assert.*
import org.junit.Test

class IflyLandscapeTest {
    @Test fun noCutoutUsesTopCenterForBothRotations() {
        val raw = SmartIslandSettings(landscapeLayoutStyle = LandscapeLayoutStyle.EDGE,
            landscapePillPosition = SmartIslandSettings.LANDSCAPE_POSITION_LEFT,
            landscapeXOffset = -100f, landscapeCircleXAdjust = 29f)
        assertFalse(raw.forIflyA12(false).showInLandscape)
        val profile = raw.forIflyA12(null)
        assertTrue(profile.showInLandscape)
        assertEquals(LandscapeLayoutStyle.CLASSIC, profile.landscapeLayoutStyle)
        for (reverse in listOf(false, true)) {
            val state = OrientationState(true, 1280f, 800f, reversed = reverse,
                rotationSide = SmartIslandSettings.LANDSCAPE_POSITION_MIDDLE)
            for (active in listOf(false, true)) {
                val result = profile.forOrientation(state, hasContent = active)
                assertEquals(0f, result.xOffset, 0.001f)
                assertEquals(profile.landscapeYOffset, result.yOffset, 0.001f)
                if (active) assertTrue(result.width > result.height)
            }
            assertNull(idleDot(profile, state))
        }
        assertEquals(LandscapeLayoutStyle.EDGE, raw.landscapeLayoutStyle)
    }
}
