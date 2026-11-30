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
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Sell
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
internal fun SettingsMainScreen(
    onNavigate: (SettingsScreen) -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(title = "Settings", onBack = onBack) {
        SettingsMenuItem(
            icon = Icons.Filled.Image,
            title = "Slideshow",
            subtitle = "Folder, interval, order, display mode, subsetting",
            onClick = { onNavigate(SettingsScreen.SLIDESHOW) }
        )
        SettingsMenuItem(
            icon = Icons.Filled.Sell,
            title = "Image Tags",
            subtitle = "Add tags by hand or import a JSON file keyed by image hash",
            onClick = { onNavigate(SettingsScreen.TAGS) }
        )
        SettingsMenuItem(
            icon = Icons.Filled.Link,
            title = "Quick Links",
            subtitle = "Manage shortcut links shown on the dashboard",
            onClick = { onNavigate(SettingsScreen.QUICK_LINKS) }
        )
        SettingsMenuItem(
            icon = Icons.Filled.Dashboard,
            title = "Widgets",
            subtitle = "Arrangement, alignment and width of weather and agenda widgets",
            onClick = { onNavigate(SettingsScreen.WIDGETS) }
        )
        SettingsMenuItem(
            icon = Icons.Filled.Cloud,
            title = "Weather",
            subtitle = "Weather widget location and settings",
            onClick = { onNavigate(SettingsScreen.WEATHER) }
        )
        SettingsMenuItem(
            icon = Icons.Filled.CalendarMonth,
            title = "Agenda",
            subtitle = "Calendar widget and DAVx5 connection",
            onClick = { onNavigate(SettingsScreen.AGENDA) }
        )
    }
}

@Composable
private fun SettingsMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = AppColors.Card),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppColors.Accent,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = AppColors.TextMuted,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = AppColors.Border
            )
        }
    }
}

