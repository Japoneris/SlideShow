package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.json.JSONObject

class PlaceSearchServiceTest {
    @Test
    fun parsesFirstPhotonFeature() {
        val json = JSONObject(
            """
            {
              "type": "FeatureCollection",
              "features": [
                {
                  "type": "Feature",
                  "properties": {
                    "osm_key": "place",
                    "osm_value": "city",
                    "type": "city",
                    "name": "Strasbourg",
                    "state": "Great East",
                    "country": "France"
                  },
                  "geometry": {
                    "type": "Point",
                    "coordinates": [7.7507127, 48.584614]
                  }
                }
              ]
            }
            """.trimIndent()
        )

        val result = PlaceSearchService.parseFirstResult(json)

        assertEquals(48.584614, result!!.latitude, 0.0)
        assertEquals(7.7507127, result.longitude, 0.0)
        assertEquals("Strasbourg, Great East, France", result.displayName)
    }

    @Test
    fun usesFirstFeatureWhenSeveralAreReturned() {
        val json = JSONObject(
            """
            {
              "features": [
                {
                  "properties": {"name": "Paris", "country": "France"},
                  "geometry": {"coordinates": [2.3488, 48.85341]}
                },
                {
                  "properties": {"name": "Paris", "country": "United States"},
                  "geometry": {"coordinates": [-98.0, 33.0]}
                }
              ]
            }
            """.trimIndent()
        )

        val result = PlaceSearchService.parseFirstResult(json)

        assertEquals(48.85341, result!!.latitude, 0.0)
        assertEquals("Paris, France", result.displayName)
    }

    @Test
    fun rejectsEmptyOrInvalidResponses() {
        assertNull(PlaceSearchService.parseFirstResult(JSONObject("""{"features": []}""")))
        assertNull(PlaceSearchService.parseFirstResult(JSONObject("{}")))
        assertNull(
            PlaceSearchService.parseFirstResult(
                JSONObject("""{"features": [{"properties": {"name": "Nowhere"}, "geometry": {"coordinates": [0.0, 91.0]}}]}""")
            )
        )
        assertNull(
            PlaceSearchService.parseFirstResult(
                JSONObject("""{"features": [{"properties": {"name": "Nowhere"}, "geometry": {"coordinates": [181.0, 0.0]}}]}""")
            )
        )
    }
}
