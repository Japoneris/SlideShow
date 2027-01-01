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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.filled.Sell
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
import androidx.compose.ui.unit.Dp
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
import com.example.slideshow.data.QuickLinkBarPosition
import com.example.slideshow.data.WeatherInfo
import com.example.slideshow.data.WeatherService
import com.example.slideshow.data.WidgetAlignment
import com.example.slideshow.data.WidgetLayout
import com.example.slideshow.data.WidgetSizing
import com.example.slideshow.data.widgetLayoutFor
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


@OptIn(ExperimentalLayoutApi::class)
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
    activeWeatherLocationIndex: Int,
    onPreviousWeatherLocation: () -> Unit,
    onNextWeatherLocation: () -> Unit,
    showWeatherWidget: Boolean,
    showCalendarWidget: Boolean,
    onToggleWeatherWidget: () -> Unit,
    onToggleCalendarWidget: () -> Unit,
    showQuickLinksBar: Boolean,
    onToggleQuickLinksBar: () -> Unit,
    onCalendarEventClick: (CalendarEvent) -> Unit,
    onMenuClick: () -> Unit,
    onShowInfo: () -> Unit,
    onEditTag: () -> Unit
) {
    // The quick links bar occupies one screen edge; the dashboard content is inset
    // on that edge so nothing is hidden behind it.
    val showBar = settings.isQuickLinksEnabled && showQuickLinksBar &&
        settings.quickLinks.isNotEmpty()
    val barPosition = settings.quickLinksBarPosition
    val barThickness = 88.dp
    val basePadding = WidgetSizing.DASHBOARD_MARGIN_DP.dp
    val contentPadding = PaddingValues(
        start = basePadding + if (showBar && barPosition == QuickLinkBarPosition.LEFT) barThickness else 0.dp,
        top = basePadding + if (showBar && barPosition == QuickLinkBarPosition.TOP) barThickness else 0.dp,
        end = basePadding + if (showBar && barPosition == QuickLinkBarPosition.RIGHT) barThickness else 0.dp,
        bottom = basePadding + if (showBar && barPosition == QuickLinkBarPosition.BOTTOM) barThickness else 0.dp
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // Percentages are relative to the screen, not to the space left by the quick
        // links bar: showing or hiding the bar must not resize the widgets.
        val screenWidth = maxWidth.value

        // Content on top - widgets and buttons consume taps; taps on the empty screen
        // fall through to the root Box, which hides any open widgets
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar - always visible: hamburger + time/date | widget toggles + info button.
            // On narrow phones the action buttons move to their own wrapping row so
            // none of them are clipped off the right edge.
            val compactTopBar = WidgetSizing.isCompactTopBar(screenWidth)
            val buttonSize = if (compactTopBar) 44.dp else 48.dp

            @Composable
            fun BrandAndClock() {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier
                            .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                            .size(buttonSize)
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
            }

            @Composable
            fun ActionButtons() {
                IconButton(
                    onClick = onTogglePlayback,
                    modifier = Modifier
                        .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                    .size(buttonSize)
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
                            .size(buttonSize)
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
                            .size(buttonSize)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cloud,
                            contentDescription = "Toggle Weather Widget",
                            tint = if (showWeatherWidget) AppColors.Accent else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                if (settings.isQuickLinksEnabled && settings.quickLinks.isNotEmpty()) {
                    IconButton(
                        onClick = onToggleQuickLinksBar,
                        modifier = Modifier
                            .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                            .size(buttonSize)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = if (showBar) "Hide Quick Links" else "Show Quick Links",
                            tint = if (showBar) AppColors.Accent else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onEditTag,
                    modifier = Modifier
                        .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                    .size(buttonSize)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sell,
                        contentDescription = "Edit Image Tag",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(
                    onClick = onShowInfo,
                    modifier = Modifier
                        .background(AppColors.ButtonOverlay, RoundedCornerShape(12.dp))
                    .size(buttonSize)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Image Info",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            if (compactTopBar) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BrandAndClock()
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ActionButtons()
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandAndClock()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionButtons()
                    }
                }
            }

            // Middle section: widgets, shown only when toggled on from the top bar.
            // Arrangement, alignment and widths all come from settings, so the same
            // rules apply in both orientations.
            val middleSectionModifier = Modifier
                .weight(1f)
                .fillMaxWidth()

            if (showWeatherWidget || showCalendarWidget) {
                BoxWithConstraints(modifier = middleSectionModifier) {
                    val widgetLayout = settings.widgetLayoutFor(isLandscape)
                    val widths = WidgetSizing.widths(
                        layout = widgetLayout,
                        weatherPercent = settings.weatherWidgetWidthPercent,
                        calendarPercent = settings.calendarWidgetWidthPercent,
                        showWeather = showWeatherWidget,
                        showCalendar = showCalendarWidget,
                        referenceWidth = WidgetSizing.screenReferenceWidth(screenWidth),
                        availableWidth = maxWidth.value,
                        spacing = WIDGET_GUTTER_DP
                    )
                    val weatherHeight = if (weatherExpanded) 260.dp else 140.dp

                    if (widgetLayout == WidgetLayout.STACKED) {
                        // Stacked in landscape and in portrait. Vertical scrolling
                        // keeps both widgets reachable on shorter screens.
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(WIDGET_GUTTER_DP.dp),
                            horizontalAlignment = settings.widgetAlignment.columnAlignment
                        ) {
                            if (showWeatherWidget) {
                                SizedWidgetBox(widths.weather.dp, weatherHeight) {
                                    WeatherWidgetCard(
                                        settings = settings,
                                        weatherInfo = weatherInfo,
                                        isFetchingWeather = isFetchingWeather,
                                        weatherExpanded = weatherExpanded,
                                        onToggleExpanded = onToggleWeatherExpanded,
                                        onRefreshWeather = onRefreshWeather,
                                        activeLocationIndex = activeWeatherLocationIndex,
                                        onPreviousLocation = onPreviousWeatherLocation,
                                        onNextLocation = onNextWeatherLocation
                                    )
                                }
                            }
                            if (showCalendarWidget) {
                                SizedWidgetBox(widths.calendar.dp, 460.dp) {
                                    CalendarWidgetCard(
                                        onEventClick = onCalendarEventClick,
                                        selectedCalendarIds = settings.selectedCalendarIds
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(
                                WIDGET_GUTTER_DP.dp,
                                settings.widgetAlignment.columnAlignment
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showWeatherWidget) {
                                SizedWidgetBox(widths.weather.dp, weatherHeight) {
                                    WeatherWidgetCard(
                                        settings = settings,
                                        weatherInfo = weatherInfo,
                                        isFetchingWeather = isFetchingWeather,
                                        weatherExpanded = weatherExpanded,
                                        onToggleExpanded = onToggleWeatherExpanded,
                                        onRefreshWeather = onRefreshWeather,
                                        activeLocationIndex = activeWeatherLocationIndex,
                                        onPreviousLocation = onPreviousWeatherLocation,
                                        onNextLocation = onNextWeatherLocation
                                    )
                                }
                            }
                            if (showCalendarWidget) {
                                SizedWidgetBox(widths.calendar.dp, 460.dp) {
                                    CalendarWidgetCard(
                                        onEventClick = onCalendarEventClick,
                                        selectedCalendarIds = settings.selectedCalendarIds
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Folder warning
            if (settings.folders.isEmpty()) {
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

        if (showBar) {
            val barModifier = when (barPosition) {
                QuickLinkBarPosition.TOP -> Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 12.dp)
                QuickLinkBarPosition.BOTTOM -> Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 12.dp)
                QuickLinkBarPosition.LEFT -> Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 12.dp)
                QuickLinkBarPosition.RIGHT -> Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp)
            }
            QuickLinksBar(
                links = settings.quickLinks,
                position = barPosition,
                opacityPercent = settings.quickLinksBarOpacityPercent,
                modifier = barModifier
            )
        }
    }
}

private const val WIDGET_GUTTER_DP = 16f

private val WidgetAlignment.columnAlignment: Alignment.Horizontal
    get() = when (this) {
        WidgetAlignment.START -> Alignment.Start
        WidgetAlignment.CENTER -> Alignment.CenterHorizontally
        WidgetAlignment.END -> Alignment.End
    }

@Composable
private fun SizedWidgetBox(
    width: Dp,
    height: Dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .pointerInput(Unit) { detectTapGestures { } } // Consume taps on widget
    ) {
        content()
    }
}

