package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsRepositoryTest {

    private val photoFolders = listOf(
        ImageFolder(
            uriString = "content://com.android.externalstorage.documents/tree/primary%3ADCIM",
            documentId = "primary:DCIM",
            displayPath = "DCIM"
        ),
        ImageFolder(
            uriString = "content://com.android.externalstorage.documents/tree/primary%3ADocuments%2Fimages",
            documentId = "primary:Documents/images",
            displayPath = "Documents/images"
        )
    )

    private class InMemoryKeyValueStore : SettingsKeyValueStore {
        private val values = mutableMapOf<String, Any?>()

        override fun getString(key: String, defaultValue: String?): String? =
            if (key in values) values[key] as? String else defaultValue

        override fun getInt(key: String, defaultValue: Int): Int =
            values[key] as? Int ?: defaultValue

        override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
            values[key] as? Boolean ?: defaultValue

        override fun getFloat(key: String, defaultValue: Float): Float =
            values[key] as? Float ?: defaultValue

        override fun putString(key: String, value: String?) {
            values[key] = value
        }

        override fun putInt(key: String, value: Int) {
            values[key] = value
        }

        override fun putBoolean(key: String, value: Boolean) {
            values[key] = value
        }

        override fun putFloat(key: String, value: Float) {
            values[key] = value
        }

        override fun apply() = Unit
    }

    @Test
    fun saveThenLoadPreservesV16ImageSettings() {
        val store = InMemoryKeyValueStore()
        val settings = AppSettings(
            imageFitMode = ImageFitMode.BLURRED_BACKGROUND,
            imageSubsettingEnabled = true
        )

        SettingsRepository.save(store, settings)
        val loaded = SettingsRepository.load(store)

        assertEquals(ImageFitMode.BLURRED_BACKGROUND, loaded.imageFitMode)
        assertTrue(loaded.imageSubsettingEnabled)
    }

    @Test
    fun saveThenLoadPreservesAllSettings() {
        val store = InMemoryKeyValueStore()
        val links = listOf(QuickLink(7L, "Home", "https://example.org", "home", "#38BDF8"))
        val settings = AppSettings(
            folders = photoFolders,
            transitionIntervalSec = 42,
            sortOrder = SortOrder.DATE_ADDED,
            imageFitMode = ImageFitMode.BLACK_BORDER,
            imageSubsettingEnabled = false,
            weatherLocations = listOf(
                WeatherLocation("Lyon", 45.764, 4.8357),
                WeatherLocation("Paris", 48.8566, 2.3522)
            ),
            weatherUnit = WeatherUnit.FAHRENHEIT,
            isSleepScheduleEnabled = true,
            sleepStartHour = 21,
            sleepStartMinute = 30,
            sleepEndHour = 6,
            sleepEndMinute = 15,
            isCalendarEnabled = false,
            isWeatherEnabled = false,
            isTimeEnabled = false,
            showSeconds = true,
            isDateEnabled = false,
            dateFormat = "yyyy-MM-dd",
            isQuickLinksEnabled = false,
            quickLinksBarPosition = QuickLinkBarPosition.LEFT,
            quickLinksBarOpacityPercent = 35,
            isGeocodingEnabled = true,
            portraitWidgetLayout = WidgetLayout.SIDE_BY_SIDE,
            landscapeWidgetLayout = WidgetLayout.SIDE_BY_SIDE,
            widgetAlignment = WidgetAlignment.END,
            weatherWidgetWidthPercent = 45,
            calendarWidgetWidthPercent = 65,
            quickLinks = links,
            tagBackgroundOpacityPercent = 25
        )

        SettingsRepository.save(store, settings)
        val loaded = SettingsRepository.load(store)

        assertEquals(photoFolders, loaded.folders)
        assertEquals("DCIM, Documents/images", loaded.folderPathText)
        assertEquals(42, loaded.transitionIntervalSec)
        assertEquals(SortOrder.DATE_ADDED, loaded.sortOrder)
        assertEquals(ImageFitMode.BLACK_BORDER, loaded.imageFitMode)
        assertEquals(false, loaded.imageSubsettingEnabled)
        assertEquals(
            listOf(
                WeatherLocation("Lyon", 45.764, 4.8357),
                WeatherLocation("Paris", 48.8566, 2.3522)
            ),
            loaded.weatherLocations
        )
        assertEquals(WeatherUnit.FAHRENHEIT, loaded.weatherUnit)
        assertEquals(true, loaded.isSleepScheduleEnabled)
        assertEquals(21, loaded.sleepStartHour)
        assertEquals(30, loaded.sleepStartMinute)
        assertEquals(6, loaded.sleepEndHour)
        assertEquals(15, loaded.sleepEndMinute)
        assertEquals(false, loaded.isCalendarEnabled)
        assertEquals(false, loaded.isWeatherEnabled)
        assertEquals(false, loaded.isTimeEnabled)
        assertEquals(true, loaded.showSeconds)
        assertEquals(false, loaded.isDateEnabled)
        assertEquals("yyyy-MM-dd", loaded.dateFormat)
        assertEquals(false, loaded.isQuickLinksEnabled)
        assertEquals(QuickLinkBarPosition.LEFT, loaded.quickLinksBarPosition)
        assertEquals(35, loaded.quickLinksBarOpacityPercent)
        assertEquals(true, loaded.isGeocodingEnabled)
        assertEquals(WidgetLayout.SIDE_BY_SIDE, loaded.portraitWidgetLayout)
        assertEquals(WidgetLayout.SIDE_BY_SIDE, loaded.landscapeWidgetLayout)
        assertEquals(WidgetAlignment.END, loaded.widgetAlignment)
        assertEquals(45, loaded.weatherWidgetWidthPercent)
        assertEquals(65, loaded.calendarWidgetWidthPercent)
        assertEquals(links, loaded.quickLinks)
        assertEquals(25, loaded.tagBackgroundOpacityPercent)
    }

    @Test
    fun emptyStoreUsesDocumentedDefaults() {
        val loaded = SettingsRepository.load(InMemoryKeyValueStore(), seedOverride = 123L)

        assertEquals("No folder selected", loaded.folderPathText)
        assertEquals(emptyList<ImageFolder>(), loaded.folders)
        assertEquals(15, loaded.transitionIntervalSec)
        assertEquals(SortOrder.RANDOM, loaded.sortOrder)
        assertEquals(ImageFitMode.ZOOM, loaded.imageFitMode)
        assertEquals(false, loaded.imageSubsettingEnabled)
        assertEquals(true, loaded.isCalendarEnabled)
        assertEquals(false, loaded.isWeatherEnabled)
        assertEquals(true, loaded.isTimeEnabled)
        assertEquals(true, loaded.isDateEnabled)
        assertEquals(true, loaded.isQuickLinksEnabled)
        assertEquals(QuickLinkBarPosition.BOTTOM, loaded.quickLinksBarPosition)
        assertEquals(45, loaded.quickLinksBarOpacityPercent)
        assertEquals(false, loaded.isGeocodingEnabled)
        assertEquals(WidgetLayout.STACKED, loaded.portraitWidgetLayout)
        assertEquals(WidgetLayout.STACKED, loaded.landscapeWidgetLayout)
        assertEquals(WidgetAlignment.START, loaded.widgetAlignment)
        assertEquals(70, loaded.weatherWidgetWidthPercent)
        assertEquals(80, loaded.calendarWidgetWidthPercent)
        assertEquals(emptyList<QuickLink>(), loaded.quickLinks)
        assertEquals("EEEE, d MMMM yyyy", loaded.dateFormat)
        assertEquals(80, loaded.tagBackgroundOpacityPercent)
        assertEquals(123L, loaded.randomSeed)
    }

    @Test
    fun existingEnabledWeatherSettingSurvivesTheNewOffByDefault() {
        val store = InMemoryKeyValueStore()
        store.putBoolean("weather_enabled", true)

        assertTrue(SettingsRepository.load(store).isWeatherEnabled)
    }

    @Test
    fun nullStringValuesFallBackToDefaults() {
        val defaults = AppSettings()
        val store = InMemoryKeyValueStore()
        store.putString("folder_uri", null)
        store.putString("folder_path_text", null)
        store.putString("weather_city", null)
        store.putString("date_format", null)

        val loaded = SettingsRepository.load(store, seedOverride = 7L)

        assertEquals(emptyList<ImageFolder>(), loaded.folders)
        assertEquals(defaults.folderPathText, loaded.folderPathText)
        assertEquals(defaults.weatherLocations, loaded.weatherLocations)
        assertEquals(defaults.weatherUnit, loaded.weatherUnit)
        assertEquals(defaults.dateFormat, loaded.dateFormat)
    }

    @Test
    fun legacySingleWeatherLocationIsMigratedOnLoad() {
        val store = InMemoryKeyValueStore()
        store.putFloat("weather_lat", 45.764f)
        store.putFloat("weather_lon", 4.8357f)
        store.putString("weather_city", "Lyon")

        assertEquals(
            listOf(WeatherLocation("Lyon", 45.764f.toDouble(), 4.8357f.toDouble())),
            SettingsRepository.load(store).weatherLocations
        )
    }

    @Test
    fun storedWeatherLocationsTakePrecedenceOverLegacyKeys() {
        val store = InMemoryKeyValueStore()
        val locations = listOf(WeatherLocation("Tokyo", 35.6762, 139.6503))
        SettingsRepository.save(store, AppSettings(weatherLocations = locations))
        store.putString("weather_city", "Old city")

        assertEquals(locations, SettingsRepository.load(store).weatherLocations)
    }

    @Test
    fun unknownEnumNamesFallBackToDefaults() {
        val store = InMemoryKeyValueStore()
        store.putString("sort_order", "NO_SUCH_ORDER")
        store.putString("image_fit_mode", "NO_SUCH_MODE")
        store.putString("widget_layout", "NO_SUCH_LAYOUT")
        store.putString("portrait_widget_layout", "NO_SUCH_LAYOUT")
        store.putString("landscape_widget_layout", "NO_SUCH_LAYOUT")
        store.putString("widget_alignment", "NO_SUCH_ALIGNMENT")
        store.putString("quick_links_bar_position", "NO_SUCH_POSITION")

        val loaded = SettingsRepository.load(store)

        assertEquals(SortOrder.RANDOM, loaded.sortOrder)
        assertEquals(ImageFitMode.ZOOM, loaded.imageFitMode)
        assertEquals(WidgetLayout.STACKED, loaded.portraitWidgetLayout)
        assertEquals(WidgetLayout.STACKED, loaded.landscapeWidgetLayout)
        assertEquals(WidgetAlignment.START, loaded.widgetAlignment)
        assertEquals(QuickLinkBarPosition.BOTTOM, loaded.quickLinksBarPosition)
    }

    @Test
    fun legacyWidgetLayoutSeedsBothOrientations() {
        val store = InMemoryKeyValueStore()
        store.putString("widget_layout", "SIDE_BY_SIDE")

        val loaded = SettingsRepository.load(store)

        assertEquals(WidgetLayout.SIDE_BY_SIDE, loaded.portraitWidgetLayout)
        assertEquals(WidgetLayout.SIDE_BY_SIDE, loaded.landscapeWidgetLayout)
        // An explicit per-orientation value wins over the legacy key.
        store.putString("portrait_widget_layout", "STACKED")
        val updated = SettingsRepository.load(store)
        assertEquals(WidgetLayout.STACKED, updated.portraitWidgetLayout)
        assertEquals(WidgetLayout.SIDE_BY_SIDE, updated.landscapeWidgetLayout)
    }

    @Test
    fun legacySingleFolderIsMigratedToFolderList() {
        val store = InMemoryKeyValueStore()
        store.putString(
            "folder_uri",
            "content://com.android.externalstorage.documents/tree/primary%3ADCIM%2FScreenshots"
        )
        store.putString("folder_path_text", "Screenshots")

        val loaded = SettingsRepository.load(store)

        assertEquals(1, loaded.folders.size)
        assertEquals("primary:DCIM/Screenshots", loaded.folders.first().documentId)
        assertEquals("DCIM/Screenshots", loaded.folders.first().displayPath)
    }

    @Test
    fun emptyFolderListDoesNotResurrectLegacyFolder() {
        val store = InMemoryKeyValueStore()
        SettingsRepository.save(store, AppSettings(folders = photoFolders))
        SettingsRepository.save(store, AppSettings())

        assertTrue(SettingsRepository.load(store).folders.isEmpty())
    }

    @Test
    fun outOfRangeWidgetWidthsAreClampedOnLoad() {
        val store = InMemoryKeyValueStore()
        store.putInt("weather_widget_width_percent", 250)
        store.putInt("calendar_widget_width_percent", -10)

        val loaded = SettingsRepository.load(store)

        assertEquals(WidgetSizing.MAX_WIDTH_PERCENT, loaded.weatherWidgetWidthPercent)
        assertEquals(WidgetSizing.MIN_WIDTH_PERCENT, loaded.calendarWidgetWidthPercent)
    }

    @Test
    fun outOfRangeQuickLinksBarOpacityIsClampedOnLoad() {
        val store = InMemoryKeyValueStore()
        store.putInt("quick_links_bar_opacity", 250)

        val loaded = SettingsRepository.load(store)

        assertEquals(QUICK_LINKS_BAR_MAX_OPACITY, loaded.quickLinksBarOpacityPercent)
        assertEquals(1f, quickLinksBarAlpha(loaded.quickLinksBarOpacityPercent), 0.0001f)

        store.putInt("quick_links_bar_opacity", -5)
        assertEquals(QUICK_LINKS_BAR_MIN_OPACITY, SettingsRepository.load(store).quickLinksBarOpacityPercent)
    }

    @Test
    fun tagBackgroundOpacityRoundTripsAndClamps() {
        val store = InMemoryKeyValueStore()
        SettingsRepository.save(store, AppSettings(tagBackgroundOpacityPercent = 60))
        val loaded = SettingsRepository.load(store)
        assertEquals(60, loaded.tagBackgroundOpacityPercent)
        assertEquals(0.6f, tagBackgroundAlpha(loaded.tagBackgroundOpacityPercent), 0.0001f)

        store.putInt("tag_background_opacity", 500)
        assertEquals(TAG_BACKGROUND_MAX_OPACITY, SettingsRepository.load(store).tagBackgroundOpacityPercent)

        store.putInt("tag_background_opacity", -20)
        assertEquals(TAG_BACKGROUND_MIN_OPACITY, SettingsRepository.load(store).tagBackgroundOpacityPercent)
    }

    @Test
    fun tagBackgroundAlphaMapsPercentToAFraction() {
        assertEquals(0f, tagBackgroundAlpha(0), 0.0001f)
        assertEquals(1f, tagBackgroundAlpha(100), 0.0001f)
        assertEquals(0.8f, tagBackgroundAlpha(80), 0.0001f)
    }

    @Test
    fun selectedCalendarIdsRoundTripAndStayEmptyForAllCalendars() {
        val store = InMemoryKeyValueStore()

        SettingsRepository.save(store, AppSettings(selectedCalendarIds = setOf(7L, 3L)))
        assertEquals(setOf(3L, 7L), SettingsRepository.load(store).selectedCalendarIds)

        SettingsRepository.save(store, AppSettings(selectedCalendarIds = emptySet()))
        assertEquals(emptySet<Long>(), SettingsRepository.load(store).selectedCalendarIds)

        // An upgrade or a hand-edited preference must not break the query.
        store.putString("selected_calendar_ids", "4, not-an-id, 9, 0")
        assertEquals(setOf(4L, 9L), SettingsRepository.load(store).selectedCalendarIds)
    }
}
