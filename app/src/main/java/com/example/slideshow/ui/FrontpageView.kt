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

@Composable
fun FrontpageView(
    settings: AppSettings,
    weatherInfo: WeatherInfo?,
    isFetchingWeather: Boolean,
    onRefreshWeather: () -> Unit,
    onStartSlideshow: () -> Unit,
    onOpenSettings: () -> Unit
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

    // Modern dark-themed dashboard background with neon highlights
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
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: Time, Date & Quick Control Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF38BDF8) // Sky blue neon
                        )
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Start Slideshow Button
                    Button(
                        onClick = onStartSlideshow,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)), // Emerald
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start Slideshow", fontWeight = FontWeight.Bold, color = Color.White)
                    }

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

            // Middle Section: Grid containing Widgets (Weather & Calendar)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Weather Widget Card (Glassmorphic)
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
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

                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "3-Day Forecast",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            weatherInfo.forecast.take(3).forEach { day ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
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

                // Calendar Widget Card (Glassmorphic)
                Box(
                    modifier = Modifier
                        .weight(1.8f)
                        .fillMaxHeight()
                        .background(Color(0x1FFFFFFF), RoundedCornerShape(24.dp))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Monthly Grid (Left Side)
                        Column(modifier = Modifier.weight(1.2f)) {
                            val yearMonth = YearMonth.now()
                            val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
                            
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

                            // Grid days calculator
                            val startDay = yearMonth.atDay(1).dayOfWeek.value // 1 = Mon, 7 = Sun
                            val daysInMonth = yearMonth.lengthOfMonth()
                            val totalCells = ((startDay - 1) + daysInMonth + 6) / 7 * 7
                            val today = LocalDate.now().dayOfMonth

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(7),
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(totalCells) { index ->
                                    val dayNum = index - (startDay - 2)
                                    val isValidDay = dayNum in 1..daysInMonth
                                    val isToday = isValidDay && dayNum == today

                                    Box(
                                        modifier = Modifier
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
    }
}
