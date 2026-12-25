package com.arenrend.domain.model

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val defaultRestSeconds: Int = 90,
    val keepScreenOnDuringWorkout: Boolean = true
)

enum class ThemeMode {
    SYSTEM, // Как в системе (по умолчанию)
    LIGHT,  // Всегда светлая
    DARK    // Всегда тёмная
}

enum class WeightUnit {
    KG,     // Килограммы
    LBS     // Фунты
}
