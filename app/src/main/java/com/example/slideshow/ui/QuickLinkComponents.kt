package com.example.slideshow.ui

import com.example.slideshow.ui.theme.AppColors
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.QuickLink
import com.example.slideshow.data.QuickLinkBarPosition
import com.example.slideshow.data.quickLinksBarAlpha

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

/**
 * Compact, always-available shortcut bar. Each item shows the icon above its name;
 * the bar follows the configured screen edge and scrolls when links overflow.
 */
@Composable
fun QuickLinksBar(
    links: List<QuickLink>,
    position: QuickLinkBarPosition,
    opacityPercent: Int,
    modifier: Modifier = Modifier
) {
    if (links.isEmpty()) return
    val context = LocalContext.current
    val vertical = position == QuickLinkBarPosition.LEFT || position == QuickLinkBarPosition.RIGHT
    val scrollState = rememberScrollState()

    BoxWithConstraints(modifier = modifier) {
        // The background wraps the items and stops after the last one instead of covering
        // the whole edge. Measuring the content (instead of assuming a fixed item size)
        // keeps the label of the last item inside the panel; the cap leaves a margin at
        // the far end and lets the bar scroll when the links do not fit.
        val barModifier = if (vertical) {
            Modifier.width(80.dp).heightIn(max = maxHeight - 12.dp)
        } else {
            Modifier.height(88.dp).widthIn(max = maxWidth - 12.dp)
        }

        Box(
            modifier = barModifier
                .background(
                    AppColors.Panel.copy(alpha = quickLinksBarAlpha(opacityPercent)),
                    RoundedCornerShape(12.dp)
                )
                .clip(RoundedCornerShape(12.dp))
                .pointerInput(Unit) { detectTapGestures { } }, // Keep root tap-to-dismiss from acting on bar taps
            contentAlignment = if (vertical) Alignment.TopCenter else Alignment.CenterStart
        ) {
            if (vertical) {
                Column(
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    links.forEach { link ->
                        QuickLinkBarItem(link = link, onClick = { openQuickLink(context, link) })
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .horizontalScroll(scrollState),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    links.forEach { link ->
                        QuickLinkBarItem(link = link, onClick = { openQuickLink(context, link) })
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLinkBarItem(link: QuickLink, onClick: () -> Unit) {
    val circleColor = quickLinkColor(link.colorHex)
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(circleColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = quickLinkIcon(link.icon),
                contentDescription = null,
                tint = iconTintFor(circleColor),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = link.name,
            color = Color.White,
            fontSize = 10.sp,
            // Without an explicit line height the label inherits bodyLarge's 24.sp,
            // which inflates every bar item and pushes the last one out of the panel.
            lineHeight = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun openQuickLink(context: Context, link: QuickLink) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.uri)))
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open \"${link.name}\"", Toast.LENGTH_SHORT).show()
    }
}
