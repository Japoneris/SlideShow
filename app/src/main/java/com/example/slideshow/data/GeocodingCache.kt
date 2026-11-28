package com.example.slideshow.data

import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object GeocodingCache {
    private const val PRECISION = 3
    private val entries = ConcurrentHashMap<String, String>()

    fun key(latitude: Double, longitude: Double): String =
        String.format(Locale.US, "%.${PRECISION}f,%.${PRECISION}f", latitude, longitude)

    fun get(key: String): String? = entries[key]

    fun put(key: String, placeName: String) {
        entries[key] = placeName
    }

    fun clear() {
        entries.clear()
    }
}
