package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TagStoreTest {
    private val hashA = "a".repeat(32)
    private val hashB = "b".repeat(32)

    private class InMemoryKeyValueStore : SettingsKeyValueStore {
        private val values = mutableMapOf<String, Any?>()

        override fun getString(key: String, defaultValue: String?): String? =
            if (key in values) values[key] as? String else defaultValue

        override fun getInt(key: String, defaultValue: Int): Int = values[key] as? Int ?: defaultValue
        override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
            values[key] as? Boolean ?: defaultValue
        override fun getFloat(key: String, defaultValue: Float): Float = values[key] as? Float ?: defaultValue
        override fun putString(key: String, value: String?) { values[key] = value }
        override fun putInt(key: String, value: Int) { values[key] = value }
        override fun putBoolean(key: String, value: Boolean) { values[key] = value }
        override fun putFloat(key: String, value: Float) { values[key] = value }
        override fun apply() = Unit
    }

    @Test
    fun manualTagWinsAndBlankManualTagHidesImportedTag() {
        val store = TagStore(InMemoryKeyValueStore())
        store.importTags(mapOf(hashA to "Imported", hashB to "Imported B"), overwriteManual = false)

        store.setManual(hashA.uppercase(), "  Typed by hand  ")
        assertEquals("Typed by hand", store.displayTag(hashA))
        assertEquals("Imported B", store.displayTag(hashB))

        store.setManual(hashA, "")
        assertNull(store.displayTag(hashA))
        assertEquals("Imported B", store.displayTag(hashB))
    }

    @Test
    fun importWithoutOverwriteKeepsExistingManualTags() {
        val keyValue = InMemoryKeyValueStore()
        val store = TagStore(keyValue)
        store.setManual(hashA, "Manual")
        store.setManual(hashB, "Manual B")

        val result = store.importTags(mapOf(hashA to "Imported"), overwriteManual = false)

        assertEquals(1, result.importedCount)
        assertEquals(1, result.conflictCount)
        assertEquals("Manual", store.displayTag(hashA))
        assertEquals("Manual B", store.displayTag(hashB))
    }

    @Test
    fun importWithOverwriteOnlyReplacesConflictingManualTags() {
        val store = TagStore(InMemoryKeyValueStore())
        store.setManual(hashA, "Manual")
        store.setManual(hashB, "Manual B")

        store.importTags(mapOf(hashA to "Imported"), overwriteManual = true)

        assertEquals("Imported", store.displayTag(hashA))
        assertEquals("Manual B", store.displayTag(hashB))
    }

    @Test
    fun tagsSurviveANewStoreOnTheSamePreferences() {
        val keyValue = InMemoryKeyValueStore()
        val first = TagStore(keyValue)
        first.setManual(hashA, "Manual")
        first.importTags(mapOf(hashB to "Imported"), overwriteManual = false)

        val reloaded = TagStore(keyValue)

        assertEquals("Manual", reloaded.displayTag(hashA))
        assertEquals("Imported", reloaded.displayTag(hashB))
    }

    @Test
    fun exportMergesManualAndImportedAndSkipsTombstones() {
        val store = TagStore(InMemoryKeyValueStore())
        store.importTags(
            mapOf(hashA to "Imported", hashB to "Imported B", "c".repeat(32) to "Hidden"),
            overwriteManual = false
        )
        store.setManual(hashA, "Manual")
        store.setManual("c".repeat(32), "")

        assertEquals(
            mapOf(hashA to "Manual", hashB to "Imported B"),
            store.exportTags()
        )
    }

    @Test
    fun clearingImportedTagsLeavesManualTagsAlone() {
        val store = TagStore(InMemoryKeyValueStore())
        store.setManual(hashA, "Manual")
        store.importTags(mapOf(hashB to "Imported"), overwriteManual = false)

        store.clearImported()

        assertEquals("Manual", store.displayTag(hashA))
        assertNull(store.displayTag(hashB))
    }
}
