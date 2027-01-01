package com.example.slideshow.data

/** Policy for the foreground image-list refresh. */
object ImageListRefresh {
    /** How often the selected folders are rescanned while the app is in the foreground. */
    const val INTERVAL_MS = 30_000L

    /**
     * Only replace the displayed list when its contents changed, so an unchanged
     * rescan does not reset the slideshow's current index.
     */
    fun <T> shouldReplace(current: List<T>, updated: List<T>): Boolean = current != updated

    /** Appends only items not already present, preserving the existing order. */
    fun <T> mergeNew(current: List<T>, incoming: List<T>, keyOf: (T) -> String): List<T> {
        val known = current.mapTo(mutableSetOf(), keyOf)
        return current + incoming.filter { known.add(keyOf(it)) }
    }
}
