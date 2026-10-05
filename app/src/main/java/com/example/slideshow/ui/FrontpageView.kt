package com.example.slideshow.ui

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.slideshow.data.CalendarService
import com.example.slideshow.data.GeocodingService
import com.example.slideshow.data.ImageFitMode
import com.example.slideshow.data.ImageItem
import com.example.slideshow.data.WeatherInfo
import com.example.slideshow.data.WeatherService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*
import kotlin.math.abs

@Composable
fun FrontpageView(
    settings: AppSettings,
    images: List<ImageItem>,
    currentImageIndex: Int,
    onPrevImage: () -> Unit,
    onNextImage: () -> Unit,
    weatherInfo: WeatherInfo?,
    isFetchingWeather: Boolean,
    onRefreshWeather: () -> Unit,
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

    var isPlaying by remember { mutableStateOf(true) }
    var showInfoPanel by remember { mutableStateOf(false) }
    var weatherExpanded by remember { mutableStateOf(false) }
    var showWeatherWidget by remember { mutableStateOf(false) }
    var showCalendarWidget by remember { mutableStateOf(false) }
    var showQuickLinksPanel by remember { mutableStateOf(false) }
    var selectedCalendarEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var imageMetadata by remember { mutableStateOf<ImageMetadata?>(null) }
    var filteredImages by remember { mutableStateOf(images) }
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    LaunchedEffect(currentImageIndex, isPlaying, settings.transitionIntervalSec, filteredImages) {
        if (isPlaying && filteredImages.isNotEmpty()) {
            delay(settings.transitionIntervalSec * 1000L)
            onNextImage()
        }
    }

    // Slideshow keeps auto-advancing; it is paused only while the info panel is open.
    // Closing the info panel restarts the slideshow.
    LaunchedEffect(showInfoPanel) {
        isPlaying = !showInfoPanel
    }

    // Load the full image metadata when the info panel opens
    LaunchedEffect(showInfoPanel, currentImageIndex) {
        if (showInfoPanel && images.isNotEmpty()) {
            filteredImages.getOrNull(currentImageIndex)?.let { image ->
                imageMetadata = loadImageMetadata(context, image.uri)
            }
        }
    }

    // Image subsetting: filter by rotation
    // When enabled, show only images matching current screen orientation
    // Landscape mode: only show landscape images (width > height)
    // Portrait mode: only show portrait images (width < height)
    LaunchedEffect(settings.imageSubsettingEnabled) {
        if (settings.imageSubsettingEnabled) {
            filteredImages = images.filter { 
                (isLandscape && it.width > it.height) || 
                (!isLandscape && it.width < it.height) ||
                (it.width == 0 || it.height == 0) // include images with unknown dimensions
            }
        } else {
            filteredImages = images
        }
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

    BackHandler(enabled = showQuickLinksPanel) {
        showQuickLinksPanel = false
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
                            Color(0xFF0F172A),
                            Color(0xFF1E1B4B)
                        )
                    )
                )
        )

        // Full-screen image
        if (filteredImages.isNotEmpty()) {
            val selectedImage = if (filteredImages.isNotEmpty() && currentImageIndex < filteredImages.size) {
    filteredImages[currentImageIndex]
} else {
    images.firstOrNull()!!
}
            var contentScale = ContentScale.Crop
            when (settings.imageFitMode) {
                ImageFitMode.ZOOM -> contentScale = ContentScale.Crop
                ImageFitMode.BLACK_BORDER -> contentScale = ContentScale.Fit
                ImageFitMode.BLURRED_BACKGROUND -> contentScale = ContentScale.Crop
            }
            AsyncImage(
                model = selectedImage.uri,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
                alpha = 1.0f
            )
        }

        // UI Layer - dashboard top bar, widget buttons and info button are always visible
        DashboardOverlay(
            settings = settings,
            timeText = timeText,
            dateText = dateText,
            isLandscape = isLandscape,
            weatherInfo = weatherInfo,
            isFetchingWeather = isFetchingWeather,
            weatherExpanded = weatherExpanded,
            onToggleWeatherExpanded = { weatherExpanded = !weatherExpanded },
            onRefreshWeather = onRefreshWeather,
            showWeatherWidget = showWeatherWidget,
            showCalendarWidget = showCalendarWidget,
            onToggleWeatherWidget = { showWeatherWidget = !showWeatherWidget },
            onToggleCalendarWidget = { showCalendarWidget = !showCalendarWidget },
            showQuickLinksPanel = showQuickLinksPanel,
            onToggleQuickLinksPanel = { showQuickLinksPanel = !showQuickLinksPanel },
            onCalendarEventClick = { selectedCalendarEvent = it },
            onMenuClick = onMenuClick,
            onShowInfo = { showInfoPanel = true }
        )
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

    // Calendar event details overlay (portrait: bottom panel, landscape: left panel)
    selectedCalendarEvent?.let { event ->
        EventDetailsOverlay(
            event = event,
            isLandscape = isLandscape,
            onClose = { selectedCalendarEvent = null }
        )
    }

    // Quick links overlay (portrait: right panel, landscape: bottom panel)
    QuickLinksPanelOverlay(
        visible = showQuickLinksPanel,
        links = settings.quickLinks,
        isLandscape = isLandscape,
        onClose = { showQuickLinksPanel = false }
    )
}

