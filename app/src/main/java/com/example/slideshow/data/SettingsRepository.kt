package com.example.slideshow.data

import android.content.SharedPreferences

/** SharedPreferences-backed implementation of [SettingsKeyValueStore]. */
class SharedPreferencesSettingsStore(private val prefs: SharedPreferences) : SettingsKeyValueStore {
    private var editor: SharedPreferences.Editor? = null

    private fun editor(): SharedPreferences.Editor = editor ?: prefs.edit().also { editor = it }

    override fun getString(key: String, defaultValue: String?): String? =
        prefs.getString(key, defaultValue)

    override fun getInt(key: String, defaultValue: Int): Int = prefs.getInt(key, defaultValue)

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        prefs.getBoolean(key, defaultValue)

    override fun getFloat(key: String, defaultValue: Float): Float =
        prefs.getFloat(key, defaultValue)

    override fun putString(key: String, value: String?) {
        editor().putString(key, value)
    }

    override fun putInt(key: String, value: Int) {
        editor().putInt(key, value)
    }

    override fun putBoolean(key: String, value: Boolean) {
        editor().putBoolean(key, value)
    }

    override fun putFloat(key: String, value: Float) {
        editor().putFloat(key, value)
    }

    override fun apply() {
        editor?.apply()
        editor = null
    }
}

/**
 * Minimal key-value contract used by [SettingsRepository], so persistence can be
 * exercised on the JVM without an Android device. The production adapter is backed
 * by SharedPreferences.
 */
interface SettingsKeyValueStore {
    fun getString(key: String, defaultValue: String?): String?
    fun getInt(key: String, defaultValue: Int): Int
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun getFloat(key: String, defaultValue: Float): Float
    fun putString(key: String, value: String?)
    fun putInt(key: String, value: Int)
    fun putBoolean(key: String, value: Boolean)
    fun putFloat(key: String, value: Float)
    fun apply()
}

/**
 * Single source of truth for the SharedPreferences mapping. New [AppSettings] fields
 * must be added here (and only here) to be persisted.
 */
object SettingsRepository {
    const val PREFS_NAME = "slideshow_prefs"

    private const val KEY_FOLDER_URI = "folder_uri"
    private const val KEY_FOLDER_PATH_TEXT = "folder_path_text"
    private const val KEY_IMAGE_FOLDERS = "image_folders"
    private const val KEY_INTERVAL = "interval"
    private const val KEY_SORT_ORDER = "sort_order"
    private const val KEY_IMAGE_FIT_MODE = "image_fit_mode"
    private const val KEY_IMAGE_SUBSETTING = "image_subsetting_enabled"
    private const val KEY_WEATHER_LAT = "weather_lat"          // legacy single location
    private const val KEY_WEATHER_LON = "weather_lon"          // legacy single location
    private const val KEY_WEATHER_CITY = "weather_city"        // legacy single location
    private const val KEY_WEATHER_LOCATIONS = "weather_locations"
    private const val KEY_WEATHER_UNIT = "weather_unit"
    private const val KEY_SLEEP_ENABLED = "sleep_enabled"
    private const val KEY_SLEEP_START_H = "sleep_start_h"
    private const val KEY_SLEEP_START_M = "sleep_start_m"
    private const val KEY_SLEEP_END_H = "sleep_end_h"
    private const val KEY_SLEEP_END_M = "sleep_end_m"
    private const val KEY_CALENDAR_ENABLED = "calendar_enabled"
    private const val KEY_SELECTED_CALENDAR_IDS = "selected_calendar_ids"
    private const val KEY_WEATHER_ENABLED = "weather_enabled"
    private const val KEY_TIME_ENABLED = "time_enabled"
    private const val KEY_SHOW_SECONDS = "show_seconds"
    private const val KEY_DATE_ENABLED = "date_enabled"
    private const val KEY_DATE_FORMAT = "date_format"
    private const val KEY_QUICK_LINKS_ENABLED = "quick_links_enabled"
    private const val KEY_QUICK_LINKS_BAR_POSITION = "quick_links_bar_position"
    private const val KEY_QUICK_LINKS_BAR_OPACITY = "quick_links_bar_opacity"
    private const val KEY_QUICK_LINKS = "quick_links"
    private const val KEY_GEOCODING = "geocoding_enabled"
    private const val KEY_TAG_BACKGROUND_OPACITY = "tag_background_opacity"
    private const val KEY_WIDGET_LAYOUT = "widget_layout" // legacy single layout key
    private const val KEY_PORTRAIT_WIDGET_LAYOUT = "portrait_widget_layout"
    private const val KEY_LANDSCAPE_WIDGET_LAYOUT = "landscape_widget_layout"
    private const val KEY_WIDGET_ALIGNMENT = "widget_alignment"
    private const val KEY_WEATHER_WIDGET_WIDTH = "weather_widget_width_percent"
    private const val KEY_CALENDAR_WIDGET_WIDTH = "calendar_widget_width_percent"

