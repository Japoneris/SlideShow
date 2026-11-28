package com.example.slideshow.data

import android.content.SharedPreferences
import android.net.Uri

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
    private const val KEY_INTERVAL = "interval"
    private const val KEY_SORT_ORDER = "sort_order"
    private const val KEY_IMAGE_FIT_MODE = "image_fit_mode"
    private const val KEY_IMAGE_SUBSETTING = "image_subsetting_enabled"
    private const val KEY_WEATHER_LAT = "weather_lat"
    private const val KEY_WEATHER_LON = "weather_lon"
    private const val KEY_WEATHER_CITY = "weather_city"
    private const val KEY_SLEEP_ENABLED = "sleep_enabled"
    private const val KEY_SLEEP_START_H = "sleep_start_h"
    private const val KEY_SLEEP_START_M = "sleep_start_m"
    private const val KEY_SLEEP_END_H = "sleep_end_h"
    private const val KEY_SLEEP_END_M = "sleep_end_m"
    private const val KEY_CALENDAR_ENABLED = "calendar_enabled"
    private const val KEY_WEATHER_ENABLED = "weather_enabled"
    private const val KEY_TIME_ENABLED = "time_enabled"
    private const val KEY_SHOW_SECONDS = "show_seconds"
    private const val KEY_DATE_ENABLED = "date_enabled"
    private const val KEY_DATE_FORMAT = "date_format"
    private const val KEY_QUICK_LINKS_ENABLED = "quick_links_enabled"
    private const val KEY_QUICK_LINKS = "quick_links"
    private const val KEY_GEOCODING = "geocoding_enabled"

    fun load(store: SettingsKeyValueStore, seedOverride: Long? = null): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            folderUri = store.getString(KEY_FOLDER_URI, null)?.let { Uri.parse(it) },
            folderPathText = store.getString(KEY_FOLDER_PATH_TEXT, defaults.folderPathText)
                ?: defaults.folderPathText,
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
            weatherLat = store.getFloat(KEY_WEATHER_LAT, defaults.weatherLat.toFloat()).toDouble(),
            weatherLon = store.getFloat(KEY_WEATHER_LON, defaults.weatherLon.toFloat()).toDouble(),
            weatherCity = store.getString(KEY_WEATHER_CITY, defaults.weatherCity) ?: defaults.weatherCity,
            isSleepScheduleEnabled = store.getBoolean(
                KEY_SLEEP_ENABLED, defaults.isSleepScheduleEnabled
            ),
            sleepStartHour = store.getInt(KEY_SLEEP_START_H, defaults.sleepStartHour),
            sleepStartMinute = store.getInt(KEY_SLEEP_START_M, defaults.sleepStartMinute),
            sleepEndHour = store.getInt(KEY_SLEEP_END_H, defaults.sleepEndHour),
            sleepEndMinute = store.getInt(KEY_SLEEP_END_M, defaults.sleepEndMinute),
            isCalendarEnabled = store.getBoolean(KEY_CALENDAR_ENABLED, defaults.isCalendarEnabled),
            isWeatherEnabled = store.getBoolean(KEY_WEATHER_ENABLED, defaults.isWeatherEnabled),
            isTimeEnabled = store.getBoolean(KEY_TIME_ENABLED, defaults.isTimeEnabled),
            showSeconds = store.getBoolean(KEY_SHOW_SECONDS, defaults.showSeconds),
            isDateEnabled = store.getBoolean(KEY_DATE_ENABLED, defaults.isDateEnabled),
            dateFormat = store.getString(KEY_DATE_FORMAT, defaults.dateFormat) ?: defaults.dateFormat,
            isQuickLinksEnabled = store.getBoolean(
                KEY_QUICK_LINKS_ENABLED, defaults.isQuickLinksEnabled
            ),
            quickLinks = quickLinksFromJson(store.getString(KEY_QUICK_LINKS, null)),
            isGeocodingEnabled = store.getBoolean(
                KEY_GEOCODING, defaults.isGeocodingEnabled
            ),
            randomSeed = seedOverride ?: kotlin.random.Random.nextLong()
        )
    }

    fun save(store: SettingsKeyValueStore, settings: AppSettings) {
        store.putString(KEY_FOLDER_URI, settings.folderUri?.toString())
        store.putString(KEY_FOLDER_PATH_TEXT, settings.folderPathText)
        store.putInt(KEY_INTERVAL, settings.transitionIntervalSec)
        store.putString(KEY_SORT_ORDER, settings.sortOrder.name)
        store.putString(KEY_IMAGE_FIT_MODE, settings.imageFitMode.name)
        store.putBoolean(KEY_IMAGE_SUBSETTING, settings.imageSubsettingEnabled)
        store.putFloat(KEY_WEATHER_LAT, settings.weatherLat.toFloat())
        store.putFloat(KEY_WEATHER_LON, settings.weatherLon.toFloat())
        store.putString(KEY_WEATHER_CITY, settings.weatherCity)
        store.putBoolean(KEY_SLEEP_ENABLED, settings.isSleepScheduleEnabled)
        store.putInt(KEY_SLEEP_START_H, settings.sleepStartHour)
        store.putInt(KEY_SLEEP_START_M, settings.sleepStartMinute)
        store.putInt(KEY_SLEEP_END_H, settings.sleepEndHour)
        store.putInt(KEY_SLEEP_END_M, settings.sleepEndMinute)
        store.putBoolean(KEY_CALENDAR_ENABLED, settings.isCalendarEnabled)
        store.putBoolean(KEY_WEATHER_ENABLED, settings.isWeatherEnabled)
        store.putBoolean(KEY_TIME_ENABLED, settings.isTimeEnabled)
        store.putBoolean(KEY_SHOW_SECONDS, settings.showSeconds)
        store.putBoolean(KEY_DATE_ENABLED, settings.isDateEnabled)
        store.putString(KEY_DATE_FORMAT, settings.dateFormat)
        store.putBoolean(KEY_QUICK_LINKS_ENABLED, settings.isQuickLinksEnabled)
        store.putString(KEY_QUICK_LINKS, quickLinksToJson(settings.quickLinks))
        store.putBoolean(KEY_GEOCODING, settings.isGeocodingEnabled)
        store.apply()
    }

    private inline fun <reified T : Enum<T>> parseEnum(name: String?, fallback: T): T =
        name?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback
}
