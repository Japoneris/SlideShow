package com.example.slideshow.ui

import com.example.slideshow.ui.theme.AppColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
                text = "Choose how the weather and agenda widgets share the dashboard. Each screen orientation has its own setting.",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Portrait",
                color = AppColors.Accent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            RadioOption(
                label = "Stacked",
                description = "One above the other",
                selected = settings.portraitWidgetLayout == WidgetLayout.STACKED,
                onClick = {
                    onSettingsChanged(settings.copy(portraitWidgetLayout = WidgetLayout.STACKED))
                },
                preview = { LayoutPreview(WidgetLayout.STACKED) }
            )
            RadioOption(
                label = "Side by side",
                description = "Weather left, agenda right",
                selected = settings.portraitWidgetLayout == WidgetLayout.SIDE_BY_SIDE,
                onClick = {
                    onSettingsChanged(settings.copy(portraitWidgetLayout = WidgetLayout.SIDE_BY_SIDE))
                },
                preview = { LayoutPreview(WidgetLayout.SIDE_BY_SIDE) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Landscape",
                color = AppColors.Accent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            RadioOption(
                label = "Stacked",
                description = "One above the other",
                selected = settings.landscapeWidgetLayout == WidgetLayout.STACKED,
                onClick = {
                    onSettingsChanged(settings.copy(landscapeWidgetLayout = WidgetLayout.STACKED))
                },
                preview = { LayoutPreview(WidgetLayout.STACKED) }
            )
            RadioOption(
                label = "Side by side",
                description = "Weather left, agenda right",
                selected = settings.landscapeWidgetLayout == WidgetLayout.SIDE_BY_SIDE,
                onClick = {
                    onSettingsChanged(settings.copy(landscapeWidgetLayout = WidgetLayout.SIDE_BY_SIDE))
                },
                preview = { LayoutPreview(WidgetLayout.SIDE_BY_SIDE) }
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
                text = "Widths are percentages of the screen width, independent of the quick links bar. " +
                    "In side-by-side mode they are scaled down together if their sum does not fit, and a " +
                    "widget wider than the remaining free space is clipped to it.",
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
                            portraitWidgetLayout = defaults.portraitWidgetLayout,
                            landscapeWidgetLayout = defaults.landscapeWidgetLayout,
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
    onClick: () -> Unit,
    preview: (@Composable () -> Unit)? = null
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
        Column(modifier = Modifier.weight(1f)) {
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
        if (preview != null) {
            Spacer(modifier = Modifier.width(12.dp))
            preview()
        }
    }
}

/** Two miniature cards showing the arrangement the option will produce. */
@Composable
private fun LayoutPreview(layout: WidgetLayout) {
    Card(
        modifier = Modifier.size(width = 64.dp, height = 44.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Card),
        shape = RoundedCornerShape(8.dp)
    ) {
        if (layout == WidgetLayout.STACKED) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(13.dp)
                        .background(AppColors.Accent, RoundedCornerShape(3.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(13.dp)
                        .background(AppColors.Border, RoundedCornerShape(3.dp))
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .fillMaxHeight()
                        .background(AppColors.Accent, RoundedCornerShape(3.dp))
                )
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .fillMaxHeight()
                        .background(AppColors.Border, RoundedCornerShape(3.dp))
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
