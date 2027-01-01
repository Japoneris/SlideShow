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
internal fun ImageInfoPanelOverlay(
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
                    .background(AppColors.Scrim)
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
                AppColors.Panel,
                RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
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

            HorizontalDivider(color = AppColors.Divider, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoRow("Name", image.name)
                // Absolute device path includes the containing subfolder, which the
                // name and root collection alone do not show when subfolders are used.
                val absolutePath = image.absolutePath
                if (absolutePath != null) {
                    InfoRow("Path", absolutePath)
                } else if (image.relativeFolderPath.isNotBlank()) {
                    InfoRow("Subfolder", image.relativeFolderPath)
                }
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
                        color = AppColors.TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

internal data class ImageMetadata(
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

internal suspend fun loadImageMetadata(
    context: Context,
    uri: Uri,
    geocodingEnabled: Boolean
): ImageMetadata? {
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
                        ExifMetadata.parseRational(rational)?.let { "f/$it" }
                    }
                focalLength = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH)?.trim()
                    ?.ifBlank { null }?.let { rational ->
                        ExifMetadata.parseRational(rational)?.let { focal ->
                            if (focal % 1.0 == 0.0) "${focal.toInt()} mm" else "${"%.1f".format(focal)} mm"
                        }
                    }
                val orientationVal = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)
                if (orientationVal != 1) orientation = orientationVal
                dateTaken = ExifMetadata.parseCaptureDate(
                    exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                )
                lat = ExifMetadata.parseGpsRational(exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE), exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF))
                lon = ExifMetadata.parseGpsRational(exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE), exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF))
            }

            val latVal = lat
            val lonVal = lon
            val locationName = if (geocodingEnabled && latVal != null && lonVal != null) {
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
internal fun InfoRow(label: String, value: String) {
    Row {
        Text(
            text = "$label: ",
            color = AppColors.TextMuted,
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

