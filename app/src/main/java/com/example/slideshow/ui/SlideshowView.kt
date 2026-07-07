package com.example.slideshow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.ExperimentalFoundationApi
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.ImageItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SlideshowView(
    settings: AppSettings,
    images: List<ImageItem>,
    onExit: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    // Prevent screen from sleeping while slideshow is running
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = false
        }
    }

    if (images.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F172A)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "No images found in collection",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                )
                Text(
                    text = "Please verify you have selected a folder containing image files (.jpg, .png, etc.) in settings.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF94A3B8)),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                ) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { images.size })
    var isPlaying by remember { mutableStateOf(true) }
    var showControls by remember { mutableStateOf(true) }

    // Auto-advance logic
    LaunchedEffect(pagerState.settledPage, isPlaying, settings.transitionIntervalSec) {
        if (isPlaying) {
            delay(settings.transitionIntervalSec * 1000L)
            val nextPage = (pagerState.settledPage + 1) % images.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    // Controls Auto-Hide timer
    LaunchedEffect(showControls) {
        if (showControls) {
            delay(4000L)
            showControls = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        showControls = !showControls
                    }
                )
            }
    ) {
        // Image Viewer
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val image = images[page]
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = image.uri,
                    contentDescription = image.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Compact Calendar Overlay (Always visible if enabled)
        if (settings.isCalendarEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .width(220.dp)
                    .background(Color(0xB30F172A), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val yearMonth = remember { YearMonth.now() }
                    val monthName = remember { yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) }
                    
                    Text(
                        text = "$monthName ${yearMonth.year}",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                            Text(
                                text = d,
                                modifier = Modifier.weight(1f),
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    val startDay = remember { yearMonth.atDay(1).dayOfWeek.value }
                    val daysInMonth = remember { yearMonth.lengthOfMonth() }
                    val totalCells = remember { ((startDay - 1) + daysInMonth + 6) / 7 * 7 }
                    val today = remember { LocalDate.now().dayOfMonth }
                    
                    val rowsCount = totalCells / 7
                    for (r in 0 until rowsCount) {
                        Row(modifier = Modifier.fillMaxWidth()) {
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
                                            shape = RoundedCornerShape(6.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isValidDay) {
                                        Text(
                                            text = dayNum.toString(),
                                            color = if (isToday) Color(0xFF0F172A) else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        // Overlay Navigation Controls
        if (showControls) {
            // Top Bar: Collection Details and Close Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0x80000000))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val currentImage = images[pagerState.currentPage]
                Column {
                    Text(
                        text = currentImage.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Collection: ${currentImage.collectionName}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp
                    )
                }

                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .background(Color(0x33FFFFFF), CircleShape)
                        .size(44.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Exit Slideshow", tint = Color.White)
                }
            }

            // Bottom Controller Overlay
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .background(Color(0xB30F172A), RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Previous Button
                IconButton(
                    onClick = {
                        val prevPage = if (pagerState.currentPage - 1 < 0) images.size - 1 else pagerState.currentPage - 1
                        coroutineScope.launch {
                            pagerState.scrollToPage(prevPage)
                        }
                    }
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Previous Image", tint = Color.White)
                }

                // Play / Pause Button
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

                // Next Button
                IconButton(
                    onClick = {
                        val nextPage = (pagerState.currentPage + 1) % images.size
                        coroutineScope.launch {
                            pagerState.scrollToPage(nextPage)
                        }
                    }
                ) {
                    Icon(Icons.Filled.ArrowForward, contentDescription = "Next Image", tint = Color.White)
                }
            }

            // Page Counter Info
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .background(Color(0x66000000), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${images.size}",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}
