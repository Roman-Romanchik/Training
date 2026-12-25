package com.arenrend.exercises

import com.arenrend.domain.model.ExerciseMetricType
import com.arenrend.domain.model.MuscleGroup

fun MuscleGroup.displayName(): String = when (this) {
    MuscleGroup.CHEST -> "Грудь"
    MuscleGroup.BACK -> "Спина"
    MuscleGroup.LEGS -> "Ноги"
    MuscleGroup.SHOULDERS -> "Плечи"
    MuscleGroup.BICEPS -> "Бицепс"
    MuscleGroup.TRICEPS -> "Трицепс"
    MuscleGroup.CORE -> "Пресс и кор"
    MuscleGroup.CARDIO -> "Кардио / Бассейн"
    MuscleGroup.FULL_BODY -> "Всё тело"
}

fun ExerciseMetricType.displayName(): String = when (this) {
    ExerciseMetricType.WEIGHT_AND_REPS -> "Вес + Повторения"
    ExerciseMetricType.REPS_ONLY -> "Только повторения"
    ExerciseMetricType.TIME_ONLY -> "Только время"
    ExerciseMetricType.DISTANCE_ONLY -> "Только дистанция"
    ExerciseMetricType.DISTANCE_AND_TIME -> "Дистанция + Время"
}
