package com.example.data.sync

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.util.Log
import com.example.data.local.StudyTaskEntity
import java.util.Calendar
import java.util.TimeZone

class GoogleCalendarSyncManager(private val context: Context) {

    /**
     * Attempts to insert study task into Android CalendarContract (Google Calendar sync).
     * Returns event ID if successful, null if permission missing or failed.
     */
    fun syncTaskToCalendar(task: StudyTaskEntity): Long? {
        return try {
            val contentResolver: ContentResolver = context.contentResolver

            // Find primary calendar ID
            val calendarId = getPrimaryCalendarId(contentResolver) ?: 1L

            val cal = Calendar.getInstance()
            val startTimeMillis = cal.timeInMillis + (30 * 60 * 1000) // 30 mins from now
            val endTimeMillis = startTimeMillis + (task.durationMinutes * 60 * 1000)

            val values = ContentValues().apply {
                put(CalendarContract.Events.DTSTART, startTimeMillis)
                put(CalendarContract.Events.DTEND, endTimeMillis)
                put(CalendarContract.Events.TITLE, "📚 StudyPulse: ${task.title}")
                put(CalendarContract.Events.DESCRIPTION, "Subject: ${task.subject}\nGoal: ${task.description}\nSynced via StudyPulse AI")
                put(CalendarContract.Events.CALENDAR_ID, calendarId)
                put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
                put(CalendarContract.Events.HAS_ALARM, 1)
            }

            val uri = contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
            val eventId = uri?.lastPathSegment?.toLongOrNull()
            Log.d("GoogleCalendarSync", "Successfully synced study task to Calendar, event ID: $eventId")
            eventId
        } catch (e: Exception) {
            Log.e("GoogleCalendarSync", "Error syncing to calendar", e)
            null
        }
    }

    /**
     * Launches the system Google Calendar event creation intent as a fail-safe fallback or interactive flow.
     */
    fun createCalendarIntent(task: StudyTaskEntity): Intent {
        val cal = Calendar.getInstance()
        val startTimeMillis = cal.timeInMillis + (30 * 60 * 1000)
        val endTimeMillis = startTimeMillis + (task.durationMinutes * 60 * 1000)

        return Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startTimeMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endTimeMillis)
            putExtra(CalendarContract.Events.TITLE, "📚 Study: ${task.title} (${task.subject})")
            putExtra(CalendarContract.Events.DESCRIPTION, task.description)
            putExtra(CalendarContract.Events.EVENT_LOCATION, "Study Desk")
            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    private fun getPrimaryCalendarId(contentResolver: ContentResolver): Long? {
        val projection = arrayOf(CalendarContract.Calendars._ID, CalendarContract.Calendars.IS_PRIMARY)
        return try {
            contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idCol = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                    if (idCol >= 0) cursor.getLong(idCol) else null
                } else null
            }
        } catch (e: SecurityException) {
            null
        }
    }
}
