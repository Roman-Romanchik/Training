package com.arenrend.domain.model

data class Exercise(
    val id: Long = 0L,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipment: Equipment,
    val description: String = "",
    val isCustom: Boolean = false
)

enum class MuscleGroup {
    CHEST,      // Грудь
    BACK,       // Спина
    LEGS,       // Ноги
    SHOULDERS,  // Плечи
    BICEPS,     // Бицепс
    TRICEPS,    // Трицепс
    CORE,       // Пресс и кор
    CARDIO,     // Кардио
    FULL_BODY   // Всё тело
}

enum class Equipment {
    BARBELL,    // Штанга
    DUMBBELLS,  // Гантели
    MACHINE,    // Тренажёр
    CABLE,      // Блок / кроссовер
    BODYWEIGHT, // Свой вес
    KETTLEBELL, // Гиря
    OTHER       // Другое
}
