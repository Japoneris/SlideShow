package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageListPositionTest {

    @Test
    fun indexFollowsTheSamePhotoWhenNewBatchesAreAppended() {
        val before = listOf("a", "b", "c")
        val currentKey = ImageListPosition.keyAt(before, 2) { it }
        assertEquals("c", currentKey)

        val after = before + listOf("d", "e")
        assertEquals(2, ImageListPosition.indexOfKey(after, currentKey) { it })
    }

    @Test
    fun indexFollowsTheSamePhotoAfterReorderOrRemoval() {
        val key = "b"

        assertEquals(2, ImageListPosition.indexOfKey(listOf("a", "c", "b"), key) { it })
        assertEquals(1, ImageListPosition.indexOfKey(listOf("a", "b"), key) { it })
        assertEquals(0, ImageListPosition.indexOfKey(listOf("b"), key) { it })
    }

    @Test
    fun missingOrUnknownKeyFallsBackToFirstPhoto() {
        assertEquals(0, ImageListPosition.indexOfKey(listOf("a", "b"), null) { it })
        assertEquals(0, ImageListPosition.indexOfKey(listOf("a", "b"), "deleted") { it })
        assertEquals(0, ImageListPosition.indexOfKey(emptyList<String>(), "a") { it })
        assertNull(ImageListPosition.keyAt(emptyList<String>(), 3) { it })
        assertEquals("b", ImageListPosition.keyAt(listOf("a", "b"), 99) { it })
    }
}
