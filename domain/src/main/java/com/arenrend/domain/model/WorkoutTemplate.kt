package com.arenrend.domain.model

data class WorkoutTemplate(
    val id: Long = 0L,
    val name: String,
    val type: WorkoutType = WorkoutType.STRENGTH,
    val description: String = "",
    val exercises: List<TemplateExercise> = emptyList()
) {
    val totalPlannedSets: Int
        get() = exercises.sumOf { it.targetSets }
}


data class TemplateExercise(
    val id: Long = 0L,
    val exercise: Exercise,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12,
    val restSeconds: Int = 90,
    val notes: String = ""
)

enum class WorkoutType {
    STRENGTH, // Силовая
    DELOAD,   // Разгрузочная
    CARDIO,   // Кардио / Бассейн
    MIXED,    // Смешанная (силовая + кардио/функционал)
    MOBILITY  // Восстановление / Растяжка
}
