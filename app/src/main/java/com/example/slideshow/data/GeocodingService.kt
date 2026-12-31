package com.example.slideshow.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeocodingService {
    private const val TAG = "GeocodingService"
    private const val FAILURE_BACKOFF_MS = 60_000L
    private var nextAllowedAttemptMillis = 0L

    /**
     * Reverse geocodes GPS coordinates into a human readable place name
     * using the free BigDataCloud client API (no API key required).
     * Returns null when offline or when no place name is found.
     */
    suspend fun reverseGeocode(lat: Double, lon: Double): String? = withContext(Dispatchers.IO) {
        val cacheKey = GeocodingCache.key(lat, lon)
        GeocodingCache.get(cacheKey)?.let { return@withContext it }

        val now = System.currentTimeMillis()
        if (now < nextAllowedAttemptMillis) return@withContext null

        var connection: HttpURLConnection? = null
        try {
            val urlString = "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=$lat&longitude=$lon&localityLanguage=en"
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseText)
                val placeName = placeNameFrom(json)
                if (placeName != null) GeocodingCache.put(cacheKey, placeName)
                placeName
            } else {
                Log.e(TAG, "Error reverse geocoding: ${connection.responseCode}")
                nextAllowedAttemptMillis = System.currentTimeMillis() + FAILURE_BACKOFF_MS
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during reverse geocoding", e)
            nextAllowedAttemptMillis = System.currentTimeMillis() + FAILURE_BACKOFF_MS
            null
        } finally {
            connection?.disconnect()
        }
    }

    /** Builds the display place name from a BigDataCloud client API response. */
    fun placeNameFrom(json: JSONObject): String? {
        val city = json.optString("city")
        val locality = json.optString("locality")
        val region = json.optString("principalSubdivision")
        val country = json.optString("countryName")

        val parts = listOfNotNull(
            city.ifBlank { locality.ifBlank { null } },
            region.ifBlank { null },
            country.ifBlank { null }
        )
        return parts.joinToString(", ").ifBlank { null }
    }
}
