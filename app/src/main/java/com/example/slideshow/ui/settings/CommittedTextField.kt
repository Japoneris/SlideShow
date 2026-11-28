package com.example.slideshow.ui

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import com.example.slideshow.ui.theme.AppColors

/** Text field that reports edits only on blur or IME "done", not per keystroke. */
@Composable
fun CommittedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    onCommit: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = AppColors.TextMuted) },
        keyboardOptions = keyboardOptions,
        keyboardActions = KeyboardActions(onDone = { onCommit() }),
        modifier = modifier.onFocusChanged { if (!it.isFocused) onCommit() },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = AppColors.Accent,
            unfocusedBorderColor = AppColors.Border
        )
    )
}
