package com.example.slideshow.data

/**
 * Framework-free navigation for a single ordered image list.
 *
 * A gesture listener is installed once per list and outlives many index
 * changes. Navigation must therefore read the index at gesture time from
 * [currentIndex], never from a value captured when the listener was installed;
 * otherwise repeated swipes always jump from the same stale index.
 */
class ImageNavigation(
    private val currentIndex: () -> Int,
    private val onIndexChange: (Int) -> Unit
) {
    fun next(size: Int) {
        onIndexChange(ImageSubsetting.nextIndex(size, currentIndex()))
    }

    fun previous(size: Int) {
        onIndexChange(ImageSubsetting.previousIndex(size, currentIndex()))
    }
}
