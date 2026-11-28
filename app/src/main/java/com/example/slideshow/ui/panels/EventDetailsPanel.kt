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
internal fun EventDetailsOverlay(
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
                    .background(AppColors.Scrim)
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
                AppColors.Panel,
                RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            )
    } else {
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.62f)
            .background(
                AppColors.Panel,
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

            HorizontalDivider(color = AppColors.Divider, thickness = 1.dp)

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
                        color = AppColors.TextMuted,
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
