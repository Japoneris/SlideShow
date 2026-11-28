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
    val height: Int = 0
)

object ImageLoader {
    private const val TAG = "ImageLoader"

    private fun loadImageDimensions(contentResolver: ContentResolver, uri: Uri): Pair<Int, Int> {
        try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            return Pair(options.outWidth ?: 0, options.outHeight ?: 0)
        } catch (e: Exception) {
            Log.e(TAG, "Error loading image dimensions for $uri", e)
            return Pair(0, 0)
        }
    }

    private fun loadCaptureDate(contentResolver: ContentResolver, uri: Uri): Long {
        try {
            contentResolver.openInputStream(uri)?.use { stream ->
                return ExifMetadata.parseCaptureDate(
                    ExifInterface(stream).getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                ) ?: 0L
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading capture date for $uri", e)
        }
        return 0L
    }

    fun scanDirectory(context: Context, rootUri: Uri): List<ImageItem> {
        val imageList = mutableListOf<ImageItem>()
        val contentResolver = context.contentResolver
        
        try {
            val rootDocId = DocumentsContract.getTreeDocumentId(rootUri)
            scanFolder(contentResolver, rootUri, rootDocId, "All Photos", imageList)
        } catch (e: Exception) {
            Log.e(TAG, "Error scanning directory", e)
        }
        return imageList
    }

    private fun scanFolder(
        contentResolver: ContentResolver,
        treeUri: Uri,
        parentDocId: String,
        collectionName: String,
        outList: MutableList<ImageItem>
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
                        scanFolder(contentResolver, treeUri, docId, displayName, outList)
                    } else if (mimeType.startsWith("image/") || 
                               displayName.endsWith(".jpg", ignoreCase = true) || 
                               displayName.endsWith(".jpeg", ignoreCase = true) || 
                               displayName.endsWith(".png", ignoreCase = true) || 
                               displayName.endsWith(".webp", ignoreCase = true)) {
                        val fileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        val (width, height) = loadImageDimensions(contentResolver, fileUri)
                        outList.add(
                            ImageItem(
                                uri = fileUri,
                                name = displayName,
                                collectionName = collectionName,
                                dateModified = dateModified,
                                dateTaken = loadCaptureDate(contentResolver, fileUri),
                                fileSize = fileSize,
                                width = width,
                                height = height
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
