package com.example.slideshow.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepSettingsTextTest {
    @Test
    fun scheduleNoteDescribesTheSoftwareOverlayWithoutPromisingBacklightChanges() {
        val note = SleepSettingsText.SCHEDULE_NOTE

        assertTrue(note.contains("foreground"))
        assertTrue(note.contains("black overlay"))
        assertTrue(note.contains("does not change"))
        assertFalse(note.contains("entirely"))
        assertFalse(note.contains("hardware off"))
    }
}
