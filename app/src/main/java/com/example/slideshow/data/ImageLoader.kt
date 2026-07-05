package com.example.slideshow.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log

data class ImageItem(
    val uri: Uri,
    val name: String,
    val collectionName: String,
    val dateModified: Long
)

object ImageLoader {
    private const val TAG = "ImageLoader"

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
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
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

                    if (DocumentsContract.Document.MIME_TYPE_DIR == mimeType) {
                        // Subdirectory represents a collection
                        scanFolder(contentResolver, treeUri, docId, displayName, outList)
                    } else if (mimeType.startsWith("image/") || 
                               displayName.endsWith(".jpg", ignoreCase = true) || 
                               displayName.endsWith(".jpeg", ignoreCase = true) || 
                               displayName.endsWith(".png", ignoreCase = true) || 
                               displayName.endsWith(".webp", ignoreCase = true)) {
                        val fileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        outList.add(
                            ImageItem(
                                uri = fileUri,
                                name = displayName,
                                collectionName = collectionName,
                                dateModified = dateModified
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
