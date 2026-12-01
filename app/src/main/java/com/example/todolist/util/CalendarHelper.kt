package com.example.todolist.util

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract

fun addTaskToCalendar(
    context: Context,
    title: String,
    description: String,
    startTimeMillis: Long
) {
    val endTimeMillis = startTimeMillis + 60 * 60 * 1000

    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI

        putExtra(CalendarContract.Events.TITLE, title)
        putExtra(CalendarContract.Events.DESCRIPTION, description)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startTimeMillis)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endTimeMillis)
    }

    context.startActivity(intent)
}