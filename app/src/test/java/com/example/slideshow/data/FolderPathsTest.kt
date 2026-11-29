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
}
