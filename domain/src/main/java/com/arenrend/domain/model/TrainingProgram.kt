package com.arenrend.domain.model

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

/**
 * Программа тренировок на 1 неделю (микроцикл) или несколько недель (месячный план).
 */
data class TrainingProgram(
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val durationWeeks: Int = 4,         // 1 = недельный сплит, 4 = месячный план и т.д.
    val startDate: LocalDate? = null,   // Дата старта программы для расчёта текущей недели
    val isActive: Boolean = false,
    val schedule: List<ProgramDay> = emptyList()
)

/**
 * Назначение конкретного дневного шаблона на день недели внутри определённой недели цикла.
 * Если template == null, это день отдыха.
 */
data class ProgramDay(
    val id: Long = 0L,
    val weekNumber: Int,                // Номер недели (1..durationWeeks)
    val dayOfWeek: DayOfWeek,           // День недели (MONDAY..SUNDAY)
    val template: WorkoutTemplate? = null
)
