package com.example.slideshow.data

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.Instant

enum class CalendarViewMode(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month")
}

/** Pure calendar math shared with the widget; no Android or Compose types. */
object CalendarRange {
    fun queryRange(
        date: LocalDate,
        mode: CalendarViewMode,
        zone: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long> {
        val start: LocalDate = when (mode) {
            CalendarViewMode.DAY -> date
            CalendarViewMode.WEEK -> date.minusDays((date.dayOfWeek.value - 1).toLong())
            CalendarViewMode.MONTH -> YearMonth.from(date).atDay(1)
        }
        val end: LocalDate = when (mode) {
            CalendarViewMode.DAY -> date
            CalendarViewMode.WEEK -> start.plusDays(6)
            CalendarViewMode.MONTH -> YearMonth.from(date).atEndOfMonth()
        }
        return Pair(
            start.atStartOfDay(zone).toInstant().toEpochMilli(),
            end.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        )
    }

    /** Offset between Julian day numbers and java.time epoch days. */
    const val JULIAN_DAY_EPOCH_OFFSET = 2440588L

    fun eventDate(beginMillis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(beginMillis).atZone(zone).toLocalDate()

    /**
     * Local calendar days occupied by an event. CalendarContract.Instances stores
     * START_DAY/END_DAY as inclusive Julian days in the local timezone, which is
     * authoritative for all-day events: their BEGIN/END are UTC midnight and would
     * land on the previous day in western timezones. Falls back to BEGIN when the
     * day columns are absent.
     */
    fun eventDates(event: CalendarEvent): List<LocalDate> {
        val startDay = event.startDay
        val endDay = event.endDay
        if (startDay == null || endDay == null) return listOf(eventDate(event.begin))
        val first = LocalDate.ofEpochDay(startDay - JULIAN_DAY_EPOCH_OFFSET)
        val last = LocalDate.ofEpochDay(maxOf(endDay, startDay) - JULIAN_DAY_EPOCH_OFFSET)
        return (first.toEpochDay()..last.toEpochDay()).map { LocalDate.ofEpochDay(it) }
    }

    fun eventCoversDate(event: CalendarEvent, date: LocalDate): Boolean =
        eventDates(event).any { it == date }

    fun previousAnchor(date: LocalDate, mode: CalendarViewMode): LocalDate = when (mode) {
        CalendarViewMode.DAY -> date.minusDays(1)
        CalendarViewMode.WEEK -> date.minusDays(7)
        CalendarViewMode.MONTH -> addMonths(date, -1)
    }

    fun nextAnchor(date: LocalDate, mode: CalendarViewMode): LocalDate = when (mode) {
        CalendarViewMode.DAY -> date.plusDays(1)
        CalendarViewMode.WEEK -> date.plusDays(7)
        CalendarViewMode.MONTH -> addMonths(date, 1)
    }

    fun addMonths(date: LocalDate, months: Long): LocalDate {
        val target = YearMonth.from(date).plusMonths(months)
        return target.atDay(minOf(date.dayOfMonth, target.lengthOfMonth()))
    }
}
