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
import com.example.slideshow.data.CalendarInfo
import com.example.slideshow.data.CalendarService
import com.example.slideshow.data.ImageFitMode
import com.example.slideshow.data.QuickLink
import com.example.slideshow.data.SortOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


@Composable
internal fun AgendaSettingsScreen(
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var calendarGranted by remember { mutableStateOf(CalendarService.hasReadPermission(context)) }
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> calendarGranted = granted }

    // Every calendar the provider exposes (the collections DAVx⁵ syncs to the device).
    var calendars by remember { mutableStateOf<List<CalendarInfo>>(emptyList()) }
    LaunchedEffect(calendarGranted) {
        calendars = if (calendarGranted) {
            withContext(Dispatchers.IO) { CalendarService.queryCalendars(context) }
        } else {
            emptyList()
        }
    }

    // An empty selection means "every calendar", so a collection added later in
    // DAVx⁵ is shown without coming back here. Toggling resolves that shorthand
    // into the explicit list of ids.
    fun setCalendarEnabled(id: Long, enabled: Boolean) {
        val allIds = calendars.map { it.id }.toSet()
        val current = settings.selectedCalendarIds.ifEmpty { allIds }
        val updated = if (enabled) current + id else current - id
        onSettingsChanged(
            settings.copy(selectedCalendarIds = if (updated == allIds) emptySet() else updated)
        )
    }

    SettingsScaffold(title = "Agenda Settings", onBack = onBack) {
        SettingsSection(title = "Calendar Widget") {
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
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = settings.isCalendarEnabled,
                    onCheckedChange = { onSettingsChanged(settings.copy(isCalendarEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Success
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Calendar Connection (DAVx5)") {
            Text(
                text = "Calendar events are displayed read-only. Syncing is handled by DAVx5, a free and open-source app that connects to any self-hosted CalDAV server (Nextcloud, Radicale, Baikal, ...). Events cannot be edited from this app.",
                color = AppColors.TextMuted,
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
                    color = if (calendarGranted) AppColors.Success else AppColors.Warning,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Button(
                    onClick = { calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR) },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Grant Calendar Access")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Calendars shown") {
            val enabledCount = if (settings.selectedCalendarIds.isEmpty()) {
                calendars.size
            } else {
                calendars.count { it.id in settings.selectedCalendarIds }
            }
            Text(
                text = "DAVx⁵ can sync many collections. Switch off the ones you do not need: " +
                    "only events from the enabled calendars are displayed. " +
                    "$enabledCount of ${calendars.size} calendar(s) enabled.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                !calendarGranted -> {
                    Text(
                        text = "Grant calendar access above to list the calendars.",
                        color = AppColors.Warning,
                        fontSize = 13.sp
                    )
                }
                calendars.isEmpty() -> {
                    Text(
                        text = "No calendar found on this device.",
                        color = AppColors.TextMuted,
                        fontSize = 13.sp
                    )
                }
                else -> {
                    calendars.forEach { calendar ->
                        val enabled = settings.selectedCalendarIds.isEmpty() ||
                            calendar.id in settings.selectedCalendarIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(
                                        calendar.color?.let { Color(it) } ?: AppColors.Accent,
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = calendar.displayName,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                calendar.accountName?.let { account ->
                                    Text(
                                        text = account,
                                        color = AppColors.TextMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { setCalendarEnabled(calendar.id, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AppColors.Success
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

