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
        val base = AppSettings(weatherLat = 48.0, weatherLon = 2.0, isWeatherEnabled = true)
        val key = base.weatherRefreshKey()

        assertEquals(
            key,
            base.copy(
                transitionIntervalSec = 99,
                imageFitMode = ImageFitMode.BLURRED_BACKGROUND,
                quickLinks = listOf(QuickLink(1L, "x", "https://example.org"))
            ).weatherRefreshKey()
        )
        assertNotEquals(key, base.copy(weatherLat = 48.1).weatherRefreshKey())
        assertNotEquals(key, base.copy(weatherLon = 2.1).weatherRefreshKey())
        assertNotEquals(key, base.copy(isWeatherEnabled = false).weatherRefreshKey())
    }

    @Test
    fun cityNameIsDisplayOnlyAndDoesNotTriggerAFetch() {
        val base = AppSettings(weatherLat = 48.8566, weatherLon = 2.3522, weatherCity = "Paris")

        assertEquals(
            base.weatherRefreshKey(),
            base.copy(weatherCity = "Cairo").weatherRefreshKey()
        )
    }
}
