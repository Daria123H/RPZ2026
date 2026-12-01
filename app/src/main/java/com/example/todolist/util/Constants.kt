package com.example.todolist.util

import androidx.compose.ui.graphics.Color
import com.example.todolist.data.entity.Task
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Priority {
    const val LOW = 0
    const val MEDIUM = 1
    const val HIGH = 2

    val all = listOf(LOW, MEDIUM, HIGH)

    fun label(priority: Int): String = when (priority) {
        LOW -> "Низький"
        HIGH -> "Високий"
        else -> "Середній"
    }

    fun color(priority: Int): Color = when (priority) {
        LOW -> Color(0xFF4CAF50)
        HIGH -> Color(0xFFF44336)
        else -> Color(0xFFFF9800)
    }
}

object Status {
    const val ACTIVE = 0
    const val COMPLETED = 1
    const val OVERDUE = 2

    fun label(status: Int): String = when (status) {
        COMPLETED -> "Виконане"
        OVERDUE -> "Прострочене"
        else -> "Активне"
    }
}

/** Фактичний статус завдання з урахуванням поточного часу. */
fun Task.effectiveStatus(now: Long = System.currentTimeMillis()): Int = when {
    status == Status.COMPLETED -> Status.COMPLETED
    dueDate < now -> Status.OVERDUE
    else -> Status.ACTIVE
}

object Formatters {
    fun dateTime(millis: Long): String =
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(millis))

    fun date(millis: Long): String =
        SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(millis))

    fun time(millis: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))

    fun weekday(millis: Long): String =
        SimpleDateFormat("EE", Locale("uk")).format(Date(millis))
}

/** Початок доби (00:00:00.000) для заданого моменту часу. */
fun startOfDay(millis: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = millis
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

const val DAY_MILLIS = 24L * 60 * 60 * 1000
