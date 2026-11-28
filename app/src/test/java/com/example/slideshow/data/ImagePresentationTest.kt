package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ImagePresentationTest {

    @Test
    fun zoomAndBlackBorderMapToTheirOwnPresentations() {
        assertEquals(ImagePresentation.CROP, imagePresentation(ImageFitMode.ZOOM, false))
        assertEquals(
            ImagePresentation.FIT_ON_BLACK,
            imagePresentation(ImageFitMode.BLACK_BORDER, false)
        )
    }

    @Test
    fun blurredBackgroundModeIsSelectedWhenSubsettingIsOff() {
        assertEquals(
            ImagePresentation.BLURRED_BACKGROUND,
            imagePresentation(ImageFitMode.BLURRED_BACKGROUND, false)
        )
    }

    @Test
    fun subsettingOverridesEveryDisplayMode() {
        ImageFitMode.values().forEach { mode ->
            assertEquals(ImagePresentation.CROP, imagePresentation(mode, true))
        }
    }
}
