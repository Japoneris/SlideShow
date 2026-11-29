package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageFoldersJsonTest {

    @Test
    fun roundTripKeepsAllSelectedFolders() {
        val folders = listOf(
            ImageFolder("content://provider/tree/primary%3ADCIM", "primary:DCIM", "DCIM"),
            ImageFolder(
                "content://provider/tree/primary%3ADocuments%2Fimages",
                "primary:Documents/images",
                "Documents/images"
            )
        )

        assertEquals(folders, imageFoldersFromJson(imageFoldersToJson(folders)))
    }

    @Test
    fun missingDocumentIdIsRecoveredFromTheUri() {
        val json = """[{"uri":"content://provider/tree/primary%3ADCIM%2FScreenshots"}]"""

        val folders = imageFoldersFromJson(json)

        assertEquals(1, folders.size)
        assertEquals("primary:DCIM/Screenshots", folders.first().documentId)
        assertEquals("DCIM/Screenshots", folders.first().displayPath)
    }

    @Test
    fun malformedJsonAndBlankUrisAreIgnored() {
        assertEquals(emptyList<ImageFolder>(), imageFoldersFromJson("not json"))
        assertEquals(emptyList<ImageFolder>(), imageFoldersFromJson(null))
        assertEquals(
            emptyList<ImageFolder>(),
            imageFoldersFromJson("""[{"uri":"  "}]""")
        )
    }
}
