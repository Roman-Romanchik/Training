package com.arenrend.domain.model

import kotlinx.datetime.LocalDate

data class BodyMeasurement(
    val id: Long = 0L,
    val date: LocalDate,
    val bodyWeight: Double? = null,     // Вес тела (кг или фунты в зависимости от настроек)
    val bodyFatPercent: Double? = null, // Процент жира (опционально)
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val hipsCm: Double? = null,
    val bicepsCm: Double? = null,
    val notes: String = ""
)