    fun load(store: SettingsKeyValueStore, seedOverride: Long? = null): AppSettings {
        val defaults = AppSettings()
        // The old single layout key only exists on upgrades. It seeds both orientations
        // when the new keys are absent (but not when they hold an explicit value).
        val legacyLayout = parseEnumOrNull<WidgetLayout>(
            store.getString(KEY_WIDGET_LAYOUT, null)
        )
        val defaultLocation = defaults.weatherLocations.first()
        // Distinguish an absent locations key (upgrade from a single location)
        // from a stored list, so deleting entries never resurrects the legacy location.
        val storedLocationsJson = store.getString(KEY_WEATHER_LOCATIONS, null)
        val legacyLat = store.getFloat(KEY_WEATHER_LAT, Float.NaN)
        val legacyLon = store.getFloat(KEY_WEATHER_LON, Float.NaN)
        val legacyCity = store.getString(KEY_WEATHER_CITY, null)?.ifBlank { null }
        val weatherLocations = if (storedLocationsJson != null) {
            weatherLocationsFromJson(storedLocationsJson)
        } else if (legacyLat.isNaN() || legacyLon.isNaN()) {
            listOf(defaultLocation)
        } else {
            listOf(
                WeatherLocation(
                    displayName = legacyCity ?: defaultLocation.displayName,
                    latitude = legacyLat.toDouble(),
                    longitude = legacyLon.toDouble()
                )
            )
        }
        return AppSettings(
            folders = loadFolders(store, defaults),
            transitionIntervalSec = store.getInt(KEY_INTERVAL, defaults.transitionIntervalSec),
            sortOrder = parseEnum(
                store.getString(KEY_SORT_ORDER, defaults.sortOrder.name),
                defaults.sortOrder
            ),
            imageFitMode = parseEnum(
                store.getString(KEY_IMAGE_FIT_MODE, defaults.imageFitMode.name),
                defaults.imageFitMode
            ),
            imageSubsettingEnabled = store.getBoolean(
                KEY_IMAGE_SUBSETTING, defaults.imageSubsettingEnabled
            ),
            weatherLocations = weatherLocations,
            weatherUnit = parseEnum(
                store.getString(KEY_WEATHER_UNIT, defaults.weatherUnit.name),
                defaults.weatherUnit
            ),
            isSleepScheduleEnabled = store.getBoolean(
                KEY_SLEEP_ENABLED, defaults.isSleepScheduleEnabled
            ),
            sleepStartHour = store.getInt(KEY_SLEEP_START_H, defaults.sleepStartHour),
            sleepStartMinute = store.getInt(KEY_SLEEP_START_M, defaults.sleepStartMinute),
            sleepEndHour = store.getInt(KEY_SLEEP_END_H, defaults.sleepEndHour),
            sleepEndMinute = store.getInt(KEY_SLEEP_END_M, defaults.sleepEndMinute),
            isCalendarEnabled = store.getBoolean(KEY_CALENDAR_ENABLED, defaults.isCalendarEnabled),
            selectedCalendarIds = parseCalendarIds(store.getString(KEY_SELECTED_CALENDAR_IDS, null)),
            isWeatherEnabled = store.getBoolean(KEY_WEATHER_ENABLED, defaults.isWeatherEnabled),
            isTimeEnabled = store.getBoolean(KEY_TIME_ENABLED, defaults.isTimeEnabled),
            showSeconds = store.getBoolean(KEY_SHOW_SECONDS, defaults.showSeconds),
            isDateEnabled = store.getBoolean(KEY_DATE_ENABLED, defaults.isDateEnabled),
            dateFormat = store.getString(KEY_DATE_FORMAT, defaults.dateFormat) ?: defaults.dateFormat,
            isQuickLinksEnabled = store.getBoolean(
                KEY_QUICK_LINKS_ENABLED, defaults.isQuickLinksEnabled
            ),
            quickLinksBarPosition = parseEnum(
                store.getString(KEY_QUICK_LINKS_BAR_POSITION, defaults.quickLinksBarPosition.name),
                defaults.quickLinksBarPosition
            ),
            quickLinksBarOpacityPercent = clampQuickLinksBarOpacity(
                store.getInt(KEY_QUICK_LINKS_BAR_OPACITY, defaults.quickLinksBarOpacityPercent)
            ),
            quickLinks = quickLinksFromJson(store.getString(KEY_QUICK_LINKS, null)),
            tagBackgroundOpacityPercent = clampTagBackgroundOpacity(
                store.getInt(KEY_TAG_BACKGROUND_OPACITY, defaults.tagBackgroundOpacityPercent)
            ),
            isGeocodingEnabled = store.getBoolean(
                KEY_GEOCODING, defaults.isGeocodingEnabled
            ),
            portraitWidgetLayout = parseEnumOrNull<WidgetLayout>(
                store.getString(KEY_PORTRAIT_WIDGET_LAYOUT, null)
            ) ?: legacyLayout ?: defaults.portraitWidgetLayout,
            landscapeWidgetLayout = parseEnumOrNull<WidgetLayout>(
                store.getString(KEY_LANDSCAPE_WIDGET_LAYOUT, null)
            ) ?: legacyLayout ?: defaults.landscapeWidgetLayout,
            widgetAlignment = parseEnum(
                store.getString(KEY_WIDGET_ALIGNMENT, defaults.widgetAlignment.name),
                defaults.widgetAlignment
            ),
            weatherWidgetWidthPercent = WidgetSizing.clampPercent(
                store.getInt(KEY_WEATHER_WIDGET_WIDTH, defaults.weatherWidgetWidthPercent)
            ),
            calendarWidgetWidthPercent = WidgetSizing.clampPercent(
                store.getInt(KEY_CALENDAR_WIDGET_WIDTH, defaults.calendarWidgetWidthPercent)
            ),
            randomSeed = seedOverride ?: kotlin.random.Random.nextLong()
        )
    }

