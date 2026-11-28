package com.example.slideshow.data

import java.time.LocalTime

object SleepSchedule {
    /** Inclusive start/end; schedules crossing midnight are active on either side. */
    fun isActive(
        now: LocalTime,
        enabled: Boolean,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int
    ): Boolean {
        if (!enabled) return false
        val start = LocalTime.of(startHour, startMinute)
        val end = LocalTime.of(endHour, endMinute)
        return if (start.isBefore(end)) {
            !now.isBefore(start) && !now.isAfter(end)
        } else {
            !now.isBefore(start) || !now.isAfter(end)
        }
    }
}
