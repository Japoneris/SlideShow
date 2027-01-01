package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageNavigationTest {

    /**
     * Mirrors a gesture listener installed once for a list: the navigation
     * instance is created a single time, while the index it reads is live.
     */
    private fun installNavigation(startIndex: Int = 0): Pair<ImageNavigation, () -> Int> {
        var index = startIndex
        val navigation = ImageNavigation(
            currentIndex = { index },
            onIndexChange = { index = it }
        )
        return navigation to { index }
    }

    private fun randomPhotos(count: Int, seed: Long): List<String> =
        ImageSorter.sort(
            (1..count).map { "photo$it" },
            SortOrder.RANDOM,
            seed,
            name = { it },
            modified = { 0L },
            captured = { 0L }
        )

    @Test
    fun repeatedNextSwipesVisitEveryRandomOrderedPhoto() {
        val photos = randomPhotos(12, seed = 42L)
        val (navigation, currentIndex) = installNavigation()

        val visited = mutableListOf<String>()
        repeat(photos.size * 3) {
            visited += photos[ImageSubsetting.safeIndex(photos.size, currentIndex())]
            navigation.next(photos.size)
        }

        val oneCycle = photos.map { it }
        assertEquals(oneCycle + oneCycle + oneCycle, visited)
        assertEquals(photos.toSet(), visited.toSet())
        assertEquals(0, currentIndex())
    }

    @Test
    fun repeatedPreviousSwipesVisitEveryRandomOrderedPhoto() {
        val photos = randomPhotos(9, seed = 17L)
        val (navigation, currentIndex) = installNavigation()

        val visited = mutableListOf<String>()
        repeat(photos.size * 2) {
            visited += photos[ImageSubsetting.safeIndex(photos.size, currentIndex())]
            navigation.previous(photos.size)
        }

        // Starting at 0, the first backward step wraps to the last photo.
        val oneCycle = listOf(photos.first()) + photos.reversed().dropLast(1)
        assertEquals(oneCycle + oneCycle, visited)
        assertEquals(photos.toSet(), visited.toSet())
        assertEquals(0, currentIndex())
    }

    @Test
    fun alternatingSwipesAlwaysResolveFromTheCurrentIndex() {
        val photos = randomPhotos(6, seed = 7L)
        val (navigation, currentIndex) = installNavigation()
        val visited = mutableListOf<String>()

        fun record() {
            visited += photos[ImageSubsetting.safeIndex(photos.size, currentIndex())]
        }

        record()                    // 0
        navigation.next(6); record() // 1
        navigation.next(6); record() // 2
        navigation.previous(6); record() // 1
        navigation.next(6); record() // 2
        navigation.next(6); record() // 3
        navigation.previous(6); record() // 2

        assertEquals(
            listOf(0, 1, 2, 1, 2, 3, 2).map { photos[it] },
            visited
        )
    }

    @Test
    fun autoAdvanceAndGestureSwipesShareTheSameLiveIndex() {
        val photos = randomPhotos(5, seed = 99L)
        val (navigation, currentIndex) = installNavigation()
        val visited = mutableListOf<Int>()

        // Simulate two independent callers using the same navigation state:
        // auto-advance and a long-lived swipe listener.
        val autoAdvance = { navigation.next(photos.size) }
        val swipeNext = { navigation.next(photos.size) }
        val swipePrevious = { navigation.previous(photos.size) }

        repeat(20) {
            visited += ImageSubsetting.safeIndex(photos.size, currentIndex())
            when (it % 4) {
                0 -> autoAdvance()
                1 -> swipeNext()
                2 -> swipePrevious()
                3 -> swipeNext()
            }
        }

        // The index must move by at most one per action and must not be pinned
        // to a snapshot from when the listeners were installed.
        visited.zip(visited.drop(1)).forEach { (from, to) ->
            val diff = to - from
            assertTrue(
                diff == 1 || diff == -1 ||
                    diff == photos.size - 1 || diff == -(photos.size - 1)
            )
        }
        assertTrue(visited.toSet().size > 2)
    }

    @Test
    fun shrinkingListClampsTheLiveIndexBeforeTheNextSwipe() {
        val photos = randomPhotos(10, seed = 5L)
        val (navigation, currentIndex) = installNavigation(startIndex = 8)

        navigation.next(photos.size)
        assertEquals(9, currentIndex())

        // List shrinks to 4 images; the live index is clamped to 3, so the next
        // gesture must wrap to 0 instead of jumping to 4 (out of range) or 0 from
        // a stale index.
        assertEquals(3, ImageSubsetting.safeIndex(4, currentIndex()))
        navigation.next(4)
        assertEquals(0, currentIndex())
    }

    @Test
    fun aSingleInstalledNavigationDoesNotOscillateBetweenTwoPhotos() {
        val photos = randomPhotos(8, seed = 2024L)
        val (navigation, currentIndex) = installNavigation()
        val staleIndexAtInstallation = currentIndex()

        // Reproduces the old failure: a listener whose callbacks captured the
        // index at installation time only ever targets index 1 (next) or 7
        // (previous), i.e. two photos out of eight.
        val staleNext = ImageSubsetting.nextIndex(photos.size, staleIndexAtInstallation)
        val stalePrevious = ImageSubsetting.previousIndex(photos.size, staleIndexAtInstallation)
        assertEquals(2, setOf(staleNext, stalePrevious).size)

        val visited = mutableSetOf<Int>()
        repeat(photos.size * 2) {
            visited += ImageSubsetting.safeIndex(photos.size, currentIndex())
            navigation.next(photos.size)
        }
        assertEquals((0 until photos.size).toSet(), visited)
        assertEquals(setOf(staleNext, stalePrevious), setOf(1, photos.size - 1))
    }
}
