package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TagJsonTest {
    private val hashA = "a".repeat(32)
    private val hashB = "b".repeat(32)

    @Test
    fun validFileNormalizesUppercaseHashesAndTrimsTags() {
        val result = TagJson.parse("""
            {"${hashA.uppercase()}": "  Family trip  ", "${hashB}": "Sunset"}
        """.trimIndent())

        assertTrue(result is TagParseResult.Success)
        val tags = (result as TagParseResult.Success).tags
        assertEquals("Family trip", tags[hashA])
        assertEquals("Sunset", tags[hashB])
    }

    @Test
    fun emptyFileIsRejected() {
        val result = TagJson.parse("   ")
        assertTrue(result is TagParseResult.Failure)
        assertEquals("The file is empty.", (result as TagParseResult.Failure).message)
    }

    @Test
    fun arrayIsRejected() {
        val result = TagJson.parse("[\"$hashA\"]")
        assertTrue(result is TagParseResult.Failure)
        assertEquals("The file is not valid JSON.", (result as TagParseResult.Failure).message)
    }

    @Test
    fun nonHashKeyIsRejected() {
        val result = TagJson.parse("{\"not-a-hash\": \"Holiday\"}")
        assertTrue(result is TagParseResult.Failure)
        assertTrue((result as TagParseResult.Failure).message.contains("MD5 hash"))
    }

    @Test
    fun nonStringValueIsRejected() {
        val result = TagJson.parse("{\"$hashA\": 12}")
        assertTrue(result is TagParseResult.Failure)
        assertEquals("The tag for $hashA must be text.", (result as TagParseResult.Failure).message)
    }

    @Test
    fun blankTagIsRejectedInImportedFile() {
        val result = TagJson.parse("{\"$hashA\": \"  \"}")
        assertTrue(result is TagParseResult.Failure)
        assertEquals("The tag for $hashA is empty.", (result as TagParseResult.Failure).message)
    }

    @Test
    fun overlyLongTagIsRejected() {
        val result = TagJson.parse("{\"$hashA\": \"${"x".repeat(MAX_TAG_LENGTH + 1)}\"}")
        assertTrue(result is TagParseResult.Failure)
        assertTrue((result as TagParseResult.Failure).message.contains("longer than"))
    }

    @Test
    fun hashesThatCollideAfterLowercasingAreRejected() {
        val result = TagJson.parse("{\"$hashB\": \"One\", \"${hashB.uppercase()}\": \"Two\"}")
        assertTrue(result is TagParseResult.Failure)
        assertEquals("Two keys use the same hash: $hashB.", (result as TagParseResult.Failure).message)
    }

    @Test
    fun storedTagsAllowBlankTombstonesAndIgnoreInvalidKeys() {
        val stored = TagJson.parseStored(
            "{\"$hashA\": \"\", \"bad-key\": \"ignored\", \"${hashB.uppercase()}\": \"Trip\"}"
        )
        assertEquals("", stored[hashA])
        assertEquals("Trip", stored[hashB])
        assertEquals(2, stored.size)
    }

    @Test
    fun roundTripPreservesTags() {
        val tags = mapOf(hashA to "Beach", hashB to "Mountains")
        val result = TagJson.parse(TagJson.toJson(tags))
        assertEquals(tags, (result as TagParseResult.Success).tags)
    }
}
