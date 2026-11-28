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
import com.example.slideshow.data.ImagePresentation
import com.example.slideshow.data.imagePresentation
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
internal fun DashboardOverlay(
    settings: AppSettings,
    timeText: String,
    dateText: String,
    isLandscape: Boolean,
    isPlaying: Boolean,
    onTogglePlayback: () -> Unit,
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
                            .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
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
                                    color = AppColors.Accent
                                )
                            )
                        }
                        if (settings.isDateEnabled) {
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = AppColors.TextMuted,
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
                    IconButton(
                        onClick = onTogglePlayback,
                        modifier = Modifier
                            .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause slideshow" else "Resume slideshow",
                            tint = if (isPlaying) AppColors.Accent else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    if (settings.isCalendarEnabled) {
                        IconButton(
                            onClick = onToggleCalendarWidget,
                            modifier = Modifier
                                .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "Toggle Calendar Widget",
                                tint = if (showCalendarWidget) AppColors.Accent else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    if (settings.isWeatherEnabled) {
                        IconButton(
                            onClick = onToggleWeatherWidget,
                            modifier = Modifier
                                .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Cloud,
                                contentDescription = "Toggle Weather Widget",
                                tint = if (showWeatherWidget) AppColors.Accent else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    if (settings.isQuickLinksEnabled) {
                        IconButton(
                            onClick = onToggleQuickLinksPanel,
                            modifier = Modifier
                                .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = "Toggle Quick Links Panel",
                                tint = if (showQuickLinksPanel) AppColors.Accent else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onShowInfo,
                        modifier = Modifier
                            .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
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
                            color = AppColors.Warning
                        )
                    )
                }
            }
        }
    }
}

