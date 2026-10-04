package com.example.slideshow.data

import org.json.JSONArray
import org.json.JSONObject

data class QuickLink(
    val id: Long,
    val name: String,
    val uri: String,
    val icon: String? = null,
    val colorHex: String? = null
)

fun quickLinksToJson(links: List<QuickLink>): String {
    val array = JSONArray()
    links.forEach { link ->
        array.put(
            JSONObject().apply {
                put("id", link.id)
                put("name", link.name)
                put("uri", link.uri)
                link.icon?.let { put("icon", it) }
                link.colorHex?.let { put("color", it) }
            }
        )
    }
    return array.toString()
}

fun quickLinksFromJson(json: String?): List<QuickLink> {
    if (json.isNullOrBlank()) return emptyList()
    return try {
        val array = JSONArray(json)
        (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val name = obj.optString("name").trim()
            val uri = obj.optString("uri").trim()
            if (name.isEmpty() || uri.isEmpty()) {
                null
            } else {
                QuickLink(
                    id = obj.optLong("id"),
                    name = name,
                    uri = uri,
                    icon = obj.optString("icon").ifBlank { null },
                    colorHex = obj.optString("color").ifBlank { null }
                )
            }
        }
    } catch (e: Exception) {
        emptyList()
    }
}
