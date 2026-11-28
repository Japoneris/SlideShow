package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GeocodingCacheTest {

    @Test
    fun keyRoundsNearbyCoordinatesToTheSamePlace() {
        assertEquals(
            GeocodingCache.key(48.85661, 2.35221),
            GeocodingCache.key(48.85664, 2.35224)
        )
        assertNotEquals(
            GeocodingCache.key(48.8566, 2.3522),
            GeocodingCache.key(48.8576, 2.3522)
        )
    }

    @Test
    fun placeNameIsReusedForSameKeyAndClearedOnRequest() {
        val key = GeocodingCache.key(48.8566, 2.3522)

        assertNull(GeocodingCache.get(key))
        GeocodingCache.put(key, "Paris, Île-de-France, France")
        assertEquals("Paris, Île-de-France, France", GeocodingCache.get(key))

        GeocodingCache.clear()
        assertNull(GeocodingCache.get(key))
    }
}
