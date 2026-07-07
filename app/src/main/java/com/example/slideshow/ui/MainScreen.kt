package com.example.slideshow.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime

enum class Screen {
    FRONTPAGE,
    SLIDESHOW,
    SETTINGS
}

@Composable
fun MainScreen(
    settings: AppSettings,
    images: List<ImageItem>,
    onSettingsChanged: (AppSettings) -> Unit,
    onPickFolder: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(Screen.FRONTPAGE) }
    var weatherInfo by remember { mutableStateOf<WeatherInfo?>(null) }
    var isFetchingWeather by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    
    // Timer states for sleep mode
    var isSleepModeActive by remember { mutableStateOf(false) }
    var tempOverrideSleepMode by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    fun checkSleepMode() {
        isSleepModeActive = if (tempOverrideSleepMode) {
            false
        } else {
            isCurrentTimeInSleepSchedule(settings)
        }
    }

    // Refresh weather when settings change (city/lat/lon)
    LaunchedEffect(settings.weatherLat, settings.weatherLon) {
        isFetchingWeather = true
        weatherInfo = WeatherService.fetchWeather(settings.weatherLat, settings.weatherLon)
        isFetchingWeather = false
    }

    // Periodic weather updates (every 30 mins) and sleep mode checks (every second)
    LaunchedEffect(settings, tempOverrideSleepMode) {
        var elapsedSec = 0
        while (true) {
            checkSleepMode()
            if (elapsedSec % 1800 == 0) {
                weatherInfo = WeatherService.fetchWeather(settings.weatherLat, settings.weatherLon)
            }
            delay(1000)
            elapsedSec++
        }
    }

    // Reset sleep override after 1 hour if it was activated
    LaunchedEffect(tempOverrideSleepMode) {
        if (tempOverrideSleepMode) {
            delay(3600 * 1000L) // 1 Hour
            tempOverrideSleepMode = false
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentScreen != Screen.SLIDESHOW,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xFF0F172A),
                drawerContentColor = Color.White
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "SlideShow Menu",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8)
                )
                Divider(color = Color(0x33FFFFFF))
                Spacer(modifier = Modifier.height(16.dp))
                NavigationDrawerItem(
                    label = { Text("Dashboard") },
                    selected = currentScreen == Screen.FRONTPAGE,
                    onClick = {
                        currentScreen = Screen.FRONTPAGE
                        coroutineScope.launch { drawerState.close() }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Color(0x3338BDF8),
                        selectedTextColor = Color(0xFF38BDF8),
                        unselectedTextColor = Color.White,
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Start Slideshow") },
                    selected = currentScreen == Screen.SLIDESHOW,
                    onClick = {
                        currentScreen = Screen.SLIDESHOW
                        coroutineScope.launch { drawerState.close() }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Color(0x3338BDF8),
                        selectedTextColor = Color(0xFF38BDF8),
                        unselectedTextColor = Color.White,
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Settings") },
                    selected = currentScreen == Screen.SETTINGS,
                    onClick = {
                        currentScreen = Screen.SETTINGS
                        coroutineScope.launch { drawerState.close() }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Color(0x3338BDF8),
                        selectedTextColor = Color(0xFF38BDF8),
                        unselectedTextColor = Color.White,
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                Screen.FRONTPAGE -> {
                    FrontpageView(
                        settings = settings,
                        images = images,
                        weatherInfo = weatherInfo,
                        isFetchingWeather = isFetchingWeather,
                        onRefreshWeather = {
                            coroutineScope.launch {
                                isFetchingWeather = true
                                weatherInfo = WeatherService.fetchWeather(settings.weatherLat, settings.weatherLon)
                                isFetchingWeather = false
                            }
                        },
                        onStartSlideshow = { currentScreen = Screen.SLIDESHOW },
                        onOpenSettings = { currentScreen = Screen.SETTINGS },
                        onMenuClick = { coroutineScope.launch { drawerState.open() } }
                    )
                }
                Screen.SLIDESHOW -> {
                    val sortedImages = remember(images, settings.sortOrder) {
                        when (settings.sortOrder) {
                            SortOrder.NAME -> images.sortedBy { it.name }
                            SortOrder.DATE_ADDED -> images.sortedByDescending { it.dateModified }
                            SortOrder.DATE_IMAGE -> images.sortedByDescending { it.dateModified } // Fallback for prototype
                            SortOrder.RANDOM -> images.shuffled()
                        }
                    }
                    SlideshowView(
                        settings = settings,
                        images = sortedImages,
                        onExit = { currentScreen = Screen.FRONTPAGE }
                    )
                }
                Screen.SETTINGS -> {
                    SettingsView(
                        settings = settings,
                        onSettingsChanged = onSettingsChanged,
                        onPickFolder = onPickFolder,
                        onBack = { currentScreen = Screen.FRONTPAGE }
                    )
                }
            }

        // Sleeping Screen Overlay
        AnimatedVisibility(
            visible = isSleepModeActive,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                tempOverrideSleepMode = true
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "[ Tablet in Scheduled Sleep Mode ]\nDouble tap screen to wake up",
                    color = Color(0x33FFFFFF),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    }
}
}



private fun isCurrentTimeInSleepSchedule(settings: AppSettings): Boolean {
    if (!settings.isSleepScheduleEnabled) return false
    val now = LocalTime.now()
    val start = LocalTime.of(settings.sleepStartHour, settings.sleepStartMinute)
    val end = LocalTime.of(settings.sleepEndHour, settings.sleepEndMinute)
    return if (start.isBefore(end)) {
        now.isAfter(start) && now.isBefore(end)
    } else {
        now.isAfter(start) || now.isBefore(end)
    }
}
