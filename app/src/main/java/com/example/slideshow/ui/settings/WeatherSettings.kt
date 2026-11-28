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
internal fun WeatherSettingsScreen(
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    var latInput by remember { mutableStateOf(settings.weatherLat.toString()) }
    var lonInput by remember { mutableStateOf(settings.weatherLon.toString()) }
    var cityInput by remember { mutableStateOf(settings.weatherCity) }

    SettingsScaffold(title = "Weather Settings", onBack = onBack) {
        SettingsSection(title = "Weather Widget") {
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
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = settings.isWeatherEnabled,
                    onCheckedChange = { onSettingsChanged(settings.copy(isWeatherEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Success
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Location") {
            CommittedTextField(
                value = cityInput,
                onValueChange = { cityInput = it },
                onCommit = {
                    val city = cityInput.trim()
                    if (city != settings.weatherCity) {
                        onSettingsChanged(settings.copy(weatherCity = city))
                    }
                },
                label = "City Name",
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CommittedTextField(
                    value = latInput,
                    onValueChange = { latInput = it },
                    onCommit = {
                        val lat = latInput.toDoubleOrNull()
                        if (lat != null && lat != settings.weatherLat) {
                            onSettingsChanged(settings.copy(weatherLat = lat))
                        } else if (lat == null) {
                            latInput = settings.weatherLat.toString()
                        }
                    },
                    label = "Latitude",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )

                CommittedTextField(
                    value = lonInput,
                    onValueChange = { lonInput = it },
                    onCommit = {
                        val lon = lonInput.toDoubleOrNull()
                        if (lon != null && lon != settings.weatherLon) {
                            onSettingsChanged(settings.copy(weatherLon = lon))
                        } else if (lon == null) {
                            lonInput = settings.weatherLon.toString()
                        }
                    },
                    label = "Longitude",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

