package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageSubsettingTest {
    private data class Photo(val name: String, val width: Int, val height: Int)

    private val filter: (List<Photo>, Boolean) -> List<Photo> = { items, isLandscape ->
        ImageSubsetting.filter(
            items,
            isLandscape = isLandscape,
            enabled = true,
            width = { it.width },
            height = { it.height }
        )
    }

    @Test
    fun portraitScreenCyclesThroughEveryPortraitAndBrokenPhotoOnly() {
        val photos = (1..6).map { Photo("landscape$it", 4000, 3000) } +
            (1..4).map { Photo("portrait$it", 3000, 4000) } +
            listOf(Photo("broken", 0, 0))

        val visible = filter(photos, false)

        assertEquals(5, visible.size)
        assertEquals(listOf("portrait1", "portrait2", "portrait3", "portrait4", "broken"), visible.map { it.name })
        assertFalse(visible.any { it.width > it.height })

        // The index must advance over the filtered list, never over the full list.
        var index = 0
        val visited = mutableListOf<String>()
        repeat(visible.size + 2) {
            visited += visible[ImageSubsetting.safeIndex(visible.size, index)].name
            index = ImageSubsetting.nextIndex(visible.size, index)
        }
        assertEquals(
            listOf("portrait1", "portrait2", "portrait3", "portrait4", "broken", "portrait1", "portrait2"),
            visited
        )
    }

    @Test
    fun landscapeScreenKeepsOnlyLandscapeAndBrokenPhotos() {
        val photos = listOf(
            Photo("landscape", 4000, 3000),
            Photo("portrait", 3000, 4000),
            Photo("broken", 0, 0)
        )

        assertEquals(
            listOf("landscape", "broken"),
            filter(photos, true).map { it.name }
        )
    }

    @Test
    fun exifRotatedPortraitIsKeptOnPortraitScreen() {
        // Stored sideways (EXIF orientation 6): raw 4000x3000, displayed 3000x4000.
        val stored = ExifMetadata.orientedDimensions(4000, 3000, 6)
        val photo = Photo("sideways", stored.first, stored.second)

        assertTrue(filter(listOf(photo), false).contains(photo))
        assertFalse(filter(listOf(photo), true).contains(photo))
    }

    @Test
    fun disabledSubsettingReturnsTheFullList() {
        val photos = listOf(Photo("landscape", 4000, 3000), Photo("portrait", 3000, 4000))

        assertEquals(
            photos,
            ImageSubsetting.filter(
                photos,
                isLandscape = false,
                enabled = false,
                width = { it.width },
                height = { it.height }
            )
        )
    }

    @Test
    fun indexHelpersClampAndWrap() {
        assertEquals(0, ImageSubsetting.safeIndex(0, 7))
        assertEquals(4, ImageSubsetting.safeIndex(5, 99))
        assertEquals(0, ImageSubsetting.safeIndex(5, -3))
        assertEquals(0, ImageSubsetting.nextIndex(0, 0))
        assertEquals(0, ImageSubsetting.previousIndex(0, 0))
        assertEquals(0, ImageSubsetting.nextIndex(5, 4))
        assertEquals(4, ImageSubsetting.previousIndex(5, 0))
        assertEquals(0, ImageSubsetting.nextIndex(5, 99))
        assertEquals(3, ImageSubsetting.previousIndex(5, 99))
    }
}
