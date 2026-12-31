package com.example.slideshow.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class PlaceResult(
    val latitude: Double,
    val longitude: Double,
    val displayName: String
)

/**
 * Forward geocodes a place name into coordinates using Photon (Komoot), the free
 * OpenStreetMap-based geocoder with no API key. Called only when the user submits
 * a search in Weather Settings.
 */
object PlaceSearchService {
    private const val TAG = "PlaceSearchService"
    private const val BASE_URL =
        "https://photon.komoot.io/api/?lang=en&limit=1&q="

    suspend fun search(query: String): PlaceResult? = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext null

        var connection: HttpURLConnection? = null
        try {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            connection = URL(BASE_URL + encoded).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                parseFirstResult(JSONObject(responseText))
            } else {
                Log.e(TAG, "Error searching place: ${connection.responseCode}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during place search", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    /** Pure parser for the first Photon GeoJSON feature. */
    fun parseFirstResult(json: JSONObject): PlaceResult? {
        val features = json.optJSONArray("features") ?: return null
        if (features.length() == 0) return null

        val first = features.getJSONObject(0)
        val coordinates = first.optJSONObject("geometry")
            ?.optJSONArray("coordinates") ?: return null
        if (coordinates.length() < 2) return null

        val lon = coordinates.optDouble(0, Double.NaN)
        val lat = coordinates.optDouble(1, Double.NaN)
        if (lat.isNaN() || lon.isNaN() || lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) {
            return null
        }

        val properties = first.optJSONObject("properties")
        val name = properties?.optString("name")?.ifBlank { properties.optString("city") } ?: ""
        val state = properties?.optString("state") ?: ""
        val country = properties?.optString("country") ?: ""
        val displayName = listOfNotNull(
            name.ifBlank { null },
            state.ifBlank { null },
            country.ifBlank { null }
        ).joinToString(", ").ifBlank { "Unknown place" }

        return PlaceResult(lat, lon, displayName)
    }
}
