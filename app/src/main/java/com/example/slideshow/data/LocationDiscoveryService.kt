package com.example.slideshow.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class DiscoveredLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String
)

/**
 * Estimates the device's location from its IP address using the free BigDataCloud
 * client-side API (no API key and no location permission required). Called only
 * when the user taps "Auto-discover location" in Weather Settings.
 */
object LocationDiscoveryService {
    private const val TAG = "LocationDiscoveryService"
    private const val URL_STRING =
        "https://api.bigdatacloud.net/data/reverse-geocode-client?localityLanguage=en"

    suspend fun discoverLocation(): DiscoveredLocation? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = URL(URL_STRING).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                parseDiscoveredLocation(JSONObject(responseText))
            } else {
                Log.e(TAG, "Error discovering location: ${connection.responseCode}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during location discovery", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    /** Pure parser for the BigDataCloud client-side geolocation response. */
    fun parseDiscoveredLocation(json: JSONObject): DiscoveredLocation? {
        val lat = json.optDouble("latitude", Double.NaN)
        val lon = json.optDouble("longitude", Double.NaN)
        if (lat.isNaN() || lon.isNaN() || lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) {
            return null
        }
        val cityName = GeocodingService.placeNameFrom(json) ?: return null
        return DiscoveredLocation(lat, lon, cityName)
    }
}
