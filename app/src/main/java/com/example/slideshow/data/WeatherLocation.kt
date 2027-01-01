package com.example.slideshow.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class WeatherLocation(
    val displayName: String,
    val latitude: Double,
    val longitude: Double
)

/** Default location used on a fresh install and after migrating legacy preferences. */
val DEFAULT_WEATHER_LOCATION = WeatherLocation("Paris", 48.8566, 2.3522)

fun weatherLocationsToJson(locations: List<WeatherLocation>): String {
    val array = JSONArray()
    locations.forEach { location ->
        array.put(
            JSONObject().apply {
                put("displayName", location.displayName)
                put("latitude", location.latitude)
                put("longitude", location.longitude)
            }
        )
    }
    return array.toString()
}

/** Strictly validates stored locations; returns [fallback] when none are valid. */
fun weatherLocationsFromJson(json: String?, fallback: List<WeatherLocation> = listOf(DEFAULT_WEATHER_LOCATION)): List<WeatherLocation> {
    if (json.isNullOrBlank()) return fallback
    return try {
        val array = JSONArray(json)
        (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val lat = obj.optDouble("latitude", Double.NaN)
            val lon = obj.optDouble("longitude", Double.NaN)
            if (lat.isNaN() || lon.isNaN() || lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) {
                null
            } else {
                WeatherLocation(
                    displayName = obj.optString("displayName").trim().ifBlank { "Unknown location" },
                    latitude = lat,
                    longitude = lon
                )
            }
        }.ifEmpty { fallback }
    } catch (e: Exception) {
        fallback
    }
}

/** Link to the coordinate on latitude.to, where the marker can be adjusted. */
fun latitudeToUrl(latitude: Double, longitude: Double): String =
    "https://latitude.to/lat/${"%.5f".format(Locale.US, latitude)}/lng/${"%.5f".format(Locale.US, longitude)}"
