package com.example.slideshow.ui

import com.example.slideshow.ui.theme.AppColors
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.CalendarService
import com.example.slideshow.data.ImageFitMode
import com.example.slideshow.data.ImageItem
import com.example.slideshow.data.QuickLink
import com.example.slideshow.data.SortOrder
import com.example.slideshow.data.TagStore

internal enum class SettingsScreen {
    MAIN,
    SLIDESHOW,
    QUICK_LINKS,
    WIDGETS,
    WEATHER,
    AGENDA,
    TAGS
}

@Composable
fun SettingsView(
    settings: AppSettings,
    tagStore: TagStore,
    images: List<ImageItem>,
    isScanning: Boolean,
    onTagsChanged: () -> Unit,
    onSettingsChanged: (AppSettings) -> Unit,
    onPickFolder: () -> Unit,
    onSyncImages: () -> Unit,
    onBack: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(SettingsScreen.MAIN) }

    when (currentScreen) {
        SettingsScreen.MAIN -> SettingsMainScreen(
            onNavigate = { currentScreen = it },
            onBack = onBack
        )
        SettingsScreen.SLIDESHOW -> SlideshowSettingsScreen(
            settings = settings,
            imageCount = images.size,
            isScanning = isScanning,
            onSettingsChanged = onSettingsChanged,
            onPickFolder = onPickFolder,
            onSyncImages = onSyncImages,
            onBack = { currentScreen = SettingsScreen.MAIN }
        )
        SettingsScreen.QUICK_LINKS -> QuickLinksSettingsScreen(
            settings = settings,
            onSettingsChanged = onSettingsChanged,
            onBack = { currentScreen = SettingsScreen.MAIN }
        )
        SettingsScreen.WIDGETS -> WidgetSettingsScreen(
            settings = settings,
            onSettingsChanged = onSettingsChanged,
            onBack = { currentScreen = SettingsScreen.MAIN }
        )
        SettingsScreen.WEATHER -> WeatherSettingsScreen(
            settings = settings,
            onSettingsChanged = onSettingsChanged,
            onBack = { currentScreen = SettingsScreen.MAIN }
        )
        SettingsScreen.AGENDA -> AgendaSettingsScreen(
            settings = settings,
            onSettingsChanged = onSettingsChanged,
            onBack = { currentScreen = SettingsScreen.MAIN }
        )
        SettingsScreen.TAGS -> TagsSettingsScreen(
            settings = settings,
            tagStore = tagStore,
            images = images,
            onSettingsChanged = onSettingsChanged,
            onTagsChanged = onTagsChanged,
            onBack = { currentScreen = SettingsScreen.MAIN }
        )
    }
}

@Composable
internal fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AppColors.Background,
                        AppColors.SettingsGradientEnd
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            content()
        }
    }
}

