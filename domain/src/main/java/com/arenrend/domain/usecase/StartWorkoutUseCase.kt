package com.arenrend.domain.usecase

import com.arenrend.domain.model.SessionExercise
import com.arenrend.domain.model.SetType
import com.arenrend.domain.model.WorkoutSession
import com.arenrend.domain.model.WorkoutSet
import com.arenrend.domain.repository.WorkoutSessionRepository
import com.arenrend.domain.repository.WorkoutTemplateRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Instant

class StartWorkoutUseCase @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val templateRepository: WorkoutTemplateRepository
) {
    /**
     * Запускает новую тренировку (по шаблону или свободную).
     * @return ID созданной (или уже активной) тренировки.
     */
    suspend operator fun invoke(
        templateId: Long? = null,
        customName: String = "Свободная тренировка",
        now: Instant = Clock.System.now()
    ): Long {
        // Если уже есть незавершённая тренировка — возвращаем её, чтобы не плодить дубли
        sessionRepository.observeActiveSession().firstOrNull()?.let { active ->
            return active.id
        }

        val template = templateId?.let { templateRepository.getTemplateById(it) }

        val sessionExercises = template?.exercises?.map { templateEx ->
            val lastSets = sessionRepository.getLastCompletedSetsForExercise(templateEx.exercise.id)

            val initialSets = (1..templateEx.targetSets).map { setIndex ->
                val previousSet = lastSets.getOrNull(setIndex - 1)
                WorkoutSet(
                    setNumber = setIndex,
                    setType = SetType.WORKING,
                    weight = previousSet?.weight ?: 0.0,
                    reps = previousSet?.reps ?: templateEx.targetRepsMin,
                    restSeconds = templateEx.restSeconds,
                    isCompleted = false
                )
            }

            SessionExercise(
                exercise = templateEx.exercise,
                orderIndex = templateEx.orderIndex,
                notes = templateEx.notes,
                sets = initialSets
            )
        }
            ?: emptyList()

        val session = WorkoutSession(
            templateId = template?.id,
            name = template?.name ?: customName,
            startedAt = now,
            exercises = sessionExercises
        )

        return sessionRepository.createSession(session)
    }
}
