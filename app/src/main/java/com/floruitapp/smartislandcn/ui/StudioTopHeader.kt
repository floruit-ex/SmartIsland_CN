/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.floruitapp.smartislandcn.R
import com.floruitapp.smartislandcn.ui.components.rememberCachedAppIcon

private const val MAX_CONTENT_WIDTH_DP = 640

internal fun contentSidePadding(screenWidthDp: Int): Dp =
    ((screenWidthDp - MAX_CONTENT_WIDTH_DP) / 2).dp.coerceAtLeast(if (screenWidthDp < 600) 16.dp else 24.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StudioTopHeader(
    isIslandEnabled: Boolean,
    canEnable: Boolean,
    onHealthClick: () -> Unit
) {
    val appIcon = rememberCachedAppIcon(LocalContext.current.packageName)
    val config = LocalConfiguration.current
    val compact = config.screenWidthDp < 360 || config.fontScale > 1.3f
    val semantic = MaterialTheme.semanticColors
    val (label, container, foreground) = when {
        !canEnable -> Triple(R.string.status_setup_needed, semantic.warningContainer, semantic.onWarningContainer)
        isIslandEnabled -> Triple(R.string.status_active, semantic.successContainer, semantic.onSuccessContainer)
        else -> Triple(R.string.status_ready, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
    }

    TopAppBar(
        windowInsets = WindowInsets(0, 0, 0, 0),
        navigationIcon = {
            if (!compact && appIcon != null) {
                Image(appIcon, contentDescription = null, modifier = Modifier.size(40.dp).clip(MaterialTheme.shapes.small))
            }
        },
        title = {
            Column {
                Text(stringResource(R.string.app_name), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (config.fontScale <= 1.3f) {
                    Text(
                        stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            FilledTonalButton(
                onClick = onHealthClick,
                modifier = Modifier.widthIn(max = (config.screenWidthDp * 0.45f).dp),
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = container, contentColor = foreground)
            ) {
                Text(stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    )
}
