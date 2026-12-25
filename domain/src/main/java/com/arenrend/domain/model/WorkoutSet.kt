package com.arenrend.domain.model

data class WorkoutSet(
    val id: Long = 0L,
    val setNumber: Int,
    val setType: SetType = SetType.WORKING,
    val weight: Double = 0.0,
    val reps: Int = 0,
    val durationSeconds: Int? = null,  // Время подхода (для планки, бассейна, кардио)
    val distanceMeters: Double? = null, // Дистанция в метрах (для бассейна, бега)
    val restSeconds: Int = 90,
    val isCompleted: Boolean = false,
    val isPersonalRecord: Boolean = false
) {
    val volume: Double
        get() = if (isCompleted) weight * reps else 0.0
}

enum class SetType {
    WARMUP, WORKING, FAILURE, DROP_SET
}
