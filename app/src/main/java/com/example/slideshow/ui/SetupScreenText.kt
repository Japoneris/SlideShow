package com.example.slideshow.ui

data class SetupNotice(val title: String, val detail: String)

object SetupScreenText {
    private const val INTRO =
        "If you see this screen, either you just installed the app, or you selected an empty image folder."

    fun notice(
        isScanning: Boolean,
        hasFolder: Boolean,
        imageCount: Int,
        errorMessage: String?
    ): SetupNotice = when {
        isScanning -> SetupNotice(
            title = "Scanning photos",
            detail = "Reading the selected folder. This can take a moment for large collections."
        )

        errorMessage != null -> SetupNotice(
            title = "Could not read the photo folder",
            detail = errorMessage
        )

        !hasFolder -> SetupNotice(
            title = "No photo folder selected",
            detail = "$INTRO Open the menu, choose Settings → Folder, then select a folder containing photos. You can also use the button below."
        )

        imageCount == 0 -> SetupNotice(
            title = "No photos in this folder",
            detail = "$INTRO Open Settings → Folder and choose another folder, or use the button below."
        )

        else -> SetupNotice(
            title = "Ready",
            detail = "$imageCount photos are available."
        )
    }
}
