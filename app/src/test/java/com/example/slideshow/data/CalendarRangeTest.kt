package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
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

    private fun julianDay(date: LocalDate): Long =
        date.toEpochDay() + CalendarRange.JULIAN_DAY_EPOCH_OFFSET

    private fun event(
        begin: LocalDate,
        endExclusive: LocalDate,
        startDay: Long? = julianDay(begin),
        endDay: Long? = julianDay(endExclusive.minusDays(1))
    ): CalendarEvent = CalendarEvent(
        title = "Test",
        begin = begin.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        end = endExclusive.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        allDay = true,
        location = null,
        description = null,
        organizer = null,
        availability = null,
        startDay = startDay,
        endDay = endDay
    )

    @Test
    fun allDayEventInChicagoUsesLocalStartDayNotUtcBegin() {
        // Dec 30 all-day: BEGIN is Dec 30 00:00 UTC = Dec 29 18:00 in Chicago.
        val chicago = ZoneId.of("America/Chicago")
        val begin = LocalDate.of(2026, 12, 30).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        assertEquals(LocalDate.of(2026, 12, 29), CalendarRange.eventDate(begin, chicago))

        val allDay = event(LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 31))

        assertEquals(listOf(LocalDate.of(2026, 12, 30)), CalendarRange.eventDates(allDay))
        assertFalse(CalendarRange.eventCoversDate(allDay, LocalDate.of(2026, 12, 29)))
        assertTrue(CalendarRange.eventCoversDate(allDay, LocalDate.of(2026, 12, 30)))
        assertFalse(CalendarRange.eventCoversDate(allDay, LocalDate.of(2026, 12, 31)))
    }

    @Test
    fun multiDayEventAppearsOnEveryDayFromStartDayThroughEndDay() {
        val multiDay = event(LocalDate.of(2026, 12, 30), LocalDate.of(2027, 1, 3))

        assertEquals(
            listOf(
                LocalDate.of(2026, 12, 30),
                LocalDate.of(2026, 12, 31),
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 2)
            ),
            CalendarRange.eventDates(multiDay)
        )
        assertFalse(CalendarRange.eventCoversDate(multiDay, LocalDate.of(2026, 12, 29)))
        assertTrue(CalendarRange.eventCoversDate(multiDay, LocalDate.of(2027, 1, 2)))
        assertFalse(CalendarRange.eventCoversDate(multiDay, LocalDate.of(2027, 1, 3)))
    }

    @Test
    fun missingDayColumnsFallBackToBeginDate() {
        val begin = LocalDate.of(2026, 12, 30).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val legacy = CalendarEvent(
            title = "Legacy",
            begin = begin,
            end = begin,
            allDay = false,
            location = null,
            description = null,
            organizer = null,
            availability = null
        )

        assertEquals(listOf(LocalDate.of(2026, 12, 30)), CalendarRange.eventDates(legacy))
    }
}
