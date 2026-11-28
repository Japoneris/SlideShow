package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test
    fun rationalRejectsMalformedFractions() {
        assertNull(ExifMetadata.parseRational("1/2/3"))
        assertNull(ExifMetadata.parseRational("x/5"))
        assertNull(ExifMetadata.parseRational("5/x"))
    }

    @Test
    fun gpsRationalRejectsMalformedComponents() {
        assertNull(ExifMetadata.parseGpsRational(null, "N"))
        assertNull(ExifMetadata.parseGpsRational("48,51/1,1800/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("x/1,51/1,1800/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/x,51/1,1800/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/1,x/1,1800/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/1,51/x,1800/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/1,51/1,x/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/1,51/1,1800/x", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/0,51/1,1800/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/1,51/0,1800/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/1,51/1,1800/0", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/1,51,1800/100", "N"))
        assertNull(ExifMetadata.parseGpsRational("48/1,51/1,1800", "N"))
    }

    @Test
    fun gpsReferenceCanBeSouthOrNeutral() {
        val coordinates = "48/1,51/1,1800/100"

        assertTrue(ExifMetadata.parseGpsRational(coordinates, "S")!! < 0.0)
        assertTrue(ExifMetadata.parseGpsRational(coordinates, null)!! > 0.0)
    }

    @Test
    fun captureDateRejectsBlankButNonEmptyText() {
        assertNull(ExifMetadata.parseCaptureDate("   "))
    }
}