@Composable
private fun DashboardOverlay(
    settings: AppSettings,
    timeText: String,
    dateText: String,
    isLandscape: Boolean,
    weatherInfo: WeatherInfo?,
    isFetchingWeather: Boolean,
    weatherExpanded: Boolean,
    onToggleWeatherExpanded: () -> Unit,
    onRefreshWeather: () -> Unit,
    showWeatherWidget: Boolean,
    showCalendarWidget: Boolean,
    onToggleWeatherWidget: () -> Unit,
    onToggleCalendarWidget: () -> Unit,
    showQuickLinksPanel: Boolean,
    onToggleQuickLinksPanel: () -> Unit,
    onCalendarEventClick: (CalendarEvent) -> Unit,
    onMenuClick: () -> Unit,
    onShowInfo: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Content on top - widgets and buttons consume taps; taps on the empty screen
        // fall through to the root Box, which hides any open widgets
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar - always visible: hamburger + time/date | widget toggles + info button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier
                            .background(Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Menu",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        if (settings.isTimeEnabled) {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = if (isLandscape) 56.sp else 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF38BDF8)
                                )
                            )
                        }
                        if (settings.isDateEnabled) {
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = if (isLandscape) 18.sp else 13.sp
                                )
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (settings.isCalendarEnabled) {
                        IconButton(
                            onClick = onToggleCalendarWidget,
                            modifier = Modifier
                                .background(Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "Toggle Calendar Widget",
                                tint = if (showCalendarWidget) Color(0xFF38BDF8) else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    if (settings.isWeatherEnabled) {
                        IconButton(
                            onClick = onToggleWeatherWidget,
                            modifier = Modifier
                                .background(Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Cloud,
                                contentDescription = "Toggle Weather Widget",
                                tint = if (showWeatherWidget) Color(0xFF38BDF8) else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    if (settings.isQuickLinksEnabled) {
                        IconButton(
                            onClick = onToggleQuickLinksPanel,
                            modifier = Modifier
                                .background(Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = "Toggle Quick Links Panel",
                                tint = if (showQuickLinksPanel) Color(0xFF38BDF8) else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onShowInfo,
                        modifier = Modifier
                            .background(Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Image Info",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Middle section: widgets, shown only when toggled on from the top bar
            val middleSectionModifier = Modifier
                .weight(1f)
                .fillMaxWidth()

            if (isLandscape) {
                if (showWeatherWidget || showCalendarWidget) {
                    // Landscape: fixed portrait-like sizes, aligned to the left edge so
                    // the widgets do not block the center of the photo view
                    Row(
                        modifier = middleSectionModifier,
                        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showWeatherWidget) {
                            Box(
                                modifier = Modifier
                                    .width(320.dp)
                                    .height(if (weatherExpanded) 260.dp else 140.dp)
                                    .pointerInput(Unit) { detectTapGestures { } } // Consume taps on widget
                            ) {
                                WeatherWidgetCard(
                                    settings = settings,
                                    weatherInfo = weatherInfo,
                                    isFetchingWeather = isFetchingWeather,
                                    weatherExpanded = weatherExpanded,
                                    onToggleExpanded = onToggleWeatherExpanded,
                                    onRefreshWeather = onRefreshWeather
                                )
                            }
                        }

                        if (showCalendarWidget) {
                            Box(
                                modifier = Modifier
                                    .width(380.dp)
                                    .height(460.dp)
                                    .pointerInput(Unit) { detectTapGestures { } } // Consume taps on widget
                            ) {
                                CalendarWidgetCard(onEventClick = onCalendarEventClick)
                            }
                        }
                    }
                }
            } else {
                if (showWeatherWidget || showCalendarWidget) {
                    // Portrait: stacked widgets with scroll
                    Column(
                        modifier = middleSectionModifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (showWeatherWidget) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (weatherExpanded) 260.dp else 140.dp)
                                    .pointerInput(Unit) { detectTapGestures { } } // Consume taps on widget
                            ) {
                                WeatherWidgetCard(
                                    settings = settings,
                                    weatherInfo = weatherInfo,
                                    isFetchingWeather = isFetchingWeather,
                                    weatherExpanded = weatherExpanded,
                                    onToggleExpanded = onToggleWeatherExpanded,
                                    onRefreshWeather = onRefreshWeather
                                )
                            }
                        }

                        if (showCalendarWidget) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(460.dp)
                                    .pointerInput(Unit) { detectTapGestures { } } // Consume taps on widget
                            ) {
                                CalendarWidgetCard(onEventClick = onCalendarEventClick)
                            }
                        }
                    }
                }
            }

            // Folder warning
            if (settings.folderUri == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⚠️ Select a source folder in settings to load images",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFFBBF24)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ImageInfoPanelOverlay(
    visible: Boolean,
    image: ImageItem,
    settings: AppSettings,
    metadata: ImageMetadata?,
    isLandscape: Boolean,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim - tap outside the panel to close it
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.matchParentSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onClose() })
                    }
            )
        }

        // Panel sliding from the bottom (portrait) or from the right (landscape)
        AnimatedVisibility(
            visible = visible,
            enter = if (isLandscape) {
                slideInHorizontally(initialOffsetX = { it })
            } else {
                slideInVertically(initialOffsetY = { it })
            },
            exit = if (isLandscape) {
                slideOutHorizontally(targetOffsetX = { it })
            } else {
                slideOutVertically(targetOffsetY = { it })
            },
            modifier = Modifier.align(
                if (isLandscape) Alignment.CenterEnd else Alignment.BottomCenter
            )
        ) {
            ImageInfoPanelContent(
                image = image,
                settings = settings,
                metadata = metadata,
                isLandscape = isLandscape,
                onClose = onClose
            )
        }
    }
}

