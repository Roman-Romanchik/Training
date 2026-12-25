package com.arenrend.domain.usecase

import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.Equipment
import com.arenrend.domain.model.MuscleGroup
import com.arenrend.domain.model.ProgramDay
import com.arenrend.domain.model.TemplateExercise
import com.arenrend.domain.model.TrainingProgram
import com.arenrend.domain.model.WorkoutTemplate
import com.arenrend.domain.repository.TrainingProgramRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetTodayWorkoutPlanUseCaseTest {

    private val repository: TrainingProgramRepository = mockk()
    private val useCase = GetTodayWorkoutPlanUseCase(repository)

    @Test
    fun `returns scheduled workout for second week of 4-week program`() = runTest {
        val template = WorkoutTemplate(
            id = 1L,
            name = "День Б: Спина",
            exercises = listOf(
                TemplateExercise(
                    exercise = Exercise(1L, "Тяга верхнего блока", MuscleGroup.BACK, Equipment.CABLE),
                    orderIndex = 0
                )
            )
        )
        val program = TrainingProgram(
            id = 10L,
            name = "Месячный цикл",
            durationWeeks = 4,
            startDate = LocalDate(2026, 12, 1), // Вторник, 1-я неделя
            isActive = true,
            schedule = listOf(
                ProgramDay(weekNumber = 2, dayOfWeek = DayOfWeek.TUESDAY, template = template)
            )
        )
        every { repository.observeActiveProgram() } returns flowOf(program)

        // Проверяем вторник 2-й недели (8 декабря)
        val result = useCase(today = LocalDate(2026, 12, 8)).first()

        assertTrue(result is TodayPlanResult.ScheduledWorkout)
        val scheduled = result as TodayPlanResult.ScheduledWorkout
        assertEquals(2, scheduled.currentWeek)
        assertEquals("День Б: Спина", scheduled.template.name)
    }
}
