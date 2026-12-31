package com.example.slideshow.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherSettingsTextTest {
    @Test
    fun cityNameHelpExplainsDisplayNameAndCoordinateLookup() {
        val help = WeatherSettingsText.CITY_NAME_HELP

        assertTrue(help.contains("Display name only"))
        assertTrue(help.contains("latitude and longitude"))
        assertTrue(help.contains("look up"))
    }

    @Test
    fun enableHelpStatesThatWeatherStartsOff() {
        val help = WeatherSettingsText.ENABLE_HELP

        assertTrue(help.contains("Off by default"))
        assertTrue(help.contains("no network request at first launch"))
        assertTrue(help.contains("Turn on"))
    }

    @Test
    fun discoverHelpExplainsIpBasedApproximateLocation() {
        assertTrue(WeatherSettingsText.DISCOVER_BUTTON.contains("Auto-discover location"))
        assertTrue(WeatherSettingsText.DISCOVER_HELP.contains("IP address"))
        assertTrue(WeatherSettingsText.DISCOVER_HELP.contains("BigDataCloud"))
        assertTrue(WeatherSettingsText.DISCOVER_HELP.contains("approximate"))
        assertTrue(WeatherSettingsText.CITY_NAME_HELP.contains("Auto-discover location"))
    }

    @Test
    fun placeSearchHelpExplainsPhotonLookupAndCustomName() {
        assertEquals("Find a place by name", WeatherSettingsText.PLACE_SEARCH_LABEL)
        assertEquals("Look up", WeatherSettingsText.PLACE_SEARCH_BUTTON)
        assertTrue(WeatherSettingsText.PLACE_SEARCH_HELP.contains("Photon"))
        assertTrue(WeatherSettingsText.PLACE_SEARCH_HELP.contains("OpenStreetMap"))
        assertTrue(WeatherSettingsText.PLACE_SEARCH_HELP.contains("city name is kept"))
        assertTrue(WeatherSettingsText.CITY_NAME_HELP.contains("Look up a place"))
    }
}
