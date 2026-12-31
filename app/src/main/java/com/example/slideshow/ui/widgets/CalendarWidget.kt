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
fun CalendarWidgetCard(
    onEventClick: (CalendarEvent) -> Unit,
    selectedCalendarIds: Set<Long> = emptySet()
) {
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
    // the provider itself in sync in the background) or when the set of enabled
    // calendars changes.
    LaunchedEffect(viewMode, anchorEpochDay, hasCalendarPermission, selectedCalendarIds) {
        events = if (hasCalendarPermission) {
            withContext(Dispatchers.IO) {
                val (fromMillis, toMillis) = CalendarRange.queryRange(anchorDate, viewMode)
                CalendarService.queryEvents(context, fromMillis, toMillis, selectedCalendarIds)
            }
        } else {
            emptyList()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Widget, RoundedCornerShape(24.dp))
            .border(1.dp, AppColors.Divider, RoundedCornerShape(24.dp))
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
                                color = if (isSelected) Color.White else AppColors.TextMuted
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Accent,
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
                    onClick = { anchorEpochDay = CalendarRange.previousAnchor(anchorDate, viewMode).toEpochDay() },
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
                    onClick = { anchorEpochDay = CalendarRange.nextAnchor(anchorDate, viewMode).toEpochDay() },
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
                        events = events.filter { CalendarRange.eventCoversDate(it, anchorDate) },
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
            text = "Grant calendar permission to display events, or connect via DAVx5 (Settings → Agenda)",
            color = AppColors.TextMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onRequestPermission,
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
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

internal fun eventTimeLabel(event: CalendarEvent): String {
    if (event.allDay) return "All day"
    val zone = ZoneId.systemDefault()
    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    val begin = Instant.ofEpochMilli(event.begin).atZone(zone).toLocalTime().format(formatter)
    val end = Instant.ofEpochMilli(event.end).atZone(zone).toLocalTime().format(formatter)
    return "$begin – $end"
}

internal fun eventFullDateLabel(event: CalendarEvent): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())
    val dates = CalendarRange.eventDates(event)
    val first = dates.first()
    val last = dates.last()
    return if (last > first) {
        "${first.format(formatter)} – ${last.format(formatter)}"
    } else {
        first.format(formatter)
    }
}
