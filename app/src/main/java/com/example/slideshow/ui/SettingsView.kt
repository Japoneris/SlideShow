package com.example.slideshow.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.CalendarService
import com.example.slideshow.data.QuickLink
import com.example.slideshow.data.SortOrder

@Composable
fun SettingsView(
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onPickFolder: () -> Unit,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    // Temporary states to allow entering text without triggering instant rebuilds of everything
    var latInput by remember { mutableStateOf(settings.weatherLat.toString()) }
    var lonInput by remember { mutableStateOf(settings.weatherLon.toString()) }
    var cityInput by remember { mutableStateOf(settings.weatherCity) }
    var customIntervalInput by remember { mutableStateOf(settings.transitionIntervalSec.toString()) }

    val context = LocalContext.current
    var calendarGranted by remember { mutableStateOf(CalendarService.hasReadPermission(context)) }
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> calendarGranted = granted }

    var editingLink by remember { mutableStateOf<QuickLink?>(null) }
    var showLinkDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Application Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Card 1: Collection Folder Picker
            SettingsSection(title = "Photo Source Collection") {
                Text(
                    text = "Selected Folder:",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp
                )
                Text(
                    text = settings.folderPathText,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Button(
                    onClick = onPickFolder,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.Folder, contentDescription = "Folder")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select Folder Directory")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card 2: Slideshow Settings
            SettingsSection(title = "Slideshow Parameters") {
                Text(
                    text = "Transition Timing Interval (seconds)",
                    color = Color(0xFF94A3B8),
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
                            label = { Text("$sec sec", color = if (isSelected) Color.White else Color(0xFF94A3B8)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF10B981)
                            )
                        )
                    }

                    OutlinedTextField(
                        value = customIntervalInput,
                        onValueChange = { newValue ->
                            customIntervalInput = newValue
                            newValue.toIntOrNull()?.let {
                                onSettingsChanged(settings.copy(transitionIntervalSec = it))
                            }
                        },
                        label = { Text("Custom Seconds", color = Color(0xFF94A3B8)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(150.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF475569)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Image Display Order",
                    color = Color(0xFF94A3B8),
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
                                    selectedColor = Color(0xFF38BDF8),
                                    unselectedColor = Color(0xFF475569)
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

            // Card: Datetime Configuration
            SettingsSection(title = "Datetime Configuration") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Time", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Display current time on the dashboard", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        }
                        Switch(
                            checked = settings.isTimeEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(isTimeEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF10B981)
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
                                Text("Display seconds in the clock", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                            Switch(
                                checked = settings.showSeconds,
                                onCheckedChange = { onSettingsChanged(settings.copy(showSeconds = it)) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF10B981)
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0x1FFFFFFF), thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Date", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Display current date on the dashboard", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        }
                        Switch(
                            checked = settings.isDateEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(isDateEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF10B981)
                            )
                        )
                    }

                    if (settings.isDateEnabled) {
                        Text("Date Format", color = Color(0xFF94A3B8), fontSize = 14.sp)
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
                                            selectedColor = Color(0xFF38BDF8),
                                            unselectedColor = Color(0xFF475569)
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(label, color = Color.White, fontSize = 14.sp)
                                        Text(pattern, color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card: Quicklinks Configuration
            SettingsSection(title = "Quicklinks") {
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
                            text = "Show the quick links button on the dashboard to open the links panel",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.isQuickLinksEnabled,
                        onCheckedChange = { onSettingsChanged(settings.copy(isQuickLinksEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF10B981)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Card: Quick Links management
                SettingsSection(title = "") {
                    Text(
                        text = "Shortcuts shown in the quick links panel on the dashboard: websites (https://...), phone calls (tel:...) or apps.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (settings.quickLinks.isEmpty()) {
                        Text(
                            text = "No quick links yet",
                            color = Color(0xFF94A3B8),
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
                                        color = Color(0xFF94A3B8),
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
                                        tint = Color(0xFFF87171)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card: Weather Configuration
            SettingsSection(title = "Weather") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Weather Widget",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Show the weather button on the dashboard to display the weather widget",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.isWeatherEnabled,
                        onCheckedChange = { onSettingsChanged(settings.copy(isWeatherEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF10B981)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Weather Widget Location
                SettingsSection(title = "Weather Widget Location") {
                    OutlinedTextField(
                        value = cityInput,
                        onValueChange = {
                            cityInput = it
                            onSettingsChanged(settings.copy(weatherCity = it))
                        },
                        label = { Text("City Name", color = Color(0xFF94A3B8)) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF475569)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = latInput,
                            onValueChange = {
                                latInput = it
                                it.toDoubleOrNull()?.let { lat ->
                                    onSettingsChanged(settings.copy(weatherLat = lat))
                                }
                            },
                            label = { Text("Latitude", color = Color(0xFF94A3B8)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF38BDF8),
                                unfocusedBorderColor = Color(0xFF475569)
                            )
                        )

                        OutlinedTextField(
                            value = lonInput,
                            onValueChange = {
                                lonInput = it
                                it.toDoubleOrNull()?.let { lon ->
                                    onSettingsChanged(settings.copy(weatherLon = lon))
                                }
                            },
                            label = { Text("Longitude", color = Color(0xFF94A3B8)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF38BDF8),
                                unfocusedBorderColor = Color(0xFF475569)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card: Calendar/Agenda Configuration
            SettingsSection(title = "Agenda") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Calendar Widget",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Show the calendar button on the dashboard to display the calendar widget",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.isCalendarEnabled,
                        onCheckedChange = { onSettingsChanged(settings.copy(isCalendarEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF10B981)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Calendar Connection (read-only, via DAVx5 + self-hosted CalDAV)
                SettingsSection(title = "Calendar Connection (DAVx5)") {
                    Text(
                        text = "Calendar events are displayed read-only. Syncing is handled by DAVx5, a free and open-source app that connects to any self-hosted CalDAV server (Nextcloud, Radicale, Baïkal, ...). Events cannot be edited from this app.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    listOf(
                        "1. Install DAVx5 (F-Droid) on this tablet",
                        "2. In DAVx5, add an account with your server URL, username and password (use an app password if available)",
                        "3. Select the calendar collections to sync and enable synchronization",
                        "4. Grant calendar access below — events appear in the calendar widget"
                    ).forEach { step ->
                        Text(
                            text = step,
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (calendarGranted) "Calendar access: granted" else "Calendar access: not granted",
                            color = if (calendarGranted) Color(0xFF10B981) else Color(0xFFFBBF24),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = { calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Grant Calendar Access")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            SettingsSection(title = "Quick Links") {
                Text(
                    text = "Shortcuts shown in the quick links panel on the dashboard: websites (https://...), phone calls (tel:...) or apps.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (settings.quickLinks.isEmpty()) {
                    Text(
                        text = "No quick links yet",
                        color = Color(0xFF94A3B8),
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
                                    color = Color(0xFF94A3B8),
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
                                    tint = Color(0xFFF87171)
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Quick Link")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card 3: Weather Configuration
            SettingsSection(title = "Weather Widget Location") {
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = {
                        cityInput = it
                        onSettingsChanged(settings.copy(weatherCity = it))
                    },
                    label = { Text("City Name", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF475569)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = latInput,
                        onValueChange = {
                            latInput = it
                            it.toDoubleOrNull()?.let { lat ->
                                onSettingsChanged(settings.copy(weatherLat = lat))
                            }
                        },
                        label = { Text("Latitude", color = Color(0xFF94A3B8)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF475569)
                        )
                    )

                    OutlinedTextField(
                        value = lonInput,
                        onValueChange = {
                            lonInput = it
                            it.toDoubleOrNull()?.let { lon ->
                                onSettingsChanged(settings.copy(weatherLon = lon))
                            }
                        },
                        label = { Text("Longitude", color = Color(0xFF94A3B8)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF475569)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card: Calendar Connection (read-only, via DAVx5 + self-hosted CalDAV)
            SettingsSection(title = "Calendar Connection (DAVx5)") {
                Text(
                    text = "Calendar events are displayed read-only. Syncing is handled by DAVx5, a free and open-source app that connects to any self-hosted CalDAV server (Nextcloud, Radicale, Baïkal, ...). Events cannot be edited from this app.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                listOf(
                    "1. Install DAVx5 (F-Droid) on this tablet",
                    "2. In DAVx5, add an account with your server URL, username and password (use an app password if available)",
                    "3. Select the calendar collections to sync and enable synchronization",
                    "4. Grant calendar access below — events appear in the calendar widget"
                ).forEach { step ->
                    Text(
                        text = step,
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (calendarGranted) "Calendar access: granted" else "Calendar access: not granted",
                        color = if (calendarGranted) Color(0xFF10B981) else Color(0xFFFBBF24),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Button(
                        onClick = { calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Grant Calendar Access")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card 4: Screen / Power Saving Schedules (P0)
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
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.isSleepScheduleEnabled,
                        onCheckedChange = { onSettingsChanged(settings.copy(isSleepScheduleEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF10B981)
                        )
                    )
                }

                if (settings.isSleepScheduleEnabled) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Start Hour selector
                        OutlinedTextField(
                            value = "${settings.sleepStartHour.toString().padStart(2, '0')}:${settings.sleepStartMinute.toString().padStart(2, '0')}",
                            onValueChange = {
                                val parts = it.split(":")
                                if (parts.size == 2) {
                                    val h = parts[0].toIntOrNull()
                                    val m = parts[1].toIntOrNull()
                                    if (h in 0..23 && m in 0..59) {
                                        onSettingsChanged(settings.copy(sleepStartHour = h!!, sleepStartMinute = m!!))
                                    }
                                }
                            },
                            label = { Text("Sleep Start (HH:MM)", color = Color(0xFF94A3B8)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF38BDF8)
                            )
                        )

                        // End Hour selector
                        OutlinedTextField(
                            value = "${settings.sleepEndHour.toString().padStart(2, '0')}:${settings.sleepEndMinute.toString().padStart(2, '0')}",
                            onValueChange = {
                                val parts = it.split(":")
                                if (parts.size == 2) {
                                    val h = parts[0].toIntOrNull()
                                    val m = parts[1].toIntOrNull()
                                    if (h in 0..23 && m in 0..59) {
                                        onSettingsChanged(settings.copy(sleepEndHour = h!!, sleepEndMinute = m!!))
                                    }
                                }
                            },
                            label = { Text("Sleep End (HH:MM)", color = Color(0xFF94A3B8)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF38BDF8)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0x113B82F6)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, contentDescription = "Info", tint = Color(0xFF38BDF8))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "During this schedule, the app dims the display backlight entirely and blocks inputs, simulating hardware off. Double tap screen to temporarily override.",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Add / edit quick link dialog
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
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0x1AFFFFFF)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color(0xFF38BDF8),
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}
