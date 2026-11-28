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

@Composable
fun QuickLinkEditDialog(
    initial: QuickLink?,
    onDismiss: () -> Unit,
    onSave: (QuickLink) -> Unit
) {
    var nameInput by remember { mutableStateOf(initial?.name ?: "") }
    var uriInput by remember { mutableStateOf(initial?.uri ?: "") }
    var iconKey by remember { mutableStateOf(initial?.icon ?: DEFAULT_ICON_KEY) }
    var selectedColor by remember { mutableStateOf(initial?.colorHex ?: "") }
    var customColorInput by remember { mutableStateOf(initial?.colorHex ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Background,
        titleContentColor = Color.White,
        textContentColor = AppColors.TextSecondary,
        title = { Text(text = if (initial == null) "Add Quick Link" else "Edit Quick Link") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = dialogFieldColors()
                )

                OutlinedTextField(
                    value = uriInput,
                    onValueChange = { uriInput = it },
                    label = { Text("URI") },
                    placeholder = { Text("https://example.com or tel:+33612345678") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = dialogFieldColors()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(quickLinkColor(selectedColor), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = quickLinkIcon(iconKey),
                            contentDescription = null,
                            tint = iconTintFor(quickLinkColor(selectedColor)),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Icon (optional)",
                        color = AppColors.TextMuted,
                        fontSize = 13.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickLinkIconChoices.forEach { (key, vector) ->
                        val isSelected = iconKey == key
                        IconButton(
                            onClick = { iconKey = key },
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (isSelected) AppColors.Selected else Color.Transparent,
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = vector,
                                contentDescription = key,
                                tint = if (isSelected) AppColors.Accent else AppColors.TextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Color (optional)",
                    color = AppColors.TextMuted,
                    fontSize = 13.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // "No color" option: keeps the neutral translucent circle
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .border(
                                width = if (selectedColor.isBlank()) 2.dp else 1.dp,
                                color = if (selectedColor.isBlank()) AppColors.Accent else AppColors.BorderSoft,
                                shape = CircleShape
                            )
                            .clickable {
                                selectedColor = ""
                                customColorInput = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "No color",
                            tint = AppColors.TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    quickLinkColorChoices.forEach { hex ->
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) AppColors.Accent else AppColors.Divider,
                                    shape = CircleShape
                                )
                                .background(parseColorOrNull(hex) ?: Color.Transparent, CircleShape)
                                .clickable {
                                    selectedColor = hex
                                    customColorInput = hex
                                }
                        )
                    }
                }

                OutlinedTextField(
                    value = customColorInput,
                    onValueChange = { input ->
                        customColorInput = input
                        val normalized = input.trim().uppercase()
                        if (hexColorRegex.matches(normalized)) {
                            selectedColor = normalized
                        }
                    },
                    label = { Text("Custom color hex (e.g. #1A2B3C)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = dialogFieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = nameInput.isNotBlank() && uriInput.isNotBlank(),
                onClick = {
                    onSave(
                        QuickLink(
                            id = initial?.id ?: System.currentTimeMillis(),
                            name = nameInput.trim(),
                            uri = uriInput.trim(),
                            icon = iconKey.ifBlank { null },
                            colorHex = selectedColor.ifBlank { null }
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun dialogFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = AppColors.Accent,
    unfocusedBorderColor = AppColors.Border
)
