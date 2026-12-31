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
    val availability: String?,
    /** Inclusive Julian start day in the local timezone (Instances.START_DAY). */
    val startDay: Long? = null,
    /** Inclusive Julian end day in the local timezone (Instances.END_DAY). */
    val endDay: Long? = null
)

/** One calendar collection readable through the provider (typically a DAVx⁵ sync). */
data class CalendarInfo(
    val id: Long,
    val displayName: String,
    val accountName: String?,
    val color: Int? = null
)

object CalendarService {

    // Read-only: the app never writes to the calendar provider.
    fun hasReadPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    // Calendars the provider exposes, i.e. every collection DAVx⁵ is allowed to sync
    // to the device. The list drives the per-calendar switches in the settings.
    fun queryCalendars(context: Context): List<CalendarInfo> {
        if (!hasReadPermission(context)) return emptyList()

        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.CALENDAR_COLOR
        )

        return try {
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                null,
                null,
                "${CalendarContract.Calendars.CALENDAR_DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                val nameIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                val accountIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
                val colorIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_COLOR)

                val calendars = mutableListOf<CalendarInfo>()
                while (cursor.moveToNext()) {
                    val id = if (idIdx >= 0) cursor.getLong(idIdx) else continue
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx)?.trim().orEmpty() else ""
                    calendars.add(
                        CalendarInfo(
                            id = id,
                            displayName = name.ifBlank { "(No name)" },
                            accountName = if (accountIdx >= 0) {
                                cursor.getString(accountIdx)?.trim()?.ifBlank { null }
                            } else null,
                            color = if (colorIdx >= 0) cursor.getInt(colorIdx) else null
                        )
                    )
                }
                calendars
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Reads events from the Android calendar provider, which is populated by DAVx5
    // syncing a self-hosted CalDAV server (Nextcloud, Radicale, Baïkal, ...).
    // The Instances table is used so recurring events come back already expanded.
    // An empty [calendarIds] means every calendar; otherwise only the selected
    // collections contribute events.
    fun queryEvents(
        context: Context,
        fromMillis: Long,
        toMillis: Long,
        calendarIds: Set<Long> = emptySet()
    ): List<CalendarEvent> {
        if (!hasReadPermission(context)) return emptyList()

        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, fromMillis)
        ContentUris.appendId(builder, toMillis)

        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.START_DAY,
            CalendarContract.Instances.END_DAY,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.EVENT_LOCATION,
            CalendarContract.Instances.DESCRIPTION,
            CalendarContract.Instances.ORGANIZER,
            CalendarContract.Instances.AVAILABILITY
        )
        val selection = calendarIdClause(calendarIds)
            ?.let { "${CalendarContract.Instances.CALENDAR_ID} IN ($it)" }

        return try {
            context.contentResolver.query(
                builder.build(),
                projection,
                selection,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                val endIdx = cursor.getColumnIndex(CalendarContract.Instances.END)
                val startDayIdx = cursor.getColumnIndex(CalendarContract.Instances.START_DAY)
                val endDayIdx = cursor.getColumnIndex(CalendarContract.Instances.END_DAY)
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
                    val startDay = if (startDayIdx >= 0 && !cursor.isNull(startDayIdx)) {
                        cursor.getLong(startDayIdx)
                    } else null
                    val endDay = if (endDayIdx >= 0 && !cursor.isNull(endDayIdx)) {
                        cursor.getLong(endDayIdx)
                    } else null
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
                            availability = availability,
                            startDay = startDay,
                            endDay = endDay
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

/**
 * Comma-separated calendar ids for an SQL `IN (...)` clause, or null when every
 * calendar is selected. Invalid ids are dropped so a stale preference cannot
 * produce an empty result set.
 */
fun calendarIdClause(calendarIds: Set<Long>): String? {
    val ids = calendarIds.filter { it > 0 }.distinct().sorted()
    return ids.takeIf { it.isNotEmpty() }?.joinToString(",")
}
