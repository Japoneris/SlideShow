package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream

class ImageHashTest {
    @Test
    fun md5MatchesKnownDigest() {
        val hash = ImageHash.md5(ByteArrayInputStream("abc".toByteArray()))
        assertEquals("900150983cd24fb0d6963f7d28e17f72", hash)
    }

    @Test
    fun md5OfEmptyStreamIsKnownDigest() {
        val hash = ImageHash.md5(ByteArrayInputStream(ByteArray(0)))
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", hash)
    }
}
