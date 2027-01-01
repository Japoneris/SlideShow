package com.example.slideshow.ui

import android.content.res.Configuration
import com.example.slideshow.ui.theme.AppColors
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime

enum class Screen {
    FRONTPAGE,
    SETTINGS
}

@Composable
fun MainScreen(
    settings: AppSettings,
    images: List<ImageItem>,
    isScanning: Boolean,
    setupMessage: String?,
    tagStore: TagStore,
    onSettingsChanged: (AppSettings) -> Unit,
    onPickFolder: () -> Unit,
    onSyncImages: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(Screen.FRONTPAGE) }
    val context = LocalContext.current
    var weatherInfo by remember { mutableStateOf<WeatherInfo?>(null) }
    var isFetchingWeather by remember { mutableStateOf(false) }
    var weatherRefreshGeneration by remember { mutableIntStateOf(0) }
    var weatherLocationIndex by rememberSaveable { mutableIntStateOf(0) }
    val weatherCache = remember { mutableStateMapOf<WeatherRefreshKey, WeatherInfo>() }
    val safeWeatherLocationIndex = if (settings.weatherLocations.isEmpty()) {
        0
    } else {
        weatherLocationIndex.coerceIn(0, settings.weatherLocations.lastIndex)
    }
    val coroutineScope = rememberCoroutineScope()
    
    var isSleepModeActive by remember { mutableStateOf(false) }
    var tempOverrideSleepMode by remember { mutableStateOf(false) }
    var pausedManually by rememberSaveable { mutableStateOf(false) }
    var pausedByInfoPanel by remember { mutableStateOf(false) }
    var pausedByTagEditor by remember { mutableStateOf(false) }

    var tagsVersion by remember { mutableIntStateOf(0) }
    var tagNotice by remember { mutableStateOf<String?>(null) }

    val playbackState = PlaybackState(
        buildSet {
            if (pausedManually) add(PauseReason.MANUAL)
            if (pausedByInfoPanel) add(PauseReason.INFO_PANEL)
            if (pausedByTagEditor) add(PauseReason.TAG_EDITOR)
            if (isSleepModeActive) add(PauseReason.SLEEP)
        }
    )

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // Sorted/shuffled images based on sort order (randomSeed is regenerated on each
    // app start so RANDOM starts from a different image every launch)
    val sortedImages = remember(images, settings.sortOrder, settings.randomSeed) {
        ImageSorter.sort(
            images,
            settings.sortOrder,
            settings.randomSeed,
            name = { it.name },
            modified = { it.dateModified },
            captured = { it.dateTaken }
        )
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Subset by orientation here, so the index and the list it addresses always
    // belong to the same collection. FrontpageView renders this list verbatim.
    val visibleImages = remember(sortedImages, settings.imageSubsettingEnabled, isLandscape) {
        ImageSubsetting.filter(
            sortedImages,
            isLandscape = isLandscape,
            enabled = settings.imageSubsettingEnabled,
            width = { it.width },
            height = { it.height }
        )
    }

    // Position is tracked by photo identity (URI) rather than a raw index, so
    // progressive batches appending new photos keep the current photo on screen
    // instead of jumping back to the first image. The index is derived live from
    // the identity on every recomposition.
    var currentImageKey by rememberSaveable { mutableStateOf<String?>(null) }
    val latestVisibleImages by rememberUpdatedState(visibleImages)
    val latestDerivedIndex by rememberUpdatedState(
        ImageListPosition.indexOfKey(visibleImages, currentImageKey) { it.uri.toString() }
    )
    val imageNavigation = remember {
        ImageNavigation(
            currentIndex = { latestDerivedIndex },
            onIndexChange = { index ->
                currentImageKey = latestVisibleImages.getOrNull(index)?.uri?.toString()
            }
        )
    }
    val safeImageIndex = ImageSubsetting.safeIndex(visibleImages.size, latestDerivedIndex)

    // Reset to the first photo only when the collection or its ordering changes.
    LaunchedEffect(
        settings.folders,
        settings.sortOrder,
        settings.randomSeed,
        settings.imageSubsettingEnabled,
        isLandscape
    ) {
        currentImageKey = null
    }

    // Latch the first photo's identity as soon as the collection has items. Without
    // this, RANDOM order reshuffles the growing list on every incoming batch and the
    // photo at index 0 flickers during the initial scan. Once latched, the identity
    // survives subsequent batches and reshuffles, and auto-advance waits for the
    // interval in FrontpageView (whose effect restarts while batches keep arriving).
    LaunchedEffect(visibleImages) {
        if (visibleImages.isEmpty()) return@LaunchedEffect
        val keyStillPresent = currentImageKey?.let { key ->
            visibleImages.any { it.uri.toString() == key }
        } == true
        if (!keyStillPresent) {
            currentImageKey = visibleImages.first().uri.toString()
        }
    }

    fun checkSleepMode() {
        isSleepModeActive = if (tempOverrideSleepMode) {
            false
        } else {
            isCurrentTimeInSleepSchedule(settings)
        }
    }

    // Weather: one fetch at startup / when the active location or enable flag changes,
    // then one every 30 minutes. A manual refresh restarts this single poller,
    // so no second concurrent fetch path exists. Switching locations shows any
    // cached data for that location while the poller refreshes it.
    val weatherKey = settings.weatherRefreshKey(safeWeatherLocationIndex)
    LaunchedEffect(weatherKey, weatherRefreshGeneration) {
        weatherInfo = weatherCache[weatherKey]
        WeatherPoller(
            fetch = { WeatherService.fetchWeather(weatherKey.lat, weatherKey.lon) }
        ).run(
            enabled = weatherKey.enabled,
            onLoadingChange = { isFetchingWeather = it },
            onResult = { info ->
                if (info != null) weatherCache[weatherKey] = info
                weatherInfo = info
            }
        )
    }

    // Sleep checks run every second and restart only when a sleep-related
    // setting or the temporary override changes.
    LaunchedEffect(
        settings.isSleepScheduleEnabled,
        settings.sleepStartHour,
        settings.sleepStartMinute,
        settings.sleepEndHour,
        settings.sleepEndMinute,
        tempOverrideSleepMode
    ) {
        while (true) {
            checkSleepMode()
            delay(1000)
        }
    }

    // Reset sleep override after 1 hour if it was activated
    LaunchedEffect(tempOverrideSleepMode) {
        if (tempOverrideSleepMode) {
            delay(3600 * 1000L) // 1 Hour
            tempOverrideSleepMode = false
        }
    }

    val onPrevImage = { imageNavigation.previous(visibleImages.size) }
    val onNextImage = { imageNavigation.next(visibleImages.size) }
    val onPrevWeatherLocation = {
        val count = settings.weatherLocations.size
        if (count > 0) weatherLocationIndex = (safeWeatherLocationIndex - 1 + count) % count
    }
    val onNextWeatherLocation = {
        val count = settings.weatherLocations.size
        if (count > 0) weatherLocationIndex = (safeWeatherLocationIndex + 1) % count
    }

    fun saveTag(image: ImageItem, tag: String) {
        coroutineScope.launch {
            val hash = withContext(Dispatchers.IO) {
                ImageHashCache.md5(context.contentResolver, image)
            }
            if (hash == null) {
                tagNotice = "Could not read this image."
                return@launch
            }
            tagStore.setManual(hash, tag)
            tagsVersion++
            tagNotice = if (tag.isBlank()) "Tag removed." else "Tag saved."
        }
    }

    // First-run and empty-folder screen. Settings remain reachable so the user
    // can fix the folder or other configuration from here.
    if (images.isEmpty() && currentScreen == Screen.FRONTPAGE) {
        SetupScreen(
            notice = SetupScreenText.notice(
                isScanning = isScanning,
                hasFolder = settings.folders.isNotEmpty(),
                imageCount = images.size,
                errorMessage = setupMessage
            ),
            isScanning = isScanning,
            onPickFolder = onPickFolder,
            onOpenSettings = { currentScreen = Screen.SETTINGS }
        )
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = false,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = AppColors.Background,
                drawerContentColor = Color.White
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "SlideShow Menu",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Accent
                )
                HorizontalDivider(color = AppColors.Divider)
                Spacer(modifier = Modifier.height(16.dp))
                NavigationDrawerItem(
                    label = { Text("Dashboard") },
                    selected = currentScreen == Screen.FRONTPAGE,
                    onClick = {
                        currentScreen = Screen.FRONTPAGE
                        coroutineScope.launch { drawerState.close() }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = AppColors.Selected,
                        selectedTextColor = AppColors.Accent,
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
                        selectedContainerColor = AppColors.Selected,
                        selectedTextColor = AppColors.Accent,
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
                        images = visibleImages,
                        currentImageIndex = safeImageIndex,
                        isLandscape = isLandscape,
                        onPrevImage = onPrevImage,
                        onNextImage = onNextImage,
                        isPlaying = playbackState.isPlaying,
                        onTogglePlayback = { pausedManually = !pausedManually },
                        onInfoPanelVisibilityChange = { pausedByInfoPanel = it },
                        weatherInfo = weatherInfo,
                        isFetchingWeather = isFetchingWeather,
                        onRefreshWeather = { weatherRefreshGeneration++ },
                        activeWeatherLocationIndex = safeWeatherLocationIndex,
                        onPreviousWeatherLocation = onPrevWeatherLocation,
                        onNextWeatherLocation = onNextWeatherLocation,
                        tagStore = tagStore,
                        tagsVersion = tagsVersion,
                        onSaveTag = { image, tag -> saveTag(image, tag) },
                        tagNotice = tagNotice,
                        onTagNoticeShown = { tagNotice = null },
                        onTagEditorVisibilityChange = { pausedByTagEditor = it },
                        onMenuClick = { coroutineScope.launch { drawerState.open() } }
                    )
                }
                Screen.SETTINGS -> {
                    SettingsView(
                        settings = settings,
                        tagStore = tagStore,
                        images = images,
                        isScanning = isScanning,
                        onTagsChanged = { tagsVersion++ },
                        onSettingsChanged = onSettingsChanged,
                        onPickFolder = onPickFolder,
                        onSyncImages = onSyncImages,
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
                    color = AppColors.Divider,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    }
}
}



private fun isCurrentTimeInSleepSchedule(settings: AppSettings): Boolean = SleepSchedule.isActive(
    now = LocalTime.now(),
    enabled = settings.isSleepScheduleEnabled,
    startHour = settings.sleepStartHour,
    startMinute = settings.sleepStartMinute,
    endHour = settings.sleepEndHour,
    endMinute = settings.sleepEndMinute
)
