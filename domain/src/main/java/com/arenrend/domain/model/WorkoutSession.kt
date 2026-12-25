package com.arenrend.domain.model

import kotlin.time.Instant
import kotlin.time.Duration

/**
 * Фактическая тренировка.
 * Если templateId == null — это свободная тренировка, собранная в моменте.
 * Пока finishedAt == null — тренировка активна и может свободно редактироваться в зале.
 */
data class WorkoutSession(
    val id: Long = 0L,
    val templateId: Long? = null,
    val name: String,
    val type: WorkoutType = WorkoutType.STRENGTH,
    val startedAt: Instant,
    val finishedAt: Instant? = null,
    val notes: String = "",
    val exercises: List<SessionExercise> = emptyList()
) {
    val isActive: Boolean
        get() = finishedAt == null

    val totalVolume: Double
        get() = exercises.sumOf { it.totalVolume }

    val completedSetsCount: Int
        get() = exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }

    fun duration(now: Instant): Duration = (finishedAt ?: now) - startedAt
}

data class SessionExercise(
    val id: Long = 0L,
    val exercise: Exercise,
    val orderIndex: Int,
    val notes: String = "",
    val sets: List<WorkoutSet> = emptyList()
) {
    val totalVolume: Double
        get() = sets.sumOf { it.volume }
}
