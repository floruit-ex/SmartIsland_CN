/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.floruitapp.smartislandcn.R
import com.floruitapp.smartislandcn.ui.components.SegmentedOptionBar
import com.floruitapp.smartislandcn.ui.components.TonalIconBadge
import androidx.compose.material3.Card
import androidx.compose.material3.Switch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MasterPowerCard(
    enabled: Boolean,
    canEnable: Boolean,
    overlayGranted: Boolean,
    notificationGranted: Boolean,
    batteryIgnored: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onSetupPermissionsClick: () -> Unit
) {
    val semantic = MaterialTheme.semanticColors
    val containerColor = if (enabled) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHighest

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDesignTokens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = enabled, enabled = canEnable || enabled, role = Role.Switch, onValueChange = onCheckedChange),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TonalIconBadge(
                    icon = Icons.Rounded.PowerSettingsNew,
                    tint = when {
                        enabled -> MaterialTheme.colorScheme.primary
                        !canEnable -> semantic.warning
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    containerColor = when {
                        enabled -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        !canEnable -> semantic.warningContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    size = 40.dp,
                    iconSize = 24.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.master_switch_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            !canEnable -> stringResource(R.string.master_switch_missing_desc)
                            enabled -> stringResource(R.string.master_switch_active_desc)
                            else -> stringResource(R.string.master_switch_ready_desc)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled,
                    enabled = canEnable || enabled,
                    onCheckedChange = null
                )
            }

            if (!canEnable || !batteryIgnored) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = semantic.warningContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SetupChip(
                                label = stringResource(R.string.setup_chip_accessibility),
                                granted = overlayGranted,
                                onClick = onSetupPermissionsClick
                            )
                            SetupChip(
                                label = stringResource(R.string.setup_chip_notifications),
                                granted = notificationGranted,
                                onClick = onSetupPermissionsClick
                            )
                            if (!batteryIgnored) {
                                SetupChip(
                                    label = stringResource(R.string.setup_chip_battery),
                                    granted = false,
                                    onClick = onSetupPermissionsClick
                                )
                            }
                        }

                        if (!canEnable) {
                            FilledTonalButton(
                                onClick = onSetupPermissionsClick,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.btn_grant_required_permissions),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ThemeModeSelector(selected: String, onSelected: (String) -> Unit) {
    val options = listOf(
        "system" to stringResource(R.string.theme_mode_system),
        "light" to stringResource(R.string.theme_mode_light),
        "dark" to stringResource(R.string.theme_mode_dark)
    )
    SegmentedOptionBar(
        options = options,
        selected = selected,
        onSelect = onSelected
    )
}

@Composable
private fun SetupChip(label: String, granted: Boolean, onClick: () -> Unit) {
    val semantic = MaterialTheme.semanticColors
    val tint = if (granted) semantic.onSuccessContainer else semantic.onWarningContainer
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = if (granted) Icons.Rounded.Check else Icons.Rounded.WarningAmber,
                contentDescription = null,
                modifier = Modifier.size(AssistChipDefaults.IconSize)
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (granted) semantic.successContainer else semantic.warningContainer,
            labelColor = tint,
            leadingIconContentColor = tint
        )
    )
}
