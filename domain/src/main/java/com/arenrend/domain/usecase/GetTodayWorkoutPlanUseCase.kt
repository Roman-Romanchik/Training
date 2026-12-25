package com.arenrend.domain.usecase

import com.arenrend.domain.model.TrainingProgram
import com.arenrend.domain.model.WorkoutTemplate
import com.arenrend.domain.repository.TrainingProgramRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import javax.inject.Inject

sealed interface TodayPlanResult {
    data object NoActiveProgram : TodayPlanResult
    data class RestDay(
        val programName: String,
        val currentWeek: Int,
        val totalWeeks: Int
    ) : TodayPlanResult
    data class ScheduledWorkout(
        val programName: String,
        val currentWeek: Int,
        val totalWeeks: Int,
        val template: WorkoutTemplate
    ) : TodayPlanResult
}

class GetTodayWorkoutPlanUseCase @Inject constructor(
    private val programRepository: TrainingProgramRepository
) {
    operator fun invoke(today: LocalDate): Flow<TodayPlanResult> {
        return programRepository.observeActiveProgram().map { program ->
            if (program == null) return@map TodayPlanResult.NoActiveProgram

            val currentWeek = calculateCurrentWeek(program, today)
            val todaySchedule = program.schedule.find {
                it.weekNumber == currentWeek && it.dayOfWeek == today.dayOfWeek
            }

            val template = todaySchedule?.template
            if (template == null) {
                TodayPlanResult.RestDay(
                    programName = program.name,
                    currentWeek = currentWeek,
                    totalWeeks = program.durationWeeks
                )
            } else {
                TodayPlanResult.ScheduledWorkout(
                    programName = program.name,
                    currentWeek = currentWeek,
                    totalWeeks = program.durationWeeks,
                    template = template
                )
            }
        }
    }

    private fun calculateCurrentWeek(program: TrainingProgram, today: LocalDate): Int {
        val start = program.startDate ?: return 1
        val daysPassed = start.daysUntil(today).coerceAtLeast(0)
        val totalWeeksPassed = daysPassed / 7
        return (totalWeeksPassed % program.durationWeeks) + 1
    }
}
