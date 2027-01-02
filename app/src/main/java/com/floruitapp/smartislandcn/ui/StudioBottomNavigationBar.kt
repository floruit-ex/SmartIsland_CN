/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.floruitapp.smartislandcn.R

@Composable
internal fun StudioBottomNavigationBar(
    selectedTab: StudioTab,
    showDemoSection: Boolean,
    onTabSelected: (StudioTab) -> Unit,
    rail: Boolean = false
) {
    val navItems = buildList {
        add(Triple(StudioTab.Studio, Icons.Rounded.FlashOn, R.string.tab_studio))
        add(Triple(StudioTab.Position, Icons.Rounded.Tune, R.string.tab_position))
        if (showDemoSection) add(Triple(StudioTab.Demo, Icons.Rounded.Science, R.string.tab_demo))
        add(Triple(StudioTab.Settings, Icons.Rounded.Settings, R.string.tab_settings))
    }

    if (rail) {
        NavigationRail {
            androidx.compose.foundation.layout.Column(Modifier.verticalScroll(rememberScrollState())) {
                navItems.forEach { (tab, icon, labelRes) ->
                    NavigationRailItem(
                        selected = selectedTab == tab,
                        onClick = { onTabSelected(tab) },
                        icon = { Icon(icon, contentDescription = null) },
                        label = { Text(stringResource(labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        }
        return
    }
    NavigationBar {
        navItems.forEach { (tab, icon, labelRes) ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(stringResource(labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
    }
}
