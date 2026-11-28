package com.example.edutrack.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

/** 85 -> "1h 25m", 60 -> "1h", 20 -> "20m" */
fun formatDuration(minutes: Int): String = when {
    minutes < 60 -> "${minutes}m"
    minutes % 60 == 0 -> "${minutes / 60}h"
    else -> "${minutes / 60}h ${minutes % 60}m"
}

fun formatClock(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}

/** "Today", "Yesterday" or "Mon, 3 Nov". */
fun formatDay(epochDay: Long): String {
    val today = todayEpochDay()
    return when (epochDay) {
        today -> "Today"
        today - 1 -> "Yesterday"
        else -> LocalDate.ofEpochDay(epochDay)
            .format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
    }
}

fun formatDayLong(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()))

fun formatDayShort(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))

fun dayLabel(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())

/** Material date pickers speak UTC-midnight millis; we store epoch days. */
fun epochDayToMillis(epochDay: Long): Long = epochDay * 86_400_000L
fun millisToEpochDay(millis: Long): Long = Math.floorDiv(millis, 86_400_000L)
