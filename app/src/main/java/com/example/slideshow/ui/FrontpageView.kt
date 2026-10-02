package com.example.slideshow.ui

import android.content.Context
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.slideshow.data.ImageItem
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
    onOpenSettings: () -> Unit,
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
    var showControls by remember { mutableStateOf(true) }
    var showMoreInfoDialog by remember { mutableStateOf(false) }
    var weatherExpanded by remember { mutableStateOf(false) }
    var imageMetadata by remember { mutableStateOf<ImageMetadata?>(null) }
    val context = LocalContext.current

    LaunchedEffect(currentImageIndex, isPlaying, settings.transitionIntervalSec, images) {
        if (isPlaying && images.isNotEmpty()) {
            delay(settings.transitionIntervalSec * 1000L)
            onNextImage()
        }
    }

    LaunchedEffect(showControls) {
        isPlaying = !showControls
        if (showControls) {
            delay(10000L)
            showControls = false
        }
    }

    LaunchedEffect(showMoreInfoDialog) {
        if (showMoreInfoDialog && images.isNotEmpty()) {
            imageMetadata = loadImageMetadata(context, images[currentImageIndex].uri)
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(images.size) {
                if (images.isEmpty()) return@pointerInput
                val slop = viewConfiguration.touchSlop.toFloat()
                awaitEachGesture {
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
                        showControls = !showControls
                    }
                }
            }
    ) {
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

        if (images.isNotEmpty()) {
            AsyncImage(
                model = images[currentImageIndex].uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 1.0f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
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

                if (isLandscape) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onOpenSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(56.dp)
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White)
                        }
                    }
                }
            }

            val middleSectionModifier = Modifier
                .weight(1f)
                .fillMaxWidth()

            if (isLandscape && !showControls) {
                if (settings.isCalendarEnabled) {
                    Row(
                        modifier = middleSectionModifier,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        if (settings.isWeatherEnabled) {
                            Box(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .fillMaxHeight()
                            ) {
                                WeatherWidgetCard(
                                    settings = settings,
                                    weatherInfo = weatherInfo,
                                    isFetchingWeather = isFetchingWeather,
                                    weatherExpanded = weatherExpanded,
                                    onToggleExpanded = { weatherExpanded = !weatherExpanded },
                                    onRefreshWeather = onRefreshWeather
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1.8f)
                                .fillMaxHeight()
                        ) {
                            CalendarWidgetCard()
                        }
                    }
                } else if (settings.isWeatherEnabled) {
                    Box(
                        modifier = middleSectionModifier,
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 400.dp)
                                .fillMaxHeight()
                        ) {
                            WeatherWidgetCard(
                                settings = settings,
                                weatherInfo = weatherInfo,
                                isFetchingWeather = isFetchingWeather,
                                weatherExpanded = weatherExpanded,
                                onToggleExpanded = { weatherExpanded = !weatherExpanded },
                                onRefreshWeather = onRefreshWeather
                            )
                        }
                    }
                }
            } else {
                if (!showControls) {
                    Column(
                        modifier = middleSectionModifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (settings.isWeatherEnabled) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (weatherExpanded) 260.dp else 140.dp)
                            ) {
                                WeatherWidgetCard(
                                    settings = settings,
                                    weatherInfo = weatherInfo,
                                    isFetchingWeather = isFetchingWeather,
                                    weatherExpanded = weatherExpanded,
                                    onToggleExpanded = { weatherExpanded = !weatherExpanded },
                                    onRefreshWeather = onRefreshWeather
                                )
                            }
                        }

                        if (settings.isCalendarEnabled) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(380.dp)
                            ) {
                                CalendarWidgetCard()
                            }
                        }
                    }
                }
            }

            if (settings.folderUri == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.BottomCenter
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

        if (showControls && images.isNotEmpty()) {
            val currentImage = images[currentImageIndex]

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0xCC000000))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentImage.name,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Active Collection: ${settings.folderPathText}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Modified: ${formatDate(currentImage.dateModified)}",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = { showMoreInfoDialog = true }) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = "More Info",
                        tint = Color.White
                    )
                }
            }


        }
    }

    if (showMoreInfoDialog && images.isNotEmpty()) {
        val currentImage = images[currentImageIndex]
        AlertDialog(
            onDismissRequest = { showMoreInfoDialog = false },
            containerColor = Color(0xFF1E293B),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFE2E8F0),
            title = {
                Text(
                    text = currentImage.name,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoRow("Collection", currentImage.collectionName)
                    InfoRow("Active Collection", settings.folderPathText)
                    InfoRow("Date Modified", formatDate(currentImage.dateModified))
                    if (currentImage.fileSize > 0) {
                        InfoRow("File Size", formatFileSize(currentImage.fileSize))
                    }
                    val meta = imageMetadata
                    if (meta != null) {
                        InfoRow("Resolution", "${meta.width} × ${meta.height}")
                        if (meta.iso != null) {
                            InfoRow("ISO", meta.iso.toString())
                        }
                        if (meta.lat != null && meta.lon != null) {
                            InfoRow("GPS", "${"%.6f".format(meta.lat)}, ${"%.6f".format(meta.lon)}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoreInfoDialog = false }) {
                    Text("Close", color = Color(0xFF38BDF8))
                }
            }
        )
    }
}

private data class ImageMetadata(
    val width: Int,
    val height: Int,
    val iso: Int?,
    val lat: Double?,
    val lon: Double?
)

private suspend fun loadImageMetadata(context: Context, uri: Uri): ImageMetadata? {
    return withContext(Dispatchers.IO) {
        try {
            var width = 0
            var height = 0
            var iso: Int? = null

            context.contentResolver.openInputStream(uri)?.use { stream ->
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(stream, null, options)
                if (options.outWidth > 0 && options.outHeight > 0) {
                    width = options.outWidth
                    height = options.outHeight
                }
            }

            var lat: Double? = null
            var lon: Double? = null

            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                val isoVal = exif.getAttributeInt(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY, -1)
                if (isoVal != -1) iso = isoVal
                if (width == 0) {
                    width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0)
                    height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0)
                }
                lat = parseGpsRational(exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE), exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF))
                lon = parseGpsRational(exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE), exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF))
            }

            if (width > 0 && height > 0) ImageMetadata(width, height, iso, lat, lon) else null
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

@Composable
fun CalendarWidgetCard() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0F172A), RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val yearMonth = remember { YearMonth.now() }
            val monthName = remember { yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) }
            val startDay = remember { yearMonth.atDay(1).dayOfWeek.value }
            val daysInMonth = remember { yearMonth.lengthOfMonth() }
            val totalCells = remember { ((startDay - 1) + daysInMonth + 6) / 7 * 7 }
            val today = remember { LocalDate.now().dayOfMonth }

            Column(modifier = Modifier.weight(1.2f)) {
                Text(
                    text = "$monthName ${yearMonth.year}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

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
                            val isToday = isValidDay && dayNum == today

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(
                                        color = if (isToday) Color(0xFF38BDF8) else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isValidDay) {
                                    Text(
                                        text = dayNum.toString(),
                                        color = if (isToday) Color(0xFF0F172A) else Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.8f)
                    .fillMaxHeight()
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                    .background(Color(0x220F172A), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Today's Agenda",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                val mockEvents = listOf(
                    "08:00 - Syncthing Sync",
                    "12:00 - Lunch with family",
                    "19:00 - Slideshow review"
                )

                mockEvents.forEach { event ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0x1FFFFFFF)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = event,
                            modifier = Modifier.padding(8.dp),
                            fontSize = 11.sp,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }
        }
    }
}
