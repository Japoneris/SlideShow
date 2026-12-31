package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageListRefreshTest {
    @Test
    fun unchangedRescanDoesNotReplaceTheList() {
        val current = listOf("a.jpg", "b.jpg")

        assertFalse(ImageListRefresh.shouldReplace(current, listOf("a.jpg", "b.jpg")))
        assertTrue(ImageListRefresh.shouldReplace(current, listOf("a.jpg", "b.jpg", "c.jpg")))
        assertTrue(ImageListRefresh.shouldReplace(current, listOf("a.jpg")))
        assertTrue(ImageListRefresh.shouldReplace(emptyList(), listOf("a.jpg")))
    }

    @Test
    fun intervalIsThirtySeconds() {
        assertEquals(30_000L, ImageListRefresh.INTERVAL_MS)
    }
}
