package com.example.slideshow.data

import java.util.Locale

/** Tags persisted by MD5 hash, so a renamed or moved photo keeps its tag. */
data class TagData(
    val manual: Map<String, String> = emptyMap(),
    val imported: Map<String, String> = emptyMap()
)

data class TagImportResult(val importedCount: Int, val conflictCount: Int)

/**
 * Tag persistence. Manual tags and imported tags are kept apart so an import
 * can be consolidated without silently destroying tags typed in the app.
 */
class TagStore(private val store: SettingsKeyValueStore) {
    private val manualKey = "image_tags_manual"
    private val importedKey = "image_tags_imported"

    var data: TagData = TagData(
        manual = TagJson.parseStored(store.getString(manualKey, null)),
        imported = TagJson.parseStored(store.getString(importedKey, null))
    )
        private set

    /** Manual tags win; an empty manual tag is an explicit "no tag" override. */
    fun resolve(hash: String): String? = data.manual[hash] ?: data.imported[hash]

    fun displayTag(hash: String): String? = resolve(hash)?.takeIf { it.isNotBlank() }

    fun setManual(hash: String, tag: String) {
        val normalized = hash.lowercase(Locale.ROOT)
        data = data.copy(manual = data.manual + (normalized to tag.trim()))
        persist()
    }

    fun importTags(tags: Map<String, String>, overwriteManual: Boolean): TagImportResult {
        val normalized = tags.mapKeys { it.key.lowercase(Locale.ROOT) }
        val conflicts = normalized.keys.count { it in data.manual }
        data = if (overwriteManual) {
            data.copy(
                manual = data.manual.filterKeys { it !in normalized.keys },
                imported = normalized
            )
        } else {
            data.copy(imported = normalized)
        }
        persist()
        return TagImportResult(normalized.size, conflicts)
    }

    fun clearImported() {
        data = data.copy(imported = emptyMap())
        persist()
    }

    /** One tag per hash, manual winning; blank manual tombstones are omitted. */
    fun exportTags(): Map<String, String> {
        val hashes = data.manual.keys + data.imported.keys
        return hashes.mapNotNull { hash ->
            val tag = when (val manualTag = data.manual[hash]) {
                null -> data.imported[hash]
                else -> manualTag.takeIf { it.isNotBlank() }
            }
            tag?.let { hash to it }
        }.toMap()
    }

    private fun persist() {
        store.putString(manualKey, TagJson.toJson(data.manual))
        store.putString(importedKey, TagJson.toJson(data.imported))
        store.apply()
    }
}
