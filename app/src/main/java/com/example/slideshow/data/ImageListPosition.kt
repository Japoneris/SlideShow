package com.example.slideshow.data

/** Resolves the slideshow position by photo identity so incremental collection
 * updates do not jump back to the first image. */
object ImageListPosition {
    fun <T> indexOfKey(items: List<T>, key: String?, keyOf: (T) -> String): Int {
        if (key == null) return 0
        val index = items.indexOfFirst { keyOf(it) == key }
        return if (index >= 0) index else 0
    }

    fun <T> keyAt(items: List<T>, index: Int, keyOf: (T) -> String): String? =
        items.getOrNull(ImageSubsetting.safeIndex(items.size, index))?.let(keyOf)
}
