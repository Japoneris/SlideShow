package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageMetadataCacheTest {

    @Test
    fun keyChangesWhenAnyIdentityComponentChanges() {
        val key = ImageMetadataCache.key("doc-1", 100L, 200L)

        assertNotEquals(key, ImageMetadataCache.key("doc-2", 100L, 200L))
        assertNotEquals(key, ImageMetadataCache.key("doc-1", 101L, 200L))
        assertNotEquals(key, ImageMetadataCache.key("doc-1", 100L, 201L))
    }

    @Test
    fun metadataIsReusedForSameKeyAndClearedOnRequest() {
        val key = ImageMetadataCache.key("doc-1", 100L, 200L)
        val metadata = ImageMetadata(1920, 1080, 1_700_000_000_000L)

        assertNull(ImageMetadataCache.get(key))
        ImageMetadataCache.put(key, metadata)
        assertEquals(metadata, ImageMetadataCache.get(key))

        ImageMetadataCache.clear()
        assertNull(ImageMetadataCache.get(key))
    }
}
