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
import androidx.compose.material.icons.filled.Refresh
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
import com.example.slideshow.data.SortOrder
import com.example.slideshow.data.TimeInput


@Composable
internal fun SlideshowSettingsScreen(
    settings: AppSettings,
    imageCount: Int,
    isScanning: Boolean,
    onSettingsChanged: (AppSettings) -> Unit,
    onPickFolder: () -> Unit,
    onSyncImages: () -> Unit,
    onBack: () -> Unit
) {
    var sleepStartInput by remember {
        mutableStateOf(TimeInput.format(settings.sleepStartHour, settings.sleepStartMinute))
    }
    var sleepEndInput by remember {
        mutableStateOf(TimeInput.format(settings.sleepEndHour, settings.sleepEndMinute))
    }

    SettingsScaffold(title = "Slideshow Settings", onBack = onBack) {
        SettingsSection(title = "Photo Source Collections") {
            Text(
                text = "Photos from all selected folders are combined. Duplicates in overlapping folders are shown only once. WebDAV mounts from DAVx⁵ and other folder-capable SAF providers can also be selected here.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (settings.folders.isEmpty()) {
                Text(
                    text = "No folders selected",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                settings.folders.forEach { folder ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Folder,
                            contentDescription = null,
                            tint = AppColors.Accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = folder.displayPath,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                onSettingsChanged(
                                    settings.copy(folders = settings.folders - folder)
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Remove ${folder.displayPath}",
                                tint = AppColors.Danger
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$imageCount image${if (imageCount == 1) "" else "s"} indexed" +
                            if (isScanning) " · scanning…" else "",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "New photos are added automatically while the app is open (every 30 seconds and on resume). Sync now rebuilds the collection and removes deleted photos.",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onSyncImages,
                    enabled = !isScanning && settings.folders.isNotEmpty(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Accent)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync now")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onPickFolder,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add folder")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Photo Folder")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Slideshow Parameters") {
            var customIntervalInput by remember { mutableStateOf(settings.transitionIntervalSec.toString()) }

            Text(
                text = "Transition Timing Interval (seconds)",
                color = AppColors.TextMuted,
                fontSize = 14.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(15, 30).forEach { sec ->
                    val isSelected = settings.transitionIntervalSec == sec
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            onSettingsChanged(settings.copy(transitionIntervalSec = sec))
                            customIntervalInput = sec.toString()
                        },
                        label = { Text("$sec sec", color = if (isSelected) Color.White else AppColors.TextMuted) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Success
                        )
                    )
                }

                CommittedTextField(
                    value = customIntervalInput,
                    onValueChange = { customIntervalInput = it },
                    onCommit = {
                        val seconds = customIntervalInput.toIntOrNull()
                        if (seconds != null && seconds > 0 && seconds != settings.transitionIntervalSec) {
                            onSettingsChanged(settings.copy(transitionIntervalSec = seconds))
                        } else if (seconds == null || seconds <= 0) {
                            customIntervalInput = settings.transitionIntervalSec.toString()
                        }
                    },
                    label = "Custom Seconds",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(150.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Image Display Order",
                color = AppColors.TextMuted,
                fontSize = 14.sp
            )

            Column(modifier = Modifier.padding(top = 8.dp)) {
                SortOrder.values().forEach { order ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.sortOrder == order,
                            onClick = { onSettingsChanged(settings.copy(sortOrder = order)) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = AppColors.Accent,
                                unselectedColor = AppColors.Border
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (order) {
                                SortOrder.NAME -> "Alphabetical by file name"
                                SortOrder.DATE_ADDED -> "By Date Added (latest modifications)"
                                SortOrder.DATE_IMAGE -> "By Photograph Metadata Date"
                                SortOrder.RANDOM -> "At Random (Shuffle)"
                            },
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Image Display Mode") {
            Text(
                text = "The display mode also applies when image subsetting is on, so a landscape photo can be fitted to a portrait screen instead of being cropped.",
                color = AppColors.TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(modifier = Modifier.padding(top = 8.dp)) {
                ImageFitMode.values().forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.imageFitMode == mode,
                            onClick = { onSettingsChanged(settings.copy(imageFitMode = mode)) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = AppColors.Accent,
                                unselectedColor = AppColors.Border
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (mode) {
                                ImageFitMode.ZOOM -> "Zoom (crop to fill)"
                                ImageFitMode.BLACK_BORDER -> "Black Border (fit to screen)"
                                ImageFitMode.BLURRED_BACKGROUND -> "Blurred Background (zoom + blur)"
                            },
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Image Subsetting") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Filter by Screen Orientation",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Show only images matching current screen orientation (landscape/portrait). The display mode above still applies.",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = settings.imageSubsettingEnabled,
                    onCheckedChange = { onSettingsChanged(settings.copy(imageSubsettingEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Success
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Datetime Configuration") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show Time", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Display current time on the dashboard", color = AppColors.TextMuted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.isTimeEnabled,
                        onCheckedChange = { onSettingsChanged(settings.copy(isTimeEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AppColors.Success
                        )
                    )
                }

                if (settings.isTimeEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Seconds", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Display seconds in the clock", color = AppColors.TextMuted, fontSize = 12.sp)
                        }
                        Switch(
                            checked = settings.showSeconds,
                            onCheckedChange = { onSettingsChanged(settings.copy(showSeconds = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AppColors.Success
                            )
                        )
                    }
                }

                HorizontalDivider(color = AppColors.CardSubtle, thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show Date", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Display current date on the dashboard", color = AppColors.TextMuted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.isDateEnabled,
                        onCheckedChange = { onSettingsChanged(settings.copy(isDateEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AppColors.Success
                        )
                    )
                }

                if (settings.isDateEnabled) {
                    Text("Date Format", color = AppColors.TextMuted, fontSize = 14.sp)
                    Column {
                        listOf(
                            "EEEE, d MMMM yyyy" to "Full (Monday, 1 January 2026)",
                            "EEE, d MMM yyyy" to "Abbreviated (Mon, 1 Jan 2026)",
                            "dd/MM/yyyy" to "DD/MM/YYYY",
                            "MM/dd/yyyy" to "MM/DD/YYYY",
                            "yyyy-MM-dd" to "YYYY-MM-DD"
                        ).forEach { (pattern, label) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.dateFormat == pattern,
                                    onClick = { onSettingsChanged(settings.copy(dateFormat = pattern)) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = AppColors.Accent,
                                        unselectedColor = AppColors.Border
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(label, color = Color.White, fontSize = 14.sp)
                                    Text(pattern, color = AppColors.TextMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Tablet Sleep Schedule (Simulation)") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Enable Daily Screen Sleep Hours",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fades screen to black to prevent burn-in",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = settings.isSleepScheduleEnabled,
                    onCheckedChange = { onSettingsChanged(settings.copy(isSleepScheduleEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Success
                    )
                )
            }

            if (settings.isSleepScheduleEnabled) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CommittedTextField(
                        value = sleepStartInput,
                        onValueChange = { sleepStartInput = it },
                        onCommit = {
                            val parsed = TimeInput.parse(sleepStartInput)
                            if (parsed != null) {
                                if (parsed.first != settings.sleepStartHour || parsed.second != settings.sleepStartMinute) {
                                    onSettingsChanged(
                                        settings.copy(sleepStartHour = parsed.first, sleepStartMinute = parsed.second)
                                    )
                                }
                            } else {
                                sleepStartInput = TimeInput.format(settings.sleepStartHour, settings.sleepStartMinute)
                            }
                        },
                        label = "Sleep Start (HH:MM)",
                        modifier = Modifier.weight(1f)
                    )

                    CommittedTextField(
                        value = sleepEndInput,
                        onValueChange = { sleepEndInput = it },
                        onCommit = {
                            val parsed = TimeInput.parse(sleepEndInput)
                            if (parsed != null) {
                                if (parsed.first != settings.sleepEndHour || parsed.second != settings.sleepEndMinute) {
                                    onSettingsChanged(
                                        settings.copy(sleepEndHour = parsed.first, sleepEndMinute = parsed.second)
                                    )
                                }
                            } else {
                                sleepEndInput = TimeInput.format(settings.sleepEndHour, settings.sleepEndMinute)
                            }
                        },
                        label = "Sleep End (HH:MM)",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.InfoCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = "Info", tint = AppColors.Accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = SleepSettingsText.SCHEDULE_NOTE,
                            fontSize = 11.sp,
                            color = AppColors.TextMuted
                        )
                    }
                }
            }
        }

        SettingsSection(title = "Photo Location (Privacy)") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Resolve GPS Place Names", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Off by default. When on, photo coordinates are sent to BigDataCloud to display a location in Image Info.",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = settings.isGeocodingEnabled,
                    onCheckedChange = { onSettingsChanged(settings.copy(isGeocodingEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Success
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

