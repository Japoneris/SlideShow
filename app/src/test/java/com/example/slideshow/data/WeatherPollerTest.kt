package com.example.slideshow.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.CancellationException
class WeatherPollerTest {

    @Test
    fun disabledDoesNotFetch() = runBlocking {
        var fetchCalls = 0
        var result: WeatherInfo? = WeatherInfo(1.0, 0, emptyList())
        var loading: Boolean? = null
        val poller = WeatherPoller(
            fetch = { fetchCalls++; WeatherInfo(20.0, 0, emptyList()) },
            delay = { throw AssertionError("delay must not run when weather is disabled") }
        )

        poller.run(enabled = false, onLoadingChange = { loading = it }, onResult = { result = it })

        assertEquals(0, fetchCalls)
        assertEquals(false, loading)
        assertNull(result)
    }

    @Test
    fun enabledFetchesImmediatelyThenWaitsThirtyMinutes() = runBlocking {
        val expected = WeatherInfo(12.3, 2, emptyList())
        var fetchCalls = 0
        val delays = mutableListOf<Long>()
        val loadingStates = mutableListOf<Boolean>()
        val results = mutableListOf<WeatherInfo?>()
        val poller = WeatherPoller(
            fetch = { fetchCalls++; expected },
            delay = { duration ->
                delays += duration
                throw CancellationException("stop after one cycle")
            }
        )

        runCatching {
            poller.run(true, { loadingStates += it }, { results += it })
        }

        assertEquals(1, fetchCalls)
        assertEquals(listOf(30L * 60 * 1000), delays)
        assertEquals(listOf(true, false), loadingStates)
        assertEquals(listOf(expected), results)
    }

    @Test
    fun refreshKeyIgnoresUnrelatedSettingsChanges() {
        val base = AppSettings(
            weatherLocations = listOf(WeatherLocation("Paris", 48.0, 2.0)),
            isWeatherEnabled = true
        )
        val key = base.weatherRefreshKey()

        assertEquals(
            key,
            base.copy(
                transitionIntervalSec = 99,
                imageFitMode = ImageFitMode.BLURRED_BACKGROUND,
                weatherUnit = WeatherUnit.FAHRENHEIT,
                quickLinks = listOf(QuickLink(1L, "x", "https://example.org"))
            ).weatherRefreshKey()
        )
        assertNotEquals(
            key,
            base.copy(weatherLocations = listOf(WeatherLocation("Lyon", 48.1, 2.0)))
                .weatherRefreshKey()
        )
        assertNotEquals(
            key,
            base.copy(weatherLocations = listOf(WeatherLocation("Lyon", 48.0, 2.1)))
                .weatherRefreshKey()
        )
        assertNotEquals(key, base.copy(isWeatherEnabled = false).weatherRefreshKey())
    }

    @Test
    fun displayNameIsDisplayOnlyAndDoesNotTriggerAFetch() {
        val base = AppSettings(
            weatherLocations = listOf(WeatherLocation("Paris", 48.8566, 2.3522))
        )

        assertEquals(
            base.weatherRefreshKey(),
            base.copy(weatherLocations = listOf(WeatherLocation("Cairo", 48.8566, 2.3522)))
                .weatherRefreshKey()
        )
    }

    @Test
    fun refreshKeySelectsTheActiveLocationAndClampsOutOfRangeIndex() {
        val settings = AppSettings(
            weatherLocations = listOf(
                WeatherLocation("Paris", 48.8566, 2.3522),
                WeatherLocation("Lyon", 45.764, 4.8357)
            ),
            isWeatherEnabled = true
        )

        assertEquals(settings.weatherRefreshKey(0), WeatherRefreshKey(48.8566, 2.3522, true))
        assertEquals(settings.weatherRefreshKey(1), WeatherRefreshKey(45.764, 4.8357, true))
        assertEquals(settings.weatherRefreshKey(99), settings.weatherRefreshKey(1))
        assertEquals(settings.weatherRefreshKey(-5), settings.weatherRefreshKey(0))
        assertEquals(
            WeatherRefreshKey(0.0, 0.0, false),
            settings.copy(weatherLocations = emptyList()).weatherRefreshKey(0)
        )
    }
}
