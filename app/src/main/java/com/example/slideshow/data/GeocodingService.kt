package com.example.slideshow.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeocodingService {
    private const val TAG = "GeocodingService"

    /**
     * Reverse geocodes GPS coordinates into a human readable place name
     * using the free BigDataCloud client API (no API key required).
     * Returns null when offline or when no place name is found.
     */
    suspend fun reverseGeocode(lat: Double, lon: Double): String? = withContext(Dispatchers.IO) {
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
                val city = json.optString("city")
                val locality = json.optString("locality")
                val region = json.optString("principalSubdivision")
                val country = json.optString("countryName")

                val parts = listOfNotNull(
                    city.ifBlank { locality.ifBlank { null } },
                    region.ifBlank { null },
                    country.ifBlank { null }
                )
                parts.joinToString(", ").ifBlank { null }
            } else {
                Log.e(TAG, "Error reverse geocoding: ${connection.responseCode}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during reverse geocoding", e)
            null
        } finally {
            connection?.disconnect()
        }
    }
}
