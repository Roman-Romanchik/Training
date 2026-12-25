package com.arenrend.domain.model

data class Exercise(
    val id: Long = 0L,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipment: Equipment? = null,
    val metricType: ExerciseMetricType = ExerciseMetricType.WEIGHT_AND_REPS,
    val description: String = "",
    val isCustom: Boolean = false
)

enum class ExerciseMetricType {
    WEIGHT_AND_REPS,
    REPS_ONLY,
    TIME_ONLY,
    DISTANCE_ONLY,
    DISTANCE_AND_TIME
}

enum class MuscleGroup {
    CHEST, BACK, LEGS, SHOULDERS, BICEPS, TRICEPS, CORE, CARDIO, FULL_BODY
}
