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

const val QUICK_LINKS_BAR_MIN_OPACITY = 10
const val QUICK_LINKS_BAR_MAX_OPACITY = 100

fun clampQuickLinksBarOpacity(value: Int): Int =
    value.coerceIn(QUICK_LINKS_BAR_MIN_OPACITY, QUICK_LINKS_BAR_MAX_OPACITY)

fun quickLinksBarAlpha(opacityPercent: Int): Float =
    clampQuickLinksBarOpacity(opacityPercent) / 100f

const val TAG_BACKGROUND_MIN_OPACITY = 0
const val TAG_BACKGROUND_MAX_OPACITY = 100

fun clampTagBackgroundOpacity(value: Int): Int =
    value.coerceIn(TAG_BACKGROUND_MIN_OPACITY, TAG_BACKGROUND_MAX_OPACITY)

fun tagBackgroundAlpha(opacityPercent: Int): Float =
    clampTagBackgroundOpacity(opacityPercent) / 100f

/** Pure orientation-aware accessor used by both the dashboard and the settings UI. */
fun AppSettings.widgetLayoutFor(isLandscape: Boolean): WidgetLayout =
    if (isLandscape) landscapeWidgetLayout else portraitWidgetLayout

data class AppSettings(
    val folders: List<ImageFolder> = emptyList(),
    val transitionIntervalSec: Int = 15,
    val sortOrder: SortOrder = SortOrder.RANDOM,
    val imageFitMode: ImageFitMode = ImageFitMode.ZOOM,
    val imageSubsettingEnabled: Boolean = false,
    val weatherLocations: List<WeatherLocation> = listOf(DEFAULT_WEATHER_LOCATION),
    val weatherUnit: WeatherUnit = WeatherUnit.CELSIUS,
    val isSleepScheduleEnabled: Boolean = false,
    val sleepStartHour: Int = 22,
    val sleepStartMinute: Int = 0,
    val sleepEndHour: Int = 7,
    val sleepEndMinute: Int = 0,
    val isCalendarEnabled: Boolean = true,
    /** Calendar collections shown in the widget; empty means every calendar. */
    val selectedCalendarIds: Set<Long> = emptySet(),
    val isWeatherEnabled: Boolean = false,
    val isTimeEnabled: Boolean = true,
    val showSeconds: Boolean = false,
    val isDateEnabled: Boolean = true,
    val dateFormat: String = "EEEE, d MMMM yyyy",
    val isQuickLinksEnabled: Boolean = true,
    val quickLinksBarPosition: QuickLinkBarPosition = QuickLinkBarPosition.BOTTOM,
    val quickLinksBarOpacityPercent: Int = 45,
    val isGeocodingEnabled: Boolean = false,
    val portraitWidgetLayout: WidgetLayout = WidgetLayout.STACKED,
    val landscapeWidgetLayout: WidgetLayout = WidgetLayout.STACKED,
    val widgetAlignment: WidgetAlignment = WidgetAlignment.START,
    val weatherWidgetWidthPercent: Int = 70,
    val calendarWidgetWidthPercent: Int = 80,
    val quickLinks: List<QuickLink> = emptyList(),
    val tagBackgroundOpacityPercent: Int = 80,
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

