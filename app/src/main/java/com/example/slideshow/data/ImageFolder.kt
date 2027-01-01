package com.example.slideshow.data

import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder

/** One SAF-selected photo directory. [uri] is resolved lazily so JSON tests stay JVM-only. */
data class ImageFolder(
    val uriString: String,
    val documentId: String,
    val displayPath: String
) {
    val uri: Uri get() = Uri.parse(uriString)
}

enum class FolderOverlap { NONE, NESTED, SAME }

/** Pure path comparisons for SAF tree document ids such as "primary:DCIM/Screenshot". */
object FolderPaths {
    fun normalize(documentId: String): String =
        documentId.replace('\\', '/').trim('/').lowercase()

    fun relation(first: String, second: String): FolderOverlap {
        val a = normalize(first)
        val b = normalize(second)
        if (a.isEmpty() || b.isEmpty()) return FolderOverlap.NONE
        if (a == b) return FolderOverlap.SAME
        if (a.startsWith("$b/") || b.startsWith("$a/")) return FolderOverlap.NESTED
        return FolderOverlap.NONE
    }

    /** Strongest overlap against all existing folders: SAME outranks NESTED. */
    fun relationToAll(existingDocumentIds: List<String>, candidateDocumentId: String): FolderOverlap =
        existingDocumentIds
            .map { relation(it, candidateDocumentId) }
            .maxByOrNull { it.ordinal } ?: FolderOverlap.NONE

    /** Display path from a tree document id: "primary:DCIM/Screenshot" -> "DCIM/Screenshot". */
    fun displayPath(documentId: String): String =
        documentId.substringAfter(':', documentId).trim('/').ifEmpty { "Root Folder" }

    /**
     * Best-effort absolute device path for a SAF document id, e.g.
     * "primary:DCIM/Trip/IMG_1.jpg" on com.android.externalstorage.documents
     * -> "/storage/emulated/0/DCIM/Trip/IMG_1.jpg".
     * Returns null for providers that do not expose a filesystem path.
     */
    fun absolutePath(documentId: String, authority: String): String? {
        if (authority == "com.android.externalstorage.documents") {
            val volume = documentId.substringBefore(':', "primary")
            val relative = documentId.substringAfter(':', "").trim('/')
            val root = when (volume.lowercase()) {
                "primary", "home" -> "/storage/emulated/0"
                else -> "/storage/$volume"
            }
            return if (relative.isEmpty()) root else "$root/$relative"
        }
        if (authority == "com.android.providers.downloads.documents" &&
            documentId.startsWith("raw:")
        ) {
            return documentId.removePrefix("raw:")
        }
        return null
    }

    /** Recover a tree document id from a persisted tree URI without calling Android APIs. */
    fun documentIdFromUriString(uriString: String): String {
        val encoded = uriString.substringAfterLast('/')
        return runCatching { URLDecoder.decode(encoded, "UTF-8") }.getOrDefault(encoded)
    }

    /** Key used to dedupe images found through different overlapping tree URIs. */
    fun documentKey(documentUri: String): String =
        documentUri.substringAfterLast("/document/", documentUri)

    /**
     * True for SAF providers outside Android's built-in local storage providers.
     * Their files are streamed over the network, so per-image EXIF reads are too
     * expensive during a scan.
     */
    fun isRemoteTreeUri(uriString: String): Boolean {
        val authority = uriString.substringAfter("content://", "").substringBefore('/')
        if (authority.isEmpty()) return false
        return authority !in setOf(
            "com.android.externalstorage.documents",
            "com.android.providers.downloads.documents",
            "com.android.providers.media.documents"
        )
    }
}

fun imageFoldersToJson(folders: List<ImageFolder>): String {
    val array = JSONArray()
    folders.forEach { folder ->
        array.put(
            JSONObject().apply {
                put("uri", folder.uriString)
                put("documentId", folder.documentId)
                put("path", folder.displayPath)
            }
        )
    }
    return array.toString()
}

fun imageFoldersFromJson(json: String?): List<ImageFolder> {
    if (json.isNullOrBlank()) return emptyList()
    return try {
        val array = JSONArray(json)
        (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val uriString = obj.optString("uri").trim()
            if (uriString.isEmpty()) return@mapNotNull null
            val documentId = obj.optString("documentId").ifBlank {
                FolderPaths.documentIdFromUriString(uriString)
            }
            ImageFolder(
                uriString = uriString,
                documentId = documentId,
                displayPath = obj.optString("path").ifBlank { FolderPaths.displayPath(documentId) }
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}
