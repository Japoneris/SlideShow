package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TagStatsTest {
    private val hashA = "a".repeat(32)
    private val hashB = "b".repeat(32)
    private val hashC = "c".repeat(32)

    @Test
    fun countsAreUnknownWhileDeviceHashesAreMissing() {
        val stats = tagStats(setOf(hashA, hashB), deviceHashes = null)

        assertEquals(2, stats.taggedCount)
        assertNull(stats.onDeviceCount)
        assertNull(stats.orphanCount)
    }

    @Test
    fun splitsTagsBetweenImagesPresentAndMissing() {
        val stats = tagStats(setOf(hashA, hashB, hashC), deviceHashes = setOf(hashA, hashC))

        assertEquals(3, stats.taggedCount)
        assertEquals(2, stats.onDeviceCount)
        assertEquals(1, stats.orphanCount)
    }

    @Test
    fun everyTagIsAnOrphanWhenNoDeviceImageMatches() {
        val stats = tagStats(setOf(hashA), deviceHashes = emptySet())

        assertEquals(1, stats.taggedCount)
        assertEquals(0, stats.onDeviceCount)
        assertEquals(1, stats.orphanCount)
    }

    @Test
    fun noTagsMeansNoCounter() {
        val stats = tagStats(emptySet(), deviceHashes = setOf(hashA))

        assertEquals(0, stats.taggedCount)
        assertEquals(0, stats.onDeviceCount)
        assertEquals(0, stats.orphanCount)
    }
}
