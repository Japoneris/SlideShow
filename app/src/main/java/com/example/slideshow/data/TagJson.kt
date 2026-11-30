package com.example.slideshow.data

import org.json.JSONObject
import java.util.Locale

const val MAX_TAG_LENGTH = 200
private const val MAX_TAG_ENTRIES = 50_000
private val MD5_KEY_REGEX = Regex("^[0-9a-fA-F]{32}$")

sealed class TagParseResult {
    data class Success(val tags: Map<String, String>) : TagParseResult()
    data class Failure(val message: String) : TagParseResult()
}

/** Parses and validates the optional MD5 -> tag JSON file imported from settings. */
object TagJson {

    fun parse(json: String): TagParseResult {
        if (json.isBlank()) return TagParseResult.Failure("The file is empty.")

        val obj = try {
            JSONObject(json)
        } catch (e: Exception) {
            return TagParseResult.Failure("The file is not valid JSON.")
        }
        if (obj.length() > MAX_TAG_ENTRIES) {
            return TagParseResult.Failure("Too many entries (limit $MAX_TAG_ENTRIES).")
        }

        val tags = LinkedHashMap<String, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val hash = key.lowercase(Locale.ROOT)
            if (!MD5_KEY_REGEX.matches(key)) {
                return TagParseResult.Failure("\"$key\" is not a 32-character MD5 hash.")
            }
            if (hash in tags) {
                return TagParseResult.Failure("Two keys use the same hash: $hash.")
            }
            val value = obj.get(key)
            if (value !is String) {
                return TagParseResult.Failure("The tag for $hash must be text.")
            }
            val tag = value.trim()
            if (tag.isEmpty()) {
                return TagParseResult.Failure("The tag for $hash is empty.")
            }
            if (tag.length > MAX_TAG_LENGTH) {
                return TagParseResult.Failure(
                    "The tag for $hash is longer than $MAX_TAG_LENGTH characters."
                )
            }
            tags[hash] = tag
        }
        return TagParseResult.Success(tags)
    }

    /** Lenient loader for data this app wrote itself; blank tags are tombstones. */
    fun parseStored(json: String?): Map<String, String> {
        if (json.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(json)
            val tags = LinkedHashMap<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = obj.get(key)
                if (MD5_KEY_REGEX.matches(key) && value is String) {
                    tags[key.lowercase(Locale.ROOT)] = value.trim()
                }
            }
            tags
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun toJson(tags: Map<String, String>): String {
        val obj = JSONObject()
        tags.toSortedMap().forEach { (hash, tag) -> obj.put(hash, tag) }
        return obj.toString()
    }
}
