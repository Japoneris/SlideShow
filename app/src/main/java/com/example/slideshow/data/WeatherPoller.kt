package com.example.slideshow.data

import kotlinx.coroutines.delay as coroutineDelay

/** Only these fields may restart the weather refresh effect. */
data class WeatherRefreshKey(val lat: Double, val lon: Double, val enabled: Boolean)

fun AppSettings.weatherRefreshKey(): WeatherRefreshKey =
    WeatherRefreshKey(weatherLat, weatherLon, isWeatherEnabled)

/**
 * Owns the weather refresh schedule so it can be exercised without a device.
 * The default delay is the coroutine delay; tests inject a fake.
 */
class WeatherPoller(
    private val fetch: suspend () -> WeatherInfo?,
    private val delay: suspend (Long) -> Unit = { coroutineDelay(it) },
    private val intervalMs: Long = 30L * 60 * 1000
) {
    suspend fun run(
        enabled: Boolean,
        onLoadingChange: (Boolean) -> Unit,
        onResult: (WeatherInfo?) -> Unit
    ) {
        if (!enabled) {
            onLoadingChange(false)
            onResult(null)
            return
        }

        while (true) {
            onLoadingChange(true)
            val info = fetch()
            onLoadingChange(false)
            onResult(info)
            delay(intervalMs)
        }
    }
}
