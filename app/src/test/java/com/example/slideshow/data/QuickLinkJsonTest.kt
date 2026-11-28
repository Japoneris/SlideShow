package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickLinkJsonTest {

    @Test
    fun allFieldsSurviveJsonRoundTrip() {
        val links = listOf(
            QuickLink(1L, "Home", "https://example.org", "home", "#38BDF8"),
            QuickLink(2L, "Call", "tel:+33123456789")
        )

        assertEquals(links, quickLinksFromJson(quickLinksToJson(links)))
    }

    @Test
    fun malformedJsonYieldsEmptyList() {
        assertTrue(quickLinksFromJson("{not json").isEmpty())
        assertTrue(quickLinksFromJson(null).isEmpty())
    }

    @Test
    fun blankJsonAndNonObjectEntriesAreHandled() {
        val json = """["not-an-object", {"name":"Ok","uri":"https://example.org"}]"""

        assertEquals(listOf(QuickLink(0L, "Ok", "https://example.org")), quickLinksFromJson(json))
        assertTrue(quickLinksFromJson("   ").isEmpty())
    }

    @Test
    fun entriesWithoutNameOrUriAreSkipped() {
        val json = """[{"id":1,"name":"","uri":"https://x"},{"id":2,"name":"Ok","uri":""}]"""

        assertTrue(quickLinksFromJson(json).isEmpty())
    }
}
