package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class CalendarRangeTest {

    private fun range(date: LocalDate, mode: CalendarViewMode) =
        CalendarRange.queryRange(date, mode, ZoneOffset.UTC)

    @Test
    fun dayRangeCoversExactlyOneDay() {
        val (from, to) = range(LocalDate.of(2026, 1, 15), CalendarViewMode.DAY)

        assertEquals("2026-01-15T00:00:00Z", java.time.Instant.ofEpochMilli(from).toString())
        assertEquals("2026-01-15T23:59:59.999Z", java.time.Instant.ofEpochMilli(to).toString())
    }

    @Test
    fun weekRangeStartsOnMonday() {
        val (from, to) = range(LocalDate.of(2026, 1, 15), CalendarViewMode.WEEK)

        assertEquals("2026-01-12T00:00:00Z", java.time.Instant.ofEpochMilli(from).toString())
        assertEquals("2026-01-18T23:59:59.999Z", java.time.Instant.ofEpochMilli(to).toString())
    }

    @Test
    fun monthRangeCoversEveryDayOfTheMonth() {
        val (from, to) = range(LocalDate.of(2024, 2, 15), CalendarViewMode.MONTH)

        assertEquals("2024-02-01T00:00:00Z", java.time.Instant.ofEpochMilli(from).toString())
        assertEquals("2024-02-29T23:59:59.999Z", java.time.Instant.ofEpochMilli(to).toString())
    }

    @Test
    fun monthNavigationClampsToTheLastValidDay() {
        assertEquals(
            LocalDate.of(2024, 2, 29),
            CalendarRange.nextAnchor(LocalDate.of(2024, 1, 31), CalendarViewMode.MONTH)
        )
        assertEquals(
            LocalDate.of(2024, 3, 30),
            CalendarRange.previousAnchor(LocalDate.of(2024, 4, 30), CalendarViewMode.MONTH)
        )
    }

    @Test
    fun previousAndNextAnchorsHandleDayAndWeek() {
        val date = LocalDate.of(2026, 1, 15)

        assertEquals(LocalDate.of(2026, 1, 14), CalendarRange.previousAnchor(date, CalendarViewMode.DAY))
        assertEquals(LocalDate.of(2026, 1, 16), CalendarRange.nextAnchor(date, CalendarViewMode.DAY))
        assertEquals(LocalDate.of(2026, 1, 8), CalendarRange.previousAnchor(date, CalendarViewMode.WEEK))
        assertEquals(LocalDate.of(2026, 1, 22), CalendarRange.nextAnchor(date, CalendarViewMode.WEEK))
    }

    @Test
    fun eventDateUsesTheProvidedZone() {
        val millis = LocalDate.of(2026, 1, 15).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        assertEquals(LocalDate.of(2026, 1, 15), CalendarRange.eventDate(millis, ZoneOffset.UTC))
    }
}
