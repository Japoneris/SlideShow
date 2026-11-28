package com.example.slideshow.data

/** How the selected image is drawn, derived from settings. */
enum class ImagePresentation {
    CROP,
    FIT_ON_BLACK,
    BLURRED_BACKGROUND
}

fun imagePresentation(mode: ImageFitMode, subsettingEnabled: Boolean): ImagePresentation =
    if (subsettingEnabled) {
        ImagePresentation.CROP
    } else {
        when (mode) {
            ImageFitMode.ZOOM -> ImagePresentation.CROP
            ImageFitMode.BLACK_BORDER -> ImagePresentation.FIT_ON_BLACK
            ImageFitMode.BLURRED_BACKGROUND -> ImagePresentation.BLURRED_BACKGROUND
        }
    }
