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
import com.example.slideshow.data.SortOrder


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

        Spacer(modifier = Modifier.height(32.dp))
    }
}

