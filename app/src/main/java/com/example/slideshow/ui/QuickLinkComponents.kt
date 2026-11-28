package com.example.slideshow.ui

import com.example.slideshow.ui.theme.AppColors
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.QuickLink

// Icon palette offered when editing a quick link; the key is persisted in settings.
// An unknown/null key falls back to the link icon.
internal val quickLinkIconChoices: Map<String, ImageVector> = mapOf(
    "link" to Icons.Filled.Link,
    "globe" to Icons.Filled.Language,
    "phone" to Icons.Filled.Phone,
    "email" to Icons.Filled.Email,
    "message" to Icons.Filled.Message,
    "home" to Icons.Filled.Home,
    "work" to Icons.Filled.Work,
    "cart" to Icons.Filled.ShoppingCart,
    "music" to Icons.Filled.MusicNote,
    "video" to Icons.Filled.Videocam,
    "camera" to Icons.Filled.PhotoCamera,
    "map" to Icons.Filled.Map,
    "star" to Icons.Filled.Star,
    "favorite" to Icons.Filled.Favorite,
    "event" to Icons.Filled.Event,
    "play" to Icons.Filled.PlayArrow
)

internal const val DEFAULT_ICON_KEY = "link"

fun quickLinkIcon(key: String?): ImageVector = quickLinkIconChoices[key] ?: Icons.Filled.Link

val quickLinkColorChoices: List<String> = listOf(
    "#38BDF8", // sky blue
    "#60A5FA", // blue
    "#10B981", // green
    "#2DD4BF", // teal
    "#F59E0B", // amber
    "#F97316", // orange
    "#EF4444", // red
    "#F472B6", // pink
    "#A78BFA", // violet
    "#FFFFFF"  // white
)

internal val hexColorRegex = Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")

internal fun parseColorOrNull(colorHex: String): Color? {
    if (!hexColorRegex.matches(colorHex.trim())) return null
    return try {
        Color(android.graphics.Color.parseColor(colorHex.trim()))
    } catch (e: IllegalArgumentException) {
        null
    }
}

fun quickLinkColor(colorHex: String?): Color {
    if (colorHex.isNullOrBlank()) return AppColors.Divider
    return parseColorOrNull(colorHex) ?: AppColors.Divider
}

fun iconTintFor(background: Color): Color =
    if (background.luminance() > 0.5f) AppColors.Background else Color.White

@Composable
fun QuickLinkRow(link: QuickLink, onClick: () -> Unit) {
    val circleColor = quickLinkColor(link.colorHex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(circleColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = quickLinkIcon(link.icon),
                contentDescription = null,
                tint = iconTintFor(circleColor),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = link.name,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = link.uri,
                color = AppColors.TextMuted,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun QuickLinksPanelOverlay(
    visible: Boolean,
    links: List<QuickLink>,
    isLandscape: Boolean,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    fun openLink(link: QuickLink) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.uri)))
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open \"${link.name}\"", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(enabled = visible) {
        onClose()
    }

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

        // Panel sliding from the right (portrait) or from the bottom (landscape)
        AnimatedVisibility(
            visible = visible,
            enter = if (isLandscape) {
                slideInVertically(initialOffsetY = { it })
            } else {
                slideInHorizontally(initialOffsetX = { it })
            },
            exit = if (isLandscape) {
                slideOutVertically(targetOffsetY = { it })
            } else {
                slideOutHorizontally(targetOffsetX = { it })
            },
            modifier = Modifier.align(
                if (isLandscape) Alignment.BottomCenter else Alignment.CenterEnd
            )
        ) {
            QuickLinksPanelContent(
                links = links,
                isLandscape = isLandscape,
                onLinkClick = { openLink(it) },
                onClose = onClose
            )
        }
    }
}

@Composable
private fun QuickLinksPanelContent(
    links: List<QuickLink>,
    isLandscape: Boolean,
    onLinkClick: (QuickLink) -> Unit,
    onClose: () -> Unit
) {
    val panelModifier = if (isLandscape) {
        // Landscape: bottom panel
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.62f)
            .background(
                AppColors.Panel,
                RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
    } else {
        // Portrait: right panel
        Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.42f)
            .widthIn(max = 460.dp)
            .background(
                AppColors.Panel,
                RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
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
                    text = "Quick Links",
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

            if (links.isEmpty()) {
                Text(
                    text = "No quick links configured. Add some in Settings → Quick Links.",
                    color = AppColors.TextMuted,
                    fontSize = 13.sp
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    links.forEach { link ->
                        QuickLinkRow(link = link, onClick = { onLinkClick(link) })
                    }
                }
            }
        }
    }
}

