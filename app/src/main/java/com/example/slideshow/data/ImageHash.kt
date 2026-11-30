package com.example.slideshow.data

import android.content.ContentResolver
import android.net.Uri
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/** MD5 helpers for matching an image against an imported tag file. */
object ImageHash {
    private const val BUFFER_SIZE = 64 * 1024

    fun md5(input: InputStream): String? = try {
        val digest = MessageDigest.getInstance("MD5")
        val buffer = ByteArray(BUFFER_SIZE)
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            digest.update(buffer, 0, read)
        }
        digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    } catch (e: Exception) {
        null
    }

    fun md5(contentResolver: ContentResolver, uri: Uri): String? = try {
        contentResolver.openInputStream(uri)?.use { md5(it) }
    } catch (e: Exception) {
        null
    }
}

/**
 * In-memory cache for one hash per displayed image. A tag lookup only needs the
 * hash when tags actually exist, so hashes are computed on demand, not per scan.
 */
object ImageHashCache {
    private val cache = ConcurrentHashMap<String, String>()

    fun key(uriString: String, fileSize: Long, dateModified: Long): String =
        "$uriString|$fileSize|$dateModified"

    fun get(key: String): String? = cache[key]

    fun put(key: String, hash: String) {
        cache[key] = hash
    }

    fun clear() {
        cache.clear()
    }

    fun md5(contentResolver: ContentResolver, item: ImageItem): String? {
        val key = key(item.uri.toString(), item.fileSize, item.dateModified)
        get(key)?.let { return it }
        val hash = ImageHash.md5(contentResolver, item.uri) ?: return null
        put(key, hash)
        return hash
    }
}
