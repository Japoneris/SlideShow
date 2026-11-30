package com.example.slideshow.ui

import com.example.slideshow.ui.theme.AppColors
import android.Manifest
import android.content.Context
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.exifinterface.media.ExifInterface
import coil.compose.AsyncImage
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.CalendarEvent
import com.example.slideshow.data.CalendarRange
import com.example.slideshow.data.CalendarViewMode
import com.example.slideshow.data.CalendarService
import com.example.slideshow.data.ExifMetadata
import com.example.slideshow.data.GeocodingService
import com.example.slideshow.data.ImageHashCache
import com.example.slideshow.data.ImagePresentation
import com.example.slideshow.data.imagePresentation
import com.example.slideshow.data.ImageItem
import com.example.slideshow.data.TagStore
import com.example.slideshow.data.WeatherInfo
import com.example.slideshow.data.WeatherService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FrontpageView(
    settings: AppSettings,
    images: List<ImageItem>,
    currentImageIndex: Int,
    onPrevImage: () -> Unit,
    onNextImage: () -> Unit,
    isPlaying: Boolean,
    onTogglePlayback: () -> Unit,
    onInfoPanelVisibilityChange: (Boolean) -> Unit,
    onResetIndex: () -> Unit,
    weatherInfo: WeatherInfo?,
    isFetchingWeather: Boolean,
    onRefreshWeather: () -> Unit,
    tagStore: TagStore,
    tagsVersion: Int,
    onSaveTag: (ImageItem, String) -> Unit,
    tagNotice: String?,
    onTagNoticeShown: () -> Unit,
    onTagEditorVisibilityChange: (Boolean) -> Unit,
    onMenuClick: () -> Unit
) {
    var timeText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }

    LaunchedEffect(settings.isTimeEnabled, settings.showSeconds, settings.isDateEnabled, settings.dateFormat) {
        while (true) {
            val now = LocalTime.now()
            val today = LocalDate.now()

            if (settings.isTimeEnabled) {
                val timePattern = if (settings.showSeconds) "HH:mm:ss" else "HH:mm"
                timeText = now.format(DateTimeFormatter.ofPattern(timePattern))
            } else {
                timeText = ""
            }

            if (settings.isDateEnabled) {
                dateText = today.format(DateTimeFormatter.ofPattern(settings.dateFormat, Locale.getDefault()))
            } else {
                dateText = ""
            }

            delay(if (settings.showSeconds) 1000 else 30000)
        }
    }

    var showInfoPanel by remember { mutableStateOf(false) }
    var weatherExpanded by remember { mutableStateOf(false) }
    var showWeatherWidget by remember { mutableStateOf(false) }
    var showCalendarWidget by remember { mutableStateOf(false) }
    var showQuickLinksBar by remember { mutableStateOf(true) }
    var showTagDialog by remember { mutableStateOf(false) }
    var selectedCalendarEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var imageMetadata by remember { mutableStateOf<ImageMetadata?>(null) }
    var filteredImages by remember { mutableStateOf(images) }
    var currentTag by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val tagData = remember(tagsVersion) { tagStore.data }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    LaunchedEffect(currentImageIndex, isPlaying, settings.transitionIntervalSec, filteredImages) {
        if (isPlaying && filteredImages.isNotEmpty()) {
            delay(settings.transitionIntervalSec * 1000L)
            onNextImage()
        }
    }

    // Report panel visibility; MainScreen combines it with manual/sleep pauses.
    LaunchedEffect(showInfoPanel) {
        onInfoPanelVisibilityChange(showInfoPanel)
    }

    // The tag editor is modal: typing must not be interrupted by auto-advance.
    LaunchedEffect(showTagDialog) {
        onTagEditorVisibilityChange(showTagDialog)
    }

    LaunchedEffect(tagNotice) {
        if (tagNotice != null) {
            delay(2500)
            onTagNoticeShown()
        }
    }

    BackHandler(enabled = showTagDialog) {
        showTagDialog = false
    }

    // Load the full image metadata when the info panel opens
    LaunchedEffect(showInfoPanel, currentImageIndex) {
        if (showInfoPanel && images.isNotEmpty()) {
            filteredImages.getOrNull(currentImageIndex)?.let { image ->
                imageMetadata = loadImageMetadata(context, image.uri, settings.isGeocodingEnabled)
            }
        }
    }

    // Image subsetting: filter by rotation
    // When enabled, show only images matching current screen orientation
    // Landscape mode: only show landscape images (width > height)
    // Portrait mode: only show portrait images (width < height)
    // Re-filters when orientation changes; resets index so the current image is NOT preserved
    LaunchedEffect(settings.imageSubsettingEnabled, isLandscape) {
        if (settings.imageSubsettingEnabled) {
            filteredImages = images.filter {
                (isLandscape && it.width > it.height) ||
                (!isLandscape && it.width < it.height) ||
                (it.width == 0 || it.height == 0)
            }
            onResetIndex()
        } else {
            filteredImages = images
        }
    }

    // Resolve the displayed image's tag from its MD5 hash. Hashing is skipped
    // until at least one tag exists, and uses the subsetted list when active.
    LaunchedEffect(filteredImages, currentImageIndex, tagData) {
        val image = filteredImages.getOrNull(currentImageIndex)
        if ((tagData.manual.isEmpty() && tagData.imported.isEmpty()) || image == null) {
            currentTag = null
            return@LaunchedEffect
        }
        val hash = withContext(Dispatchers.IO) {
            ImageHashCache.md5(context.contentResolver, image)
        }
        currentTag = hash?.let { tagStore.displayTag(it) }
    }

    BackHandler(enabled = showInfoPanel) {
        showInfoPanel = false
    }

    // Closing the calendar widget (toggle or tap on the empty screen) also closes
    // any open event details panel
    LaunchedEffect(showCalendarWidget) {
        if (!showCalendarWidget) selectedCalendarEvent = null
    }

    BackHandler(enabled = selectedCalendarEvent != null) {
        selectedCalendarEvent = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(images.size) {
                if (images.isEmpty()) return@pointerInput
                val slop = viewConfiguration.touchSlop.toFloat()
                awaitEachGesture {
                    // Swipe/tap gestures are ignored while the info panel is open
                    if (showInfoPanel) return@awaitEachGesture
                    val down = awaitFirstDown()
                    var dragDistance = 0f
                    var wasDrag = false
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.pressed) {
                            dragDistance += change.position.x - change.previousPosition.x
                            if (abs(dragDistance) > slop && !wasDrag) {
                                wasDrag = true
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.id == down.id && it.pressed })

                    if (wasDrag) {
                        if (dragDistance < 0f) onNextImage() else onPrevImage()
                    } else {
                        // Tap on the empty screen hides any open widgets for a clean photo view
                        showWeatherWidget = false
                        showCalendarWidget = false
                        selectedCalendarEvent = null
                    }
                }
            }
    ) {
        // Background gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AppColors.Background,
                            AppColors.GradientEnd
                        )
                    )
                )
        )

        // Full-screen image
        val selectedImage = filteredImages.getOrNull(currentImageIndex) ?: images.firstOrNull()
        if (selectedImage != null) {
            when (imagePresentation(settings.imageFitMode)) {
                ImagePresentation.CROP -> AsyncImage(
                    model = selectedImage.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                ImagePresentation.FIT_ON_BLACK -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    AsyncImage(
                        model = selectedImage.uri,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                ImagePresentation.BLURRED_BACKGROUND -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    AsyncImage(
                        model = selectedImage.uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(18.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AppColors.BlurScrim)
                    )
                    AsyncImage(
                        model = selectedImage.uri,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Tag for the current image, if any
        TagOverlay(
            text = currentTag,
            opacityPercent = settings.tagBackgroundOpacityPercent,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // UI Layer - dashboard top bar, widget buttons and info button are always visible
        DashboardOverlay(
            settings = settings,
            timeText = timeText,
            dateText = dateText,
            isLandscape = isLandscape,
            isPlaying = isPlaying,
            onTogglePlayback = onTogglePlayback,
            weatherInfo = weatherInfo,
            isFetchingWeather = isFetchingWeather,
            weatherExpanded = weatherExpanded,
            onToggleWeatherExpanded = { weatherExpanded = !weatherExpanded },
            onRefreshWeather = onRefreshWeather,
            showWeatherWidget = showWeatherWidget,
            showCalendarWidget = showCalendarWidget,
            onToggleWeatherWidget = { showWeatherWidget = !showWeatherWidget },
            onToggleCalendarWidget = { showCalendarWidget = !showCalendarWidget },
            showQuickLinksBar = showQuickLinksBar,
            onToggleQuickLinksBar = { showQuickLinksBar = !showQuickLinksBar },
            onCalendarEventClick = { selectedCalendarEvent = it },
            onMenuClick = onMenuClick,
            onShowInfo = { showInfoPanel = true },
            onEditTag = {
                showInfoPanel = false
                showTagDialog = true
            }
        )

        tagNotice?.let { message ->
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = { TextButton(onClick = onTagNoticeShown) { Text("OK") } }
            ) { Text(message) }
        }
    }

    // Image info panel overlay (portrait: bottom panel, landscape: right panel)
    val panelImage = filteredImages.getOrNull(currentImageIndex)
    if (panelImage != null) {
        ImageInfoPanelOverlay(
            visible = showInfoPanel,
            image = panelImage,
            settings = settings,
            metadata = imageMetadata,
            isLandscape = isLandscape,
            onClose = { showInfoPanel = false }
        )
    }

    if (showTagDialog) {
        filteredImages.getOrNull(currentImageIndex)?.let { image ->
            TagEditDialog(
                initialTag = currentTag.orEmpty(),
                onDismiss = { showTagDialog = false },
                onSave = { onSaveTag(image, it) },
                onClear = { onSaveTag(image, "") }
            )
        }
    }

    // Calendar event details overlay (portrait: bottom panel, landscape: left panel)
    selectedCalendarEvent?.let { event ->
        EventDetailsOverlay(
            event = event,
            isLandscape = isLandscape,
            onClose = { selectedCalendarEvent = null }
        )
    }

}

