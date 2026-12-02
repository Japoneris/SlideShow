package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalendarSelectionTest {

    @Test
    fun emptySelectionMeansEveryCalendar() {
        assertNull(calendarIdClause(emptySet()))
    }

    @Test
    fun idsAreSortedDeduplicatedAndQuotedAsAList() {
        assertEquals("2,7,11", calendarIdClause(setOf(11L, 2L, 7L, 2L)))
    }

    @Test
    fun staleOrInvalidIdsAreDropped() {
        assertNull(calendarIdClause(setOf(0L, -3L)))
        assertEquals("5", calendarIdClause(setOf(0L, 5L)))
    }
}
