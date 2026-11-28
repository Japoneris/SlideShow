package com.example.slideshow.data

import kotlin.random.Random

/** Pure ordering rules shared by the UI; no Android types so they can be unit-tested. */
object ImageSorter {
    fun <T> sort(
        items: List<T>,
        order: SortOrder,
        seed: Long,
        name: (T) -> String,
        modified: (T) -> Long,
        captured: (T) -> Long
    ): List<T> = when (order) {
        SortOrder.NAME -> items.sortedBy(name)
        SortOrder.DATE_ADDED -> items.sortedBy(modified)
        SortOrder.DATE_IMAGE -> items.sortedBy { item ->
            captured(item).takeIf { it > 0L } ?: modified(item)
        }
        SortOrder.RANDOM -> items.shuffled(Random(seed))
    }
}
