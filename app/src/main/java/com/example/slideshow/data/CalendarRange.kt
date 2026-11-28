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

    fun eventDate(beginMillis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(beginMillis).atZone(zone).toLocalDate()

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
