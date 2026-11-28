package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExifMetadataTest {

    @Test
    fun rationalValuesAreParsed() {
        assertEquals(2.8, ExifMetadata.parseRational("14/5") ?: 0.0, 0.00001)
        assertEquals(1.5, ExifMetadata.parseRational("1.5") ?: 0.0, 0.00001)
        assertNull(ExifMetadata.parseRational("1/0"))
        assertNull(ExifMetadata.parseRational("nope"))
    }

    @Test
    fun gpsRationalUsesSouthWestReferences() {
        val parisLat = ExifMetadata.parseGpsRational("48/1,51/1,1800/100", "N")
        val parisLon = ExifMetadata.parseGpsRational("2/1,21/1,3600/100", "W")

        assertEquals(48.855, parisLat ?: 0.0, 0.00001)
        assertEquals(-2.36, parisLon ?: 0.0, 0.00001)
        assertNull(ExifMetadata.parseGpsRational("48/1,51/1", "N"))
    }
}
