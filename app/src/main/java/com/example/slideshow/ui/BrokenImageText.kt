package com.example.slideshow.ui

/** User-facing copy shown when a photo in the selected folders cannot be decoded. */
object BrokenImageText {
    fun message(name: String): String =
        "Could not display \"$name\". The file may be damaged or unsupported. " +
            "Swipe or wait for the next photo."
}
