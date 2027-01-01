package com.example.slideshow.ui

import com.example.slideshow.ui.theme.AppColors
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.DEFAULT_WEATHER_LOCATION
import com.example.slideshow.data.LocationDiscoveryService
import com.example.slideshow.data.PlaceSearchService
import com.example.slideshow.data.WeatherLocation
import com.example.slideshow.data.WeatherUnit
import com.example.slideshow.data.latitudeToUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
internal fun WeatherSettingsScreen(
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val latestSettings by rememberUpdatedState(settings)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }

    val locations = latestSettings.weatherLocations
    val safeSelectedIndex = if (locations.isEmpty()) {
        0
    } else {
        selectedIndex.coerceIn(0, locations.lastIndex)
    }
    val selectedLocation = locations.getOrNull(safeSelectedIndex)

    fun updateLocation(index: Int, updated: WeatherLocation) {
        val current = latestSettings.weatherLocations
        if (index !in current.indices) return
        onSettingsChanged(
            latestSettings.copy(
                weatherLocations = current.toMutableList().also { it[index] = updated }
            )
        )
    }

    fun addLocation() {
        val current = latestSettings.weatherLocations
        val newLocation = (current.lastOrNull() ?: DEFAULT_WEATHER_LOCATION)
            .copy(displayName = "New location")
        onSettingsChanged(latestSettings.copy(weatherLocations = current + newLocation))
        selectedIndex = current.size
    }

    fun removeLocation(index: Int) {
        val current = latestSettings.weatherLocations
        if (current.size <= 1 || index !in current.indices) return
        onSettingsChanged(
            latestSettings.copy(weatherLocations = current.filterIndexed { i, _ -> i != index })
        )
        selectedIndex = minOf(safeSelectedIndex, current.size - 2)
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
                    onCheckedChange = { onSettingsChanged(latestSettings.copy(isWeatherEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Success
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = WeatherSettingsText.UNIT_TITLE,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeatherUnit.entries.forEach { unit ->
                    FilterChip(
                        selected = settings.weatherUnit == unit,
                        onClick = { onSettingsChanged(latestSettings.copy(weatherUnit = unit)) },
                        label = {
                            Text(
                                if (unit == WeatherUnit.CELSIUS) WeatherSettingsText.CELSIUS_LABEL
                                else WeatherSettingsText.FAHRENHEIT_LABEL
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Selected,
                            selectedLabelColor = AppColors.Accent,
                            labelColor = Color.White
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = WeatherSettingsText.LOCATIONS_TITLE) {
            Text(
                text = WeatherSettingsText.LOCATIONS_HELP,
                color = AppColors.TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            locations.forEachIndexed { index, location ->
                val isSelected = index == safeSelectedIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) AppColors.Selected else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedIndex = index }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { selectedIndex = index },
                        colors = RadioButtonDefaults.colors(selectedColor = AppColors.Accent)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = location.displayName,
                            color = Color.White,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            text = String.format(
                                Locale.US, "%.4f, %.4f", location.latitude, location.longitude
                            ),
                            color = AppColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    if (locations.size > 1) {
                        IconButton(onClick = { removeLocation(index) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = WeatherSettingsText.DELETE_LOCATION_DESCRIPTION,
                                tint = AppColors.Warning
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { addLocation() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Accent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(WeatherSettingsText.ADD_LOCATION_BUTTON)
            }
        }

        if (selectedLocation != null) {
            Spacer(modifier = Modifier.height(16.dp))
            SettingsSection(title = WeatherSettingsText.EDIT_LOCATION_TITLE) {
                // key() resets the editor's text inputs when switching locations.
                key(safeSelectedIndex) {
                    WeatherLocationEditor(
                        location = selectedLocation,
                        onUpdate = { updateLocation(safeSelectedIndex, it) },
                        scope = scope,
                        context = context
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun WeatherLocationEditor(
    location: WeatherLocation,
    onUpdate: (WeatherLocation) -> Unit,
    scope: CoroutineScope,
    context: Context
) {
    var latInput by remember { mutableStateOf(location.latitude.toString()) }
    var lonInput by remember { mutableStateOf(location.longitude.toString()) }
    var displayNameInput by remember { mutableStateOf(location.displayName) }
    var placeQuery by remember { mutableStateOf("") }
    var isDiscovering by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    val isBusy = isDiscovering || isSearching
    val latestLocation by rememberUpdatedState(location)

    fun lookupPlace() {
        val query = placeQuery.trim()
        if (query.isEmpty() || isBusy) return
        scope.launch {
            isSearching = true
            locationMessage = null
            val result = PlaceSearchService.search(query)
            isSearching = false
            if (result != null) {
                val displayName = displayNameInput.ifBlank { result.displayName }
                latInput = result.latitude.toString()
                lonInput = result.longitude.toString()
                displayNameInput = displayName
                onUpdate(WeatherLocation(displayName, result.latitude, result.longitude))
                locationMessage = WeatherSettingsText.PLACE_SEARCH_SUCCESS
            } else {
                locationMessage = WeatherSettingsText.PLACE_SEARCH_FAILURE
            }
        }
    }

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
            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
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
                        displayNameInput = discovered.cityName
                        onUpdate(
                            WeatherLocation(
                                discovered.cityName,
                                discovered.latitude,
                                discovered.longitude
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
        value = displayNameInput,
        onValueChange = { displayNameInput = it },
        onCommit = {
            val displayName = displayNameInput.trim()
            if (displayName != latestLocation.displayName) {
                onUpdate(latestLocation.copy(displayName = displayName))
            }
        },
        label = WeatherSettingsText.DISPLAY_NAME_LABEL,
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
    )
    Text(
        text = WeatherSettingsText.DISPLAY_NAME_HELP,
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
                if (lat != null && lat != latestLocation.latitude) {
                    onUpdate(latestLocation.copy(latitude = lat))
                } else if (lat == null) {
                    latInput = latestLocation.latitude.toString()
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
                if (lon != null && lon != latestLocation.longitude) {
                    onUpdate(latestLocation.copy(longitude = lon))
                } else if (lon == null) {
                    lonInput = latestLocation.longitude.toString()
                }
            },
            label = "Longitude",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f)
        )
    }

    Text(
        text = WeatherSettingsText.COORDINATE_LINK_LABEL,
        color = AppColors.Accent,
        fontSize = 12.sp,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clickable {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(latitudeToUrl(latestLocation.latitude, latestLocation.longitude))
                    )
                )
            }
    )
    Text(
        text = WeatherSettingsText.COORDINATE_LINK_HELP,
        color = AppColors.TextMuted,
        fontSize = 12.sp,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    )
}
