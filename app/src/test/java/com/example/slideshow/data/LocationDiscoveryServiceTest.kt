package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.json.JSONObject

class LocationDiscoveryServiceTest {
    @Test
    fun parsesIpGeolocationResponse() {
        val json = JSONObject(
            """
            {
              "latitude": 48.56999969482422,
              "longitude": 7.75,
              "lookupSource": "ip geolocation",
              "city": "Strasbourg",
              "locality": "Strasbourg",
              "principalSubdivision": "Grand-Est",
              "countryName": "France"
            }
            """.trimIndent()
        )

        val location = LocationDiscoveryService.parseDiscoveredLocation(json)

        assertEquals(48.56999969482422, location!!.latitude, 0.0)
        assertEquals(7.75, location.longitude, 0.0)
        assertEquals("Strasbourg, Grand-Est, France", location.cityName)
    }

    @Test
    fun fallsBackToLocalityThenRegionThenCountryForName() {
        val localityOnly = JSONObject(
            """{"latitude": 10.0, "longitude": 20.0, "locality": "Lyon", "countryName": "France"}"""
        )
        val countryOnly = JSONObject(
            """{"latitude": 10.0, "longitude": 20.0, "countryName": "France"}"""
        )

        assertEquals("Lyon, France", LocationDiscoveryService.parseDiscoveredLocation(localityOnly)!!.cityName)
        assertEquals("France", LocationDiscoveryService.parseDiscoveredLocation(countryOnly)!!.cityName)
    }

    @Test
    fun rejectsMissingOrInvalidCoordinates() {
        assertNull(LocationDiscoveryService.parseDiscoveredLocation(JSONObject("{}")))
        assertNull(
            LocationDiscoveryService.parseDiscoveredLocation(
                JSONObject("""{"latitude": 91.0, "longitude": 0.0, "city": "Nowhere"}""")
            )
        )
        assertNull(
            LocationDiscoveryService.parseDiscoveredLocation(
                JSONObject("""{"latitude": 0.0, "longitude": -181.0, "city": "Nowhere"}""")
            )
        )
        assertNull(
            LocationDiscoveryService.parseDiscoveredLocation(
                JSONObject("""{"latitude": "invalid", "longitude": 2.0, "city": "Nowhere"}""")
            )
        )
    }

    @Test
    fun rejectsResponseWithoutAnyPlaceName() {
        assertNull(
            LocationDiscoveryService.parseDiscoveredLocation(
                JSONObject("""{"latitude": 48.0, "longitude": 2.0}""")
            )
        )
    }
}
