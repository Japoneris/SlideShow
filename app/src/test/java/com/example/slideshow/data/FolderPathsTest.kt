package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderPathsTest {

    @Test
    fun identicalPathsAreReportedAsDuplicates() {
        assertEquals(
            FolderOverlap.SAME,
            FolderPaths.relation("primary:DCIM", "primary:DCIM")
        )
        assertEquals(
            FolderOverlap.SAME,
            FolderPaths.relation("primary:DCIM/", "PRIMARY:dcim")
        )
    }

    @Test
    fun parentAndChildFoldersOverlap() {
        assertEquals(
            FolderOverlap.NESTED,
            FolderPaths.relation("primary:DCIM", "primary:DCIM/Screenshot")
        )
        assertEquals(
            FolderOverlap.NESTED,
            FolderPaths.relation("primary:DCIM/Screenshot", "primary:DCIM")
        )
    }

    @Test
    fun similarlyNamedSiblingFoldersDoNotOverlap() {
        assertEquals(
            FolderOverlap.NONE,
            FolderPaths.relation("primary:DCIM", "primary:DCIMs")
        )
        assertEquals(
            FolderOverlap.NONE,
            FolderPaths.relation("primary:Documents/images", "primary:Documents/images2")
        )
    }

    @Test
    fun sameRelativePathOnDifferentRootsDoesNotOverlap() {
        assertEquals(
            FolderOverlap.NONE,
            FolderPaths.relation("primary:DCIM", "sdcard:DCIM")
        )
    }

    @Test
    fun unknownDocumentIdsCannotBeCompared() {
        assertEquals(FolderOverlap.NONE, FolderPaths.relation("", "primary:DCIM"))
    }

    @Test
    fun displayPathDropsTheProviderPrefix() {
        assertEquals("DCIM/Screenshot", FolderPaths.displayPath("primary:DCIM/Screenshot"))
        assertEquals("Root Folder", FolderPaths.displayPath("primary:"))
    }

    @Test
    fun strongestOverlapAcrossExistingFoldersIsUsed() {
        val candidate = "primary:DCIM/Screenshot"
        assertEquals(
            FolderOverlap.NONE,
            FolderPaths.relationToAll(emptyList(), candidate)
        )
        assertEquals(
            FolderOverlap.NESTED,
            FolderPaths.relationToAll(listOf("primary:DCIM", "primary:Pictures"), candidate)
        )
        assertEquals(
            FolderOverlap.SAME,
            FolderPaths.relationToAll(listOf("primary:DCIM", candidate), candidate)
        )
    }

    @Test
    fun remoteSafProvidersAreDetectedForExifSkip() {
        val localExternal = "content://com.android.externalstorage.documents/tree/primary%3ADCIM"
        val localDownloads = "content://com.android.providers.downloads.documents/tree/raw%3A/downloads"
        val davx5 = "content://at.bitfire.davdroid.webdav/document/1234"
        val nextcloud = "content://org.nextcloud.documents/document/abc"

        assertFalse(FolderPaths.isRemoteTreeUri(localExternal))
        assertFalse(FolderPaths.isRemoteTreeUri(localDownloads))
        assertTrue(FolderPaths.isRemoteTreeUri(davx5))
        assertTrue(FolderPaths.isRemoteTreeUri(nextcloud))
        assertFalse(FolderPaths.isRemoteTreeUri(""))
    }

    @Test
    fun documentKeyIsStableAcrossDifferentTreeRoots() {
        val fromParent = "content://provider/tree/primary%3ADCIM/document/primary%3ADCIM%2FScreenshot%2Fa.jpg"
        val fromChild = "content://provider/tree/primary%3ADCIM%2FScreenshot/document/primary%3ADCIM%2FScreenshot%2Fa.jpg"

        assertEquals(
            FolderPaths.documentKey(fromParent),
            FolderPaths.documentKey(fromChild)
        )
    }

    @Test
    fun documentIdIsDecodedFromTreeUri() {
        assertEquals(
            "primary:DCIM/Screenshot",
            FolderPaths.documentIdFromUriString(
                "content://com.android.externalstorage.documents/tree/primary%3ADCIM%2FScreenshot"
            )
        )
    }

    @Test
    fun absolutePathIncludesSubfoldersForLocalExternalStorage() {
        val authority = "com.android.externalstorage.documents"

        assertEquals(
            "/storage/emulated/0/DCIM/Trip/IMG_1234.jpg",
            FolderPaths.absolutePath("primary:DCIM/Trip/IMG_1234.jpg", authority)
        )
        assertEquals(
            "/storage/emulated/0",
            FolderPaths.absolutePath("primary:", authority)
        )
        assertEquals(
            "/storage/sdcard/Pictures/a.png",
            FolderPaths.absolutePath("sdcard:Pictures/a.png", authority)
        )
        assertEquals(
            "/storage/emulated/0/Download/a.png",
            FolderPaths.absolutePath(
                "raw:/storage/emulated/0/Download/a.png",
                "com.android.providers.downloads.documents"
            )
        )
    }

    @Test
    fun absolutePathIsUnavailableForRemoteOrOpaqueProviders() {
        assertEquals(null, FolderPaths.absolutePath("image:42", "com.android.providers.media.documents"))
        assertEquals(null, FolderPaths.absolutePath("abc123", "org.nextcloud.documents"))
        assertEquals(null, FolderPaths.absolutePath("1234", "com.android.providers.downloads.documents"))
    }

    @Test
    fun absolutePathWorksOnEncodedDocumentUri() {
        val uri = "content://com.android.externalstorage.documents/tree/primary%3ADCIM/document/primary%3ADCIM%2FTrip%2FIMG_1234.jpg"
        val decoded = FolderPaths.documentIdFromUriString(uri)
        assertEquals(
            "/storage/emulated/0/DCIM/Trip/IMG_1234.jpg",
            FolderPaths.absolutePath(decoded, "com.android.externalstorage.documents")
        )
    }
}
