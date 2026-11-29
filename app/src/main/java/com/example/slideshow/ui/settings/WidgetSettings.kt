package com.example.slideshow.ui

import com.example.slideshow.ui.theme.AppColors
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.WidgetAlignment
import com.example.slideshow.data.WidgetLayout
import com.example.slideshow.data.WidgetSizing
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetSettingsScreen(
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(title = "Widget Settings", onBack = onBack) {
        SettingsSection(title = "Arrangement") {
            Text(
                text = "Choose how the weather and agenda widgets share the dashboard.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            RadioOption(
                label = "Stacked",
                description = "One above the other; used in both landscape and portrait",
                selected = settings.widgetLayout == WidgetLayout.STACKED,
                onClick = { onSettingsChanged(settings.copy(widgetLayout = WidgetLayout.STACKED)) }
            )
            RadioOption(
                label = "Side by side",
                description = "Weather on the left, agenda on the right; needs a wide screen",
                selected = settings.widgetLayout == WidgetLayout.SIDE_BY_SIDE,
                onClick = { onSettingsChanged(settings.copy(widgetLayout = WidgetLayout.SIDE_BY_SIDE)) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Alignment") {
            Text(
                text = "Horizontal position of the widgets in the dashboard.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            listOf(
                WidgetAlignment.START to "Left",
                WidgetAlignment.CENTER to "Center",
                WidgetAlignment.END to "Right"
            ).forEach { (alignment, label) ->
                RadioOption(
                    label = label,
                    description = "",
                    selected = settings.widgetAlignment == alignment,
                    onClick = { onSettingsChanged(settings.copy(widgetAlignment = alignment)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Width") {
            Text(
                text = "Widths are percentages of the available screen width. In side-by-side mode they are scaled down together if their sum does not fit.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            WidthSlider(
                label = "Weather widget",
                value = settings.weatherWidgetWidthPercent,
                onValueChange = { onSettingsChanged(settings.copy(weatherWidgetWidthPercent = it)) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            WidthSlider(
                label = "Agenda widget",
                value = settings.calendarWidgetWidthPercent,
                onValueChange = { onSettingsChanged(settings.copy(calendarWidgetWidthPercent = it)) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(
                onClick = {
                    val defaults = AppSettings()
                    onSettingsChanged(
                        settings.copy(
                            widgetLayout = defaults.widgetLayout,
                            widgetAlignment = defaults.widgetAlignment,
                            weatherWidgetWidthPercent = defaults.weatherWidgetWidthPercent,
                            calendarWidgetWidthPercent = defaults.calendarWidgetWidthPercent
                        )
                    )
                }
            ) {
                Text("Reset layout defaults", color = AppColors.Accent)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun RadioOption(
    label: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = AppColors.Accent,
                unselectedColor = AppColors.Border
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    color = AppColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun WidthSlider(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$value%",
                color = AppColors.Accent,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = WidgetSizing.MIN_WIDTH_PERCENT.toFloat()..WidgetSizing.MAX_WIDTH_PERCENT.toFloat(),
            steps = WidgetSizing.MAX_WIDTH_PERCENT - WidgetSizing.MIN_WIDTH_PERCENT - 1,
            colors = SliderDefaults.colors(
                thumbColor = AppColors.Accent,
                activeTrackColor = AppColors.Accent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
