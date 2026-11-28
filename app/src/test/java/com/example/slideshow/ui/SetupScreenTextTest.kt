package com.example.slideshow.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupScreenTextTest {

    @Test
    fun scanningNoticeTakesPrecedence() {
        val notice = SetupScreenText.notice(
            isScanning = true,
            hasFolder = true,
            imageCount = 0,
            errorMessage = "Old error"
        )

        assertEquals("Scanning photos", notice.title)
        assertTrue(notice.detail.contains("Reading the selected folder"))
    }

    @Test
    fun errorMessageIsShownWhenScanningHasFinished() {
        val notice = SetupScreenText.notice(
            isScanning = false,
            hasFolder = true,
            imageCount = 0,
            errorMessage = "Permission was denied"
        )

        assertEquals("Could not read the photo folder", notice.title)
        assertEquals("Permission was denied", notice.detail)
    }

    @Test
    fun firstRunInstructionsExplainTheSituationAndNextStep() {
        val notice = SetupScreenText.notice(
            isScanning = false,
            hasFolder = false,
            imageCount = 0,
            errorMessage = null
        )

        assertEquals("No photo folder selected", notice.title)
        assertTrue(notice.detail.contains("If you see this screen, either you just installed the app"))
        assertTrue(notice.detail.contains("Settings"))
        assertTrue(notice.detail.contains("Folder"))
    }

    @Test
    fun emptyFolderInstructionsAreShownWhenAFolderIsConfigured() {
        val notice = SetupScreenText.notice(
            isScanning = false,
            hasFolder = true,
            imageCount = 0,
            errorMessage = null
        )

        assertEquals("No photos in this folder", notice.title)
        assertTrue(notice.detail.contains("empty image folder"))
        assertTrue(notice.detail.contains("another folder"))
    }

    @Test
    fun readyNoticeIsShownWhenPhotosAreAvailable() {
        val notice = SetupScreenText.notice(
            isScanning = false,
            hasFolder = true,
            imageCount = 12,
            errorMessage = null
        )

        assertEquals("Ready", notice.title)
        assertTrue(notice.detail.contains("12 photos"))
    }
}
