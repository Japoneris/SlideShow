package com.example.slideshow.ui

import org.junit.Assert.assertTrue
import org.junit.Test

class BrokenImageTextTest {
    @Test
    fun brokenImageMessageNamesTheFileAndExplainsWhatHappensNext() {
        val message = BrokenImageText.message("holiday.jpg")

        assertTrue(message.contains("holiday.jpg"))
        assertTrue(message.contains("Could not display"))
        assertTrue(message.contains("next photo"))
    }
}
