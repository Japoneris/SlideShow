package com.example.slideshow.data

import android.content.ContentResolver
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import androidx.exifinterface.media.ExifInterface

data class ImageItem(
    val uri: Uri,
    val name: String,
    val collectionName: String,
    val dateModified: Long,
    val dateTaken: Long = 0L,
    val fileSize: Long = 0,
    val width: Int = 0,
    val height: Int = 0,
    /** Subfolder path relative to the selected root, empty when at the root. */
    val relativeFolderPath: String = ""
) {
    /** Absolute path on the device when the SAF provider exposes one (local storage). */
    val absolutePath: String?
        get() = FolderPaths.absolutePath(
            documentId = FolderPaths.documentIdFromUriString(uri.toString()),
            authority = uri.authority.orEmpty()
        )
}

object ImageLoader {
    private const val TAG = "ImageLoader"

    private fun loadImageDimensions(contentResolver: ContentResolver, uri: Uri): Pair<Int, Int> {
        try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            return Pair(options.outWidth, options.outHeight)
        } catch (e: Exception) {
            Log.e(TAG, "Error loading image dimensions for $uri", e)
            return Pair(0, 0)
        }
    }

    private fun loadMetadata(contentResolver: ContentResolver, uri: Uri): ImageMetadata {
        var width = 0
        var height = 0
        var dateTaken = 0L
        var orientation = ExifInterface.ORIENTATION_NORMAL

        try {
            contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                dateTaken = ExifMetadata.parseCaptureDate(
                    exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                ) ?: 0L
                orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
                width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0)
                height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading image metadata for $uri", e)
        }

        if (width <= 0 || height <= 0) {
            val fallback = loadImageDimensions(contentResolver, uri)
            width = fallback.first
            height = fallback.second
        }

        // BitmapFactory and EXIF width/length report stored pixels; EXIF 5..8
        // rotate the displayed image by 90°, so swap them for orientation filtering.
        val oriented = ExifMetadata.orientedDimensions(width, height, orientation)
        return ImageMetadata(oriented.first, oriented.second, dateTaken)
    }

    /** Scans several directories and removes duplicates caused by overlapping folders.
     * [onBatch] receives deduplicated items as they are found, in bounded batches,
     * so the UI can start showing photos before the whole tree has been scanned. */
    suspend fun scanDirectories(
        context: Context,
        folders: List<ImageFolder>,
        onBatch: suspend (List<ImageItem>) -> Unit = {},
        batchSize: Int = ImageBatchCollector.DEFAULT_BATCH_SIZE
    ): List<ImageItem> {
        val collector = ImageBatchCollector<ImageItem>(
            batchSize = batchSize,
            keyOf = { FolderPaths.documentKey(it.uri.toString()) },
            onBatch = onBatch
        )
        folders.forEach { folder ->
            scanTree(
                context.contentResolver,
                folder.uri,
                // Reading EXIF would download every original from a remote provider.
                readMetadata = !FolderPaths.isRemoteTreeUri(folder.uriString),
                onItem = collector::add
            )
        }
        collector.flush()
        return collector.all
    }

    private suspend fun scanTree(
        contentResolver: ContentResolver,
        rootUri: Uri,
        readMetadata: Boolean,
        onItem: suspend (ImageItem) -> Unit
    ) {
        try {
            val rootDocId = DocumentsContract.getTreeDocumentId(rootUri)
            scanFolder(
                contentResolver, rootUri, rootDocId, "All Photos", "", onItem, readMetadata
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error scanning directory", e)
        }
    }

    private suspend fun scanFolder(
        contentResolver: ContentResolver,
        treeUri: Uri,
        parentDocId: String,
        collectionName: String,
        relativeFolderPath: String,
        onItem: suspend (ImageItem) -> Unit,
        readMetadata: Boolean
    ) {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            DocumentsContract.Document.COLUMN_SIZE
        )

        try {
            contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val modCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                if (idCol == -1 || nameCol == -1 || mimeCol == -1 || modCol == -1) {
                    return
                }

                while (cursor.moveToNext()) {
                    val docId = cursor.getString(idCol)
                    val displayName = cursor.getString(nameCol) ?: "Unnamed"
                    val mimeType = cursor.getString(mimeCol) ?: ""
                    val dateModified = cursor.getLong(modCol)
                    val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                    val fileSize = if (sizeCol != -1) cursor.getLong(sizeCol) else 0L

                    if (DocumentsContract.Document.MIME_TYPE_DIR == mimeType) {
                        val childPath = if (relativeFolderPath.isEmpty()) {
                            displayName
                        } else {
                            "$relativeFolderPath/$displayName"
                        }
                        scanFolder(
                            contentResolver, treeUri, docId, displayName, childPath, onItem, readMetadata
                        )
                    } else if (mimeType.startsWith("image/") || 
                               displayName.endsWith(".jpg", ignoreCase = true) || 
                               displayName.endsWith(".jpeg", ignoreCase = true) || 
                               displayName.endsWith(".png", ignoreCase = true) || 
                               displayName.endsWith(".webp", ignoreCase = true)) {
                        val fileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        val metadata = if (readMetadata) {
                            val cacheKey = ImageMetadataCache.key(
                                fileUri.toString(), fileSize, dateModified
                            )
                            ImageMetadataCache.get(cacheKey)
                                ?: loadMetadata(contentResolver, fileUri).also {
                                    ImageMetadataCache.put(cacheKey, it)
                                }
                        } else {
                            // Remote providers stream files on demand: use the listing's
                            // timestamp instead of downloading every original for EXIF.
                            ImageMetadata(0, 0, dateModified)
                        }
                        onItem(
                            ImageItem(
                                uri = fileUri,
                                name = displayName,
                                collectionName = collectionName,
                                dateModified = dateModified,
                                dateTaken = metadata.dateTaken,
                                fileSize = fileSize,
                                width = metadata.width,
                                height = metadata.height,
                                relativeFolderPath = relativeFolderPath
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error scanning folder: $parentDocId", e)
        }
    }
}
