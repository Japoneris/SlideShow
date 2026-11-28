package com.example.slideshow.data

import android.net.Uri

enum class SortOrder {
    NAME,
    DATE_ADDED,
    DATE_IMAGE,
    RANDOM
}

enum class ImageFitMode {
    ZOOM,
    BLACK_BORDER,
    BLURRED_BACKGROUND
}

data class AppSettings(
    val folderUri: Uri? = null,
    val folderPathText: String = "No folder selected",
    val transitionIntervalSec: Int = 15,
    val sortOrder: SortOrder = SortOrder.RANDOM,
    val imageFitMode: ImageFitMode = ImageFitMode.ZOOM,
    val imageSubsettingEnabled: Boolean = false,
    val weatherLat: Double = 48.8566,
    val weatherLon: Double = 2.3522,
    val weatherCity: String = "Paris",
    val isSleepScheduleEnabled: Boolean = false,
    val sleepStartHour: Int = 22,
    val sleepStartMinute: Int = 0,
    val sleepEndHour: Int = 7,
    val sleepEndMinute: Int = 0,
    val isCalendarEnabled: Boolean = true,
    val isWeatherEnabled: Boolean = true,
    val isTimeEnabled: Boolean = true,
    val showSeconds: Boolean = false,
    val isDateEnabled: Boolean = true,
    val dateFormat: String = "EEEE, d MMMM yyyy",
    val isQuickLinksEnabled: Boolean = true,
    val isGeocodingEnabled: Boolean = false,
    val quickLinks: List<QuickLink> = emptyList(),
    val randomSeed: Long = 0L
)

