package com.example.slideshow.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.ImageHashCache
import com.example.slideshow.data.ImageItem
import com.example.slideshow.data.TAG_BACKGROUND_MAX_OPACITY
import com.example.slideshow.data.TAG_BACKGROUND_MIN_OPACITY
import com.example.slideshow.data.TagJson
import com.example.slideshow.data.TagParseResult
import com.example.slideshow.data.TagStore
import com.example.slideshow.data.tagStats
import com.example.slideshow.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
internal fun TagsSettingsScreen(
    settings: AppSettings,
    tagStore: TagStore,
    images: List<ImageItem>,
    onSettingsChanged: (AppSettings) -> Unit,
    onTagsChanged: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var status by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var pendingTags by remember { mutableStateOf<Map<String, String>?>(null) }
    var pendingFileName by remember { mutableStateOf("") }
    var overwriteChecked by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    // Hashes of the images currently on the device. Hashes are only computed when a
    // tag exists to match; null means "not known yet" while they are being read.
    var deviceHashes by remember { mutableStateOf<Set<String>?>(null) }

    val openJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        pendingTags = null
        status = null
        coroutineScope.launch {
            val text = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                } catch (e: Exception) {
                    null
                }
            }
            if (text == null) {
                status = "Could not read that file." to true
                return@launch
            }
            when (val parsed = TagJson.parse(text)) {
                is TagParseResult.Success -> {
                    pendingTags = parsed.tags
                    pendingFileName = uri.lastPathSegment ?: "tags.json"
                    overwriteChecked = false
                }
                is TagParseResult.Failure -> status = parsed.message to true
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val tags = tagStore.exportTags()
            val written = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(TagJson.toJson(tags).toByteArray(Charsets.UTF_8))
                    } != null
                } catch (e: Exception) {
                    false
                }
            }
            status = if (written) {
                "Exported ${tags.size} tag(s)." to false
            } else {
                "Could not write that file." to true
            }
        }
    }

    SettingsScaffold(title = "Image Tags", onBack = onBack) {
        val taggedHashes = remember(tagStore.data) { tagStore.exportTags().keys }
        LaunchedEffect(images, taggedHashes) {
            // Nothing to match: report an empty device instead of "checking" forever.
            deviceHashes = if (taggedHashes.isEmpty() || images.isEmpty()) emptySet() else null
            if (taggedHashes.isNotEmpty() && images.isNotEmpty()) {
                deviceHashes = withContext(Dispatchers.IO) {
                    images.mapNotNull { ImageHashCache.md5(context.contentResolver, it) }.toSet()
                }
            }
        }

        val stats = tagStats(taggedHashes, deviceHashes)
        val statsLine = when {
            images.isEmpty() -> "No image is loaded on this device."
            deviceHashes == null -> "Checking the images on this device…"
            stats.orphanCount == 0 -> "Every tag matches an image on this device."
            else -> "${stats.onDeviceCount} match an image on this device, " +
                "${stats.orphanCount} match none."
        }

        val importedCount = tagStore.data.imported.size
        val exportCount = tagStore.exportTags().size

        SettingsSection(title = "Manual tags") {
            Text(
                text = "Currently ${stats.taggedCount} image(s) with a tag.",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statsLine,
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Tag appearance") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Background opacity",
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${settings.tagBackgroundOpacityPercent}%",
                    color = AppColors.Accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Lower values make the tag background more transparent so the photo stays " +
                    "visible behind the text.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Slider(
                value = settings.tagBackgroundOpacityPercent.toFloat(),
                onValueChange = {
                    onSettingsChanged(
                        settings.copy(tagBackgroundOpacityPercent = it.roundToInt())
                    )
                },
                valueRange = TAG_BACKGROUND_MIN_OPACITY.toFloat()..TAG_BACKGROUND_MAX_OPACITY.toFloat(),
                steps = TAG_BACKGROUND_MAX_OPACITY - TAG_BACKGROUND_MIN_OPACITY - 1,
                colors = SliderDefaults.colors(
                    thumbColor = AppColors.Accent,
                    activeTrackColor = AppColors.Accent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Import / Export") {
            Text(
                text = "Load a JSON file that maps MD5 hashes to tags. Every key must be a 32-character " +
                    "MD5 hash and every value a single non-empty string. Invalid files are rejected. " +
                    "$importedCount imported tag(s) are loaded.",
                color = AppColors.TextMuted,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Example: {\"900150983cd24fb0d6963f7d28e17f72\": \"Family trip\"}",
                color = AppColors.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { openJsonLauncher.launch("*/*") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Load JSON file")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { showClearConfirm = true },
                enabled = importedCount > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Danger,
                    contentColor = AppColors.Background,
                    disabledContainerColor = AppColors.Disabled,
                    disabledContentColor = AppColors.TextMuted
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Clear imported tags")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val name = "slideshow-tags-" +
                        LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".json"
                    exportJsonLauncher.launch(name)
                },
                enabled = exportCount > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Accent,
                    contentColor = AppColors.Background,
                    disabledContainerColor = AppColors.Disabled,
                    disabledContentColor = AppColors.TextMuted
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Export tags")
            }
        }

        status?.let { (message, isError) ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                color = if (isError) AppColors.Warning else AppColors.Success,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    pendingTags?.let { tags ->
        val conflicts = tags.keys.count { it in tagStore.data.manual }
        AlertDialog(
            onDismissRequest = { pendingTags = null },
            title = { Text("Import ${tags.size} tag(s)?") },
            text = {
                Column {
                    Text("File: $pendingFileName")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Imported tags fill any gap left by manual tags. Matching is done by MD5 hash.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (conflicts > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Warning: $conflicts existing manual tag(s) match this file. " +
                                "They take precedence unless you overwrite them. Overwriting cannot be undone.",
                            color = AppColors.Warning,
                            fontSize = 13.sp
                        )
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Checkbox(
                                checked = overwriteChecked,
                                onCheckedChange = { overwriteChecked = it }
                            )
                            Text(
                                text = "Overwrite matching manual tags",
                                color = Color.White,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val result = tagStore.importTags(tags, overwriteChecked)
                        pendingTags = null
                        onTagsChanged()
                        status = if (result.conflictCount > 0 && !overwriteChecked) {
                            "Imported ${result.importedCount} tag(s). ${result.conflictCount} manual tag(s) were kept."
                        } else {
                            "Imported ${result.importedCount} tag(s)."
                        } to false
                    }
                ) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { pendingTags = null }) { Text("Cancel") }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear imported tags?") },
            text = { Text("Manual tags are not affected. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        tagStore.clearImported()
                        showClearConfirm = false
                        onTagsChanged()
                        status = "Imported tags cleared." to false
                    }
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
