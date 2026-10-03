package com.example.slideshow.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat

data class CalendarEvent(
    val title: String,
    val begin: Long,
    val end: Long,
    val allDay: Boolean,
    val location: String?,
    val description: String?,
    val organizer: String?,
    val availability: String?
)

object CalendarService {

    // Read-only: the app never writes to the calendar provider.
    fun hasReadPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    // Reads events from the Android calendar provider, which is populated by DAVx5
    // syncing a self-hosted CalDAV server (Nextcloud, Radicale, Baïkal, ...).
    // The Instances table is used so recurring events come back already expanded.
    fun queryEvents(context: Context, fromMillis: Long, toMillis: Long): List<CalendarEvent> {
        if (!hasReadPermission(context)) return emptyList()

        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, fromMillis)
        ContentUris.appendId(builder, toMillis)

        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.EVENT_LOCATION,
            CalendarContract.Instances.DESCRIPTION,
            CalendarContract.Instances.ORGANIZER,
            CalendarContract.Instances.AVAILABILITY
        )

        return try {
            context.contentResolver.query(
                builder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                val endIdx = cursor.getColumnIndex(CalendarContract.Instances.END)
                val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                val locationIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION)
                val descriptionIdx = cursor.getColumnIndex(CalendarContract.Instances.DESCRIPTION)
                val organizerIdx = cursor.getColumnIndex(CalendarContract.Instances.ORGANIZER)
                val availabilityIdx = cursor.getColumnIndex(CalendarContract.Instances.AVAILABILITY)

                val events = mutableListOf<CalendarEvent>()
                while (cursor.moveToNext()) {
                    val title = if (titleIdx >= 0) cursor.getString(titleIdx) ?: "" else ""
                    val begin = if (beginIdx >= 0) cursor.getLong(beginIdx) else 0L
                    val end = if (endIdx >= 0) cursor.getLong(endIdx) else begin
                    val allDay = if (allDayIdx >= 0) cursor.getInt(allDayIdx) == 1 else false
                    val location = if (locationIdx >= 0) {
                        cursor.getString(locationIdx)?.trim()?.ifBlank { null }
                    } else null
                    val description = if (descriptionIdx >= 0) {
                        cursor.getString(descriptionIdx)?.trim()?.ifBlank { null }
                    } else null
                    val organizer = if (organizerIdx >= 0) {
                        cursor.getString(organizerIdx)?.trim()?.ifBlank { null }
                    } else null
                    val availability = if (availabilityIdx >= 0) {
                        availabilityLabel(cursor.getInt(availabilityIdx))
                    } else null

                    events.add(
                        CalendarEvent(
                            title = title.ifBlank { "(No title)" },
                            begin = begin,
                            end = end,
                            allDay = allDay,
                            location = location,
                            description = description,
                            organizer = organizer,
                            availability = availability
                        )
                    )
                }
                events
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun availabilityLabel(availability: Int): String? = when (availability) {
        CalendarContract.Instances.AVAILABILITY_BUSY -> "Busy"
        CalendarContract.Instances.AVAILABILITY_FREE -> "Free"
        CalendarContract.Instances.AVAILABILITY_TENTATIVE -> "Tentative"
        else -> null
    }
}
