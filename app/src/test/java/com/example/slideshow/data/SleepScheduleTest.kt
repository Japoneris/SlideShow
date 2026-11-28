package com.example.slideshow.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class SleepScheduleTest {

    @Test
    fun disabledScheduleIsNeverActive() {
        assertFalse(SleepSchedule.isActive(LocalTime.of(23, 0), false, 22, 0, 7, 0))
    }

    @Test
    fun sameDayScheduleIsActiveBetweenStartAndEnd() {
        assertTrue(SleepSchedule.isActive(LocalTime.of(22, 30), true, 22, 0, 23, 0))
        assertFalse(SleepSchedule.isActive(LocalTime.of(21, 59), true, 22, 0, 23, 0))
        assertFalse(SleepSchedule.isActive(LocalTime.of(23, 1), true, 22, 0, 23, 0))
    }

    @Test
    fun overnightScheduleWrapsPastMidnight() {
        assertTrue(SleepSchedule.isActive(LocalTime.of(23, 30), true, 22, 0, 7, 0))
        assertTrue(SleepSchedule.isActive(LocalTime.of(3, 0), true, 22, 0, 7, 0))
        assertFalse(SleepSchedule.isActive(LocalTime.of(12, 0), true, 22, 0, 7, 0))
    }

    @Test
    fun boundariesAreIncluded() {
        assertTrue(SleepSchedule.isActive(LocalTime.of(22, 0), true, 22, 0, 23, 0))
        assertTrue(SleepSchedule.isActive(LocalTime.of(23, 0), true, 22, 0, 23, 0))
    }
}
