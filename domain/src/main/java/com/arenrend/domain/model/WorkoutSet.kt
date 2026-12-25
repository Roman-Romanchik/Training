package com.arenrend.domain.model

data class WorkoutSet(
    val id: Long = 0L,
    val setNumber: Int,
    val setType: SetType = SetType.WORKING,
    val weight: Double = 0.0,
    val reps: Int = 0,
    val restSeconds: Int = 90,
    val isCompleted: Boolean = false,
    val isPersonalRecord: Boolean = false
) {
    /** Тоннаж подхода (учитывается только для завершённых неразминочных подходов или всех завершённых) */
    val volume: Double
        get() = if (isCompleted) weight * reps else 0.0
}

enum class SetType {
    WARMUP,     // Разминочный
    WORKING,    // Рабочий
    FAILURE,    // Отказной
    DROP_SET    // Дроп-сет
}