@Composable
private fun ImageInfoPanelContent(
    image: ImageItem,
    settings: AppSettings,
    metadata: ImageMetadata?,
    isLandscape: Boolean,
    onClose: () -> Unit
) {
    val panelModifier = if (isLandscape) {
        Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.42f)
            .widthIn(max = 460.dp)
            .background(
                Color(0xF20F172A),
                RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
            )
    } else {
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.62f)
            .background(
                Color(0xF20F172A),
                RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
    }

    Box(
        modifier = panelModifier
            .pointerInput(Unit) { detectTapGestures { } } // Consume taps inside the panel
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Image Info",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }

            HorizontalDivider(color = Color(0x33FFFFFF), thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoRow("Name", image.name)
                InfoRow("Collection", image.collectionName)
                InfoRow("Source Folder", settings.folderPathText)
                InfoRow("Date Modified", formatDate(image.dateModified))
                if (image.fileSize > 0) {
                    InfoRow("File Size", formatFileSize(image.fileSize))
                }

                if (metadata != null) {
                    InfoRow("Resolution", "${metadata.width} × ${metadata.height}")
                    if (metadata.locationName != null) {
                        InfoRow("Location", metadata.locationName)
                    }
                    if (metadata.lat != null && metadata.lon != null) {
                        InfoRow("GPS", "${"%.6f".format(metadata.lat)}, ${"%.6f".format(metadata.lon)}")
                    }
                    val camera = listOfNotNull(metadata.cameraMake, metadata.cameraModel)
                        .joinToString(" ")
                        .ifBlank { null }
                    if (camera != null) {
                        InfoRow("Camera", camera)
                    }
                    if (metadata.iso != null) {
                        InfoRow("ISO", metadata.iso.toString())
                    }
                    if (metadata.exposure != null) {
                        InfoRow("Exposure", metadata.exposure)
                    }
                    if (metadata.aperture != null) {
                        InfoRow("Aperture", metadata.aperture)
                    }
                    if (metadata.focalLength != null) {
                        InfoRow("Focal Length", metadata.focalLength)
                    }
                    if (metadata.dateTaken != null) {
                        InfoRow("Date Taken", formatDate(metadata.dateTaken))
                    }
                    if (metadata.orientation != null) {
                        InfoRow("Orientation", orientationLabel(metadata.orientation))
                    }
                } else {
                    Text(
                        text = "No extra metadata available for this image",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

private data class ImageMetadata(
    val width: Int,
    val height: Int,
    val iso: Int?,
    val lat: Double?,
    val lon: Double?,
    val locationName: String?,
    val cameraMake: String?,
    val cameraModel: String?,
    val exposure: String?,
    val aperture: String?,
    val focalLength: String?,
    val dateTaken: Long?,
    val orientation: Int?
)

private suspend fun loadImageMetadata(context: Context, uri: Uri): ImageMetadata? {
    return withContext(Dispatchers.IO) {
        try {
            var width = 0
            var height = 0
            var iso: Int? = null
            var make: String? = null
            var model: String? = null
            var exposure: String? = null
            var aperture: String? = null
            var focalLength: String? = null
            var dateTaken: Long? = null
            var orientation: Int? = null
            var lat: Double? = null
            var lon: Double? = null

            context.contentResolver.openInputStream(uri)?.use { stream ->
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(stream, null, options)
                if (options.outWidth > 0 && options.outHeight > 0) {
                    width = options.outWidth
                    height = options.outHeight
                }
            }

            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                val isoVal = exif.getAttributeInt(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY, -1)
                if (isoVal != -1) iso = isoVal
                if (width == 0) {
                    width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0)
                    height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0)
                }
                make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim()?.ifBlank { null }
                model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim()?.ifBlank { null }
                exposure = exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME)?.trim()
                    ?.ifBlank { null }?.let { "$it s" }
                aperture = exif.getAttribute(ExifInterface.TAG_F_NUMBER)?.trim()
                    ?.ifBlank { null }?.let { rational ->
                        parseRational(rational)?.let { "f/$it" }
                    }
                focalLength = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH)?.trim()
                    ?.ifBlank { null }?.let { rational ->
                        parseRational(rational)?.let { focal ->
                            if (focal % 1.0 == 0.0) "${focal.toInt()} mm" else "${"%.1f".format(focal)} mm"
                        }
                    }
                val orientationVal = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)
                if (orientationVal != 1) orientation = orientationVal
                dateTaken = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)?.trim()
                    ?.ifBlank { null }?.let { taken ->
                        try {
                            LocalDateTime.parse(taken, DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss"))
                                .atZone(ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli()
                        } catch (e: Exception) {
                            null
                        }
                    }
                lat = parseGpsRational(exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE), exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF))
                lon = parseGpsRational(exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE), exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF))
            }

            val latVal = lat
            val lonVal = lon
            val locationName = if (latVal != null && lonVal != null) {
                try {
                    GeocodingService.reverseGeocode(latVal, lonVal)
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }

            if (width > 0 && height > 0) {
                ImageMetadata(
                    width = width,
                    height = height,
                    iso = iso,
                    lat = lat,
                    lon = lon,
                    locationName = locationName,
                    cameraMake = make,
                    cameraModel = model,
                    exposure = exposure,
                    aperture = aperture,
                    focalLength = focalLength,
                    dateTaken = dateTaken,
                    orientation = orientation
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(
            text = "$label: ",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 13.sp
        )
    }
}

private fun parseRational(value: String): Double? {
    val parts = value.split("/")
    return when (parts.size) {
        1 -> parts[0].trim().toDoubleOrNull()
        2 -> {
            val num = parts[0].trim().toDoubleOrNull() ?: return null
            val den = parts[1].trim().toDoubleOrNull() ?: return null
            if (den == 0.0) null else num / den
        }
        else -> null
    }
}

private fun parseGpsRational(rational: String?, ref: String?): Double? {
    if (rational == null) return null
    val parts = rational.split(",")
    if (parts.size != 3) return null
    val degrees = parts[0].trim().split("/")
    val minutes = parts[1].trim().split("/")
    val seconds = parts[2].trim().split("/")
    if (degrees.size != 2 || minutes.size != 2 || seconds.size != 2) return null
    val d = degrees[0].toDoubleOrNull() ?: return null
    val dDen = degrees[1].toDoubleOrNull() ?: return null
    val m = minutes[0].toDoubleOrNull() ?: return null
    val mDen = minutes[1].toDoubleOrNull() ?: return null
    val s = seconds[0].toDoubleOrNull() ?: return null
    val sDen = seconds[1].toDoubleOrNull() ?: return null
    if (dDen == 0.0 || mDen == 0.0 || sDen == 0.0) return null
    var result = d / dDen + m / mDen / 60.0 + s / sDen / 3600.0
    if (ref == "S" || ref == "W") result = -result
    return result
}

private fun orientationLabel(orientation: Int): String = when (orientation) {
    1 -> "Normal"
    2, 4 -> "Flipped"
    3 -> "Rotated 180°"
    5, 7 -> "Transposed"
    6 -> "Rotated 90° CW"
    8 -> "Rotated 270° CW"
    else -> "Unknown"
}

private fun formatDate(timestamp: Long): String {
    if (timestamp == 0L) return "Unknown"
    val localDateTime = Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()
    return localDateTime.format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm"))
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> "${"%.1f".format(bytes.toDouble() / (1024 * 1024))} MB"
    }
}

