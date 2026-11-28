package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeInputTest {

    @Test
    fun formatPadsBothFields() {
        assertEquals("07:05", TimeInput.format(7, 5))
        assertEquals("22:30", TimeInput.format(22, 30))
    }

    @Test
    fun parseAcceptsValidTimesAndRejectsInvalidOnes() {
        assertEquals(Pair(7, 5), TimeInput.parse("07:05"))
        assertEquals(Pair(23, 59), TimeInput.parse("23:59"))
        assertNull(TimeInput.parse("24:00"))
        assertNull(TimeInput.parse("12:60"))
        assertNull(TimeInput.parse("noon"))
        assertNull(TimeInput.parse("ab:cd"))
        assertNull(TimeInput.parse("12:cd"))
        assertNull(TimeInput.parse("-1:00"))
        assertNull(TimeInput.parse("00:-1"))
        assertEquals(Pair(7, 5), TimeInput.parse(" 07:05 "))
    }
}
