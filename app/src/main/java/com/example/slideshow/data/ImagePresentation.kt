package com.example.slideshow.data

/** How the selected image is drawn, derived from settings. */
enum class ImagePresentation {
    CROP,
    FIT_ON_BLACK,
    BLURRED_BACKGROUND
}

/**
 * Display mode is independent of orientation subsetting: subsetting only filters
 * which images are shown, it must not force a crop. A 16:9 photo on a 4:3 screen
 * can therefore still be shown with black borders or a blurred background.
 */
fun imagePresentation(mode: ImageFitMode): ImagePresentation = when (mode) {
    ImageFitMode.ZOOM -> ImagePresentation.CROP
    ImageFitMode.BLACK_BORDER -> ImagePresentation.FIT_ON_BLACK
    ImageFitMode.BLURRED_BACKGROUND -> ImagePresentation.BLURRED_BACKGROUND
}
