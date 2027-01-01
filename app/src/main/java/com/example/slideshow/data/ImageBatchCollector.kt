package com.example.slideshow.data

/**
 * Emits deduplicated items in bounded batches while a directory tree is being
 * scanned, so the UI can display the first photos before the scan finishes.
 */
class ImageBatchCollector<T>(
    private val batchSize: Int = DEFAULT_BATCH_SIZE,
    private val keyOf: (T) -> String,
    private val onBatch: suspend (List<T>) -> Unit
) {
    private val seen = mutableSetOf<String>()
    private val accumulated = mutableListOf<T>()
    private var pending = mutableListOf<T>()

    val all: List<T> get() = accumulated

    suspend fun add(item: T) {
        if (!seen.add(keyOf(item))) return
        accumulated += item
        pending += item
        if (pending.size >= batchSize) flush()
    }

    suspend fun flush() {
        if (pending.isEmpty()) return
        onBatch(pending.toList())
        pending = mutableListOf()
    }

    companion object {
        const val DEFAULT_BATCH_SIZE = 20
    }
}
