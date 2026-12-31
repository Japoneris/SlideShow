package com.example.slideshow.data

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object ExifMetadata {
    private val FORMATTER = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")

    /** Converts an EXIF DateTimeOriginal string to epoch millis, or null if unparseable. */
    fun parseCaptureDate(value: String?): Long? {
        val text = value?.trim()
        if (text.isNullOrBlank()) return null
        return try {
            LocalDateTime.parse(text, FORMATTER)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (e: Exception) {
            null
        }
    }

    /** EXIF orientations 5..8 rotate the image by 90°, swapping stored width and height. */
    fun swapsDimensions(orientation: Int): Boolean = orientation in 5..8

    fun orientedDimensions(width: Int, height: Int, orientation: Int): Pair<Int, Int> =
        if (swapsDimensions(orientation)) Pair(height, width) else Pair(width, height)

    fun parseRational(value: String): Double? {
        val parts = value.split("/")
        return when (parts.size) {
            1 -> parts[0].trim().toDoubleOrNull()
            2 -> {
                val numerator = parts[0].trim().toDoubleOrNull() ?: return null
                val denominator = parts[1].trim().toDoubleOrNull() ?: return null
                if (denominator == 0.0) null else numerator / denominator
            }
            else -> null
        }
    }

    fun parseGpsRational(rational: String?, ref: String?): Double? {
        val parts = rational?.split(",")
        if (parts?.size != 3) return null
        val degrees = parts[0].trim().split("/").map { it.toDoubleOrNull() }
        val minutes = parts[1].trim().split("/").map { it.toDoubleOrNull() }
        val seconds = parts[2].trim().split("/").map { it.toDoubleOrNull() }
        if (degrees.size != 2 || minutes.size != 2 || seconds.size != 2) return null
        val d = degrees[0] ?: return null
        val dDen = degrees[1] ?: return null
        val m = minutes[0] ?: return null
        val mDen = minutes[1] ?: return null
        val s = seconds[0] ?: return null
        val sDen = seconds[1] ?: return null
        if (dDen == 0.0 || mDen == 0.0 || sDen == 0.0) return null
        val result = d / dDen + m / mDen / 60.0 + s / sDen / 3600.0
        return if (ref == "S" || ref == "W") -result else result
    }
}
