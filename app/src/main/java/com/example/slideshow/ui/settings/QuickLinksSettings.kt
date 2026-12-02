package com.example.slideshow.ui

import com.example.slideshow.ui.theme.AppColors
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.CalendarService
import com.example.slideshow.data.ImageFitMode
import com.example.slideshow.data.QuickLink
import com.example.slideshow.data.QuickLinkBarPosition
import com.example.slideshow.data.QUICK_LINKS_BAR_MAX_OPACITY
import com.example.slideshow.data.QUICK_LINKS_BAR_MIN_OPACITY
import com.example.slideshow.data.SortOrder
import kotlin.math.roundToInt


@Composable
internal fun QuickLinksSettingsScreen(
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    var editingLink by remember { mutableStateOf<QuickLink?>(null) }
    var showLinkDialog by remember { mutableStateOf(false) }

    SettingsScaffold(title = "Quick Links", onBack = onBack) {
        // The links themselves come first: adding and reordering them is by far the
        // most frequent action on this screen.
        SettingsSection(title = "Manage Links") {
            Text(
                text = "Shortcuts shown on the quick links bar: websites (https://...), phone calls (tel:...) or apps.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (settings.quickLinks.isEmpty()) {
                Text(
                    text = "No quick links yet",
                    color = AppColors.TextMuted,
                    fontSize = 13.sp
                )
            } else {
                settings.quickLinks.forEachIndexed { index, link ->
                    val circleColor = quickLinkColor(link.colorHex)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(circleColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = quickLinkIcon(link.icon),
                                contentDescription = null,
                                tint = iconTintFor(circleColor),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = link.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = link.uri,
                                color = AppColors.TextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                val reordered = settings.quickLinks.toMutableList()
                                val moved = reordered[index]
                                reordered[index] = reordered[index - 1]
                                reordered[index - 1] = moved
                                onSettingsChanged(settings.copy(quickLinks = reordered))
                            },
                            enabled = index > 0,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowUp,
                                contentDescription = "Move Up",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                val reordered = settings.quickLinks.toMutableList()
                                val moved = reordered[index]
                                reordered[index] = reordered[index + 1]
                                reordered[index + 1] = moved
                                onSettingsChanged(settings.copy(quickLinks = reordered))
                            },
                            enabled = index < settings.quickLinks.size - 1,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Move Down",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                editingLink = link
                                showLinkDialog = true
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                onSettingsChanged(
                                    settings.copy(
                                        quickLinks = settings.quickLinks.filterNot { it.id == link.id }
                                    )
                                )
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete",
                                tint = AppColors.Danger
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    editingLink = null
                    showLinkDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Quick Link")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Quick Links") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Enable Quick Links",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Show a compact bar of shortcuts (icon and name) on the selected screen edge",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = settings.isQuickLinksEnabled,
                    onCheckedChange = { onSettingsChanged(settings.copy(isQuickLinksEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Success
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Bar position") {
            Text(
                text = "Edge of the screen where the quick links bar is shown. The dashboard makes room for it automatically.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            listOf(
                QuickLinkBarPosition.TOP to "Top",
                QuickLinkBarPosition.LEFT to "Left",
                QuickLinkBarPosition.RIGHT to "Right",
                QuickLinkBarPosition.BOTTOM to "Bottom"
            ).forEach { (position, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSettingsChanged(settings.copy(quickLinksBarPosition = position))
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = settings.quickLinksBarPosition == position,
                        onClick = { onSettingsChanged(settings.copy(quickLinksBarPosition = position)) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = AppColors.Accent,
                            unselectedColor = AppColors.Border
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(label, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Bar appearance") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Bar background opacity",
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${settings.quickLinksBarOpacityPercent}%",
                    color = AppColors.Accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Lower values make the bar more transparent so the photo stays visible behind it.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Slider(
                value = settings.quickLinksBarOpacityPercent.toFloat(),
                onValueChange = {
                    onSettingsChanged(
                        settings.copy(quickLinksBarOpacityPercent = it.roundToInt())
                    )
                },
                valueRange = QUICK_LINKS_BAR_MIN_OPACITY.toFloat()..QUICK_LINKS_BAR_MAX_OPACITY.toFloat(),
                steps = QUICK_LINKS_BAR_MAX_OPACITY - QUICK_LINKS_BAR_MIN_OPACITY - 1,
                colors = SliderDefaults.colors(
                    thumbColor = AppColors.Accent,
                    activeTrackColor = AppColors.Accent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showLinkDialog) {
        QuickLinkEditDialog(
            initial = editingLink,
            onDismiss = { showLinkDialog = false },
            onSave = { link ->
                val updated = if (editingLink == null) {
                    settings.quickLinks + link
                } else {
                    settings.quickLinks.map { if (it.id == link.id) link else it }
                }
                onSettingsChanged(settings.copy(quickLinks = updated))
                showLinkDialog = false
            }
        )
    }
}