@Composable
fun WeatherWidgetCard(
    settings: AppSettings,
    weatherInfo: WeatherInfo?,
    isFetchingWeather: Boolean,
    weatherExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0F172A), RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${settings.weatherCity} Weather",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
                Row {
                    IconButton(onClick = onToggleExpanded, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (weatherExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (weatherExpanded) "Collapse" else "Expand",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onRefreshWeather, modifier = Modifier.size(36.dp)) {
                        if (isFetchingWeather) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (weatherInfo != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${weatherInfo.currentTemp}°C",
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = WeatherService.getWeatherDescription(weatherInfo.currentConditionCode),
                            style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE2E8F0)),
                            fontSize = 18.sp
                        )

                    }
                }

                if (weatherExpanded) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "3-Day Forecast",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    weatherInfo.forecast.take(3).forEach { day ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = day.date.substring(5),
                                style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFCBD5E1))
                            )
                            Text(
                                text = WeatherService.getWeatherDescription(day.conditionCode).substringAfter(" ").substringBefore(" "),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "${day.minTemp}° / ${day.maxTemp}°",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No weather data. Tap refresh to load.",
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private enum class CalendarViewMode(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month")
}

@Composable
fun CalendarWidgetCard(onEventClick: (CalendarEvent) -> Unit) {
    var viewMode by rememberSaveable { mutableStateOf(CalendarViewMode.MONTH) }
    var anchorEpochDay by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    // When the day view was opened by tapping a day in the month/week view, remember
    // which view to return to (the back arrow navigates back to it)
    var dayViewReturnMode by rememberSaveable { mutableStateOf(CalendarViewMode.MONTH) }
    var isDrillDownDay by rememberSaveable { mutableStateOf(false) }
    val anchorDate = LocalDate.ofEpochDay(anchorEpochDay)
    val context = LocalContext.current

    fun drillDownToDay(day: LocalDate, fromMode: CalendarViewMode) {
        anchorEpochDay = day.toEpochDay()
        dayViewReturnMode = fromMode
        isDrillDownDay = true
        viewMode = CalendarViewMode.DAY
    }

    var hasCalendarPermission by remember { mutableStateOf(CalendarService.hasReadPermission(context)) }
    var events by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCalendarPermission = granted }

    // Re-query the calendar provider when the visible range changes (DAVx5 keeps
    // the provider itself in sync in the background)
    LaunchedEffect(viewMode, anchorEpochDay, hasCalendarPermission) {
        events = if (hasCalendarPermission) {
            withContext(Dispatchers.IO) {
                val (fromMillis, toMillis) = calendarQueryRange(anchorDate, viewMode)
                CalendarService.queryEvents(context, fromMillis, toMillis)
            }
        } else {
            emptyList()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0F172A), RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // View mode selector: day / week / month; a back arrow is shown while the
            // day view was opened by tapping a day in the month/week view
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (viewMode == CalendarViewMode.DAY && isDrillDownDay) {
                    IconButton(
                        onClick = {
                            viewMode = dayViewReturnMode
                            isDrillDownDay = false
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to ${dayViewReturnMode.label.lowercase()} view",
                            tint = Color.White
                        )
                    }
                }
                CalendarViewMode.values().forEach { mode ->
                    val isSelected = viewMode == mode
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            viewMode = mode
                            isDrillDownDay = false
                        },
                        label = {
                            Text(
                                text = mode.label,
                                color = if (isSelected) Color.White else Color(0xFF94A3B8)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF38BDF8),
                            containerColor = Color.Transparent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation header: previous / next
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { anchorEpochDay = previousAnchor(anchorDate, viewMode).toEpochDay() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous",
                        tint = Color.White
                    )
                }
                Text(
                    text = calendarHeaderLabel(anchorDate, viewMode),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(
                    onClick = { anchorEpochDay = nextAnchor(anchorDate, viewMode).toEpochDay() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!hasCalendarPermission) {
                CalendarPermissionPrompt(
                    onRequestPermission = {
                        permissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                    }
                )
            } else {
                when (viewMode) {
                    // Filter to the anchor date so the day view is correct even while
                    // the day-range query is still in flight
                    CalendarViewMode.DAY -> CalendarDayContent(
                        date = anchorDate,
                        events = events.filter { eventDate(it) == anchorDate },
                        onEventClick = onEventClick
                    )
                    CalendarViewMode.WEEK -> CalendarWeekContent(anchorDate, events) { day ->
                        drillDownToDay(day, CalendarViewMode.WEEK)
                    }
                    CalendarViewMode.MONTH -> CalendarMonthContent(anchorDate, events) { day ->
                        drillDownToDay(day, CalendarViewMode.MONTH)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarPermissionPrompt(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No calendar access",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Grant calendar permission to display events, or connect via DAVx5 (Settings → Calendar Connection)",
            color = Color(0xFF94A3B8),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onRequestPermission,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Grant Access")
        }
    }
}

private fun calendarHeaderLabel(date: LocalDate, mode: CalendarViewMode): String {
    return when (mode) {
        CalendarViewMode.DAY -> date.format(
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())
        )
        CalendarViewMode.WEEK -> {
            val weekStart = date.minusDays((date.dayOfWeek.value - 1).toLong())
            val weekEnd = weekStart.plusDays(6)
            val startFormat = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
            val endFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
            "${weekStart.format(startFormat)} – ${weekEnd.format(endFormat)}"
        }
        CalendarViewMode.MONTH -> {
            val monthName = date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
            "$monthName ${date.year}"
        }
    }
}

private fun previousAnchor(date: LocalDate, mode: CalendarViewMode): LocalDate = when (mode) {
    CalendarViewMode.DAY -> date.minusDays(1)
    CalendarViewMode.WEEK -> date.minusDays(7)
    CalendarViewMode.MONTH -> addMonths(date, -1)
}

private fun nextAnchor(date: LocalDate, mode: CalendarViewMode): LocalDate = when (mode) {
    CalendarViewMode.DAY -> date.plusDays(1)
    CalendarViewMode.WEEK -> date.plusDays(7)
    CalendarViewMode.MONTH -> addMonths(date, 1)
}

private fun addMonths(date: LocalDate, months: Long): LocalDate {
    val target = YearMonth.from(date).plusMonths(months)
    return target.atDay(minOf(date.dayOfMonth, target.lengthOfMonth()))
}

// Epoch millis range covering the currently visible day / week / month
private fun calendarQueryRange(date: LocalDate, mode: CalendarViewMode): Pair<Long, Long> {
    val zone = ZoneId.systemDefault()
    val start: LocalDate = when (mode) {
        CalendarViewMode.DAY -> date
        CalendarViewMode.WEEK -> date.minusDays((date.dayOfWeek.value - 1).toLong())
        CalendarViewMode.MONTH -> YearMonth.from(date).atDay(1)
    }
    val end: LocalDate = when (mode) {
        CalendarViewMode.DAY -> date
        CalendarViewMode.WEEK -> start.plusDays(6)
        CalendarViewMode.MONTH -> YearMonth.from(date).atEndOfMonth()
    }
    return Pair(
        start.atStartOfDay(zone).toInstant().toEpochMilli(),
        end.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
    )
}

private fun eventDate(event: CalendarEvent): LocalDate =
    Instant.ofEpochMilli(event.begin).atZone(ZoneId.systemDefault()).toLocalDate()

@Composable
private fun CalendarDayContent(
    date: LocalDate,
    events: List<CalendarEvent>,
    onEventClick: (CalendarEvent) -> Unit
) {
    val today = LocalDate.now()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        if (events.isEmpty()) {
            Text(
                text = if (date == today) "No events planned for today" else "No events planned for this day",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp
            )
        } else {
            if (date == today) {
                Text(
                    text = "Today's Agenda",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            events.forEach { event ->
                EventCard(event = event, onClick = { onEventClick(event) })
            }
        }
    }
}

@Composable
private fun CalendarWeekContent(
    anchorDate: LocalDate,
    events: List<CalendarEvent>,
    onSelectDay: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val weekStart = anchorDate.minusDays((anchorDate.dayOfWeek.value - 1).toLong())
    val daysWithEvents = events.map { eventDate(it) }.toSet()

    Row(modifier = Modifier.fillMaxWidth()) {
        for (i in 0 until 7) {
            val day = weekStart.plusDays(i.toLong())
            val isToday = day == today
            val hasEvents = day in daysWithEvents
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelectDay(day) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            color = if (isToday) Color(0xFF38BDF8) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.dayOfMonth.toString(),
                        color = if (isToday) Color(0xFF0F172A) else Color.White,
                        fontSize = 14.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(
                            color = if (hasEvents) Color(0xFF38BDF8) else Color.Transparent,
                            shape = RoundedCornerShape(50)
                        )
                )
            }
        }
    }
}

@Composable
private fun CalendarMonthContent(
    anchorDate: LocalDate,
    events: List<CalendarEvent>,
    onSelectDay: (LocalDate) -> Unit
) {
    val yearMonth = YearMonth.from(anchorDate)
    val startDay = yearMonth.atDay(1).dayOfWeek.value
    val daysInMonth = yearMonth.lengthOfMonth()
    val totalCells = ((startDay - 1) + daysInMonth + 6) / 7 * 7
    val today = LocalDate.now()
    val daysWithEvents = events.map { eventDate(it) }.toSet()

    Column {
        val daysOfWeek = listOf("M", "T", "W", "T", "F", "S", "S")
        Row(modifier = Modifier.fillMaxWidth()) {
            daysOfWeek.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val rowsCount = totalCells / 7
        for (r in 0 until rowsCount) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (c in 0 until 7) {
                    val index = r * 7 + c
                    val dayNum = index - (startDay - 2)
                    val isValidDay = dayNum in 1..daysInMonth
                    val isToday = isValidDay &&
                        dayNum == today.dayOfMonth &&
                        yearMonth == YearMonth.from(today)
                    val hasEvents = isValidDay && yearMonth.atDay(dayNum) in daysWithEvents

                    // Fixed-height cells keep even 6-row months inside the widget
                    // without squeezing the last row
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                color = if (isToday) Color(0xFF38BDF8) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable(enabled = isValidDay) { onSelectDay(yearMonth.atDay(dayNum)) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isValidDay) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = dayNum.toString(),
                                    color = if (isToday) Color(0xFF0F172A) else Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .background(
                                            color = if (hasEvents) {
                                                if (isToday) Color(0xFF0F172A) else Color(0xFF38BDF8)
                                            } else Color.Transparent,
                                            shape = RoundedCornerShape(50)
                                        )
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun EventCard(event: CalendarEvent, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0x1FFFFFFF)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    fontSize = 13.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                if (event.location != null) {
                    Text(
                        text = event.location,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = eventTimeLabel(event),
                fontSize = 11.sp,
                color = Color(0xFF38BDF8)
            )
        }
    }
}

private fun eventTimeLabel(event: CalendarEvent): String {
    if (event.allDay) return "All day"
    val zone = ZoneId.systemDefault()
    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    val begin = Instant.ofEpochMilli(event.begin).atZone(zone).toLocalTime().format(formatter)
    val end = Instant.ofEpochMilli(event.end).atZone(zone).toLocalTime().format(formatter)
    return "$begin – $end"
}

private fun eventFullDateLabel(event: CalendarEvent): String =
    Instant.ofEpochMilli(event.begin)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()))

@Composable
private fun EventDetailsOverlay(
    event: CalendarEvent,
    isLandscape: Boolean,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim - tap outside the panel to close it
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.matchParentSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onClose() })
                    }
            )
        }

        // Panel sliding from the bottom (portrait) or from the left (landscape)
        AnimatedVisibility(
            visible = true,
            enter = if (isLandscape) {
                slideInHorizontally(initialOffsetX = { -it })
            } else {
                slideInVertically(initialOffsetY = { it })
            },
            exit = if (isLandscape) {
                slideOutHorizontally(targetOffsetX = { -it })
            } else {
                slideOutVertically(targetOffsetY = { it })
            },
            modifier = Modifier.align(
                if (isLandscape) Alignment.CenterStart else Alignment.BottomCenter
            )
        ) {
            EventDetailsContent(
                event = event,
                isLandscape = isLandscape,
                onClose = onClose
            )
        }
    }
}

@Composable
private fun EventDetailsContent(
    event: CalendarEvent,
    isLandscape: Boolean,
    onClose: () -> Unit
) {
    val panelModifier = if (isLandscape) {
        Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.42f)
            .widthIn(max = 460.dp)
            .background(
                Color(0xF20F172A),
                RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            )
    } else {
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.62f)
            .background(
                Color(0xF20F172A),
                RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
    }

    Box(
        modifier = panelModifier
            .pointerInput(Unit) { detectTapGestures { } } // Consume taps inside the panel
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Event Details",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }

            HorizontalDivider(color = Color(0x33FFFFFF), thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    fontSize = 18.sp
                )
                InfoRow("Date", eventFullDateLabel(event))
                InfoRow("Time", eventTimeLabel(event))
                event.location?.let { InfoRow("Location", it) }
                event.organizer?.let { InfoRow("Organizer", it) }
                event.availability?.let { InfoRow("Status", it) }
                event.description?.let { description ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Description",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = description,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
