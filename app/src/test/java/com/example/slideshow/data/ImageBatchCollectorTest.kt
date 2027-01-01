package com.example.slideshow.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ImageBatchCollectorTest {

    @Test
    fun emitsBoundedBatchesAndFlushesRemainder() = runBlocking {
        val batches = mutableListOf<List<String>>()
        val collector = ImageBatchCollector(
            batchSize = 3,
            keyOf = { it },
            onBatch = { batches.add(it) }
        )

        repeat(7) { collector.add("img$it") }
        assertEquals(listOf(listOf("img0", "img1", "img2"), listOf("img3", "img4", "img5")), batches)

        collector.flush()
        assertEquals(
            listOf(
                listOf("img0", "img1", "img2"),
                listOf("img3", "img4", "img5"),
                listOf("img6")
            ),
            batches
        )
        assertEquals((0 until 7).map { "img$it" }, collector.all)
    }

    @Test
    fun duplicateItemsAreEmittedOnlyOnceAcrossFolders() = runBlocking {
        val batches = mutableListOf<List<String>>()
        val collector = ImageBatchCollector(
            batchSize = 2,
            keyOf = { it.substringAfterLast('/') },
            onBatch = { batches.add(it) }
        )

        collector.add("folderA/a.jpg")
        collector.add("folderA/b.jpg")
        collector.add("folderB/b.jpg") // duplicate key, must be skipped
        collector.add("folderB/c.jpg")
        collector.flush()

        assertEquals(
            listOf("folderA/a.jpg", "folderA/b.jpg", "folderB/c.jpg"),
            collector.all
        )
        assertEquals(
            listOf(listOf("folderA/a.jpg", "folderA/b.jpg"), listOf("folderB/c.jpg")),
            batches
        )
    }

    @Test
    fun emptyCollectorDoesNotEmitAnEmptyBatch() = runBlocking {
        var calls = 0
        val collector = ImageBatchCollector<String>(
            batchSize = 2,
            keyOf = { it },
            onBatch = { calls++ }
        )

        collector.flush()
        assertEquals(0, calls)
        assertEquals(emptyList<String>(), collector.all)
    }
}
