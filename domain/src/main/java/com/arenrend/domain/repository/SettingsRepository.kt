package com.arenrend.domain.repository

import com.arenrend.domain.model.ThemeMode
import com.arenrend.domain.model.UserSettings
import com.arenrend.domain.model.WeightUnit
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<UserSettings>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setWeightUnit(unit: WeightUnit)

    suspend fun setDefaultRestSeconds(seconds: Int)

    suspend fun setKeepScreenOnDuringWorkout(keepScreenOn: Boolean)
}
