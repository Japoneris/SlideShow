package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetSizingTest {

    @Test
    fun stackedWidgetsUseTheirOwnPercentOfAvailableWidth() {
        val widths = WidgetSizing.widths(
            layout = WidgetLayout.STACKED,
            weatherPercent = 60,
            calendarPercent = 80,
            showWeather = true,
            showCalendar = true,
            availableWidth = 1000f
        )

        assertEquals(600f, widths.weather, 0.001f)
        assertEquals(800f, widths.calendar, 0.001f)
    }

    @Test
    fun sideBySideWidgetsAreScaledToFitIncludingGutter() {
        val widths = WidgetSizing.widths(
            layout = WidgetLayout.SIDE_BY_SIDE,
            weatherPercent = 70,
            calendarPercent = 80,
            showWeather = true,
            showCalendar = true,
            availableWidth = 1000f,
            spacing = 20f
        )

        // 700 + 800 > 980 usable, so the two widths keep their 7:8 ratio.
        assertEquals(980f, widths.weather + widths.calendar, 0.001f)
        assertEquals(7f / 8f, widths.weather / widths.calendar, 0.001f)
    }

    @Test
    fun sideBySideWidgetsKeepConfiguredWidthWhenTheyFit() {
        val widths = WidgetSizing.widths(
            layout = WidgetLayout.SIDE_BY_SIDE,
            weatherPercent = 40,
            calendarPercent = 50,
            showWeather = true,
            showCalendar = true,
            availableWidth = 1000f,
            spacing = 20f
        )

        assertEquals(400f, widths.weather, 0.001f)
        assertEquals(500f, widths.calendar, 0.001f)
    }

    @Test
    fun hiddenWidgetDoesNotScaleTheVisibleOne() {
        val widths = WidgetSizing.widths(
            layout = WidgetLayout.SIDE_BY_SIDE,
            weatherPercent = 100,
            calendarPercent = 100,
            showWeather = false,
            showCalendar = true,
            availableWidth = 1000f,
            spacing = 20f
        )

        assertEquals(0f, widths.weather, 0.001f)
        assertEquals(1000f, widths.calendar, 0.001f)
    }

    @Test
    fun invalidWidthsAndAvailableWidthAreGuarded() {
        assertEquals(WidgetSizing.MIN_WIDTH_PERCENT, WidgetSizing.clampPercent(-5))
        assertEquals(WidgetSizing.MAX_WIDTH_PERCENT, WidgetSizing.clampPercent(500))

        val widths = WidgetSizing.widths(
            layout = WidgetLayout.STACKED,
            weatherPercent = 70,
            calendarPercent = 80,
            showWeather = true,
            showCalendar = true,
            availableWidth = 0f
        )

        assertEquals(0f, widths.weather, 0.001f)
        assertEquals(0f, widths.calendar, 0.001f)
    }

    @Test
    fun layoutForOrientationUsesTheMatchingSetting() {
        val settings = AppSettings(
            portraitWidgetLayout = WidgetLayout.STACKED,
            landscapeWidgetLayout = WidgetLayout.SIDE_BY_SIDE
        )

        assertEquals(WidgetLayout.STACKED, settings.widgetLayoutFor(false))
        assertEquals(WidgetLayout.SIDE_BY_SIDE, settings.widgetLayoutFor(true))
    }
}
