package com.example.slideshow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.MAX_TAG_LENGTH
import com.example.slideshow.data.tagBackgroundAlpha
import com.example.slideshow.ui.theme.AppColors

/**
 * Distance kept between the tag and the bottom edge of the screen: the tag sits close to
 * the bottom without touching it.
 */
private val TAG_BOTTOM_MARGIN = 48.dp

/** Bottom-of-image tag. Nothing is rendered when the resolved tag is blank. */
@Composable
internal fun TagOverlay(
    text: String?,
    opacityPercent: Int,
    modifier: Modifier = Modifier
) {
    if (text.isNullOrBlank()) return
    Box(
        modifier = modifier
            .padding(start = 24.dp, end = 24.dp, bottom = TAG_BOTTOM_MARGIN)
            .background(
                AppColors.Widget.copy(alpha = tagBackgroundAlpha(opacityPercent)),
                RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 18.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun TagEditDialog(
    initialTag: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onClear: () -> Unit
) {
    var text by rememberSaveable(initialTag) { mutableStateOf(initialTag) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Image tag") },
        text = {
            Column {
                Text(
                    text = "The tag appears at the bottom of this image. Any text is allowed.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { value ->
                        if (value.length <= MAX_TAG_LENGTH) text = value
                    },
                    label = { Text("Tag") },
                    singleLine = true,
                    supportingText = { Text("${text.length}/$MAX_TAG_LENGTH") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSave(text); onDismiss() })
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(text); onDismiss() }) { Text("Save") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onClear(); onDismiss() }) { Text("Clear") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
