package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ImagePresentationTest {

    @Test
    fun zoomAndBlackBorderMapToTheirOwnPresentations() {
        assertEquals(ImagePresentation.CROP, imagePresentation(ImageFitMode.ZOOM))
        assertEquals(
            ImagePresentation.FIT_ON_BLACK,
            imagePresentation(ImageFitMode.BLACK_BORDER)
        )
    }

    @Test
    fun blurredBackgroundMapsToItsOwnPresentation() {
        assertEquals(
            ImagePresentation.BLURRED_BACKGROUND,
            imagePresentation(ImageFitMode.BLURRED_BACKGROUND)
        )
    }

    @Test
    fun everyDisplayModeKeepsItsOwnPresentation() {
        val expected = listOf(
            ImagePresentation.CROP,
            ImagePresentation.FIT_ON_BLACK,
            ImagePresentation.BLURRED_BACKGROUND
        )
        assertEquals(expected, ImageFitMode.values().map { imagePresentation(it) })
    }
}
