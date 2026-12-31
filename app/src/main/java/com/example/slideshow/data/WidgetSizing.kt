package com.example.slideshow.data

/** Computed widget widths, in the same unit as the widths passed in. */
data class WidgetWidths(val weather: Float, val calendar: Float)

/**
 * Pure sizing rules shared by the dashboard and the settings screen.
 *
 * Percentages refer to [screenReferenceWidth], i.e. the screen width minus the fixed
 * dashboard margins. Transient overlays such as the quick links bar must never feed
 * into that reference: toggling them would otherwise resize the widgets.
 *
 * [availableWidth] is the width the widgets actually have once those overlays are taken
 * into account. It is only used as an upper bound so a wide widget is trimmed instead of
 * being drawn past the screen edge.
 */
object WidgetSizing {
    const val MIN_WIDTH_PERCENT = 25
    const val MAX_WIDTH_PERCENT = 100

    /** Fixed margin the dashboard keeps on each side of the screen. */
    const val DASHBOARD_MARGIN_DP = 24f

    /** Below this width the dashboard top bar splits into two rows so no button is clipped. */
    const val COMPACT_TOP_BAR_WIDTH_DP = 600f

    fun isCompactTopBar(screenWidth: Float): Boolean = screenWidth < COMPACT_TOP_BAR_WIDTH_DP

    fun clampPercent(value: Int): Int = value.coerceIn(MIN_WIDTH_PERCENT, MAX_WIDTH_PERCENT)

    /** Width the configured percentages are relative to. Independent of any overlay. */
    fun screenReferenceWidth(screenWidth: Float, margin: Float = DASHBOARD_MARGIN_DP): Float =
        (screenWidth - margin * 2f).coerceAtLeast(0f)

    fun widths(
        layout: WidgetLayout,
        weatherPercent: Int,
        calendarPercent: Int,
        showWeather: Boolean,
        showCalendar: Boolean,
        referenceWidth: Float,
        availableWidth: Float = referenceWidth,
        spacing: Float = 0f
    ): WidgetWidths {
        if (referenceWidth <= 0f) return WidgetWidths(0f, 0f)

        var weather = if (showWeather) clampPercent(weatherPercent) / 100f * referenceWidth else 0f
        var calendar = if (showCalendar) clampPercent(calendarPercent) / 100f * referenceWidth else 0f

        if (layout == WidgetLayout.SIDE_BY_SIDE && showWeather && showCalendar) {
            val usableWidth = (referenceWidth - spacing).coerceAtLeast(0f)
            val total = weather + calendar
            if (total > usableWidth && total > 0f) {
                val scale = usableWidth / total
                weather *= scale
                calendar *= scale
            }
        }

        // Only clip what would not fit; requested widths stay as configured otherwise.
        val cap = availableWidth.coerceAtLeast(0f)
        return WidgetWidths(minOf(weather, cap), minOf(calendar, cap))
    }
}
