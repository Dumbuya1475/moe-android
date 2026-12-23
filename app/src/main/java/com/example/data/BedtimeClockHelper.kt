package com.example.data

import java.util.Calendar

object BedtimeClockHelper {

    /**
     * Checks whether [hourOfDay] (0..23) falls inside the configured bedtime window.
     * Supports overnight wraparound (e.g. 20..6 locks from 8 PM until 6 AM).
     * If [startHour] == [endHour], bedtime clock window is disabled.
     */
    fun isWithinBedtimeWindow(
        hourOfDay: Int,
        startHour: Int,
        endHour: Int,
    ): Boolean {
        val h = ((hourOfDay % 24) + 24) % 24
        val start = ((startHour % 24) + 24) % 24
        val end = ((endHour % 24) + 24) % 24
        return when {
            start == end -> false
            start > end -> h >= start || h < end
            else -> h in start until end
        }
    }

    fun isBedtimeRightNow(startHour: Int, endHour: Int): Boolean {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return isWithinBedtimeWindow(currentHour, startHour, endHour)
    }

    fun formatHourLabel(hourOfDay: Int): String {
        val h = ((hourOfDay % 24) + 24) % 24
        return when (h) {
            0 -> "12 AM"
            12 -> "12 PM"
            in 1..11 -> "$h AM"
            else -> "${h - 12} PM"
        }
    }
}
