package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherLocationTest {

    @Test
    fun jsonRoundTripPreservesMultipleLocations() {
        val locations = listOf(
            WeatherLocation("Paris", 48.8566, 2.3522),
            WeatherLocation("Lyon", 45.764, 4.8357),
            WeatherLocation("Reykjavík", 64.1466, -21.9426)
        )

        assertEquals(locations, weatherLocationsFromJson(weatherLocationsToJson(locations)))
    }

    @Test
    fun invalidCoordinatesAndBrokenEntriesAreSkipped() {
        val json = """
            [
              {"displayName": "Good", "latitude": 48.85, "longitude": 2.35},
              {"displayName": "Bad lat", "latitude": 120.0, "longitude": 2.35},
              {"displayName": "Bad lon", "latitude": 48.85, "longitude": -200.0},
              {"displayName": "Missing", "latitude": "n/a", "longitude": 2.35},
              "not an object"
            ]
        """.trimIndent()

        assertEquals(listOf(WeatherLocation("Good", 48.85, 2.35)), weatherLocationsFromJson(json))
    }

    @Test
    fun blankDisplayNameAndMalformedJsonUseFallbacks() {
        val fallback = listOf(WeatherLocation("Fallback", 0.0, 0.0))

        assertEquals(
            listOf(WeatherLocation("Unknown location", 1.0, 2.0)),
            weatherLocationsFromJson(
                """[{"displayName": "  ", "latitude": 1.0, "longitude": 2.0}]""",
                fallback
            )
        )
        assertEquals(fallback, weatherLocationsFromJson("[]", fallback))
        assertEquals(fallback, weatherLocationsFromJson("{broken", fallback))
        assertEquals(fallback, weatherLocationsFromJson(null, fallback))
    }

    @Test
    fun latitudeToUrlFormatsCoordinatesWithFiveDecimals() {
        assertEquals(
            "https://latitude.to/lat/48.85350/lng/2.34839",
            latitudeToUrl(48.8535, 2.34839)
        )
        assertEquals(
            "https://latitude.to/lat/-33.86880/lng/151.20930",
            latitudeToUrl(-33.8688, 151.2093)
        )
    }
}
