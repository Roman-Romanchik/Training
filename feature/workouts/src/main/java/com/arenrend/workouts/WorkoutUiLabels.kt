package com.arenrend.workouts

import com.arenrend.domain.model.WorkoutType
import kotlinx.datetime.DayOfWeek

fun WorkoutType.displayName(): String = when (this) {
    WorkoutType.STRENGTH -> "Силовая"
    WorkoutType.DELOAD -> "Разгрузочная"
    WorkoutType.CARDIO -> "Кардио / Бассейн"
    WorkoutType.MIXED -> "Смешанная"
    WorkoutType.MOBILITY -> "Восстановление"
}

fun DayOfWeek.shortRussianName(): String = when (this) {
    DayOfWeek.MONDAY -> "Пн"
    DayOfWeek.TUESDAY -> "Вт"
    DayOfWeek.WEDNESDAY -> "Ср"
    DayOfWeek.THURSDAY -> "Чт"
    DayOfWeek.FRIDAY -> "Пт"
    DayOfWeek.SATURDAY -> "Сб"
    DayOfWeek.SUNDAY -> "Вс"
}

