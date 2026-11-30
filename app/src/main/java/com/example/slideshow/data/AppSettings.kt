package com.example.slideshow.data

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

/** How the weather and agenda widgets share the dashboard's middle section. */
enum class WidgetLayout {
    STACKED,
    SIDE_BY_SIDE
}

/** Horizontal placement of the widgets inside that section. */
enum class WidgetAlignment {
    START,
    CENTER,
    END
}

/** Screen edge where the quick links bar is displayed. */
enum class QuickLinkBarPosition {
    TOP,
    LEFT,
    RIGHT,
    BOTTOM
}

/** Pure orientation-aware accessor used by both the dashboard and the settings UI. */
fun AppSettings.widgetLayoutFor(isLandscape: Boolean): WidgetLayout =
    if (isLandscape) landscapeWidgetLayout else portraitWidgetLayout

data class AppSettings(
    val folders: List<ImageFolder> = emptyList(),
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
    val quickLinksBarPosition: QuickLinkBarPosition = QuickLinkBarPosition.BOTTOM,
    val isGeocodingEnabled: Boolean = false,
    val portraitWidgetLayout: WidgetLayout = WidgetLayout.STACKED,
    val landscapeWidgetLayout: WidgetLayout = WidgetLayout.STACKED,
    val widgetAlignment: WidgetAlignment = WidgetAlignment.START,
    val weatherWidgetWidthPercent: Int = 70,
    val calendarWidgetWidthPercent: Int = 80,
    val quickLinks: List<QuickLink> = emptyList(),
    val randomSeed: Long = 0L
) {
    /** Display text kept for the dashboard and the photo info panel. */
    val folderPathText: String
        get() = if (folders.isEmpty()) {
            "No folder selected"
        } else {
            folders.joinToString(", ") { it.displayPath }
        }
}

