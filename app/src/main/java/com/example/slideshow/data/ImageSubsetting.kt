package com.example.slideshow.data

/**
 * Pure orientation-subsetting and index rules shared by MainScreen and its tests.
 * Broken images (width or height 0) stay in the filtered list so they can still be
 * inspected rather than silently disappearing from the slideshow.
 */
object ImageSubsetting {
    fun <T> filter(
        items: List<T>,
        isLandscape: Boolean,
        enabled: Boolean,
        width: (T) -> Int,
        height: (T) -> Int
    ): List<T> = if (!enabled) {
        items
    } else {
        items.filter { item ->
            val w = width(item)
            val h = height(item)
            w <= 0 || h <= 0 || (isLandscape && w > h) || (!isLandscape && w < h)
        }
    }

    fun safeIndex(size: Int, index: Int): Int =
        if (size <= 0) 0 else index.coerceIn(0, size - 1)

    fun nextIndex(size: Int, index: Int): Int =
        if (size <= 0) 0 else (safeIndex(size, index) + 1) % size

    fun previousIndex(size: Int, index: Int): Int =
        if (size <= 0) 0 else (safeIndex(size, index) - 1 + size) % size
}
