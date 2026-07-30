package com.example.slideshow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import coil.compose.AsyncImage
import com.example.slideshow.data.ImageItem
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.WeatherInfo
import com.example.slideshow.data.WeatherService
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause

@Composable
fun FrontpageView(
    settings: AppSettings,
    images: List<ImageItem>,
    weatherInfo: WeatherInfo?,
    isFetchingWeather: Boolean,
    onRefreshWeather: () -> Unit,
    onOpenSettings: () -> Unit,
    onMenuClick: () -> Unit
) {
    // Live clock and date
    var timeText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) {
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())
        while (true) {
            val now = LocalTime.now()
            val today = LocalDate.now()
            timeText = now.format(timeFormatter)
            dateText = today.format(dateFormatter)
            delay(1000)
        }
    }

    var currentImageIndex by remember { mutableStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var showControls by remember { mutableStateOf(true) }

    LaunchedEffect(currentImageIndex, isPlaying, settings.transitionIntervalSec, images) {
        if (isPlaying && images.isNotEmpty()) {
            delay(settings.transitionIntervalSec * 1000L)
            currentImageIndex = (currentImageIndex + 1) % images.size
        }
    }

    LaunchedEffect(showControls) {
        if (showControls && images.isNotEmpty()) {
            delay(4000L)
            showControls = false
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Modern dark-themed dashboard background with neon highlights
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { showControls = !showControls })
            }
    ) {
        // Gradient base background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F172A), // Slate 900
                            Color(0xFF1E1B4B)  // Indigo 950
                        )
                    )
                )
        )

        // Slideshow background image with auto-advance
        if (images.isNotEmpty()) {
            AsyncImage(
                model = images[currentImageIndex].uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.5f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: Time, Date & Hamburger/Quick Buttons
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
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = if (isLandscape) 56.sp else 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8) // Sky blue neon
                            )
                        )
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

                if (isLandscape) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Settings Button
                        Button(
                            onClick = onOpenSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)), // Slate 600
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(56.dp)
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White)
                        }
                    }
                }
            }

            // Middle Section: Responsive layout with Weather and Calendar
            val middleSectionModifier = Modifier
                .weight(1f)
                .fillMaxWidth()

            if (isLandscape) {
                Row(
                    modifier = middleSectionModifier,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Weather Card
                    if (settings.isWeatherEnabled) {
                        Box(
                            modifier = Modifier
                                .weight(if (settings.isCalendarEnabled) 1.2f else 3f)
                                .fillMaxHeight()
                        ) {
                            WeatherWidgetCard(
                                settings = settings,
                                weatherInfo = weatherInfo,
                                isFetchingWeather = isFetchingWeather,
                                onRefreshWeather = onRefreshWeather
                            )
                        }
                    }

                    // Calendar Card
                    if (settings.isCalendarEnabled) {
                        Box(
                            modifier = Modifier
                                .weight(1.8f)
                                .fillMaxHeight()
                        ) {
                            CalendarWidgetCard()
                        }
                    }
                }
            } else {
                // Portrait layout: vertical stack
                Column(
                    modifier = middleSectionModifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Weather Card (full width, fixed height)
                    if (settings.isWeatherEnabled) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                        ) {
                            WeatherWidgetCard(
                                settings = settings,
                                weatherInfo = weatherInfo,
                                isFetchingWeather = isFetchingWeather,
                                onRefreshWeather = onRefreshWeather
                            )
                        }
                    }

                    // Calendar Card (full width, fixed height)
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

            // Bottom Section: Status & Footer info
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = if (settings.folderUri == null) "⚠️ Select a source folder in settings to load images" else "📂 Active Collection: ${settings.folderPathText}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (settings.folderUri == null) Color(0xFFFBBF24) else Color(0xFF94A3B8)
                    )
                )
            }
        }
        // Slideshow Controls Overlay
        if (showControls && images.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0x80000000))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val currentImage = images[currentImageIndex]
                Column {
                    Text(
                        text = currentImage.name,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Collection: ${currentImage.collectionName}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .background(Color(0xB30F172A), RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                IconButton(
                    onClick = {
                        currentImageIndex = if (currentImageIndex - 1 < 0) images.size - 1 else currentImageIndex - 1
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous", tint = Color.White)
                }

                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier
                        .background(Color(0xFF3B82F6), CircleShape)
                        .size(56.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(
                    onClick = {
                        currentImageIndex = (currentImageIndex + 1) % images.size
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next", tint = Color.White)
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .background(Color(0x66000000), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${currentImageIndex + 1} / ${images.size}",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun WeatherWidgetCard(
    settings: AppSettings,
    weatherInfo: WeatherInfo?,
    isFetchingWeather: Boolean,
    onRefreshWeather: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x1FFFFFFF), RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weather: ${settings.weatherCity}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(onClick = onRefreshWeather, modifier = Modifier.size(36.dp)) {
                    if (isFetchingWeather) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = Color.White)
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
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = WeatherService.getWeatherDescription(weatherInfo.currentConditionCode),
                        style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE2E8F0)),
                        fontSize = 18.sp
                    )
                }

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
                            text = day.date.substring(5), // Show mm-dd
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
            .background(Color(0x1FFFFFFF), RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val yearMonth = remember { YearMonth.now() }
            val monthName = remember { yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) }
            val startDay = remember { yearMonth.atDay(1).dayOfWeek.value } // 1 = Mon, 7 = Sun
            val daysInMonth = remember { yearMonth.lengthOfMonth() }
            val totalCells = remember { ((startDay - 1) + daysInMonth + 6) / 7 * 7 }
            val today = remember { LocalDate.now().dayOfMonth }

            // Monthly Grid (Left Side)
            Column(modifier = Modifier.weight(1.2f)) {
                Text(
                    text = "$monthName ${yearMonth.year}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Day of week headers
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

                // Use custom Column and Rows to avoid LazyVerticalGrid nesting crashes in scrollable view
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

            // Agenda / Event list (Right Side)
            Column(
                modifier = Modifier
                    .weight(0.8f)
                    .fillMaxHeight()
                    .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
                    .background(Color(0x0AFFFFFF), RoundedCornerShape(12.dp))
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

