/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun ClickableRowItem(
    label: String,
    icon: ImageVector,
    subtitle: String? = null,
    infoDescription: String? = subtitle,
    value: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconBg: Color = iconTint.copy(alpha = 0.14f),
    valueContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
    valueTextColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    onClick: () -> Unit
) {
    val showSubtitle = infoDescription.isNullOrBlank() && !subtitle.isNullOrBlank()
    ListItem(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { TonalIconBadge(icon = icon, tint = iconTint, containerColor = iconBg) },
        headlineContent = { Text(label) },
        supportingContent = if (showSubtitle || !value.isNullOrBlank()) {
            {
                Column {
                    if (showSubtitle) Text(subtitle.orEmpty())
                    if (!value.isNullOrBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = valueContainerColor,
                            contentColor = valueTextColor
                        ) {
                            Text(
                                text = value,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        } else null,
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!infoDescription.isNullOrBlank()) {
                    InfoDescriptionButton(title = label, description = infoDescription)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
            }
        }
    )
}