    fun save(store: SettingsKeyValueStore, settings: AppSettings) {
        store.putString(KEY_IMAGE_FOLDERS, imageFoldersToJson(settings.folders))
        // Mirror the first folder into the old keys so an older app version can still
        // find it after a downgrade. The new key stays authoritative on load.
        val firstFolder = settings.folders.firstOrNull()
        store.putString(KEY_FOLDER_URI, firstFolder?.uriString)
        store.putString(KEY_FOLDER_PATH_TEXT, firstFolder?.displayPath ?: defaults().folderPathText)
        store.putInt(KEY_INTERVAL, settings.transitionIntervalSec)
        store.putString(KEY_SORT_ORDER, settings.sortOrder.name)
        store.putString(KEY_IMAGE_FIT_MODE, settings.imageFitMode.name)
        store.putBoolean(KEY_IMAGE_SUBSETTING, settings.imageSubsettingEnabled)
        store.putString(KEY_WEATHER_LOCATIONS, weatherLocationsToJson(settings.weatherLocations))
        // Mirror the first location into the legacy keys so an older app version can
        // still show a location after a downgrade. The list key stays authoritative.
        val firstLocation = settings.weatherLocations.firstOrNull() ?: DEFAULT_WEATHER_LOCATION
        store.putFloat(KEY_WEATHER_LAT, firstLocation.latitude.toFloat())
        store.putFloat(KEY_WEATHER_LON, firstLocation.longitude.toFloat())
        store.putString(KEY_WEATHER_CITY, firstLocation.displayName)
        store.putString(KEY_WEATHER_UNIT, settings.weatherUnit.name)
        store.putBoolean(KEY_SLEEP_ENABLED, settings.isSleepScheduleEnabled)
        store.putInt(KEY_SLEEP_START_H, settings.sleepStartHour)
        store.putInt(KEY_SLEEP_START_M, settings.sleepStartMinute)
        store.putInt(KEY_SLEEP_END_H, settings.sleepEndHour)
        store.putInt(KEY_SLEEP_END_M, settings.sleepEndMinute)
        store.putBoolean(KEY_CALENDAR_ENABLED, settings.isCalendarEnabled)
        store.putString(KEY_SELECTED_CALENDAR_IDS, calendarIdsToStored(settings.selectedCalendarIds))
        store.putBoolean(KEY_WEATHER_ENABLED, settings.isWeatherEnabled)
        store.putBoolean(KEY_TIME_ENABLED, settings.isTimeEnabled)
        store.putBoolean(KEY_SHOW_SECONDS, settings.showSeconds)
        store.putBoolean(KEY_DATE_ENABLED, settings.isDateEnabled)
        store.putString(KEY_DATE_FORMAT, settings.dateFormat)
        store.putBoolean(KEY_QUICK_LINKS_ENABLED, settings.isQuickLinksEnabled)
        store.putString(KEY_QUICK_LINKS_BAR_POSITION, settings.quickLinksBarPosition.name)
        store.putInt(
            KEY_QUICK_LINKS_BAR_OPACITY,
            clampQuickLinksBarOpacity(settings.quickLinksBarOpacityPercent)
        )
        store.putString(KEY_QUICK_LINKS, quickLinksToJson(settings.quickLinks))
        store.putInt(
            KEY_TAG_BACKGROUND_OPACITY,
            clampTagBackgroundOpacity(settings.tagBackgroundOpacityPercent)
        )
        store.putBoolean(KEY_GEOCODING, settings.isGeocodingEnabled)
        store.putString(KEY_PORTRAIT_WIDGET_LAYOUT, settings.portraitWidgetLayout.name)
        store.putString(KEY_LANDSCAPE_WIDGET_LAYOUT, settings.landscapeWidgetLayout.name)
        // Mirror the portrait layout into the legacy key so an older app still has a
        // valid single-layout setting after a downgrade.
        store.putString(KEY_WIDGET_LAYOUT, settings.portraitWidgetLayout.name)
        store.putString(KEY_WIDGET_ALIGNMENT, settings.widgetAlignment.name)
        store.putInt(KEY_WEATHER_WIDGET_WIDTH, settings.weatherWidgetWidthPercent)
        store.putInt(KEY_CALENDAR_WIDGET_WIDTH, settings.calendarWidgetWidthPercent)
        store.apply()
    }

