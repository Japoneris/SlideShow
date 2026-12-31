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
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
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
import com.example.slideshow.data.LocationDiscoveryService
import com.example.slideshow.data.PlaceSearchService
import com.example.slideshow.data.QuickLink
import com.example.slideshow.data.SortOrder
import kotlinx.coroutines.launch


@Composable
internal fun WeatherSettingsScreen(
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    var latInput by remember { mutableStateOf(settings.weatherLat.toString()) }
    var lonInput by remember { mutableStateOf(settings.weatherLon.toString()) }
    var cityInput by remember { mutableStateOf(settings.weatherCity) }
    var placeQuery by remember { mutableStateOf("") }
    var isDiscovering by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    val isBusy = isDiscovering || isSearching
    val latestSettings by rememberUpdatedState(settings)
    val scope = rememberCoroutineScope()

    fun lookupPlace() {
        val query = placeQuery.trim()
        if (query.isEmpty() || isBusy) return
        scope.launch {
            isSearching = true
            locationMessage = null
            val result = PlaceSearchService.search(query)
            isSearching = false
            if (result != null) {
                val city = cityInput.ifBlank { result.displayName }
                latInput = result.latitude.toString()
                lonInput = result.longitude.toString()
                cityInput = city
                onSettingsChanged(
                    latestSettings.copy(
                        weatherLat = result.latitude,
                        weatherLon = result.longitude,
                        weatherCity = city
                    )
                )
                locationMessage = WeatherSettingsText.PLACE_SEARCH_SUCCESS
            } else {
                locationMessage = WeatherSettingsText.PLACE_SEARCH_FAILURE
            }
        }
    }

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
                        text = WeatherSettingsText.ENABLE_HELP,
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = placeQuery,
                    onValueChange = { placeQuery = it },
                    label = { Text(WeatherSettingsText.PLACE_SEARCH_LABEL, color = AppColors.TextMuted) },
                    keyboardActions = KeyboardActions(onDone = { lookupPlace() }),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AppColors.Accent,
                        unfocusedBorderColor = AppColors.Border
                    )
                )
                Button(
                    onClick = { lookupPlace() },
                    enabled = !isBusy && placeQuery.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSearching) WeatherSettingsText.PLACE_SEARCHING else WeatherSettingsText.PLACE_SEARCH_BUTTON)
                }
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.Accent
                    )
                }
            }
            Text(
                text = WeatherSettingsText.PLACE_SEARCH_HELP,
                color = AppColors.TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isDiscovering = true
                            locationMessage = null
                            val discovered = LocationDiscoveryService.discoverLocation()
                            isDiscovering = false
                            if (discovered != null) {
                                latInput = discovered.latitude.toString()
                                lonInput = discovered.longitude.toString()
                                cityInput = discovered.cityName
                                onSettingsChanged(
                                    latestSettings.copy(
                                        weatherLat = discovered.latitude,
                                        weatherLon = discovered.longitude,
                                        weatherCity = discovered.cityName
                                    )
                                )
                                locationMessage = WeatherSettingsText.DISCOVERY_SUCCESS
                            } else {
                                locationMessage = WeatherSettingsText.DISCOVERY_FAILURE
                            }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isDiscovering) WeatherSettingsText.DISCOVERING else WeatherSettingsText.DISCOVER_BUTTON)
                }
                if (isDiscovering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.Accent
                    )
                }
            }
            Text(
                text = WeatherSettingsText.DISCOVER_HELP,
                color = AppColors.TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            locationMessage?.let { message ->
                Text(
                    text = message,
                    color = if (
                        message == WeatherSettingsText.DISCOVERY_SUCCESS ||
                        message == WeatherSettingsText.PLACE_SEARCH_SUCCESS
                    ) {
                        AppColors.Success
                    } else {
                        AppColors.Warning
                    },
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }

            CommittedTextField(
                value = cityInput,
                onValueChange = { cityInput = it },
                onCommit = {
                    val city = cityInput.trim()
                    if (city != latestSettings.weatherCity) {
                        onSettingsChanged(latestSettings.copy(weatherCity = city))
                    }
                },
                label = "City Name",
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            )
            Text(
                text = WeatherSettingsText.CITY_NAME_HELP,
                color = AppColors.TextMuted,
                fontSize = 12.sp,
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
                        if (lat != null && lat != latestSettings.weatherLat) {
                            onSettingsChanged(latestSettings.copy(weatherLat = lat))
                        } else if (lat == null) {
                            latInput = latestSettings.weatherLat.toString()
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
                        if (lon != null && lon != latestSettings.weatherLon) {
                            onSettingsChanged(latestSettings.copy(weatherLon = lon))
                        } else if (lon == null) {
                            lonInput = latestSettings.weatherLon.toString()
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

