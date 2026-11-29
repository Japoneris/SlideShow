package com.example.slideshow.data

/** Computed widget widths, in the same unit as the available width passed in. */
data class WidgetWidths(val weather: Float, val calendar: Float)

/**
 * Pure sizing rules shared by the dashboard and the settings screen. Widths are
 * percentages of the available width; in side-by-side mode they are scaled down
 * proportionally when their sum (plus the gutter) would overflow.
 */
object WidgetSizing {
    const val MIN_WIDTH_PERCENT = 25
    const val MAX_WIDTH_PERCENT = 100

    fun clampPercent(value: Int): Int = value.coerceIn(MIN_WIDTH_PERCENT, MAX_WIDTH_PERCENT)

    fun widths(
        layout: WidgetLayout,
        weatherPercent: Int,
        calendarPercent: Int,
        showWeather: Boolean,
        showCalendar: Boolean,
        availableWidth: Float,
        spacing: Float = 0f
    ): WidgetWidths {
        if (availableWidth <= 0f) return WidgetWidths(0f, 0f)

        var weather = if (showWeather) clampPercent(weatherPercent) / 100f * availableWidth else 0f
        var calendar = if (showCalendar) clampPercent(calendarPercent) / 100f * availableWidth else 0f

        if (layout == WidgetLayout.SIDE_BY_SIDE && showWeather && showCalendar) {
            val usableWidth = (availableWidth - spacing).coerceAtLeast(0f)
            val total = weather + calendar
            if (total > usableWidth && total > 0f) {
                val scale = usableWidth / total
                weather *= scale
                calendar *= scale
            }
        }

        return WidgetWidths(weather, calendar)
    }
}
