package com.example.slideshow.data

import java.util.concurrent.ConcurrentHashMap

data class ImageMetadata(
    val width: Int,
    val height: Int,
    val dateTaken: Long
)

object ImageMetadataCache {
    private val entries = ConcurrentHashMap<String, ImageMetadata>()

    fun key(documentId: String, fileSize: Long, lastModified: Long): String =
        "$documentId|$fileSize|$lastModified"

    fun get(key: String): ImageMetadata? = entries[key]

    fun put(key: String, metadata: ImageMetadata) {
        entries[key] = metadata
    }

    fun clear() {
        entries.clear()
    }
}