    private fun defaults(): AppSettings = AppSettings()

    /** An empty selection is stored as an empty string and means "every calendar". */
    internal fun calendarIdsToStored(ids: Set<Long>): String =
        ids.filter { it > 0 }.distinct().sorted().joinToString(",")

    internal fun parseCalendarIds(raw: String?): Set<Long> =
        raw?.split(',')
            ?.mapNotNull { it.trim().toLongOrNull() }
            ?.filter { it > 0 }
            ?.toSet()
            ?: emptySet()

    private fun loadFolders(store: SettingsKeyValueStore, defaults: AppSettings): List<ImageFolder> {
        val storedJson = store.getString(KEY_IMAGE_FOLDERS, null)
        if (storedJson != null) return imageFoldersFromJson(storedJson)

        // Upgrade from the old single-folder keys without calling Android APIs.
        val legacyUri = store.getString(KEY_FOLDER_URI, null)
        if (legacyUri.isNullOrBlank()) return defaults.folders
        val documentId = FolderPaths.documentIdFromUriString(legacyUri)
        return listOf(ImageFolder(legacyUri, documentId, FolderPaths.displayPath(documentId)))
    }

    private inline fun <reified T : Enum<T>> parseEnum(name: String?, fallback: T): T =
        parseEnumOrNull<T>(name) ?: fallback

    private inline fun <reified T : Enum<T>> parseEnumOrNull(name: String?): T? =
        name?.let { runCatching { enumValueOf<T>(it) }.getOrNull() }
}
