package com.arenrend.common.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.number
import kotlinx.datetime.todayIn
import java.util.Locale
import kotlin.time.Clock

object WorkoutFormatters {

    /** Форматирует секунды в MM:SS (например, 90 -> "01:30") или HH:MM:SS, если больше часа */
    fun formatDurationSeconds(totalSeconds: Int): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0)
        val hours = safeSeconds / 3600
        val minutes = (safeSeconds % 3600) / 60
        val seconds = safeSeconds % 60

        return if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    /** Форматирует вес без лишнего нуля после точки (80.0 -> "80", 82.5 -> "82.5") */
    fun formatWeight(weight: Double): String {
        return if (weight % 1.0 == 0.0) {
            weight.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", weight)
        }
    }

    /** Форматирует дистанцию (до 1000 м -> "850 м", от 1000 м -> "1.5 км") */
    fun formatDistance(meters: Double): String {
        return if (meters < 1000.0) {
            "${meters.toInt()} м"
        } else {
            val km = meters / 1000.0
            "${formatWeight(km)} км"
        }
    }

    /** Форматирует дату в привычный формат ДД.ММ.ГГГГ */
    fun formatDate(date: LocalDate): String {
        return String.format(
            Locale.US,
            "%02d.%02d.%04d",
            date.day,
            date.month.number,
            date.year
        )
    }

    /** Возвращает текущую локальную дату устройства */
    fun today(): LocalDate = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())
}
