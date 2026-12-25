package com.arenrend.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.arenrend.domain.model.ThemeMode
import com.arenrend.domain.model.UserSettings
import com.arenrend.domain.model.WeightUnit
import com.arenrend.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val DEFAULT_REST_SECONDS = intPreferencesKey("default_rest_seconds")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on_during_workout")
    }

    override fun observeSettings(): Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM

            val weightUnit = prefs[Keys.WEIGHT_UNIT]
                ?.let { runCatching { WeightUnit.valueOf(it) }.getOrNull() }
                ?: WeightUnit.KG

            val defaultRest = prefs[Keys.DEFAULT_REST_SECONDS] ?: 90
            val keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true

            UserSettings(
                themeMode = themeMode,
                weightUnit = weightUnit,
                defaultRestSeconds = defaultRest,
                keepScreenOnDuringWorkout = keepScreenOn
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    override suspend fun setWeightUnit(unit: WeightUnit) {
        dataStore.edit { prefs ->
            prefs[Keys.WEIGHT_UNIT] = unit.name
        }
    }

    override suspend fun setDefaultRestSeconds(seconds: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_REST_SECONDS] = seconds.coerceAtLeast(0)
        }
    }

    override suspend fun setKeepScreenOnDuringWorkout(keepScreenOn: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_ON] = keepScreenOn
        }
    }
}
