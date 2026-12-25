package com.arenrend.domain.usecase

import com.arenrend.domain.model.SetType
import com.arenrend.domain.model.WorkoutSet
import com.arenrend.domain.repository.SettingsRepository
import com.arenrend.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class CompleteSetUseCase @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val settingsRepository: SettingsRepository
) {
    /**
     * Обновляет статус выполнения подхода.
     * @return Количество секунд для запуска таймера отдыха или null, если подход снят с выполнения.
     */
    suspend operator fun invoke(
        exerciseId: Long,
        set: WorkoutSet
    ): Int? {
        val newCompletedState = !set.isCompleted

        val isPersonalRecord = if (
            newCompletedState &&
            set.setType != SetType.WARMUP &&
            set.weight > 0.0 &&
            set.reps > 0
        ) {
            val previousBest = sessionRepository.getBestWeightForExercise(exerciseId) ?: 0.0
            set.weight > previousBest
        } else {
            false
        }

        val updatedSet = set.copy(
            isCompleted = newCompletedState,
            isPersonalRecord = isPersonalRecord
        )
        sessionRepository.updateSet(updatedSet)

        if (!newCompletedState) return null

        val defaultRest = settingsRepository.observeSettings().first().defaultRestSeconds
        return set.restSeconds.takeIf { it > 0 } ?: defaultRest
    }
}
