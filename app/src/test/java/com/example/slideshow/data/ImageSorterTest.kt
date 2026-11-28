package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class ImageSorterTest {

    private data class TestImage(val name: String, val modified: Long, val captured: Long)

    private fun sort(items: List<TestImage>, order: SortOrder, seed: Long = 0L) =
        ImageSorter.sort(
            items,
            order,
            seed,
            name = { it.name },
            modified = { it.modified },
            captured = { it.captured }
        )

    @Test
    fun dateImageSortUsesCaptureDateAndFallsBackToModifiedDate() {
        val images = listOf(
            TestImage("a", modified = 100, captured = 150),
            TestImage("b", modified = 100, captured = 0),
            TestImage("c", modified = 200, captured = 250)
        )

        assertEquals(listOf("b", "a", "c"), sort(images, SortOrder.DATE_IMAGE).map { it.name })
    }

    @Test
    fun nameAndDateAddedSortsUseTheirOwnKeys() {
        val images = listOf(
            TestImage("b", modified = 300, captured = 10),
            TestImage("a", modified = 100, captured = 20),
            TestImage("c", modified = 200, captured = 30)
        )

        assertEquals(listOf("a", "b", "c"), sort(images, SortOrder.NAME).map { it.name })
        assertEquals(listOf("a", "c", "b"), sort(images, SortOrder.DATE_ADDED).map { it.name })
    }

    @Test
    fun randomSortIsDeterministicForTheSameSeed() {
        val images = listOf(
            TestImage("a", modified = 100, captured = 150),
            TestImage("b", modified = 200, captured = 0),
            TestImage("c", modified = 300, captured = 250)
        )

        assertEquals(sort(images, SortOrder.RANDOM, 42L), sort(images, SortOrder.RANDOM, 42L))
    }

    @Test
    fun exifCaptureDateParsesValidTimestampAndRejectsInvalidOnes() {
        val expected = LocalDateTime.of(2024, 5, 6, 7, 8, 9)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        assertEquals(expected, ExifMetadata.parseCaptureDate("2024:05:06 07:08:09"))
        assertNull(ExifMetadata.parseCaptureDate("not a date"))
        assertNull(ExifMetadata.parseCaptureDate(null))
        assertNull(ExifMetadata.parseCaptureDate(""))
    }
}
