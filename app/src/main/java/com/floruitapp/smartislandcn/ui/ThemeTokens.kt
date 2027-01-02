/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal object AppDesignTokens {
    val CardCornerRadius = 12.dp
    val InnerCornerRadius = 8.dp
    val PillCornerRadius = 14.dp
    val SearchCornerRadius = 28.dp
    val CardPadding = 16.dp
    val GroupSpacing = 12.dp
    val SectionSpacing = 16.dp
}

internal val SmartIslandTypography = Typography()

@Immutable
internal data class AppSemanticColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color
)

internal val LocalAppSemanticColors = staticCompositionLocalOf {
    appSemanticColors(dark = false)
}

internal val MaterialTheme.semanticColors: AppSemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppSemanticColors.current

internal fun appSemanticColors(dark: Boolean): AppSemanticColors {
    return if (dark) {
        AppSemanticColors(
            success = Color(0xFF4ADE80),
            onSuccess = Color(0xFF003919),
            successContainer = Color(0xFF0A4725),
            onSuccessContainer = Color(0xFFA7F3D0),
            warning = Color(0xFFFBBF24),
            onWarning = Color(0xFF422C00),
            warningContainer = Color(0xFF563A00),
            onWarningContainer = Color(0xFFFDE68A),
            info = Color(0xFF60A5FA),
            onInfo = Color(0xFF002F65),
            infoContainer = Color(0xFF163D6E),
            onInfoContainer = Color(0xFFDBEAFE)
        )
    } else {
        AppSemanticColors(
            success = Color(0xFF15803D),
            onSuccess = Color(0xFFFFFFFF),
            successContainer = Color(0xFFDCFCE7),
            onSuccessContainer = Color(0xFF14532D),
            warning = Color(0xFFB45309),
            onWarning = Color(0xFFFFFFFF),
            warningContainer = Color(0xFFFEF3C7),
            onWarningContainer = Color(0xFF78350F),
            info = Color(0xFF1D4ED8),
            onInfo = Color(0xFFFFFFFF),
            infoContainer = Color(0xFFDBEAFE),
            onInfoContainer = Color(0xFF1E3A8A)
        )
    }
}
